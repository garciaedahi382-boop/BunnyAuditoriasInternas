package com.bunny.auditoriasinternas.services;

import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class SuperUserTokenService {

    private static final Duration VALIDEZ_POR_DEFECTO = Duration.ofMinutes(15);

    private final Duration validez;
    private final AtomicReference<String> token = new AtomicReference<>();
    private final AtomicReference<Instant> expiracion = new AtomicReference<>();

    public SuperUserTokenService() {
        this(VALIDEZ_POR_DEFECTO);
    }

    public SuperUserTokenService(Duration validez) {
        this.validez = validez;
    }

    public String generarToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String nuevo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        token.set(nuevo);
        expiracion.set(Instant.now().plus(validez));
        return nuevo;
    }

    public boolean validarYConsumir(String candidato) {
        String actual = token.get();
        Instant expira = expiracion.get();
        if (actual == null || expira == null || candidato == null || Instant.now().isAfter(expira)) {
            limpiar();
            return false;
        }
        boolean valido = MessageDigest.isEqual(
                actual.getBytes(StandardCharsets.UTF_8),
                candidato.getBytes(StandardCharsets.UTF_8));
        if (valido) {
            limpiar();
        }
        return valido;
    }

    private void limpiar() {
        token.set(null);
        expiracion.set(null);
    }
}