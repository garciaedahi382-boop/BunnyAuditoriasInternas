package com.bunny.auditoriasinternas.repositories;

import com.bunny.auditoriasinternas.models.Auditoria;
import com.bunny.auditoriasinternas.models.EstadoAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findByPlanId(Long planId);

    List<Auditoria> findByEstado(EstadoAuditoria estado);

    @Query("SELECT a FROM Auditoria a WHERE a.plan.id = :planId AND a.estado = :estado")
    List<Auditoria> findByPlanIdAndEstado(@Param("planId") Long planId, @Param("estado") EstadoAuditoria estado);
}