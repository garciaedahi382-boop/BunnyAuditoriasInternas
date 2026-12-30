package com.bunny.auditoriasinternas.services;

import com.bunny.auditoriasinternas.dtos.AuditoriaDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.models.Auditoria;
import com.bunny.auditoriasinternas.models.EstadoAuditoria;
import com.bunny.auditoriasinternas.models.PlanAuditoria;
import com.bunny.auditoriasinternas.models.Usuario;
import com.bunny.auditoriasinternas.repositories.AuditoriaRepository;
import com.bunny.auditoriasinternas.repositories.PlanAuditoriaRepository;
import com.bunny.auditoriasinternas.repositories.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final PlanAuditoriaRepository planRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository,
                            PlanAuditoriaRepository planRepository,
                            UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.planRepository = planRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<AuditoriaDto> listar() {
        return auditoriaRepository.findAll().stream()
                .map(AuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditoriaDto> listarPorPlan(Long planId) {
        return auditoriaRepository.findByPlanId(planId).stream()
                .map(AuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditoriaDto> listarPorEstado(EstadoAuditoria estado) {
        return auditoriaRepository.findByEstado(estado).stream()
                .map(AuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditoriaDto> listarPorPlanYEstado(Long planId, EstadoAuditoria estado) {
        return auditoriaRepository.findByPlanIdAndEstado(planId, estado).stream()
                .map(AuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public AuditoriaDto obtener(Long id) {
        return AuditoriaDto.desdeEntity(buscar(id));
    }

    @Transactional
    public AuditoriaDto crear(AuditoriaDto dto) {
        validarFechas(dto.fechaInicio(), dto.fechaFin());
        PlanAuditoria plan = buscarPlan(dto.planId());
        Usuario auditorLider = buscarUsuario(dto.auditorLiderId(), "El auditor líder");
        Usuario auditado = buscarUsuario(dto.auditadoId(), "El auditado");

        Auditoria auditoria = new Auditoria();
        aplicarDatos(auditoria, dto, plan, auditorLider, auditado);
        auditoria.setEstado(dto.estado() != null ? dto.estado() : EstadoAuditoria.PLANIFICADA);

        return AuditoriaDto.desdeEntity(auditoriaRepository.save(auditoria));
    }

    @Transactional
    public AuditoriaDto actualizar(Long id, AuditoriaDto dto) {
        validarFechas(dto.fechaInicio(), dto.fechaFin());
        Auditoria auditoria = buscar(id);
        PlanAuditoria plan = buscarPlan(dto.planId());
        Usuario auditorLider = buscarUsuario(dto.auditorLiderId(), "El auditor líder");
        Usuario auditado = buscarUsuario(dto.auditadoId(), "El auditado");

        aplicarDatos(auditoria, dto, plan, auditorLider, auditado);
        if (dto.estado() != null) {
            auditoria.setEstado(dto.estado());
        }

        return AuditoriaDto.desdeEntity(auditoriaRepository.save(auditoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Auditoria auditoria = buscar(id);
        auditoriaRepository.delete(auditoria);
    }

    @Transactional
    public AuditoriaDto cerrar(Long id) {
        Auditoria auditoria = buscar(id);
        auditoria.setEstado(EstadoAuditoria.CERRADA);
        auditoria.setFechaCierre(LocalDateTime.now());
        return AuditoriaDto.desdeEntity(auditoriaRepository.save(auditoria));
    }

    private Auditoria buscar(Long id) {
        return auditoriaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Auditoría no encontrada"));
    }

    private PlanAuditoria buscarPlan(Long planId) {
        if (planId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El plan es obligatorio");
        }
        return planRepository.findById(planId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "El plan de auditoría no existe"));
    }

    private Usuario buscarUsuario(Long usuarioId, String mensaje) {
        if (usuarioId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, mensaje + " es obligatorio");
        }
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        mensaje + " no existe"));
    }

    private void validarFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaFin != null && (fechaInicio == null || fechaFin.isBefore(fechaInicio))) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La fecha de fin debe ser posterior o igual a la fecha de inicio");
        }
    }

    private void aplicarDatos(Auditoria auditoria, AuditoriaDto dto,
                              PlanAuditoria plan, Usuario auditorLider, Usuario auditado) {
        auditoria.setTitulo(dto.titulo());
        auditoria.setFechaInicio(dto.fechaInicio());
        auditoria.setFechaFin(dto.fechaFin());
        auditoria.setAlcance(dto.alcance());
        auditoria.setCriterios(dto.criterios());
        auditoria.setObservaciones(dto.observaciones());
        auditoria.setPlan(plan);
        auditoria.setAuditorLider(auditorLider);
        auditoria.setAuditado(auditado);
    }
}