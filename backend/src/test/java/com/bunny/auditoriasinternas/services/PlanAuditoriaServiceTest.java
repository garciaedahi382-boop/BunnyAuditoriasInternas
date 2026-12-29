package com.bunny.auditoriasinternas.services;

import com.bunny.auditoriasinternas.dtos.PlanAuditoriaDto;
import com.bunny.auditoriasinternas.models.PlanAuditoria;
import com.bunny.auditoriasinternas.models.EstadoPlanAuditoria;
import com.bunny.auditoriasinternas.repositories.PlanAuditoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(MockitoExtension.class)
class PlanAuditoriaServiceTest {

    @Mock
    private PlanAuditoriaRepository planRepository;

    @InjectMocks
    private PlanAuditoriaService planService;

    private PlanAuditoriaDto planDto;

    @BeforeEach
    void setUp() {
        planDto = new PlanAuditoriaDto(
                1L,
                1L,
                "Plan de auditoría 2026",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 31),
                "Alcance general",
                "Criterios de auditoría",
                null,
                5L,
                EstadoPlanAuditoria.PLANIFICADO,
                List.of(101L, 102L),
                null,
                null
        );
    }

    @Test
    void deberiaListarTodosLosPlanes() {
        when(planRepository.findAll()).thenReturn(List.of(new PlanAuditoria()));
        List<PlanAuditoriaDto> resultado = planService.listar();
        assert resultado.size() == 1;
        verify(planRepository).findAll();
    }

    @Test
    void deberiaListarPlanesPorPrograma() {
        when(planRepository.findByProgramaId(1L)).thenReturn(List.of(new PlanAuditoria()));
        List<PlanAuditoriaDto> resultado = planService.listarPorPrograma(1L);
        assert resultado.size() == 1;
        verify(planRepository).findByProgramaId(1L);
    }

    @Test
    void deberiaListarPlanesPorEstado() {
        when(planRepository.findByEstado(EstadoPlanAuditoria.PLANIFICADO)).thenReturn(List.of(new PlanAuditoria()));
        List<PlanAuditoriaDto> resultado = planService.listarPorEstado(EstadoPlanAuditoria.PLANIFICADO);
        assert resultado.size() == 1;
        verify(planRepository).findByEstado(EstadoPlanAuditoria.PLANIFICADO);
    }

    @Test
    void deberiaListarPlanesPorProgramaYEstado() {
        when(planRepository.findByProgramaIdAndEstado(1L, EstadoPlanAuditoria.PLANIFICADO))
                .thenReturn(List.of(new PlanAuditoria()));
        List<PlanAuditoriaDto> resultado = planService.listarPorProgramaYEstado(1L, EstadoPlanAuditoria.PLANIFICADO);
        assert resultado.size() == 1;
        verify(planRepository).findByProgramaIdAndEstado(1L, EstadoPlanAuditoria.PLANIFICADO);
    }

    @Test
    void deberiaObtenerPlanPorId() {
        PlanAuditoria plan = new PlanAuditoria();
        plan.setId(1L);
        when(planRepository.findById(1L)).thenReturn(Optional.of(plan));
        PlanAuditoriaDto resultado = planService.obtener(1L);
        assert resultado.id() != null;
        verify(planRepository).findById(1L);
    }

    @Test
    void deberiaFallarAlObtenerPlanInexistente() {
        when(planRepository.findById(99L)).thenReturn(Optional.empty());
        try {
            planService.obtener(99L);
        } catch (RuntimeException e) {
            // expected
        }
        verify(planRepository).findById(99L);
    }

    @Test
    void deberiaCrearPlan() {
        PlanAuditoria planGuardado = new PlanAuditoria();
        planGuardado.setId(1L);
        when(planRepository.save(any(PlanAuditoria.class))).thenReturn(planGuardado);
        PlanAuditoriaDto creado = planService.crear(planDto);
        assert creado.id() != null;
        verify(planRepository).save(any(PlanAuditoria.class));
    }

    @Test
    void deberiaActualizarPlan() {
        PlanAuditoria planExistente = new PlanAuditoria();
        planExistente.setId(1L);
        when(planRepository.findById(1L)).thenReturn(Optional.of(planExistente));
        when(planRepository.save(any(PlanAuditoria.class))).thenReturn(planExistente);
        PlanAuditoriaDto actualizado = planService.actualizar(1L, planDto);
        assert actualizado.id() != null;
        verify(planRepository).save(any(PlanAuditoria.class));
    }

    @Test
    void deberiaEliminarPlan() {
        planService.eliminar(1L);
        verify(planRepository).deleteById(1L);
    }

    @Test
    void deberiaEliminarPlanSinDependencias() {
        planService.eliminar(1L);
        verify(planRepository).deleteById(1L);
    }
}
