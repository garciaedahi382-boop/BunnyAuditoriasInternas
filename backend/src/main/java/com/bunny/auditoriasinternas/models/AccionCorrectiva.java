package com.bunny.auditoriasinternas.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "accion_correctiva")
public class AccionCorrectiva {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "accion_correctiva_seq")
    @SequenceGenerator(name = "accion_correctiva_seq", sequenceName = "accion_correctiva_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hallazgo_id", nullable = false)
    private Hallazgo hallazgo;

    @Column(name = "descripcion", nullable = false, length = 2000)
    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 2000, message = "La descripción no debe exceder los 2000 caracteres")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable_id", nullable = false)
    private Usuario responsable;

    @Column(name = "fecha_limite", nullable = false)
    @NotNull(message = "La fecha límite es obligatoria")
    private LocalDate fechaLimite;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, columnDefinition = "VARCHAR(30) default 'PENDIENTE'")
    private EstadoAccionCorrectiva estado = EstadoAccionCorrectiva.PENDIENTE;

    @Column(name = "observaciones", length = 1000)
    @Size(max = 1000, message = "Las observaciones no deben exceder los 1000 caracteres")
    private String observaciones;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validado_por_id")
    private Usuario validadoPor;

    @Column(name = "fecha_validacion")
    private LocalDateTime fechaValidacion;



    public AccionCorrectiva() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Hallazgo getHallazgo() {
        return hallazgo;
    }

    public void setHallazgo(Hallazgo hallazgo) {
        this.hallazgo = hallazgo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Usuario getResponsable() {
        return responsable;
    }

    public void setResponsable(Usuario responsable) {
        this.responsable = responsable;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(LocalDate fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

    public EstadoAccionCorrectiva getEstado() {
        return estado;
    }

    public void setEstado(EstadoAccionCorrectiva estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDateTime fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public Usuario getValidadoPor() {
        return validadoPor;
    }

    public void setValidadoPor(Usuario validadoPor) {
        this.validadoPor = validadoPor;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }

    public void setFechaValidacion(LocalDateTime fechaValidacion) {
        this.fechaValidacion = fechaValidacion;
    }
}