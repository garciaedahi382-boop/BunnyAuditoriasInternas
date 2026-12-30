package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.ClasificacionHallazgoRequest;
import com.bunny.auditoriasinternas.dtos.HallazgoDto;
import com.bunny.auditoriasinternas.services.HallazgoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hallazgos")
public class HallazgoController {

    private final HallazgoService hallazgoService;

    public HallazgoController(HallazgoService hallazgoService) {
        this.hallazgoService = hallazgoService;
    }

    @GetMapping
    public List<HallazgoDto> listar(@RequestParam(required = false) Long auditoriaId) {
        if (auditoriaId != null) {
            return hallazgoService.listarPorAuditoria(auditoriaId);
        }
        return hallazgoService.listar();
    }

    @GetMapping("/{id}")
    public HallazgoDto obtener(@PathVariable Long id) {
        return hallazgoService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<HallazgoDto> crear(@Valid @RequestBody HallazgoDto dto) {
        return ResponseEntity.status(201).body(hallazgoService.crear(dto));
    }

    @PutMapping("/{id}")
    public HallazgoDto actualizar(@PathVariable Long id, @Valid @RequestBody HallazgoDto dto) {
        return hallazgoService.actualizar(id, dto);
    }

    @PatchMapping("/{id}/clasificar")
    public HallazgoDto clasificar(@PathVariable Long id,
                                  @Valid @RequestBody ClasificacionHallazgoRequest request) {
        return hallazgoService.clasificar(id, request.clasificacion());
    }
}