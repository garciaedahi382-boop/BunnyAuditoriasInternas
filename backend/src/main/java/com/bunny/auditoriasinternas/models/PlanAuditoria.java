package com.bunny.auditoriasinternas.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "plan_auditoria")
public class PlanAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "plan_auditoria_seq")
    @SequenceGenerator(name = "plan_auditoria_seq", sequenceName = "plan_auditoria_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "programa_id", nullable = false)
    private ProgramaAuditoria programa;

    @Column(name = "titulo", nullable = false, length = 100)
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 100, message = "El título no debe exceder los 100 caracteres")
    private String titulo;

    @Column(name = "fecha_inicio", nullable = false)
    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    @NotNull(message = "La fecha de fin es obligatoria")
    @PastOrPresent(message = "La fecha de fin debe ser posterior o igual a la fecha de inicio")
    private LocalDate fechaFin;

    @Column(name = "alcance", length = 2000)
    @Size(max = 2000, message = "El alcance no debe exceder los 2000 caracteres")
    private String alcance;

    @Column(name = "criterios", length = 2000)
    @Size(max = 2000, message = "Los criterios no deben exceder los 2000 caracteres")
    private String criterios;

    @Column(name = "auditores_ids")
    @ElementCollection
    @CollectionTable(name = "plan_auditoria_auditor", joinColumns = @JoinColumn(name = "plan_auditoria_id"))
    private List<Long> auditoresIds;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auditado_id", nullable = false)
    private Usuario auditado;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, columnDefinition = "VARCHAR(20) default 'PLANIFICADO'")
    private EstadoPlanAuditoria estado = EstadoPlanAuditoria.PLANIFICADO;

    @Column(name = "observaciones", length = 1000)
    @Size(max = 1000, message = "Las observaciones no deben exceder los 1000 caracteres")
    private String observaciones;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    

    public PlanAuditoria() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProgramaAuditoria getPrograma() {
        return programa;
    }

    public void setPrograma(ProgramaAuditoria programa) {
        this.programa = programa;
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

    public List<Long> getAuditoresIds() {
        return auditoresIds;
    }

    public void setAuditoresIds(List<Long> auditoresIds) {
        this.auditoresIds = auditoresIds;
    }

    public Usuario getAuditado() {
        return auditado;
    }

    public void setAuditado(Usuario auditado) {
        this.auditado = auditado;
    }

    public EstadoPlanAuditoria getEstado() {
        return estado;
    }

    public void setEstado(EstadoPlanAuditoria estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
