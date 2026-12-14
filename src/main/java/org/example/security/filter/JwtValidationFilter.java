package org.example.security.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.example.security.TokenJwtConfig.CONTENT_TYPE;
import static org.example.security.TokenJwtConfig.HEADER_STRING;
import static org.example.security.TokenJwtConfig.JWT_TOKEN_PREFIX;
import static org.example.security.TokenJwtConfig.SECRET_KEY;

public class JwtValidationFilter extends BasicAuthenticationFilter {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public JwtValidationFilter(AuthenticationManager authenticationManager) {
        super(authenticationManager);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String header = request.getHeader(HEADER_STRING);
        if (header == null || !header.startsWith(JWT_TOKEN_PREFIX)) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(JWT_TOKEN_PREFIX.length()).trim();
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(SECRET_KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String username = claims.getSubject();
            Collection<? extends GrantedAuthority> authorities = authoritiesFrom(claims);
            if (username == null || username.isBlank() || authorities.isEmpty()) {
                writeUnauthorized(response, "El token no contiene identidad o permisos válidos.");
                return;
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            chain.doFilter(request, response);
        } catch (JwtException exception) {
            writeUnauthorized(response, "El token no es válido o expiró.");
        }
    }

    /**
     * El login actual incluye un claim role firmado. Se usa como fuente canónica para
     * evitar depender de la deserialización de authorities, que históricamente se guardó
     * como JSON serializado dentro de otro JSON. Los tokens antiguos conservan fallback.
     */
    private Collection<? extends GrantedAuthority> authoritiesFrom(Claims claims) {
        String roleClaim = claims.get("role", String.class);
        if (roleClaim != null && !roleClaim.isBlank()) {
            return List.of(authorityFor(roleClaim));
        }

        Object legacyClaim = claims.get("authorities");
        if (!(legacyClaim instanceof String serializedAuthorities)) {
            return List.of();
        }

        try {
            JsonNode nodes = OBJECT_MAPPER.readTree(serializedAuthorities);
            if (!nodes.isArray()) return List.of();
            List<GrantedAuthority> authorities = new ArrayList<>();
            for (JsonNode node : nodes) {
                String authority = node.isTextual()
                        ? node.asText()
                        : node.path("authority").asText("");
                if (!authority.isBlank()) authorities.add(authorityFor(authority));
            }
            return authorities;
        } catch (IOException exception) {
            return List.of();
        }
    }

    private SimpleGrantedAuthority authorityFor(String role) {
        String normalized = role.trim().toUpperCase(Locale.ROOT);
        if (!normalized.startsWith("ROLE_")) normalized = "ROLE_" + normalized;
        // No se concede ningún rol desconocido ni se permite que se convierta en admin.
        if (!normalized.equals("ROLE_ADMIN")) normalized = "ROLE_USER";
        return new SimpleGrantedAuthority(normalized);
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(CONTENT_TYPE);
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(Map.of(
                "message", message,
                "error", "Unauthorized"
        )));
    }
}