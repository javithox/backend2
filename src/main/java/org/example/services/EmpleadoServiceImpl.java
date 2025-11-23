package org.example.services;

import org.example.models.Empleado;
import org.example.repositories.EmpleadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmpleadoServiceImpl implements EmpleadoService{
    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Override
    public List<Empleado> findAll() {
        return this.empleadoRepository.findAll();
    }

    @Override
    public Optional<Empleado> findById(Long id) {
        return this.empleadoRepository.findById(id);
    }

    @Override
    public Empleado save(Empleado empleado) {
        return this.empleadoRepository.save(empleado);
    }

    @Override
    public void deleteById(Long id) {
        this.empleadoRepository.deleteById(id);

    }
}
