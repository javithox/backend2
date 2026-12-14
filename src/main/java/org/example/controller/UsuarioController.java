package org.example.controller;


import jakarta.validation.Valid;
import org.example.models.Usuario;
import org.example.services.Usuarioservice;
import org.example.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/usuario")
public class UsuarioController {

    @Autowired private Usuarioservice usuarioService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<List<Usuario>> findAll() { return ResponseEntity.ok(usuarioService.findAll()); }

    @GetMapping("/{id}")
    public ResponseEntity<Optional<Usuario>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.findById(id));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Optional<Usuario> usuario = usuarioRepository.findByUsername(authentication.getName());
        if (usuario.isEmpty()) return ResponseEntity.notFound().build();
        Usuario data = usuario.get();
        data.setPassword(null);
        return ResponseEntity.ok(data);
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMe(Authentication authentication, @RequestBody Map<String, Object> changes) {
        if (authentication == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Optional<Usuario> found = usuarioRepository.findByUsername(authentication.getName());
        if (found.isEmpty()) return ResponseEntity.notFound().build();

        Usuario usuario = found.get();
        if (changes.get("nombreUsuario") != null) usuario.setNombreUsuario(String.valueOf(changes.get("nombreUsuario")).trim());
        if (changes.get("correo") != null) usuario.setCorreo(String.valueOf(changes.get("correo")).trim());
        if (changes.get("runUsuario") != null) usuario.setRunUsuario(String.valueOf(changes.get("runUsuario")).trim());
        if (changes.get("password") != null) {
            String password = String.valueOf(changes.get("password")).trim();
            if (!password.isEmpty()) usuario.setPassword(passwordEncoder.encode(password));
        }

        Usuario saved = usuarioRepository.save(usuario);
        saved.setPassword(null);
        return ResponseEntity.ok(saved);
    }

    @PostMapping
    public ResponseEntity<Usuario> save(@Valid @RequestBody Usuario usuario) {
        usuario.setRole("USER");
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.save(usuario));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody Usuario usuario) {
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("message", "El nombre de usuario ya existe"));
        }
        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            return ResponseEntity.badRequest().body(Map.of("message", "El correo ya está registrado"));
        }
        usuario.setRole("USER");
        Usuario saved = usuarioService.save(usuario);
        saved.setPassword(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
