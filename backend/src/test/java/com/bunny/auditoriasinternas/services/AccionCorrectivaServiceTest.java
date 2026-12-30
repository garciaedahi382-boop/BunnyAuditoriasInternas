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
class AccionCorrectivaServiceTest {

    @Mock
    private AccionCorrectivaRepository accionRepository;

    @Mock
    private HallazgoRepository hallazgoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AccionCorrectivaService accionService;

    private AccionCorrectivaDto accionDto;

    @BeforeEach
    void setUp() {
        accionDto = new AccionCorrectivaDto(
                1L,
                1L,
                "Implementar el registro de evidencias de revisión por dirección",
                6L,
                LocalDate.of(2026, 5, 30),
                EstadoAccionCorrectiva.PENDIENTE,
                null,
                null,
                null,
                null
        );
    }

    private void stubReferenciasExistentes() {
        when(hallazgoRepository.findById(1L)).thenReturn(Optional.of(new Hallazgo()));
        when(usuarioRepository.findById(6L)).thenReturn(Optional.of(new Usuario()));
    }

    @Test
    void deberiaListarTodasLasAcciones() {
        when(accionRepository.findAll()).thenReturn(List.of(new AccionCorrectiva()));
        List<AccionCorrectivaDto> resultado = accionService.listar();
        assertEquals(1, resultado.size());
        verify(accionRepository).findAll();
    }

    @Test
    void deberiaListarAccionesPorHallazgo() {
        when(accionRepository.findByHallazgoId(1L)).thenReturn(List.of(new AccionCorrectiva()));
        List<AccionCorrectivaDto> resultado = accionService.listarPorHallazgo(1L);
        assertEquals(1, resultado.size());
        verify(accionRepository).findByHallazgoId(1L);
    }

    @Test
    void deberiaObtenerAccionPorId() {
        AccionCorrectiva accion = new AccionCorrectiva();
        accion.setId(1L);
        when(accionRepository.findById(1L)).thenReturn(Optional.of(accion));
        AccionCorrectivaDto resultado = accionService.obtener(1L);
        assertNotNull(resultado.id());
        verify(accionRepository).findById(1L);
    }

    @Test
    void deberiaFallarAlObtenerAccionInexistente() {
        when(accionRepository.findById(99L)).thenReturn(Optional.empty());
        ApiException excepcion = assertThrows(ApiException.class, () -> accionService.obtener(99L));
        assertEquals("Acción correctiva no encontrada", excepcion.getMessage());
    }

    @Test
    void deberiaCrearAccionPorDefectoPendiente() {
        AccionCorrectivaDto sinEstado = new AccionCorrectivaDto(
                null, 1L, "Implementar el registro de evidencias", 6L,
                LocalDate.of(2026, 5, 30), null, null, null, null, null);
        stubReferenciasExistentes();
        AccionCorrectiva guardada = new AccionCorrectiva();
        guardada.setId(1L);
        when(accionRepository.save(any(AccionCorrectiva.class))).thenReturn(guardada);

        AccionCorrectivaDto creada = accionService.crear(sinEstado);

        assertNotNull(creada.id());
        verify(accionRepository).save(any(AccionCorrectiva.class));
    }

    @Test
    void deberiaFallarSiHallazgoNoExiste() {
        when(hallazgoRepository.findById(1L)).thenReturn(Optional.empty());

        ApiException excepcion = assertThrows(ApiException.class,
                () -> accionService.crear(accionDto));
        assertEquals("El hallazgo no existe", excepcion.getMessage());
    }

    @Test
    void deberiaActualizarAccion() {
        AccionCorrectiva existente = new AccionCorrectiva();
        existente.setId(1L);
        when(accionRepository.findById(1L)).thenReturn(Optional.of(existente));
        stubReferenciasExistentes();
        when(accionRepository.save(any(AccionCorrectiva.class))).thenReturn(existente);

        AccionCorrectivaDto actualizada = accionService.actualizar(1L, accionDto);

        assertNotNull(actualizada.id());
        verify(accionRepository).save(existente);
    }

    @Test
    void deberiaValidarAccionComoEficaz() {
        AccionCorrectiva existente = new AccionCorrectiva();
        existente.setId(1L);
        existente.setEstado(EstadoAccionCorrectiva.PENDIENTE_VALIDACION);
        when(accionRepository.findById(1L)).thenReturn(Optional.of(existente));
        Usuario validador = new Usuario();
        validador.setId(5L);
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(validador));
        when(accionRepository.save(any(AccionCorrectiva.class))).thenReturn(existente);

        AccionCorrectivaDto validada = accionService.validar(1L, true, 5L);

        assertEquals(EstadoAccionCorrectiva.EFICAZ, validada.estado());
        assertNotNull(validada.fechaValidacion());
        assertEquals(5L, validada.validadoPorId());
        verify(accionRepository).save(existente);
    }

    @Test
    void deberiaValidarAccionComoNoEficaz() {
        AccionCorrectiva existente = new AccionCorrectiva();
        existente.setId(1L);
        existente.setEstado(EstadoAccionCorrectiva.PENDIENTE_VALIDACION);
        when(accionRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(accionRepository.save(any(AccionCorrectiva.class))).thenReturn(existente);

        AccionCorrectivaDto validada = accionService.validar(1L, false, null);

        assertEquals(EstadoAccionCorrectiva.NO_EFICAZ, validada.estado());
        assertNotNull(validada.fechaValidacion());
        verify(accionRepository).save(existente);
    }

    @Test
    void deberiaFallarAlValidarAccionInexistente() {
        when(accionRepository.findById(99L)).thenReturn(Optional.empty());

        ApiException excepcion = assertThrows(ApiException.class,
                () -> accionService.validar(99L, true, null));
        assertEquals("Acción correctiva no encontrada", excepcion.getMessage());
    }
}