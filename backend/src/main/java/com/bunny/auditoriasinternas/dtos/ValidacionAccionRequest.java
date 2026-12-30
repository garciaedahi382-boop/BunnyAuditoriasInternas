package com.bunny.auditoriasinternas.dtos;

import jakarta.validation.constraints.NotNull;

public record ValidacionAccionRequest(
        @NotNull(message = "El resultado de la validación es obligatorio")
        Boolean eficaz,

        Long validadorId) {
}