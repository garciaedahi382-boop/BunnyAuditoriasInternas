package com.bunny.auditoriasinternas.services;

import com.bunny.auditoriasinternas.dtos.AccionCorrectivaDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.models.AccionCorrectiva;
import com.bunny.auditoriasinternas.models.EstadoAccionCorrectiva;
import com.bunny.auditoriasinternas.models.Hallazgo;
import com.bunny.auditoriasinternas.models.Usuario;
import com.bunny.auditoriasinternas.repositories.AccionCorrectivaRepository;
import com.bunny.auditoriasinternas.repositories.HallazgoRepository;
import com.bunny.auditoriasinternas.repositories.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccionCorrectivaService {

    private final AccionCorrectivaRepository accionRepository;
    private final HallazgoRepository hallazgoRepository;
    private final UsuarioRepository usuarioRepository;

    public AccionCorrectivaService(AccionCorrectivaRepository accionRepository,
                                   HallazgoRepository hallazgoRepository,
                                   UsuarioRepository usuarioRepository) {
        this.accionRepository = accionRepository;
        this.hallazgoRepository = hallazgoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<AccionCorrectivaDto> listar() {
        return accionRepository.findAll().stream()
                .map(AccionCorrectivaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AccionCorrectivaDto> listarPorHallazgo(Long hallazgoId) {
        return accionRepository.findByHallazgoId(hallazgoId).stream()
                .map(AccionCorrectivaDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccionCorrectivaDto obtener(Long id) {
        return AccionCorrectivaDto.desdeEntity(buscar(id));
    }

    @Transactional
    public AccionCorrectivaDto crear(AccionCorrectivaDto dto) {
        Hallazgo hallazgo = buscarHallazgo(dto.hallazgoId());
        Usuario responsable = buscarUsuario(dto.responsableId(), "El responsable");

        AccionCorrectiva accion = new AccionCorrectiva();
        aplicarDatos(accion, dto, hallazgo, responsable);
        accion.setEstado(dto.estado() != null ? dto.estado() : EstadoAccionCorrectiva.PENDIENTE);

        return AccionCorrectivaDto.desdeEntity(accionRepository.save(accion));
    }

    @Transactional
    public AccionCorrectivaDto actualizar(Long id, AccionCorrectivaDto dto) {
        AccionCorrectiva accion = buscar(id);
        Hallazgo hallazgo = buscarHallazgo(dto.hallazgoId());
        Usuario responsable = buscarUsuario(dto.responsableId(), "El responsable");

        aplicarDatos(accion, dto, hallazgo, responsable);
        if (dto.estado() != null) {
            accion.setEstado(dto.estado());
        }

        return AccionCorrectivaDto.desdeEntity(accionRepository.save(accion));
    }

    @Transactional
    public AccionCorrectivaDto validar(Long id, Boolean eficaz, Long validadorId) {
        AccionCorrectiva accion = buscar(id);
        accion.setEstado(Boolean.TRUE.equals(eficaz)
                ? EstadoAccionCorrectiva.EFICAZ
                : EstadoAccionCorrectiva.NO_EFICAZ);
        accion.setFechaValidacion(LocalDateTime.now());
        if (validadorId != null) {
            accion.setValidadoPor(buscarUsuario(validadorId, "El validador"));
        }
        return AccionCorrectivaDto.desdeEntity(accionRepository.save(accion));
    }

    private AccionCorrectiva buscar(Long id) {
        return accionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Acción correctiva no encontrada"));
    }

    private Hallazgo buscarHallazgo(Long hallazgoId) {
        if (hallazgoId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El hallazgo es obligatorio");
        }
        return hallazgoRepository.findById(hallazgoId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "El hallazgo no existe"));
    }

    private Usuario buscarUsuario(Long usuarioId, String mensaje) {
        if (usuarioId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, mensaje + " es obligatorio");
        }
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        mensaje + " no existe"));
    }

    private void aplicarDatos(AccionCorrectiva accion, AccionCorrectivaDto dto,
                              Hallazgo hallazgo, Usuario responsable) {
        accion.setHallazgo(hallazgo);
        accion.setDescripcion(dto.descripcion());
        accion.setResponsable(responsable);
        accion.setFechaLimite(dto.fechaLimite());
        accion.setObservaciones(dto.observaciones());
    }
}