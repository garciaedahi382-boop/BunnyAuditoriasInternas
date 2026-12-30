package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.AuditoriaDto;
import com.bunny.auditoriasinternas.models.EstadoAuditoria;
import com.bunny.auditoriasinternas.services.AuditoriaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditorias")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public List<AuditoriaDto> listar(
            @RequestParam(required = false) Long plan,
            @RequestParam(required = false) EstadoAuditoria estado) {
        if (plan != null && estado != null) {
            return auditoriaService.listarPorPlanYEstado(plan, estado);
        }
        if (plan != null) {
            return auditoriaService.listarPorPlan(plan);
        }
        if (estado != null) {
            return auditoriaService.listarPorEstado(estado);
        }
        return auditoriaService.listar();
    }

    @GetMapping("/{id}")
    public AuditoriaDto obtener(@PathVariable Long id) {
        return auditoriaService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<AuditoriaDto> crear(@Valid @RequestBody AuditoriaDto dto) {
        return ResponseEntity.status(201).body(auditoriaService.crear(dto));
    }

    @PutMapping("/{id}")
    public AuditoriaDto actualizar(@PathVariable Long id, @Valid @RequestBody AuditoriaDto dto) {
        return auditoriaService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        auditoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/cerrar")
    public AuditoriaDto cerrar(@PathVariable Long id) {
        return auditoriaService.cerrar(id);
    }
}