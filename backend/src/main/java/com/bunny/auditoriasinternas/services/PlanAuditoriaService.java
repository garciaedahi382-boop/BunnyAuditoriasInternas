package com.bunny.auditoriasinternas.services;

import com.bunny.auditoriasinternas.dtos.PlanAuditoriaDto;
import com.bunny.auditoriasinternas.models.EstadoPlanAuditoria;
import com.bunny.auditoriasinternas.models.PlanAuditoria;
import com.bunny.auditoriasinternas.repositories.PlanAuditoriaRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PlanAuditoriaService {

    private final PlanAuditoriaRepository planRepository;

    public PlanAuditoriaService(PlanAuditoriaRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Transactional(readOnly = true)
    public List<PlanAuditoriaDto> listar() {
        return planRepository.findAll().stream()
                .map(PlanAuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlanAuditoriaDto> listarPorPrograma(Long programaId) {
        return planRepository.findByProgramaId(programaId).stream()
                .map(PlanAuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlanAuditoriaDto> listarPorEstado(EstadoPlanAuditoria estado) {
        return planRepository.findByEstado(estado).stream()
                .map(PlanAuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlanAuditoriaDto> listarPorProgramaYEstado(Long programaId, EstadoPlanAuditoria estado) {
        return planRepository.findByProgramaIdAndEstado(programaId, estado).stream()
                .map(PlanAuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PlanAuditoriaDto obtener(Long id) {
        PlanAuditoria plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan de auditoría no encontrado con id: " + id));
        return PlanAuditoriaDto.desdeEntity(plan);
    }

    @Transactional
    public PlanAuditoriaDto crear(@Valid PlanAuditoriaDto dto) {
        PlanAuditoria plan = new PlanAuditoria();
        aplicarDatos(plan, dto);
        plan.setFechaCreacion(LocalDateTime.now());
        plan.setEstado(dto.estado());
        return PlanAuditoriaDto.desdeEntity(planRepository.save(plan));
    }

    @Transactional
    public PlanAuditoriaDto actualizar(Long id, @Valid PlanAuditoriaDto dto) {
        PlanAuditoria plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan de auditoría no encontrado con id: " + id));
        aplicarDatos(plan, dto);
        plan.setFechaActualizacion(LocalDateTime.now());
        plan.setEstado(dto.estado());
        return PlanAuditoriaDto.desdeEntity(planRepository.save(plan));
    }

    @Transactional
    public void eliminar(Long id) {
        planRepository.deleteById(id);
    }

    private void aplicarDatos(PlanAuditoria plan, PlanAuditoriaDto dto) {
        plan.setTitulo(dto.titulo());
        plan.setFechaInicio(dto.fechaInicio());
        plan.setFechaFin(dto.fechaFin());
        plan.setAlcance(dto.alcance());
        plan.setCriterios(dto.criterios());
        plan.setObservaciones(dto.observaciones());
        
    }
}
