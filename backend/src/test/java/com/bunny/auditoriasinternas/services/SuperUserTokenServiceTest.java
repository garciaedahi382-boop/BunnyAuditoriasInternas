package com.bunny.auditoriasinternas.services;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuperUserTokenServiceTest {

    @Test
    void deberiaAceptarElTokenGenerado() {
        SuperUserTokenService service = new SuperUserTokenService();
        String token = service.generarToken();

        assertTrue(service.validarYConsumir(token));
    }

    @Test
    void deberiaRechazarElTokenReutilizado() {
        SuperUserTokenService service = new SuperUserTokenService();
        String token = service.generarToken();

        assertTrue(service.validarYConsumir(token));
        assertFalse(service.validarYConsumir(token));
    }

    @Test
    void deberiaRechazarUnTokenIncorrecto() {
        SuperUserTokenService service = new SuperUserTokenService();
        service.generarToken();

        assertFalse(service.validarYConsumir("token-equivocado"));
    }

    @Test
    void deberiaRechazarUnTokenNulo() {
        SuperUserTokenService service = new SuperUserTokenService();
        service.generarToken();

        assertFalse(service.validarYConsumir(null));
    }

    @Test
    void deberiaRechazarTokenExpirado() {
        SuperUserTokenService service = new SuperUserTokenService(Duration.ofSeconds(-1));
        String token = service.generarToken();

        assertFalse(service.validarYConsumir(token));
    }

    @Test
    void deberiaGenerarTokensDistintos() {
        SuperUserTokenService service = new SuperUserTokenService();

        assertNotEquals(service.generarToken(), service.generarToken());
    }
}