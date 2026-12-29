# Caso de uso general — Sistema de Auditorías Internas

## Propósito

Describir el alcance funcional completo del sistema de gestión de auditorías internas, basado en la norma **ISO 19011** (Directrices para la auditoría de sistemas de gestión). El sistema cubre el ciclo de vida de una auditoría: gestión del programa, planificación, ejecución, informe, cierre y seguimiento/mejora, más la administración de usuarios y roles.

En este modelo **los actores son los permisos** del enum `Permiso`. Cada permiso representa una capacidad funcional que un usuario puede tener (vía su rol) y que habilita para participar en uno o más casos de uso. No se modelan roles como actores; los roles son solo el mecanismo de agrupación de permisos.

## Actores (permisos)

Los 25 permisos se agrupan por fase del proceso ISO 19011:

### Gestión del programa de auditoría
- `PROGRAMA_AUDITORIA_VER` — Ver el catálogo de programas de auditoría
- `PROGRAMA_AUDITORIA_CREAR` — Crear o editar programas de auditoría
- `PROGRAMA_AUDITORIA_ELIMINAR` — Eliminar programas de auditoría

### Planificación
- `PLAN_VER` — Ver planes de auditoría
- `PLAN_GESTIONAR` — Crear y gestionar planes de auditoría y asignación de auditores
- `CHECKLIST_GESTIONAR` — Gestionar checklists y criterios de auditoría

### Ejecución
- `AUDITORIA_VER` — Ver auditorías
- `AUDITORIA_CREAR` — Crear auditorías
- `AUDITORIA_EDITAR` — Editar auditorías
- `AUDITORIA_ELIMINAR` — Eliminar auditorías
- `AUDITORIA_CERRAR` — Cerrar formalmente una auditoría
- `EVIDENCIA_VER` — Ver evidencias y documentos
- `EVIDENCIA_SUBIR` — Subir evidencias y documentos
- `HALLAZGO_VER` — Ver hallazgos
- `HALLAZGO_CREAR` — Crear hallazgos durante la auditoría
- `HALLAZGO_EDITAR` — Editar hallazgos propios
- `HALLAZGO_CLASIFICAR` — Clasificar hallazgos como mayores/menores (auditor líder)

### Informe y cierre
- `INFORME_VER` — Ver informes de auditoría
- `INFORME_REDACTAR` — Redactar el acta o informe de auditoría
- `INFORME_APROBAR` — Aprobar y firmar el informe de auditoría

### Seguimiento y mejora
- `ACCION_CORRECTIVA_VER` — Ver acciones correctivas
- `ACCION_CORRECTIVA_GESTIONAR` — Crear y actualizar acciones correctivas (auditado)
- `ACCION_VALIDAR` — Validar la eficacia de las acciones correctivas (auditor)

### Administración
- `USUARIOS_GESTIONAR` — Gestionar usuarios
- `ROLES_GESTIONAR` — Gestionar roles y permisos

## Casos de uso específicos

Cada caso de uso específico tiene su propio documento en esta carpeta (`docs/casos-de-uso/`):

