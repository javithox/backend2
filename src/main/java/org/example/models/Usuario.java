package org.example.models;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter @Setter
@ToString
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {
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
    @Column(nullable = false)
    @NotBlank(message = "El campo de correo no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private String correo;
}
