package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.HallazgoDto;
import com.bunny.auditoriasinternas.exceptions.ApiException;
import com.bunny.auditoriasinternas.exceptions.ApiExceptionHandler;
import com.bunny.auditoriasinternas.models.ClasificacionHallazgo;
import com.bunny.auditoriasinternas.models.EstadoHallazgo;
import com.bunny.auditoriasinternas.models.TipoHallazgo;
import com.bunny.auditoriasinternas.services.HallazgoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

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
class HallazgoControllerTest {

    private static final String URL = "/api/hallazgos";
    private static final String JSON_CREAR = """
            {
              "auditoriaId": 1,
              "tipo": "NO_CONFORMIDAD",
              "titulo": "Falta evidencia de revisión por dirección",
              "descripcion": "No se encontró la evidencia de la revisión por dirección del periodo",
              "criterio": "ISO 9001:2015 9.3",
              "autorId": 5,
              "auditadoId": 6
            }
            """;

    @Mock
    private HallazgoService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new HallazgoController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void deberiaListarHallazgos() throws Exception {
        when(service.listar()).thenReturn(List.of(hallazgoDto(1L)));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Falta evidencia de revisión por dirección"));
    }

    @Test
    void deberiaObtenerHallazgoPorId() throws Exception {
        when(service.obtener(1L)).thenReturn(hallazgoDto(1L));

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Falta evidencia de revisión por dirección"));
    }

    @Test
    void deberiaCrearHallazgo() throws Exception {
        when(service.crear(any(HallazgoDto.class))).thenReturn(hallazgoDto(1L));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON_CREAR))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Falta evidencia de revisión por dirección"));
    }

    @Test
    void deberiaActualizarHallazgo() throws Exception {
        when(service.actualizar(eq(1L), any(HallazgoDto.class))).thenReturn(hallazgoDto(1L));

        mockMvc.perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(JSON_CREAR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deberiaClasificarHallazgo() throws Exception {
        HallazgoDto clasificado = new HallazgoDto(
                1L, 1L, TipoHallazgo.NO_CONFORMIDAD, ClasificacionHallazgo.MAYOR,
                "Falta evidencia de revisión por dirección",
                "No se encontró la evidencia de la revisión por dirección del periodo",
                "ISO 9001:2015 9.3", EstadoHallazgo.ABIERTO, 5L, 6L, null, null);
        when(service.clasificar(1L, ClasificacionHallazgo.MAYOR)).thenReturn(clasificado);

        mockMvc.perform(patch(URL + "/1/clasificar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clasificacion\": \"MAYOR\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clasificacion").value("MAYOR"));
    }

    @Test
    void deberiaResponder404SiHallazgoNoExiste() throws Exception {
        when(service.obtener(99L)).thenThrow(
                new ApiException(HttpStatus.NOT_FOUND, "Hallazgo no encontrado"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Hallazgo no encontrado"));
    }

    @Test
    void deberiaFiltrarPorAuditoria() throws Exception {
        when(service.listarPorAuditoria(1L)).thenReturn(List.of(hallazgoDto(1L)));

        mockMvc.perform(get(URL).param("auditoriaId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Falta evidencia de revisión por dirección"));
    }

    private HallazgoDto hallazgoDto(Long id) {
        return new HallazgoDto(
                id,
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
}