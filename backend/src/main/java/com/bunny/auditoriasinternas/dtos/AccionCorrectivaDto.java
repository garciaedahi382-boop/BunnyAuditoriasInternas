package com.bunny.auditoriasinternas.dtos;

import com.bunny.auditoriasinternas.models.AccionCorrectiva;
import com.bunny.auditoriasinternas.models.EstadoAccionCorrectiva;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AccionCorrectivaDto(
        Long id,

        @NotNull(message = "El ID del hallazgo es obligatorio")
        Long hallazgoId,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 2000, message = "La descripción no debe exceder los 2000 caracteres")
        String descripcion,

        @NotNull(message = "El responsable es obligatorio")
        Long responsableId,

        @NotNull(message = "La fecha límite es obligatoria")
        LocalDate fechaLimite,

        EstadoAccionCorrectiva estado,

        @Size(max = 1000, message = "Las observaciones no deben exceder los 1000 caracteres")
        String observaciones,

        LocalDateTime fechaCierre,

        Long validadoPorId,

        LocalDateTime fechaValidacion) {

    public static AccionCorrectivaDto desdeEntity(AccionCorrectiva accion) {
        return new AccionCorrectivaDto(
                accion.getId(),
                accion.getHallazgo() != null ? accion.getHallazgo().getId() : null,
                accion.getDescripcion(),
                accion.getResponsable() != null ? accion.getResponsable().getId() : null,
                accion.getFechaLimite(),
                accion.getEstado(),
                accion.getObservaciones(),
                accion.getFechaCierre(),
                accion.getValidadoPor() != null ? accion.getValidadoPor().getId() : null,
                accion.getFechaValidacion());
    }
}