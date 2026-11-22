package com.estudiante.hotel_mirador_.repository;

import com.estudiante.hotel_mirador_.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Usuario findByUsername(String username);
}