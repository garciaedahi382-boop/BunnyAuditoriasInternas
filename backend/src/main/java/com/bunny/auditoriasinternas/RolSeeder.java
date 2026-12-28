package com.bunny.auditoriasinternas;

import com.bunny.auditoriasinternas.models.Permiso;
import com.bunny.auditoriasinternas.models.Rol;
import com.bunny.auditoriasinternas.repositories.RolRepository;
import com.bunny.auditoriasinternas.services.SuperUserTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RolSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(RolSeeder.class);

    private static final Set<Permiso> PERMISOS_ADMIN = Set.of(Permiso.values());

    private static final Set<Permiso> PERMISOS_USER = Set.of(
            Permiso.AUDITORIA_VER,
            Permiso.PLAN_VER,
            Permiso.EVIDENCIA_VER,
            Permiso.EVIDENCIA_SUBIR,
            Permiso.HALLAZGO_VER,
            Permiso.HALLAZGO_CREAR,
            Permiso.HALLAZGO_EDITAR,
            Permiso.INFORME_VER,
            Permiso.ACCION_CORRECTIVA_VER,
            Permiso.ACCION_CORRECTIVA_GESTIONAR
    );

    private final RolRepository rolRepository;
    private final SuperUserTokenService superUserTokenService;

    public RolSeeder(RolRepository rolRepository, SuperUserTokenService superUserTokenService) {
        this.rolRepository = rolRepository;
        this.superUserTokenService = superUserTokenService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        sembrarRol("ADMIN", PERMISOS_ADMIN);
        sembrarRol("USER", PERMISOS_USER);
        avisarSiFaltaSuperUser();
    }

    private void avisarSiFaltaSuperUser() {
        if (rolRepository.findByNombre("SUPERUSER").isPresent()) {
            return;
        }
        String token = superUserTokenService.generarToken();
        log.info("""

                ======================================================
                 SUPERUSER NO REGISTRADO
                 Regístrate con (solo desde localhost, reemplaza <TU_CONTRASEÑA>):
                 http://localhost:8080/superuser/registro?token={}&password=<TU_CONTRASEÑA>
                 (token válido 15 min, un solo uso; contraseña de 8 a 100 caracteres)
                ======================================================
                """, token);
    }

    private void sembrarRol(String nombre, Set<Permiso> permisos) {
        if (rolRepository.findByNombre(nombre).isPresent()) {
            log.debug("Rol '{}' ya existe, no se siembra", nombre);
            return;
        }
        Rol rol = new Rol();
        rol.setNombre(nombre);
        rol.setTipoPermiso(codigos(permisos));
        rolRepository.save(rol);
        log.info("Rol '{}' sembrado con {} permisos", nombre, permisos.size());
    }

    private String codigos(Set<Permiso> permisos) {
        return permisos.stream()
                .map(Permiso::name)
                .sorted()
                .collect(Collectors.joining(","));
    }
}