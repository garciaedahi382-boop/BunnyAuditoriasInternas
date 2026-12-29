package com.bunny.auditoriasinternas.dtos;

import com.bunny.auditoriasinternas.models.ProgramaAuditoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ProgramaAuditoriaDto(
        Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre debe tener como máximo 100 caracteres")
        String nombre,

        @Size(max = 1000, message = "La descripción debe tener como máximo 1000 caracteres")
        String descripcion,

        @Size(max = 2000, message = "El alcance debe tener como máximo 2000 caracteres")
        String alcance,

        @Size(max = 2000, message = "Los objetivos deben tener como máximo 2000 caracteres")
        String objetivos,

        @Size(max = 2000, message = "Los criterios deben tener como máximo 2000 caracteres")
        String criterios,

        @NotNull(message = "El responsable es obligatorio")
        Long responsableId,

        LocalDateTime fechaCreacion,

        LocalDateTime fechaActualizacion,

        Boolean activo) {

    public static ProgramaAuditoriaDto desdeEntity(ProgramaAuditoria programa) {
        return new ProgramaAuditoriaDto(
                programa.getId(),
                programa.getNombre(),
                programa.getDescripcion(),
                programa.getAlcance(),
                programa.getObjetivos(),
                programa.getCriterios(),
                programa.getResponsable() != null ? programa.getResponsable().getId() : null,
                programa.getFechaCreacion(),
                programa.getFechaActualizacion(),
                programa.isActivo());
    }
}
