package com.bunny.auditoriasinternas.dtos;

import com.bunny.auditoriasinternas.models.EstadoPlanAuditoria;
import com.bunny.auditoriasinternas.models.PlanAuditoria;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlanAuditoriaDtoTest {

    @Test
    void deberiaCrearPlanAuditoriaDto() {
        PlanAuditoriaDto dto = new PlanAuditoriaDto(
                1L,
                1L,
                "Titulo de prueba",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 31),
                "Alcance",
                "Criterios",
                "Observaciones",
                5L,
                EstadoPlanAuditoria.PLANIFICADO,
                List.of(101L, 102L),
                null,
                null
        );

        assertAll("PlanAuditoriaDto",
                () -> assertEquals(1L, dto.id()),
                () -> assertEquals(1L, dto.programaId()),
                () -> assertEquals("Titulo de prueba", dto.titulo()),
                () -> assertEquals(LocalDate.of(2026, 3, 1), dto.fechaInicio()),
                () -> assertEquals(LocalDate.of(2026, 3, 31), dto.fechaFin()),
                () -> assertEquals("Alcance", dto.alcance()),
                () -> assertEquals("Criterios", dto.criterios()),
                () -> assertEquals("Observaciones", dto.observaciones()),
                () -> assertEquals(5L, dto.auditadoId()),
                () -> assertEquals(EstadoPlanAuditoria.PLANIFICADO, dto.estado()),
                () -> assertEquals(List.of(101L, 102L), dto.auditoresIds()),
                () -> assertNull(dto.fechaCreacion()),
                () -> assertNull(dto.fechaActualizacion())
        );
    }

    @Test
    void deberiaConvertirEntidadADto() {
        PlanAuditoria entidad = new PlanAuditoria();
        entidad.setId(2L);
        entidad.setTitulo("Desde entidad");
        entidad.setFechaInicio(LocalDate.of(2025, 1, 1));
        entidad.setFechaFin(LocalDate.of(2025, 12, 31));
        entidad.setAlcance("Alcance entidad");
        entidad.setCriterios("Criterios entidad");
        entidad.setObservaciones("Observaciones entidad");
        // No set auditado para que dto.auditadoId sea null
        entidad.setEstado(EstadoPlanAuditoria.EN_CURSO);
        entidad.setAuditoresIds(List.of(200L));
        entidad.setFechaCreacion(java.time.LocalDateTime.now());
        entidad.setFechaActualizacion(java.time.LocalDateTime.now());

        PlanAuditoriaDto dto = PlanAuditoriaDto.desdeEntity(entidad);

        assertAll("convertir entidad a dto",
                () -> assertEquals(2L, dto.id()),
                () -> assertEquals("Desde entidad", dto.titulo()),
                () -> assertEquals(LocalDate.of(2025, 1, 1), dto.fechaInicio()),
                () -> assertEquals(LocalDate.of(2025, 12, 31), dto.fechaFin()),
                () -> assertEquals("Alcance entidad", dto.alcance()),
                () -> assertEquals("Criterios entidad", dto.criterios()),
                () -> assertEquals("Observaciones entidad", dto.observaciones()),
                () -> assertNull(dto.auditadoId()),
                () -> assertEquals(EstadoPlanAuditoria.EN_CURSO, dto.estado()),
                () -> assertEquals(List.of(200L), dto.auditoresIds())
        );
    }
}
