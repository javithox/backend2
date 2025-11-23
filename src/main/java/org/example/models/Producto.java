package org.example.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Table(name = "Productos")
@Getter @Setter
@ToString
@NoArgsConstructor @AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long idProducto;
    @Column(nullable = false)
    @NotBlank(message = "El campo de nombre producto no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private String nombreProducto;
    @Column(nullable = false)
    @NotBlank(message = "El campo de precio no puede estar vacio")
    @Pattern(regexp = "el campo",message = "debe ser completado")
    private Integer precioProducto;
}
