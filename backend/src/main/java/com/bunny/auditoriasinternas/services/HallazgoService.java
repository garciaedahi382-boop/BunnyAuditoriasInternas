package com.bunny.auditoriasinternas.services;

import com.bunny.auditoriasinternas.dtos.HallazgoDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.models.Auditoria;
import com.bunny.auditoriasinternas.models.ClasificacionHallazgo;
import com.bunny.auditoriasinternas.models.EstadoHallazgo;
import com.bunny.auditoriasinternas.models.Hallazgo;
import com.bunny.auditoriasinternas.models.Usuario;
import com.bunny.auditoriasinternas.repositories.AuditoriaRepository;
import com.bunny.auditoriasinternas.repositories.HallazgoRepository;
import com.bunny.auditoriasinternas.repositories.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HallazgoService {

    private final HallazgoRepository hallazgoRepository;
    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public HallazgoService(HallazgoRepository hallazgoRepository,
                           AuditoriaRepository auditoriaRepository,
                           UsuarioRepository usuarioRepository) {
        this.hallazgoRepository = hallazgoRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<HallazgoDto> listar() {
        return hallazgoRepository.findAll().stream()
                .map(HallazgoDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HallazgoDto> listarPorAuditoria(Long auditoriaId) {
        return hallazgoRepository.findByAuditoriaId(auditoriaId).stream()
                .map(HallazgoDto::desdeEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public HallazgoDto obtener(Long id) {
        return HallazgoDto.desdeEntity(buscar(id));
    }

    @Transactional
    public HallazgoDto crear(HallazgoDto dto) {
        Auditoria auditoria = buscarAuditoria(dto.auditoriaId());
        Usuario autor = buscarUsuario(dto.autorId(), "El autor");

        Hallazgo hallazgo = new Hallazgo();
        aplicarDatos(hallazgo, dto, auditoria, autor);
        hallazgo.setFechaCreacion(LocalDateTime.now());
        hallazgo.setEstado(dto.estado() != null ? dto.estado() : EstadoHallazgo.ABIERTO);

        return HallazgoDto.desdeEntity(hallazgoRepository.save(hallazgo));
    }

    @Transactional
    public HallazgoDto actualizar(Long id, HallazgoDto dto) {
        Hallazgo hallazgo = buscar(id);
        Auditoria auditoria = buscarAuditoria(dto.auditoriaId());
        Usuario autor = buscarUsuario(dto.autorId(), "El autor");

        aplicarDatos(hallazgo, dto, auditoria, autor);
        if (dto.estado() != null) {
            hallazgo.setEstado(dto.estado());
        }
        hallazgo.setFechaActualizacion(LocalDateTime.now());

        return HallazgoDto.desdeEntity(hallazgoRepository.save(hallazgo));
    }

    @Transactional
    public HallazgoDto clasificar(Long id, ClasificacionHallazgo clasificacion) {
        Hallazgo hallazgo = buscar(id);
        hallazgo.setClasificacion(clasificacion);
        hallazgo.setFechaActualizacion(LocalDateTime.now());
        return HallazgoDto.desdeEntity(hallazgoRepository.save(hallazgo));
    }

    private Hallazgo buscar(Long id) {
        return hallazgoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Hallazgo no encontrado"));
    }

    private Auditoria buscarAuditoria(Long auditoriaId) {
        if (auditoriaId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La auditoría es obligatoria");
        }
        return auditoriaRepository.findById(auditoriaId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "La auditoría no existe"));
    }

    private Usuario buscarUsuario(Long usuarioId, String mensaje) {
        if (usuarioId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, mensaje + " es obligatorio");
        }
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        mensaje + " no existe"));
    }

    private void aplicarDatos(Hallazgo hallazgo, HallazgoDto dto, Auditoria auditoria, Usuario autor) {
        hallazgo.setAuditoria(auditoria);
        hallazgo.setTipo(dto.tipo());
        hallazgo.setClasificacion(dto.clasificacion());
        hallazgo.setTitulo(dto.titulo());
        hallazgo.setDescripcion(dto.descripcion());
        hallazgo.setCriterio(dto.criterio());
        hallazgo.setAutor(autor);
        hallazgo.setAuditado(dto.auditadoId() != null ? buscarUsuarioOptativo(dto.auditadoId()) : null);
    }

    private Usuario buscarUsuarioOptativo(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "El auditado no existe"));
    }
}