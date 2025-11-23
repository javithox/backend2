package org.example.controller;


import jakarta.validation.Valid;
import org.example.models.Empleado;
import org.example.services.EmpleadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/empleado")
public class EmpleadoController {

    @Autowired
    private EmpleadoService empleadoService;
    @GetMapping
    public ResponseEntity<List<Empleado>> findAll() {
        List<Empleado> empleados = this.empleadoService.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(empleados);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Optional<Empleado>> findById(@PathVariable Long id) {
        Optional<Empleado> empleado = this.empleadoService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(empleado);
    }

    @PostMapping
    public ResponseEntity<Empleado> save(@Valid @RequestBody Empleado empleado) {
        Empleado saved = this.empleadoService.save(empleado);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
