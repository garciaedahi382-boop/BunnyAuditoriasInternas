package com.bunny.auditoriasinternas.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RolDto(
        Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre debe tener como máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "El tipo de permiso es obligatorio")
        @Size(max = 100, message = "El tipo de permiso debe tener como máximo 100 caracteres")
        String tipoPermiso) {
}