package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.AuditoriaDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.exceptions.ApiExceptionHandler;
import com.bunny.auditoriasinternas.models.EstadoAuditoria;
import com.bunny.auditoriasinternas.services.AuditoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuditoriaControllerTest {

    private static final String URL = "/api/auditorias";
    private static final String JSON_CREAR = """
            {
              "planId": 10,
              "titulo": "Auditoría interna 2026",
              "fechaInicio": "2026-04-01",
              "fechaFin": "2026-04-15",
              "alcance": "Alcance ejecutado",
              "criterios": "Criterios aplicados",
              "auditorLiderId": 5,
              "auditadoId": 6
            }
            """;

    @Mock
    private AuditoriaService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AuditoriaController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void deberiaListarAuditorias() throws Exception {
        when(service.listar()).thenReturn(List.of(auditoriaDto(1L, EstadoAuditoria.PLANIFICADA)));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Auditoría interna 2026"));
    }

    @Test
    void deberiaObtenerAuditoriaPorId() throws Exception {
        when(service.obtener(1L)).thenReturn(auditoriaDto(1L, EstadoAuditoria.PLANIFICADA));

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Auditoría interna 2026"));
    }

    @Test
    void deberiaCrearAuditoria() throws Exception {
        when(service.crear(any(AuditoriaDto.class)))
                .thenReturn(auditoriaDto(1L, EstadoAuditoria.PLANIFICADA));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON_CREAR))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Auditoría interna 2026"));
    }

    @Test
    void deberiaActualizarAuditoria() throws Exception {
        when(service.actualizar(eq(1L), any(AuditoriaDto.class)))
                .thenReturn(auditoriaDto(1L, EstadoAuditoria.EN_CURSO));

        mockMvc.perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(JSON_CREAR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deberiaEliminarAuditoria() throws Exception {
        mockMvc.perform(delete(URL + "/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void deberiaCerrarAuditoria() throws Exception {
        AuditoriaDto cerrada = new AuditoriaDto(
                1L, 10L, "Auditoría interna 2026",
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 15),
                "Alcance ejecutado", "Criterios aplicados",
                EstadoAuditoria.CERRADA, 5L, 6L,
                LocalDateTime.of(2026, 4, 15, 17, 30), null);
        when(service.cerrar(1L)).thenReturn(cerrada);

        mockMvc.perform(patch(URL + "/1/cerrar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CERRADA"))
                .andExpect(jsonPath("$.fechaCierre").value("2026-04-15T17:30:00"));
    }

    @Test
    void deberiaResponder404SiAuditoriaNoExiste() throws Exception {
        when(service.obtener(99L)).thenThrow(
                new ApiException(HttpStatus.NOT_FOUND, "Auditoría no encontrada"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Auditoría no encontrada"));
    }

    @Test
    void deberiaAplicarFiltrosDePlanYEstado() throws Exception {
        when(service.listarPorPlanYEstado(eq(10L), any()))
                .thenReturn(List.of(auditoriaDto(1L, EstadoAuditoria.PLANIFICADA)));

        mockMvc.perform(get(URL).param("plan", "10").param("estado", "PLANIFICADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Auditoría interna 2026"));
    }

    private AuditoriaDto auditoriaDto(Long id, EstadoAuditoria estado) {
        return new AuditoriaDto(
                id,
                10L,
                "Auditoría interna 2026",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 15),
                "Alcance ejecutado",
                "Criterios aplicados",
                estado,
                5L,
                6L,
                null,
                null
        );
    }
}