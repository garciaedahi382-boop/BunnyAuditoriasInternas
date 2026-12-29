package com.bunny.auditoriasinternas.repositories;

import com.bunny.auditoriasinternas.models.ProgramaAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgramaAuditoriaRepository extends JpaRepository<ProgramaAuditoria, Long> {

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdNot(String nombre, Long id);
}
