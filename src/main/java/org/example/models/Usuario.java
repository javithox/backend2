package org.example.models;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter @Setter
@ToString(exclude = "password")
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;
    @Column(nullable = false)
    @NotBlank(message = "El campo de rut no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private String runUsuario;
    @Column(nullable = false)
    @NotBlank(message = "El campo de nombre no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private String nombreUsuario;
    @Column(nullable = false, unique = true)
    @Email(message = "Debe ingresar un correo válido")
    @NotBlank(message = "El campo de correo no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private String correo;
    @Column(nullable = false, unique = true)
    @NotBlank(message = "El usuario no puede estar vacío")
    private String username;
    @Column(nullable = false)
    @NotBlank(message = "La contraseña no puede estar vacía")
    private String password;
    @Column(nullable = false)
    private String role = "USER";

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String normalizedRole = role == null ? "USER" : role.trim().toUpperCase();
        if (normalizedRole.startsWith("ROLE_")) normalizedRole = normalizedRole.substring(5);
        if (!normalizedRole.equals("ADMIN")) normalizedRole = "USER";
        return List.of(new SimpleGrantedAuthority("ROLE_" + normalizedRole));
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
