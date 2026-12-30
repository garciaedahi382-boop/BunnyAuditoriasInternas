package com.bunny.auditoriasinternas.dtos;

import com.bunny.auditoriasinternas.models.Auditoria;
import com.bunny.auditoriasinternas.models.EstadoAuditoria;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AuditoriaDto(
        Long id,

        @NotNull(message = "El ID del plan es obligatorio")
        Long planId,

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título no debe exceder los 100 caracteres")
        String titulo,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fechaInicio,

        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDate fechaFin,

        @Size(max = 2000, message = "El alcance no debe exceder los 2000 caracteres")
        String alcance,

        @Size(max = 2000, message = "Los criterios no deben exceder los 2000 caracteres")
        String criterios,

        EstadoAuditoria estado,

        @NotNull(message = "El auditor líder es obligatorio")
        Long auditorLiderId,

        @NotNull(message = "El auditado es obligatorio")
        Long auditadoId,

        LocalDateTime fechaCierre,

        @Size(max = 1000, message = "Las observaciones no deben exceder los 1000 caracteres")
        String observaciones) {

    public static AuditoriaDto desdeEntity(Auditoria auditoria) {
        return new AuditoriaDto(
                auditoria.getId(),
                auditoria.getPlan() != null ? auditoria.getPlan().getId() : null,
                auditoria.getTitulo(),
                auditoria.getFechaInicio(),
                auditoria.getFechaFin(),
                auditoria.getAlcance(),
                auditoria.getCriterios(),
                auditoria.getEstado(),
                auditoria.getAuditorLider() != null ? auditoria.getAuditorLider().getId() : null,
                auditoria.getAuditado() != null ? auditoria.getAuditado().getId() : null,
                auditoria.getFechaCierre(),
                auditoria.getObservaciones());
    }
}