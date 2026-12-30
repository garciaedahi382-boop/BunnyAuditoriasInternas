package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.AccionCorrectivaDto;
import com.bunny.auditoriasinternas.dtos.ValidacionAccionRequest;
import com.bunny.auditoriasinternas.services.AccionCorrectivaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/acciones-correctivas")
public class AccionCorrectivaController {

    private final AccionCorrectivaService accionService;

    public AccionCorrectivaController(AccionCorrectivaService accionService) {
        this.accionService = accionService;
    }

    @GetMapping
    public List<AccionCorrectivaDto> listar(@RequestParam(required = false) Long hallazgoId) {
        if (hallazgoId != null) {
            return accionService.listarPorHallazgo(hallazgoId);
        }
        return accionService.listar();
    }

    @GetMapping("/{id}")
    public AccionCorrectivaDto obtener(@PathVariable Long id) {
        return accionService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<AccionCorrectivaDto> crear(@Valid @RequestBody AccionCorrectivaDto dto) {
        return ResponseEntity.status(201).body(accionService.crear(dto));
    }

    @PutMapping("/{id}")
    public AccionCorrectivaDto actualizar(@PathVariable Long id, @Valid @RequestBody AccionCorrectivaDto dto) {
        return accionService.actualizar(id, dto);
    }

    @PatchMapping("/{id}/validar")
    public AccionCorrectivaDto validar(@PathVariable Long id,
                                       @Valid @RequestBody ValidacionAccionRequest request) {
        return accionService.validar(id, request.eficaz(), request.validadorId());
    }
}