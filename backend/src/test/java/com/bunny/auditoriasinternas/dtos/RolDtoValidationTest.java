package com.bunny.auditoriasinternas.dtos;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RolDtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Test
    void deberiaSerValidoConDatosCorrectos() {
        RolDto rol = new RolDto(1L, "Auditor", "AUDITOR");

        assertTrue(validator.validate(rol).isEmpty());
    }

    @Test
    void deberiaRechazarNombreVacio() {
        RolDto rol = new RolDto(1L, "", "AUDITOR");

        Set<ConstraintViolation<RolDto>> violaciones = validator.validate(rol);

        assertEquals(1, violaciones.size());
    }

    @Test
    void deberiaRechazarNombreDeMasDe100Caracteres() {
        RolDto rol = new RolDto(1L, "a".repeat(101), "AUDITOR");

        Set<ConstraintViolation<RolDto>> violaciones = validator.validate(rol);

        assertEquals(1, violaciones.size());
    }

    @Test
    void deberiaRechazarTipoDePermisoVacio() {
        RolDto rol = new RolDto(1L, "Auditor", "");

        Set<ConstraintViolation<RolDto>> violaciones = validator.validate(rol);

        assertEquals(1, violaciones.size());
    }

    @Test
    void deberiaAceptarTipoDePermisoDeHasta1000Caracteres() {
        RolDto rol = new RolDto(1L, "Auditor", "a".repeat(1000));

        assertTrue(validator.validate(rol).isEmpty());
    }

    @Test
    void deberiaRechazarTipoDePermisoDeMasDe1000Caracteres() {
        RolDto rol = new RolDto(1L, "Auditor", "a".repeat(1001));

        Set<ConstraintViolation<RolDto>> violaciones = validator.validate(rol);

        assertEquals(1, violaciones.size());
    }
}