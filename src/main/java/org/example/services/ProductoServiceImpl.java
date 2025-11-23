package org.example.services;

import org.example.models.Producto;
import org.example.repositories.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoServiceImpl implements ProductoService{
    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public List<Producto> findAll() {
        return this.productoRepository.findAll();
    }

    @Override
    public Optional<Producto> findById(Long id) {
        return this.productoRepository.findById(id);
    }

    @Override
    public Producto save(Producto producto) {
        return this.productoRepository.save(producto);
    }

    @Override
    public Producto deleteById(Long id) {
         this.productoRepository.deleteById(id);
        return null;
    }
}
