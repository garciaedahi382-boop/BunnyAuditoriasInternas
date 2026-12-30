package com.bunny.auditoriasinternas.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "hallazgo")
public class Hallazgo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "hallazgo_seq")
    @SequenceGenerator(name = "hallazgo_seq", sequenceName = "hallazgo_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auditoria_id", nullable = false)
    private Auditoria auditoria;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    @NotNull(message = "El tipo de hallazgo es obligatorio")
    private TipoHallazgo tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "clasificacion", length = 10)
    private ClasificacionHallazgo clasificacion;

    @Column(name = "titulo", nullable = false, length = 150)
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no debe exceder los 150 caracteres")
    private String titulo;

    @Column(name = "descripcion", nullable = false, length = 2000)
    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 2000, message = "La descripción no debe exceder los 2000 caracteres")
    private String descripcion;

    @Column(name = "criterio", length = 500)
    @Size(max = 500, message = "El criterio no debe exceder los 500 caracteres")
    private String criterio;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, columnDefinition = "VARCHAR(20) default 'ABIERTO'")
    private EstadoHallazgo estado = EstadoHallazgo.ABIERTO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auditado_id")
    private Usuario auditado;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;



    public Hallazgo() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Auditoria getAuditoria() {
        return auditoria;
    }

    public void setAuditoria(Auditoria auditoria) {
        this.auditoria = auditoria;
    }

    public TipoHallazgo getTipo() {
        return tipo;
    }

    public void setTipo(TipoHallazgo tipo) {
        this.tipo = tipo;
    }

    public ClasificacionHallazgo getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(ClasificacionHallazgo clasificacion) {
        this.clasificacion = clasificacion;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCriterio() {
        return criterio;
    }

    public void setCriterio(String criterio) {
        this.criterio = criterio;
    }

    public EstadoHallazgo getEstado() {
        return estado;
    }

    public void setEstado(EstadoHallazgo estado) {
        this.estado = estado;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public Usuario getAuditado() {
        return auditado;
    }

    public void setAuditado(Usuario auditado) {
        this.auditado = auditado;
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