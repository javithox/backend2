package org.example;

import org.example.models.Usuario;
import org.example.repositories.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class BackendAplication {
    public static void main(String[] args) {
        SpringApplication.run(BackendAplication.class, args);
    }

    @Bean
    CommandLineRunner createInitialAdmin(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            Usuario admin = usuarioRepository.findByUsername("admin").orElseGet(Usuario::new);
            admin.setRunUsuario("00000000-0");
            admin.setNombreUsuario("Administrador Lulubel");
            admin.setCorreo("admin@lulubel.com");
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("Admin123*"));
            admin.setRole("ADMIN");
            usuarioRepository.save(admin);
        };
    }
}