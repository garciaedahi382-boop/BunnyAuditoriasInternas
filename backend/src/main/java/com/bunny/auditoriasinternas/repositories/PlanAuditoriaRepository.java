package com.bunny.auditoriasinternas.repositories;

import com.bunny.auditoriasinternas.models.PlanAuditoria;
import com.bunny.auditoriasinternas.models.EstadoPlanAuditoria;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PlanAuditoriaRepository extends JpaRepository<PlanAuditoria, Long> {

    boolean existsByProgramaId(Long programaId);

    List<PlanAuditoria> findByProgramaId(Long programaId);

    List<PlanAuditoria> findByEstado(EstadoPlanAuditoria estado);

    @Query("SELECT p FROM PlanAuditoria p WHERE p.programa.id = :programaId AND p.estado = :estado")
    List<PlanAuditoria> findByProgramaIdAndEstado(@Param("programaId") Long programaId, @Param("estado") EstadoPlanAuditoria estado);
}
