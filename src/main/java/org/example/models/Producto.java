package org.example.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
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
    @NotBlank(message = "El nombre del producto no puede estar vacío")
    private String nombreProducto;

    @Column(nullable = false)
    @Positive(message = "El precio debe ser mayor que cero")
    private Integer precioProducto;

    @Column(length = 40)
    private String categoriaProducto;

    @Column(length = 1000)
    private String descripcionProducto;

    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stockProducto;

    @Column(length = 4000)
    private String imagenUrl;
}
