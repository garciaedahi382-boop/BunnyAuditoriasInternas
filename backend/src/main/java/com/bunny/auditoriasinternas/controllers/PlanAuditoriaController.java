package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.PlanAuditoriaDto;
import com.bunny.auditoriasinternas.models.EstadoPlanAuditoria;
import com.bunny.auditoriasinternas.services.PlanAuditoriaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planes-auditoria")
public class PlanAuditoriaController {

    private final PlanAuditoriaService planService;

    public PlanAuditoriaController(PlanAuditoriaService planService) {
        this.planService = planService;
    }

    @GetMapping
    public List<PlanAuditoriaDto> listar(
            @RequestParam(required = false) Long programa,
            @RequestParam(required = false) EstadoPlanAuditoria estado) {
        if (programa != null && estado != null) {
            return planService.listarPorProgramaYEstado(programa, estado);
        }
        if (programa != null) {
            return planService.listarPorPrograma(programa);
        }
        if (estado != null) {
            return planService.listarPorEstado(estado);
        }
        return planService.listar();
    }

    @GetMapping("/{id}")
    public PlanAuditoriaDto obtener(@PathVariable Long id) {
        return planService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<PlanAuditoriaDto> crear(@Valid @RequestBody PlanAuditoriaDto dto) {
        return ResponseEntity.status(201).body(planService.crear(dto));
    }

    @PutMapping("/{id}")
    public PlanAuditoriaDto actualizar(@PathVariable Long id, @Valid @RequestBody PlanAuditoriaDto dto) {
        return planService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        planService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
