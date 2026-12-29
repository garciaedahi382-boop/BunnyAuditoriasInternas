package com.bunny.auditoriasinternas.dtos;

import com.bunny.auditoriasinternas.models.PlanAuditoria;
import com.bunny.auditoriasinternas.models.EstadoPlanAuditoria;
import com.bunny.auditoriasinternas.models.Usuario;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PlanAuditoriaDto(
        Long id,

        @NotNull(message = "El ID del programa es obligatorio")
        Long programaId,

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título no debe exceder los 100 caracteres")
        String titulo,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fechaInicio,

        @NotNull(message = "La fecha de fin es obligatoria")
        @PastOrPresent(message = "La fecha de fin debe ser posterior o igual a la fecha de inicio")
        LocalDate fechaFin,

        @Size(max = 2000, message = "El alcance no debe exceder los 2000 caracteres")
        String alcance,

        @Size(max = 2000, message = "Los criterios no deben exceder los 2000 caracteres")
        String criterios,

        @Size(max = 2000, message = "Las observaciones no deben exceder los 1000 caracteres")
        String observaciones,

        @NotNull(message = "El auditoría es obligatoria")
        Long auditadoId,

        @NotNull(message = "El estado es obligatorio")
        EstadoPlanAuditoria estado,

        List<Long> auditoresIds,

        LocalDateTime fechaCreacion,

        LocalDateTime fechaActualizacion) {

    public static PlanAuditoriaDto desdeEntity(PlanAuditoria plan) {
        return new PlanAuditoriaDto(
                plan.getId(),
                plan.getPrograma() != null ? plan.getPrograma().getId() : null,
                plan.getTitulo(),
                plan.getFechaInicio(),
                plan.getFechaFin(),
                plan.getAlcance(),
                plan.getCriterios(),
                plan.getObservaciones(),
                plan.getAuditado() != null ? plan.getAuditado().getId() : null,
                plan.getEstado(),
                plan.getAuditoresIds() != null ? plan.getAuditoresIds() : List.of(),
                plan.getFechaCreacion(),
                plan.getFechaActualizacion());
    }
}
