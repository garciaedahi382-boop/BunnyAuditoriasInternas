# ProgramaAuditoria — Programa de auditoría

**Fase ISO 19011:** Gestión del programa de auditoría (establecimiento y gestión: objetivos, alcance, criterios, frecuencia, métodos y responsabilidades).

## Campos

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | `Long` | PK, autogenerado | Identificador |
| `nombre` | `String` | obligatorio, ≤ 100 | Nombre del programa |
| `descripcion` | `String` | ≤ 1000 | Descripción general |
| `alcance` | `String` | ≤ 2000 | Alcance (áreas, procesos, sedes incluidas) |
| `objetivos` | `String` | ≤ 2000 | Objetivos de la auditoría |
| `criterios` | `String` | ≤ 2000 | Criterios de auditoría (normas, referencias, políticas) |
| `responsableId` | `Long` | FK `usuario`, obligatorio | Responsable del programa (participante ISO 19011) |
| `fechaCreacion` | `LocalDateTime` | obligatorio | Fecha de creación |
| `fechaActualizacion` | `LocalDateTime` | — | Última actualización |
| `activo` | `boolean` | por defecto `true` | Si el programa sigue vigente |

## Endpoints

Base: `/api/programas-auditoria`

| Método | Ruta | Permiso | Descripción |
|---|---|---|---|
| GET | `/api/programas-auditoria` | `PROGRAMA_AUDITORIA_VER` | Listar programas |
| GET | `/api/programas-auditoria/{id}` | `PROGRAMA_AUDITORIA_VER` | Detalle de un programa |
| POST | `/api/programas-auditoria` | `PROGRAMA_AUDITORIA_CREAR` | Crear programa |
| PUT | `/api/programas-auditoria/{id}` | `PROGRAMA_AUDITORIA_CREAR` | Editar programa |
| DELETE | `/api/programas-auditoria/{id}` | `PROGRAMA_AUDITORIA_ELIMINAR` | Eliminar programa |

## Relaciones

- N:1 con `Usuario` (responsable del programa).
- 1:N con `PlanAuditoria` (un programa agrupa varios planes).

> La aplicación de los permisos se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security (ADR-002).