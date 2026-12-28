package com.bunny.auditoriasinternas.repositories;

import com.bunny.auditoriasinternas.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByUsuario(String usuario);
}