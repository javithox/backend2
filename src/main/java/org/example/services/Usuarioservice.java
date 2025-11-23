package org.example.services;



import org.example.models.Usuario;


import java.util.List;
import java.util.Optional;


public interface Usuarioservice{
    List<Usuario> findAll();
    Optional<Usuario> findById(Long id);
    Usuario save(Usuario usuario);
    void deleteById(Long id);
}
