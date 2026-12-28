package com.bunny.auditoriasinternas.dtos;

import com.bunny.auditoriasinternas.models.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RolDto(
        Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre debe tener como máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "El tipo de permiso es obligatorio")
        @Size(max = 1000, message = "El tipo de permiso debe tener como máximo 1000 caracteres")
        String tipoPermiso) {

    public static RolDto desdeEntity(Rol rol) {
        return new RolDto(rol.getId(), rol.getNombre(), rol.getTipoPermiso());
    }
}