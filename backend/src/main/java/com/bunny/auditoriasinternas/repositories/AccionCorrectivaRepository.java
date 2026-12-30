package com.bunny.auditoriasinternas.repositories;

import com.bunny.auditoriasinternas.models.AccionCorrectiva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccionCorrectivaRepository extends JpaRepository<AccionCorrectiva, Long> {

    List<AccionCorrectiva> findByHallazgoId(Long hallazgoId);
}