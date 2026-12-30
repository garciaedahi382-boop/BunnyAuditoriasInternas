package com.bunny.auditoriasinternas.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "auditoria_seq")
    @SequenceGenerator(name = "auditoria_seq", sequenceName = "auditoria_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private PlanAuditoria plan;

    @Column(name = "titulo", nullable = false, length = 100)
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 100, message = "El título no debe exceder los 100 caracteres")
    private String titulo;

    @Column(name = "fecha_inicio", nullable = false)
    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    @NotNull(message = "La fecha de fin es obligatoria")
    private LocalDate fechaFin;

    @Column(name = "alcance", length = 2000)
    @Size(max = 2000, message = "El alcance no debe exceder los 2000 caracteres")
    private String alcance;

    @Column(name = "criterios", length = 2000)
    @Size(max = 2000, message = "Los criterios no deben exceder los 2000 caracteres")
    private String criterios;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, columnDefinition = "VARCHAR(20) default 'PLANIFICADA'")
    private EstadoAuditoria estado = EstadoAuditoria.PLANIFICADA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auditor_lider_id", nullable = false)
    private Usuario auditorLider;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auditado_id", nullable = false)
    private Usuario auditado;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "observaciones", length = 1000)
    @Size(max = 1000, message = "Las observaciones no deben exceder los 1000 caracteres")
    private String observaciones;



    public Auditoria() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PlanAuditoria getPlan() {
        return plan;
    }

    public void setPlan(PlanAuditoria plan) {
        this.plan = plan;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getAlcance() {
        return alcance;
    }

    public void setAlcance(String alcance) {
        this.alcance = alcance;
    }

    public String getCriterios() {
        return criterios;
    }

    public void setCriterios(String criterios) {
        this.criterios = criterios;
    }

    public EstadoAuditoria getEstado() {
        return estado;
    }

    public void setEstado(EstadoAuditoria estado) {
        this.estado = estado;
    }

    public Usuario getAuditorLider() {
        return auditorLider;
    }

    public void setAuditorLider(Usuario auditorLider) {
        this.auditorLider = auditorLider;
    }

    public Usuario getAuditado() {
        return auditado;
    }

    public void setAuditado(Usuario auditado) {
        this.auditado = auditado;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDateTime fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}