package com.bunny.auditoriasinternas.services;

import com.bunny.auditoriasinternas.dtos.HallazgoDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.models.Auditoria;
import com.bunny.auditoriasinternas.models.ClasificacionHallazgo;
import com.bunny.auditoriasinternas.models.EstadoHallazgo;
import com.bunny.auditoriasinternas.models.Hallazgo;
import com.bunny.auditoriasinternas.models.TipoHallazgo;
import com.bunny.auditoriasinternas.models.Usuario;
import com.bunny.auditoriasinternas.repositories.AuditoriaRepository;
import com.bunny.auditoriasinternas.repositories.HallazgoRepository;
import com.bunny.auditoriasinternas.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HallazgoServiceTest {

    @Mock
    private HallazgoRepository hallazgoRepository;

    @Mock
    private AuditoriaRepository auditoriaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private HallazgoService hallazgoService;

    private HallazgoDto hallazgoDto;

    @BeforeEach
    void setUp() {
        hallazgoDto = new HallazgoDto(
                1L,
                1L,
                TipoHallazgo.NO_CONFORMIDAD,
                null,
                "Falta evidencia de revisión por dirección",
                "No se encontró la evidencia de la revisión por dirección del periodo",
                "ISO 9001:2015 9.3",
                EstadoHallazgo.ABIERTO,
                5L,
                6L,
                null,
                null
        );
    }

    private void stubReferenciasExistentes() {
        when(auditoriaRepository.findById(1L)).thenReturn(Optional.of(new Auditoria()));
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(new Usuario()));
        when(usuarioRepository.findById(6L)).thenReturn(Optional.of(new Usuario()));
    }

    @Test
    void deberiaListarTodosLosHallazgos() {
        when(hallazgoRepository.findAll()).thenReturn(List.of(new Hallazgo()));
        List<HallazgoDto> resultado = hallazgoService.listar();
        assertEquals(1, resultado.size());
        verify(hallazgoRepository).findAll();
    }

    @Test
    void deberiaListarHallazgosPorAuditoria() {
        when(hallazgoRepository.findByAuditoriaId(1L)).thenReturn(List.of(new Hallazgo()));
        List<HallazgoDto> resultado = hallazgoService.listarPorAuditoria(1L);
        assertEquals(1, resultado.size());
        verify(hallazgoRepository).findByAuditoriaId(1L);
    }

    @Test
    void deberiaObtenerHallazgoPorId() {
        Hallazgo hallazgo = new Hallazgo();
        hallazgo.setId(1L);
        when(hallazgoRepository.findById(1L)).thenReturn(Optional.of(hallazgo));
        HallazgoDto resultado = hallazgoService.obtener(1L);
        assertNotNull(resultado.id());
        verify(hallazgoRepository).findById(1L);
    }

    @Test
    void deberiaFallarAlObtenerHallazgoInexistente() {
        when(hallazgoRepository.findById(99L)).thenReturn(Optional.empty());
        ApiException excepcion = assertThrows(ApiException.class, () -> hallazgoService.obtener(99L));
        assertEquals("Hallazgo no encontrado", excepcion.getMessage());
    }

    @Test
    void deberiaCrearHallazgoPorDefectoAbierto() {
        HallazgoDto sinEstado = new HallazgoDto(
                null, 1L, TipoHallazgo.OBSERVACION, null,
                "Observación de ejemplo", "Descripción de la observación", null,
                null, 5L, 6L, null, null);
        stubReferenciasExistentes();
        Hallazgo guardado = new Hallazgo();
        guardado.setId(1L);
        when(hallazgoRepository.save(any(Hallazgo.class))).thenReturn(guardado);

        HallazgoDto creado = hallazgoService.crear(sinEstado);

        assertNotNull(creado.id());
        verify(hallazgoRepository).save(any(Hallazgo.class));
    }

    @Test
    void deberiaFallarSiAuditoriaNoExiste() {
        when(auditoriaRepository.findById(1L)).thenReturn(Optional.empty());

        ApiException excepcion = assertThrows(ApiException.class,
                () -> hallazgoService.crear(hallazgoDto));
        assertEquals("La auditoría no existe", excepcion.getMessage());
    }

    @Test
    void deberiaActualizarHallazgo() {
        Hallazgo existente = new Hallazgo();
        existente.setId(1L);
        when(hallazgoRepository.findById(1L)).thenReturn(Optional.of(existente));
        stubReferenciasExistentes();
        when(hallazgoRepository.save(any(Hallazgo.class))).thenReturn(existente);

        HallazgoDto actualizado = hallazgoService.actualizar(1L, hallazgoDto);

        assertNotNull(actualizado.id());
        verify(hallazgoRepository).save(existente);
    }

    @Test
    void deberiaClasificarHallazgoComoMayor() {
        Hallazgo existente = new Hallazgo();
        existente.setId(1L);
        when(hallazgoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(hallazgoRepository.save(any(Hallazgo.class))).thenReturn(existente);

        HallazgoDto clasificado = hallazgoService.clasificar(1L, ClasificacionHallazgo.MAYOR);

        assertEquals(ClasificacionHallazgo.MAYOR, clasificado.clasificacion());
        verify(hallazgoRepository).save(existente);
    }

    @Test
    void deberiaFallarAlClasificarHallazgoInexistente() {
        when(hallazgoRepository.findById(99L)).thenReturn(Optional.empty());

        ApiException excepcion = assertThrows(ApiException.class,
                () -> hallazgoService.clasificar(99L, ClasificacionHallazgo.MENOR));
        assertEquals("Hallazgo no encontrado", excepcion.getMessage());
    }

    @Test
    void deberiaDejarClasificacionNulaSiNoSeEnvia() {
        HallazgoDto sinClasificacion = new HallazgoDto(
                null, 1L, TipoHallazgo.OPORTUNIDAD_MEJORA, null,
                "Oportunidad de mejora", "Descripción", null,
                null, 5L, null, null, null);
        when(auditoriaRepository.findById(1L)).thenReturn(Optional.of(new Auditoria()));
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(new Usuario()));
        Hallazgo guardado = new Hallazgo();
        guardado.setId(1L);
        when(hallazgoRepository.save(any(Hallazgo.class))).thenReturn(guardado);

        HallazgoDto creado = hallazgoService.crear(sinClasificacion);

        assertNull(creado.clasificacion());
    }
}