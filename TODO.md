# TODO

## Pendientes

- [ ] Agregar la FK opcional a `Checklist` en `Hallazgo` (`checklistId`, relación 0:1 según `docs/modelos/hallazgo.md`): la entidad `Checklist` aún no existe; se agrega cuando se implemente su doc.
- [ ] Implementar los modelos restantes de `docs/modelos/`: `Checklist`, `Evidencia`, `Informe`.
- [ ] Aplicar `@PreAuthorize("hasAuthority('CODIGO')")` en los controladores al integrar Spring Security (ADR-002).
- [ ] Regla de aplicación de `PUT /api/hallazgos/{id}` ("solo los propios", permiso `HALLAZGO_EDITAR`): requiere usuario autenticado (Spring Security).
- [ ] `validadoPorId` en `PATCH /api/acciones-correctivas/{id}/validar` debería provenir del usuario autenticado al integrar Spring Security (hoy se acepta opcionalmente en el body).