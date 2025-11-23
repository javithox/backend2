package org.example.services;



import org.example.models.Producto;


import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> findAll();
    Optional<Producto> findById(Long id);
    Producto save(Producto producto);
    Producto deleteById(Long id);

}
