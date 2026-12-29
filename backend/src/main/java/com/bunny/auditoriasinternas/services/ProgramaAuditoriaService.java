package com.bunny.auditoriasinternas.services;

import com.bunny.auditoriasinternas.dtos.ProgramaAuditoriaDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.models.ProgramaAuditoria;
import com.bunny.auditoriasinternas.models.Usuario;
import com.bunny.auditoriasinternas.repositories.PlanAuditoriaRepository;
import com.bunny.auditoriasinternas.repositories.ProgramaAuditoriaRepository;
import com.bunny.auditoriasinternas.repositories.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProgramaAuditoriaService {

    private final ProgramaAuditoriaRepository programaRepository;
    private final PlanAuditoriaRepository planRepository;
    private final UsuarioRepository usuarioRepository;

    public ProgramaAuditoriaService(ProgramaAuditoriaRepository programaRepository,
                                    PlanAuditoriaRepository planRepository,
                                    UsuarioRepository usuarioRepository) {
        this.programaRepository = programaRepository;
        this.planRepository = planRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<ProgramaAuditoriaDto> listar() {
        return programaRepository.findAll().stream()
                .map(ProgramaAuditoriaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProgramaAuditoriaDto obtener(Long id) {
        return ProgramaAuditoriaDto.desdeEntity(buscar(id));
    }

    @Transactional
    public ProgramaAuditoriaDto crear(ProgramaAuditoriaDto dto) {
        validarNombreUnico(dto.nombre(), null);
        Usuario responsable = buscarResponsable(dto.responsableId());

        ProgramaAuditoria programa = new ProgramaAuditoria();
        aplicarDatos(programa, dto, responsable);
        programa.setFechaCreacion(LocalDateTime.now());
        programa.setActivo(dto.activo() == null || dto.activo());

        return guardar(programa);
    }

    @Transactional
    public ProgramaAuditoriaDto actualizar(Long id, ProgramaAuditoriaDto dto) {
        ProgramaAuditoria programa = buscar(id);
        validarNombreUnico(dto.nombre(), id);
        Usuario responsable = buscarResponsable(dto.responsableId());

        aplicarDatos(programa, dto, responsable);
        programa.setFechaActualizacion(LocalDateTime.now());
        if (dto.activo() != null) {
            programa.setActivo(dto.activo());
        }

        return guardar(programa);
    }

    @Transactional
    public void eliminar(Long id) {
        ProgramaAuditoria programa = buscar(id);
        if (planRepository.existsByProgramaId(id)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "El programa tiene planes de auditoría asociados; desactívelo (activo=false) o elimine primero los planes");
        }
        programaRepository.delete(programa);
    }

    private ProgramaAuditoriaDto guardar(ProgramaAuditoria programa) {
        try {
            return ProgramaAuditoriaDto.desdeEntity(programaRepository.save(programa));
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Ya existe un programa de auditoría con ese nombre");
        }
    }

    private ProgramaAuditoria buscar(Long id) {
        return programaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Programa de auditoría no encontrado"));
    }

    private Usuario buscarResponsable(Long responsableId) {
        if (responsableId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El responsable es obligatorio");
        }
        return usuarioRepository.findById(responsableId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "El responsable no existe"));
    }

    private void validarNombreUnico(String nombre, Long id) {
        boolean existe = id == null
                ? programaRepository.existsByNombre(nombre)
                : programaRepository.existsByNombreAndIdNot(nombre, id);
        if (existe) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Ya existe un programa de auditoría con ese nombre");
        }
    }

    private void aplicarDatos(ProgramaAuditoria programa, ProgramaAuditoriaDto dto, Usuario responsable) {
        programa.setNombre(dto.nombre());
        programa.setDescripcion(dto.descripcion());
        programa.setAlcance(dto.alcance());
        programa.setObjetivos(dto.objetivos());
        programa.setCriterios(dto.criterios());
        programa.setResponsable(responsable);
    }
}
