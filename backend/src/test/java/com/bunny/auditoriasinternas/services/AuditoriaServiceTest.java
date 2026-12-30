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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditoriaServiceTest {

    @Mock
    private AuditoriaRepository auditoriaRepository;

    @Mock
    private PlanAuditoriaRepository planRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AuditoriaService auditoriaService;

    private AuditoriaDto auditoriaDto;

    @BeforeEach
    void setUp() {
        auditoriaDto = new AuditoriaDto(
                1L,
                10L,
                "Auditoría interna 2026",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 15),
                "Alcance ejecutado",
                "Criterios aplicados",
                EstadoAuditoria.EN_CURSO,
                5L,
                6L,
                null,
                null
        );
    }

    private void stubReferenciasExistentes() {
        when(planRepository.findById(10L)).thenReturn(Optional.of(new PlanAuditoria()));
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(new Usuario()));
        when(usuarioRepository.findById(6L)).thenReturn(Optional.of(new Usuario()));
    }

    @Test
    void deberiaListarTodasLasAuditorias() {
        when(auditoriaRepository.findAll()).thenReturn(List.of(new Auditoria()));
        List<AuditoriaDto> resultado = auditoriaService.listar();
        assertEquals(1, resultado.size());
        verify(auditoriaRepository).findAll();
    }

    @Test
    void deberiaListarAuditoriasPorPlan() {
        when(auditoriaRepository.findByPlanId(10L)).thenReturn(List.of(new Auditoria()));
        List<AuditoriaDto> resultado = auditoriaService.listarPorPlan(10L);
        assertEquals(1, resultado.size());
        verify(auditoriaRepository).findByPlanId(10L);
    }

    @Test
    void deberiaListarAuditoriasPorEstado() {
        when(auditoriaRepository.findByEstado(EstadoAuditoria.EN_CURSO)).thenReturn(List.of(new Auditoria()));
        List<AuditoriaDto> resultado = auditoriaService.listarPorEstado(EstadoAuditoria.EN_CURSO);
        assertEquals(1, resultado.size());
        verify(auditoriaRepository).findByEstado(EstadoAuditoria.EN_CURSO);
    }

    @Test
    void deberiaListarAuditoriasPorPlanYEstado() {
        when(auditoriaRepository.findByPlanIdAndEstado(10L, EstadoAuditoria.EN_CURSO))
                .thenReturn(List.of(new Auditoria()));
        List<AuditoriaDto> resultado = auditoriaService.listarPorPlanYEstado(10L, EstadoAuditoria.EN_CURSO);
        assertEquals(1, resultado.size());
        verify(auditoriaRepository).findByPlanIdAndEstado(10L, EstadoAuditoria.EN_CURSO);
    }

    @Test
    void deberiaObtenerAuditoriaPorId() {
        Auditoria auditoria = new Auditoria();
        auditoria.setId(1L);
        when(auditoriaRepository.findById(1L)).thenReturn(Optional.of(auditoria));
        AuditoriaDto resultado = auditoriaService.obtener(1L);
        assertNotNull(resultado.id());
        verify(auditoriaRepository).findById(1L);
    }

    @Test
    void deberiaFallarAlObtenerAuditoriaInexistente() {
        when(auditoriaRepository.findById(99L)).thenReturn(Optional.empty());
        ApiException excepcion = assertThrows(ApiException.class, () -> auditoriaService.obtener(99L));
        assertEquals("Auditoría no encontrada", excepcion.getMessage());
        verify(auditoriaRepository).findById(99L);
    }

    @Test
    void deberiaCrearAuditoriaPorDefectoPlanificada() {
        AuditoriaDto sinEstado = new AuditoriaDto(
                null, 10L, "Auditoría interna 2026",
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 15),
                null, null, null, 5L, 6L, null, null);
        stubReferenciasExistentes();
        Auditoria guardada = new Auditoria();
        guardada.setId(1L);
        when(auditoriaRepository.save(any(Auditoria.class))).thenReturn(guardada);

        AuditoriaDto creada = auditoriaService.crear(sinEstado);

        assertNotNull(creada.id());
        verify(auditoriaRepository).save(any(Auditoria.class));
    }

    @Test
    void deberiaFallarSiFechaFinEsAnteriorAFechaInicio() {
        AuditoriaDto fechasInvalidas = new AuditoriaDto(
                null, 10L, "Auditoría interna 2026",
                LocalDate.of(2026, 4, 15), LocalDate.of(2026, 4, 1),
                null, null, null, 5L, 6L, null, null);

        ApiException excepcion = assertThrows(ApiException.class,
                () -> auditoriaService.crear(fechasInvalidas));
        assertEquals("La fecha de fin debe ser posterior o igual a la fecha de inicio",
                excepcion.getMessage());
    }

    @Test
    void deberiaFallarSiPlanNoExiste() {
        when(planRepository.findById(10L)).thenReturn(Optional.empty());

        ApiException excepcion = assertThrows(ApiException.class,
                () -> auditoriaService.crear(auditoriaDto));
        assertEquals("El plan de auditoría no existe", excepcion.getMessage());
    }

    @Test
    void deberiaActualizarAuditoria() {
        Auditoria existente = new Auditoria();
        existente.setId(1L);
        when(auditoriaRepository.findById(1L)).thenReturn(Optional.of(existente));
        stubReferenciasExistentes();
        when(auditoriaRepository.save(any(Auditoria.class))).thenReturn(existente);

        AuditoriaDto actualizada = auditoriaService.actualizar(1L, auditoriaDto);

        assertNotNull(actualizada.id());
        verify(auditoriaRepository).save(existente);
    }

    @Test
    void deberiaEliminarAuditoria() {
        Auditoria existente = new Auditoria();
        existente.setId(1L);
        when(auditoriaRepository.findById(1L)).thenReturn(Optional.of(existente));

        auditoriaService.eliminar(1L);

        verify(auditoriaRepository).delete(existente);
    }

    @Test
    void deberiaCerrarAuditoriaFormalmente() {
        Auditoria existente = new Auditoria();
        existente.setId(1L);
        existente.setEstado(EstadoAuditoria.EN_CURSO);
        when(auditoriaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(auditoriaRepository.save(any(Auditoria.class))).thenReturn(existente);

        AuditoriaDto cerrada = auditoriaService.cerrar(1L);

        assertEquals(EstadoAuditoria.CERRADA, cerrada.estado());
        assertNotNull(cerrada.fechaCierre());
        verify(auditoriaRepository).save(existente);
    }

    @Test
    void deberiaFallarAlCerrarAuditoriaInexistente() {
        when(auditoriaRepository.findById(99L)).thenReturn(Optional.empty());

        ApiException excepcion = assertThrows(ApiException.class, () -> auditoriaService.cerrar(99L));
        assertEquals("Auditoría no encontrada", excepcion.getMessage());
    }
}