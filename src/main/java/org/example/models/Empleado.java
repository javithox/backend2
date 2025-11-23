package org.example.models;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter @Setter
@ToString
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "Empleado")
public class Empleado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empleado")
    private Long idEmpleado;
    @Column(nullable = false)
    @NotBlank(message = "El campo de Rut no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private String runEmpleado;
    @Column(nullable = false)
    @NotBlank(message = "El campo de nombre empleado no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private String nombreEmpleado;
    @Column(nullable = false)
    @NotBlank(message = "El campo de correo empleado no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private String correoEmpleado;
}
