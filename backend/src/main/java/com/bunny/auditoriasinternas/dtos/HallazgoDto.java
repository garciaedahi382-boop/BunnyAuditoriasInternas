package com.bunny.auditoriasinternas.dtos;

import com.bunny.auditoriasinternas.models.Hallazgo;
import com.bunny.auditoriasinternas.models.TipoHallazgo;
import com.bunny.auditoriasinternas.models.ClasificacionHallazgo;
import com.bunny.auditoriasinternas.models.EstadoHallazgo;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record HallazgoDto(
        Long id,

        @NotNull(message = "El ID de la auditoría es obligatorio")
        Long auditoriaId,

        @NotNull(message = "El tipo de hallazgo es obligatorio")
        TipoHallazgo tipo,

        ClasificacionHallazgo clasificacion,

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no debe exceder los 150 caracteres")
        String titulo,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 2000, message = "La descripción no debe exceder los 2000 caracteres")
        String descripcion,

        @Size(max = 500, message = "El criterio no debe exceder los 500 caracteres")
        String criterio,

        EstadoHallazgo estado,

        @NotNull(message = "El autor es obligatorio")
        Long autorId,

        Long auditadoId,

        LocalDateTime fechaCreacion,

        LocalDateTime fechaActualizacion) {

    public static HallazgoDto desdeEntity(Hallazgo hallazgo) {
        return new HallazgoDto(
                hallazgo.getId(),
                hallazgo.getAuditoria() != null ? hallazgo.getAuditoria().getId() : null,
                hallazgo.getTipo(),
                hallazgo.getClasificacion(),
                hallazgo.getTitulo(),
                hallazgo.getDescripcion(),
                hallazgo.getCriterio(),
                hallazgo.getEstado(),
                hallazgo.getAutor() != null ? hallazgo.getAutor().getId() : null,
                hallazgo.getAuditado() != null ? hallazgo.getAuditado().getId() : null,
                hallazgo.getFechaCreacion(),
                hallazgo.getFechaActualizacion());
    }
}