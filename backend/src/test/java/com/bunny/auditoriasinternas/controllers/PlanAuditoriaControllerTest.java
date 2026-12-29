package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.PlanAuditoriaDto;
import com.bunny.auditoriasinternas.models.EstadoPlanAuditoria;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.exceptions.ApiExceptionHandler;
import com.bunny.auditoriasinternas.services.PlanAuditoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PlanAuditoriaControllerTest {

    private static final String URL = "/api/planes-auditoria";
    private static final String JSON_CREAR = """
            {
              "programaId": 1,
              "titulo": "Plan de auditoría 2026",
              "fechaInicio": "2026-03-01",
              "fechaFin": "2026-03-31",
              "alcance": "Alcance general del plan",
              "criterios": "Criterios de auditoría",
              "auditadoId": 5,
              "estado": "PLANIFICADO",
              "auditoresIds": [101, 102]
            }
            """;

    @Mock
    private PlanAuditoriaService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PlanAuditoriaController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void deberiaListarPlanes() throws Exception {
        when(service.listar()).thenReturn(List.of(planDto(1L)));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Plan de auditoría 2026"));
    }

    @Test
    void deberiaObtenerPlanPorId() throws Exception {
        when(service.obtener(1L)).thenReturn(planDto(1L));

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Plan de auditoría 2026"));
    }

    @Test
    void deberiaCrearPlan() throws Exception {
        when(service.crear(any(PlanAuditoriaDto.class))).thenReturn(planDto(1L));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON_CREAR))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Plan de auditoría 2026"));
    }

    @Test
    void deberiaActualizarPlan() throws Exception {
        when(service.actualizar(eq(1L), any(PlanAuditoriaDto.class))).thenReturn(planDto(1L));

        mockMvc.perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(JSON_CREAR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deberiaEliminarPlan() throws Exception {
        mockMvc.perform(delete(URL + "/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void deberiaResponder404SiPlanNoExiste() throws Exception {
        when(service.obtener(99L)).thenThrow(
                new ApiException(HttpStatus.NOT_FOUND, "Plan de auditoría no encontrado"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Plan de auditoría no encontrado"));
    }

    @Test
    void deberiaAplicarFiltrosDeProgramaYEstado() throws Exception {
        when(service.listarPorProgramaYEstado(eq(1L), any()))
                .thenReturn(List.of(planDto(1L)));

        mockMvc.perform(get(URL).param("programa", "1").param("estado", "PLANIFICADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Plan de auditoría 2026"));
    }

    private PlanAuditoriaDto planDto(Long id) {
        return new PlanAuditoriaDto(
                id,
                1L,
                "Plan de auditoría 2026",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 31),
                "Alcance general del plan",
                "Criterios de auditoría",
                null,
                5L,
                EstadoPlanAuditoria.PLANIFICADO,
                List.of(101L, 102L),
                null,
                null
        );
    }
}
