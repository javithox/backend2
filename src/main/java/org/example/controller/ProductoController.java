package org.example.controller;


import jakarta.validation.Valid;
import org.example.models.Producto;
import org.example.services.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/Productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<Producto>> findAll(){
        List<Producto> productos = this.productoService.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(productos);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Optional<Producto>> findById(@PathVariable Long id) {
        Optional<Producto> producto = this.productoService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(producto);
    }

    @PostMapping
    public ResponseEntity<Producto> save(@Valid @RequestBody Producto producto) {
        Producto saved = this.productoService.save(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    @DeleteMapping
    public Producto deleteById(@PathVariable Long id){
        return this.productoService.deleteById(id);
    }
}
