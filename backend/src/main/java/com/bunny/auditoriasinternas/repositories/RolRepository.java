package com.bunny.auditoriasinternas.repositories;

import com.bunny.auditoriasinternas.models.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Long> {
}