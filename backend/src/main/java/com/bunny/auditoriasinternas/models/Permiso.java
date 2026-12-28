package com.bunny.auditoriasinternas.models;

public enum Permiso {

    PROGRAMA_AUDITORIA_VER("Ver el catálogo de programas de auditoría"),
    PROGRAMA_AUDITORIA_CREAR("Crear o editar programas de auditoría"),
    PROGRAMA_AUDITORIA_ELIMINAR("Eliminar programas de auditoría"),

    PLAN_VER("Ver planes de auditoría"),
    PLAN_GESTIONAR("Crear y gestionar planes de auditoría y asignación de auditores"),
    CHECKLIST_GESTIONAR("Gestionar checklists y criterios de auditoría"),

    AUDITORIA_VER("Ver auditorías"),
    AUDITORIA_CREAR("Crear auditorías"),
    AUDITORIA_EDITAR("Editar auditorías"),
    AUDITORIA_ELIMINAR("Eliminar auditorías"),
    AUDITORIA_CERRAR("Cerrar formalmente una auditoría"),
    EVIDENCIA_VER("Ver evidencias y documentos"),
    EVIDENCIA_SUBIR("Subir evidencias y documentos"),
    HALLAZGO_VER("Ver hallazgos (no conformidades, observaciones, mejoras)"),
    HALLAZGO_CREAR("Crear hallazgos durante la auditoría"),
    HALLAZGO_EDITAR("Editar hallazgos propios"),
    HALLAZGO_CLASIFICAR("Clasificar hallazgos como mayores/menores (auditor líder)"),

    INFORME_VER("Ver informes de auditoría"),
    INFORME_REDACTAR("Redactar el acta o informe de auditoría"),
    INFORME_APROBAR("Aprobar y firmar el informe de auditoría"),

    ACCION_CORRECTIVA_VER("Ver acciones correctivas"),
    ACCION_CORRECTIVA_GESTIONAR("Crear y actualizar acciones correctivas (auditado)"),
    ACCION_VALIDAR("Validar la eficacia de las acciones correctivas (auditor)"),

    USUARIOS_GESTIONAR("Gestionar usuarios"),
    ROLES_GESTIONAR("Gestionar roles y permisos");

    private final String descripcion;

    Permiso(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}