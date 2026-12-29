package com.bunny.auditoriasinternas.models;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "plan_auditoria")
public class PlanAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "plan_auditoria_seq")
    @SequenceGenerator(name = "plan_auditoria_seq", sequenceName = "plan_auditoria_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "programa_id", nullable = false)
    private ProgramaAuditoria programa;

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
}
