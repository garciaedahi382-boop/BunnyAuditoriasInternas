package com.bunny.auditoriasinternas.dtos;

import com.bunny.auditoriasinternas.models.ClasificacionHallazgo;
import jakarta.validation.constraints.NotNull;

public record ClasificacionHallazgoRequest(
        @NotNull(message = "La clasificación es obligatoria")
        ClasificacionHallazgo clasificacion) {
}