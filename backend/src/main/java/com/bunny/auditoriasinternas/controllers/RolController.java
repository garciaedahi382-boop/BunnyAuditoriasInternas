package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.RolDto;
import com.bunny.auditoriasinternas.models.Rol;
import com.bunny.auditoriasinternas.repositories.RolRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rol")
public class RolController {

    private final RolRepository rolRepository;

    public RolController(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @GetMapping
    public List<RolDto> listar() {
        return rolRepository.findAll().stream()
                .map(RolDto::desdeEntity)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolDto> obtener(@PathVariable Long id) {
        return rolRepository.findById(id)
                .map(rol -> ResponseEntity.ok(RolDto.desdeEntity(rol)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Valid
    public ResponseEntity<RolDto> crear(@Valid @RequestBody RolDto dto) {
        Rol rol = new Rol();
        rol.setNombre(dto.nombre());
        rol.setTipoPermiso(dto.tipoPermiso());
        Rol guardado = rolRepository.save(rol);
        return ResponseEntity.status(HttpStatus.CREATED).body(RolDto.desdeEntity(guardado));
    }

    @PutMapping("/{id}")
    @Valid
    public ResponseEntity<RolDto> actualizar(@PathVariable Long id, @Valid @RequestBody RolDto dto) {
        return rolRepository.findById(id)
                .map(rol -> {
                    rol.setNombre(dto.nombre());
                    rol.setTipoPermiso(dto.tipoPermiso());
                    return ResponseEntity.ok(RolDto.desdeEntity(rolRepository.save(rol)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!rolRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        rolRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}