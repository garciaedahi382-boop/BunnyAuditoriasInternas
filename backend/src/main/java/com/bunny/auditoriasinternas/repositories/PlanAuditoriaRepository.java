package com.bunny.auditoriasinternas.repositories;

import com.bunny.auditoriasinternas.models.PlanAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanAuditoriaRepository extends JpaRepository<PlanAuditoria, Long> {

    boolean existsByProgramaId(Long programaId);
}
