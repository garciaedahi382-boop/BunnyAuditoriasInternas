package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.AccionCorrectivaDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.exceptions.ApiExceptionHandler;
import com.bunny.auditoriasinternas.models.EstadoAccionCorrectiva;
import com.bunny.auditoriasinternas.services.AccionCorrectivaService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AccionCorrectivaControllerTest {

    private static final String URL = "/api/acciones-correctivas";
    private static final String JSON_CREAR = """
            {
              "hallazgoId": 1,
              "descripcion": "Implementar el registro de evidencias de revisión por dirección",
              "responsableId": 6,
              "fechaLimite": "2026-05-30"
            }
            """;

    @Mock
    private AccionCorrectivaService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AccionCorrectivaController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void deberiaListarAcciones() throws Exception {
        when(service.listar()).thenReturn(List.of(accionDto(1L, EstadoAccionCorrectiva.PENDIENTE)));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descripcion").exists());
    }

    @Test
    void deberiaObtenerAccionPorId() throws Exception {
        when(service.obtener(1L)).thenReturn(accionDto(1L, EstadoAccionCorrectiva.PENDIENTE));

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deberiaCrearAccion() throws Exception {
        when(service.crear(any(AccionCorrectivaDto.class)))
                .thenReturn(accionDto(1L, EstadoAccionCorrectiva.PENDIENTE));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON_CREAR))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deberiaActualizarAccion() throws Exception {
        when(service.actualizar(eq(1L), any(AccionCorrectivaDto.class)))
                .thenReturn(accionDto(1L, EstadoAccionCorrectiva.EN_EJECUCION));

        mockMvc.perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(JSON_CREAR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_EJECUCION"));
    }

    @Test
    void deberiaValidarEficaciaDeAccion() throws Exception {
        AccionCorrectivaDto validada = new AccionCorrectivaDto(
                1L, 1L, "Implementar el registro de evidencias", 6L,
                LocalDate.of(2026, 5, 30), EstadoAccionCorrectiva.EFICAZ,
                null, null, 5L, LocalDateTime.of(2026, 5, 28, 10, 0));
        when(service.validar(1L, true, 5L)).thenReturn(validada);

        mockMvc.perform(patch(URL + "/1/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eficaz\": true, \"validadorId\": 5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EFICAZ"))
                .andExpect(jsonPath("$.validadoPorId").value(5))
                .andExpect(jsonPath("$.fechaValidacion").exists());
    }

    @Test
    void deberiaResponder404SiAccionNoExiste() throws Exception {
        when(service.obtener(99L)).thenThrow(
                new ApiException(HttpStatus.NOT_FOUND, "Acción correctiva no encontrada"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Acción correctiva no encontrada"));
    }

    @Test
    void deberiaFiltrarPorHallazgo() throws Exception {
        when(service.listarPorHallazgo(1L)).thenReturn(List.of(accionDto(1L, EstadoAccionCorrectiva.PENDIENTE)));

        mockMvc.perform(get(URL).param("hallazgoId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    private AccionCorrectivaDto accionDto(Long id, EstadoAccionCorrectiva estado) {
        return new AccionCorrectivaDto(
                id,
                1L,
                "Implementar el registro de evidencias de revisión por dirección",
                6L,
                LocalDate.of(2026, 5, 30),
                estado,
                null,
                null,
                null,
                null
        );
    }
}