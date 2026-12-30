package com.bunny.auditoriasinternas.repositories;

import com.bunny.auditoriasinternas.models.Hallazgo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HallazgoRepository extends JpaRepository<Hallazgo, Long> {

    List<Hallazgo> findByAuditoriaId(Long auditoriaId);
}