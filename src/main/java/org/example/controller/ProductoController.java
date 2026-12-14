package org.example.controller;


import jakarta.validation.Valid;
import org.example.models.Producto;
import org.example.services.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/Productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<Producto>> findAll(){
        List<Producto> productos = this.productoService.findAll();
        for (Producto producto : productos) {
            producto.setCategoriaProducto(inferCategory(producto.getNombreProducto(), producto.getCategoriaProducto()));
        }
        return ResponseEntity.status(HttpStatus.OK).body(productos);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Optional<Producto>> findById(@PathVariable Long id) {
        Optional<Producto> producto = this.productoService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(producto);
    }

    @PostMapping
    public ResponseEntity<Producto> save(@Valid @RequestBody Producto producto) {
        String category = inferCategory(producto.getNombreProducto(), producto.getCategoriaProducto());
        producto.setCategoriaProducto(category);
        if (producto.getStockProducto() == null) producto.setStockProducto(0);
        if (producto.getDescripcionProducto() == null || producto.getDescripcionProducto().isBlank()) {
            producto.setDescripcionProducto("Producto de alta calidad seleccionado para tu hogar.");
        }
        Producto saved = this.productoService.save(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    @DeleteMapping("/{id}")
    public Producto deleteById(@PathVariable Long id){
        return this.productoService.deleteById(id);
    }

    private String inferCategory(String name, String requestedCategory) {
        if (requestedCategory != null && !requestedCategory.isBlank()) return requestedCategory.trim();
        String text = (name == null ? "" : name).toLowerCase(Locale.ROOT);
        if (text.matches(".*(cocina|plato|taza|vaso|cubierto|olla|sarten|cuchillo|vasija).*")) return "Cocina";
        if (text.matches(".*(decor|florero|cuadro|vela|adorno|lampara|jarron).*")) return "Decoración";
        if (text.matches(".*(textil|cojin|manta|cortina|alfombra|toalla|saban).*")) return "Textiles";
        if (text.matches(".*(organiza|caja|estante|canasto|recipiente|bandeja|contenedor).*")) return "Organización";
        return "Decoración";
    }
}
