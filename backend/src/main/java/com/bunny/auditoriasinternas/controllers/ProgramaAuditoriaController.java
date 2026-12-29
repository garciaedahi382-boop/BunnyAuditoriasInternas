package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.ProgramaAuditoriaDto;
import com.bunny.auditoriasinternas.services.ProgramaAuditoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/programas-auditoria")
public class ProgramaAuditoriaController {

    private final ProgramaAuditoriaService programaService;

    public ProgramaAuditoriaController(ProgramaAuditoriaService programaService) {
        this.programaService = programaService;
    }

    @GetMapping
    public List<ProgramaAuditoriaDto> listar() {
        return programaService.listar();
    }

    @GetMapping("/{id}")
    public ProgramaAuditoriaDto obtener(@PathVariable Long id) {
        return programaService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<ProgramaAuditoriaDto> crear(@Valid @RequestBody ProgramaAuditoriaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(programaService.crear(dto));
    }

    @PutMapping("/{id}")
    public ProgramaAuditoriaDto actualizar(@PathVariable Long id, @Valid @RequestBody ProgramaAuditoriaDto dto) {
        return programaService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        programaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
