package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.ProgramaAuditoriaDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.exceptions.ApiExceptionHandler;
import com.bunny.auditoriasinternas.services.ProgramaAuditoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.HttpStatus;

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
class ProgramaAuditoriaControllerTest {

    private static final String URL = "/api/programas-auditoria";
    private static final String JSON = """
            {"nombre":"Programa 2026","descripcion":"Desc","alcance":"Alcance",
             "objetivos":"Objetivos","criterios":"Criterios","responsableId":7}
            """;

    @Mock
    private ProgramaAuditoriaService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProgramaAuditoriaController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void deberiaListar() throws Exception {
        when(service.listar()).thenReturn(List.of(dto()));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Programa 2026"));
    }

    @Test
    void deberiaObtenerPorId() throws Exception {
        when(service.obtener(1L)).thenReturn(dto());

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responsableId").value(7));
    }

    @Test
    void deberiaCrear() throws Exception {
        when(service.crear(any())).thenReturn(dto());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Programa 2026"));
    }

    @Test
    void deberiaRechazarCrearConDatosInvalidos() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"responsableId\":null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deberiaActualizar() throws Exception {
        when(service.actualizar(eq(1L), any())).thenReturn(dto());

        mockMvc.perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deberiaEliminar() throws Exception {
        mockMvc.perform(delete(URL + "/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void deberiaResponder404SiNoExiste() throws Exception {
        when(service.obtener(99L)).thenThrow(
                new ApiException(HttpStatus.NOT_FOUND, "Programa de auditoría no encontrado"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Programa de auditoría no encontrado"));
    }

    @Test
    void deberiaResponder409ConMensajeEnConflicto() throws Exception {
        when(service.crear(any())).thenThrow(
                new ApiException(HttpStatus.CONFLICT, "Ya existe un programa de auditoría con ese nombre"));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya existe un programa de auditoría con ese nombre"));
    }

    private ProgramaAuditoriaDto dto() {
        return new ProgramaAuditoriaDto(1L, "Programa 2026", "Desc", "Alcance",
                "Objetivos", "Criterios", 7L, null, null, true);
    }
}