| # | Caso de uso | Actores (permisos) | Documento |
|---|---|---|---|
| 1 | Gestionar programa de auditoría | `PROGRAMA_AUDITORIA_VER`, `PROGRAMA_AUDITORIA_CREAR`, `PROGRAMA_AUDITORIA_ELIMINAR` | `caso-uso-gestionar-programa-auditoria.md` |
| 2 | Gestionar plan de auditoría | `PLAN_VER`, `PLAN_GESTIONAR` | `caso-uso-gestionar-plan-auditoria.md` |
| 3 | Gestionar checklist | `CHECKLIST_GESTIONAR` | `caso-uso-gestionar-checklist.md` |
| 4 | Gestionar auditoría | `AUDITORIA_VER`, `AUDITORIA_CREAR`, `AUDITORIA_EDITAR`, `AUDITORIA_ELIMINAR` | `caso-uso-gestionar-auditoria.md` |
| 5 | Cerrar auditoría | `AUDITORIA_CERRAR` | `caso-uso-cerrar-auditoria.md` |
| 6 | Gestionar evidencia | `EVIDENCIA_VER`, `EVIDENCIA_SUBIR` | `caso-uso-gestionar-evidencia.md` |
| 7 | Gestionar hallazgo | `HALLAZGO_VER`, `HALLAZGO_CREAR`, `HALLAZGO_EDITAR` | `caso-uso-gestionar-hallazgo.md` |
| 8 | Clasificar hallazgo | `HALLAZGO_CLASIFICAR` | `caso-uso-clasificar-hallazgo.md` |
| 9 | Gestionar informe | `INFORME_VER`, `INFORME_REDACTAR` | `caso-uso-gestionar-informe.md` |
| 10 | Aprobar informe | `INFORME_APROBAR` | `caso-uso-aprobar-informe.md` |
| 11 | Gestionar acción correctiva | `ACCION_CORRECTIVA_VER`, `ACCION_CORRECTIVA_GESTIONAR` | `caso-uso-gestionar-accion-correctiva.md` |
| 12 | Validar acción correctiva | `ACCION_VALIDAR` | `caso-uso-validar-accion-correctiva.md` |
| 13 | Gestionar usuarios | `USUARIOS_GESTIONAR` | `caso-uso-gestionar-usuarios.md` |
| 14 | Gestionar roles | `ROLES_GESTIONAR` | `caso-uso-gestionar-roles.md` |

## Relaciones entre casos de uso (en texto)

- **Gestionar plan de auditoría** depende de que exista un **programa de auditoría** (el plan se crea dentro de un programa).
- **Gestionar checklist** depende de que exista un **plan de auditoría**.
- **Gestionar auditoría** depende de un **plan de auditoría**.
- **Gestionar evidencia**, **gestionar hallazgo** y **gestionar informe** dependen de una **auditoría** existente.
- **Clasificar hallazgo** opera sobre un hallazgo ya creado (extiende a **gestionar hallazgo**).
- **Cerrar auditoría** es un evento formal que normalmente ocurre tras redactar el informe, pero puede ejecutarse de forma independiente.
- **Gestionar acción correctiva** depende de un **hallazgo** (la acción nace de un hallazgo).
- **Validar acción correctiva** opera sobre una acción ya gestionada (extiende a **gestionar acción correctiva**).
- **Aprobar informe** opera sobre un informe ya redactado (extiende a **gestionar informe**).
- **Gestionar usuarios** y **gestionar roles** son transversales: habilitan la asignación de permisos que los demás casos de uso consumen.

## Flujo típico del proceso (línea de texto)

1. Se crea un **programa de auditoría** (`PROGRAMA_AUDITORIA_CREAR`).
2. Se planifica un **plan de auditoría** con auditores y alcance (`PLAN_GESTIONAR`).
3. Se preparan los **checklists** y criterios (`CHECKLIST_GESTIONAR`).
4. Se ejecuta la **auditoría** (`AUDITORIA_CREAR` → `AUDITORIA_EDITAR`).
5. Durante la ejecución se suben **evidencias** (`EVIDENCIA_SUBIR`) y se registran **hallazgos** (`HALLAZGO_CREAR`), que el auditor líder **clasifica** (`HALLAZGO_CLASIFICAR`).
6. Se **redacta el informe** (`INFORME_REDACTAR`) y se **aprueba/firma** (`INFORME_APROBAR`).
7. Se **cierra la auditoría** formalmente (`AUDITORIA_CERRAR`).
8. De los hallazgos se derivan **acciones correctivas** (`ACCION_CORRECTIVA_GESTIONAR`) que el auditor **valida** por su eficacia (`ACCION_VALIDAR`).

## Nota sobre la aplicación de permisos

La aplicación efectiva de los actores (permisos) se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security, mapeando el CSV `tipoPermiso` del rol a `GrantedAuthority` (ver ADR-002). En estos casos de uso el permiso es la unidad de autorización; el rol es solo su contenedor.