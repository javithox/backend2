package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.example.models.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.Date;
import java.util.Map;

import static org.example.security.TokenJwtConfig.*;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final AuthenticationManager authenticationManager;

    public AuthController(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario credentials) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(credentials.getUsername(), credentials.getPassword())
            );

            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
            String role = "ROLE_USER";
            for (GrantedAuthority authority : authorities) {
                String authorityName = authority.getAuthority();
                role = authorityName.startsWith("ROLE_") ? authorityName : "ROLE_" + authorityName;
                break;
            }

            Claims claims = Jwts.claims()
                    .add("authorities", new ObjectMapper().writeValueAsString(authorities))
                    .add("role", role)
                    .add("username", authentication.getName())
                    .build();

            String token = Jwts.builder()
                    .subject(authentication.getName())
                    .claims(claims)
                    .expiration(new Date(System.currentTimeMillis() + 3600000))
                    .issuedAt(new Date())
                    .signWith(SECRET_KEY)
                    .compact();

            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "username", authentication.getName(),
                    "role", role,
                    "message", "Inicio de sesión exitoso"
            ));
        } catch (BadCredentialsException | org.springframework.security.core.userdetails.UsernameNotFoundException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "message", "Usuario o contraseña inválidos",
                    "error", "Bad credentials"
            ));
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "message", "No fue posible iniciar sesión",
                    "error", exception.getMessage()
            ));
        }
    }
}
