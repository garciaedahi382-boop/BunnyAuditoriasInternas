package com.bunny.auditoriasinternas.services;

import com.bunny.auditoriasinternas.dtos.ProgramaAuditoriaDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.models.ProgramaAuditoria;
import com.bunny.auditoriasinternas.models.Usuario;
import com.bunny.auditoriasinternas.repositories.PlanAuditoriaRepository;
import com.bunny.auditoriasinternas.repositories.ProgramaAuditoriaRepository;
import com.bunny.auditoriasinternas.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgramaAuditoriaServiceTest {

    @Mock
    private ProgramaAuditoriaRepository programaRepository;

    @Mock
    private PlanAuditoriaRepository planRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private ProgramaAuditoriaService service;

    @BeforeEach
    void setUp() {
        service = new ProgramaAuditoriaService(programaRepository, planRepository, usuarioRepository);
    }

    @Test
    void deberiaCrearProgramaActivoConFechaCreacion() {
        when(programaRepository.existsByNombre("Programa 2026")).thenReturn(false);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(responsable()));
        when(programaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProgramaAuditoriaDto dto = new ProgramaAuditoriaDto(null, "Programa 2026", "Desc", "Alcance",
                "Objetivos", "Criterios", 7L, null, null, null);

        ProgramaAuditoriaDto creado = service.crear(dto);

        assertNotNull(creado.fechaCreacion());
        assertTrue(creado.activo());
        assertEquals(7L, creado.responsableId());
        ArgumentCaptor<ProgramaAuditoria> captor = ArgumentCaptor.forClass(ProgramaAuditoria.class);
        verify(programaRepository).save(captor.capture());
        assertEquals("Programa 2026", captor.getValue().getNombre());
    }

    @Test
    void deberiaRechazarNombreDuplicadoAlCrear() {
        when(programaRepository.existsByNombre("Programa 2026")).thenReturn(true);

        assertThrows(ApiException.class, () -> service.crear(dto(7L)));
        verify(programaRepository, never()).save(any());
    }

    @Test
    void deberiaConvertirViolacionDeUnicidadEnConflicto() {
        when(programaRepository.existsByNombre("Programa 2026")).thenReturn(false);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(responsable()));
        when(programaRepository.save(any())).thenThrow(new DataIntegrityViolationException("unique"));

        ApiException ex = assertThrows(ApiException.class, () -> service.crear(dto(7L)));

        assertEquals(HttpStatus.CONFLICT, ex.getEstado());
    }

    @Test
    void deberiaRechazarResponsableInexistente() {
        when(programaRepository.existsByNombre("Programa 2026")).thenReturn(false);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ApiException.class, () -> service.crear(dto(7L)));
        verify(programaRepository, never()).save(any());
    }

    @Test
    void deberiaActualizarDatosYFechaActualizacion() {
        ProgramaAuditoria existente = new ProgramaAuditoria();
        existente.setId(1L);
        existente.setNombre("Programa 2026");
        existente.setActivo(true);
        when(programaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(programaRepository.existsByNombreAndIdNot("Programa 2026", 1L)).thenReturn(false);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(responsable()));
        when(programaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProgramaAuditoriaDto actualizado = service.actualizar(1L,
                new ProgramaAuditoriaDto(1L, "Programa 2026", "Nueva desc", "Alcance",
                        "Objetivos", "Criterios", 7L, null, null, false));

        assertEquals("Nueva desc", actualizado.descripcion());
        assertNotNull(actualizado.fechaActualizacion());
        assertEquals(false, actualizado.activo());
    }

    @Test
    void deberiaRechazarNombreDuplicadoAlActualizar() {
        ProgramaAuditoria existente = new ProgramaAuditoria();
        existente.setId(1L);
        when(programaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(programaRepository.existsByNombreAndIdNot("Programa 2026", 1L)).thenReturn(true);

        assertThrows(ApiException.class, () -> service.actualizar(1L, dto(7L)));
        verify(programaRepository, never()).save(any());
    }

    @Test
    void deberiaFallarAlObtenerOEliminarInexistente() {
        when(programaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ApiException.class, () -> service.obtener(99L));
        assertThrows(ApiException.class, () -> service.eliminar(99L));
        verify(programaRepository, never()).delete(any());
    }

    @Test
    void deberiaEliminarProgramaExistenteSinPlanes() {
        ProgramaAuditoria existente = new ProgramaAuditoria();
        existente.setId(1L);
        when(programaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(planRepository.existsByProgramaId(1L)).thenReturn(false);

        service.eliminar(1L);

        verify(programaRepository).delete(existente);
    }

    @Test
    void deberiaRechazarEliminacionSiTienePlanesAsociados() {
        ProgramaAuditoria existente = new ProgramaAuditoria();
        existente.setId(1L);
        when(programaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(planRepository.existsByProgramaId(1L)).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class, () -> service.eliminar(1L));

        assertEquals(HttpStatus.CONFLICT, ex.getEstado());
        verify(programaRepository, never()).delete(any());
    }

    private Usuario responsable() {
        Usuario responsable = new Usuario();
        responsable.setId(7L);
        return responsable;
    }

    private ProgramaAuditoriaDto dto(Long responsableId) {
        return new ProgramaAuditoriaDto(null, "Programa 2026", "Desc", "Alcance",
                "Objetivos", "Criterios", responsableId, null, null, null);
    }
}
