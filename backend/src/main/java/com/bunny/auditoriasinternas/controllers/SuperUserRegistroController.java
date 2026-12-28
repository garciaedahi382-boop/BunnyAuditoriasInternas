package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.dtos.SuperUserRegistroDto;
import com.bunny.auditoriasinternas.dtos.SuperUserRegistroRequest;
import com.bunny.auditoriasinternas.models.Permiso;
import com.bunny.auditoriasinternas.models.Rol;
import com.bunny.auditoriasinternas.models.Usuario;
import com.bunny.auditoriasinternas.repositories.RolRepository;
import com.bunny.auditoriasinternas.repositories.UsuarioRepository;
import com.bunny.auditoriasinternas.services.SuperUserTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
public class SuperUserRegistroController {

    private static final String ROL_SUPERUSER = "SUPERUSER";
    private static final Set<String> ORIGENES_LOCALES = Set.of("127.0.0.1", "::1", "0:0:0:0:0:0:0:1");

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final SuperUserTokenService tokenService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SuperUserRegistroController(RolRepository rolRepository,
                                       UsuarioRepository usuarioRepository,
                                       SuperUserTokenService tokenService) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
    }

    @GetMapping("/superuser/registro")
    public ResponseEntity<?> registrar(@Valid @ModelAttribute SuperUserRegistroRequest solicitud,
                                       HttpServletRequest request) {
        if (!esLocal(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensaje", "El registro de SUPERUSER solo está permitido desde localhost"));
        }
        if (rolRepository.findByNombre(ROL_SUPERUSER).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", "SUPERUSER ya está registrado"));
        }
        String nombreUsuario = (solicitud.usuario() == null || solicitud.usuario().isBlank())
                ? "admin" : solicitud.usuario().trim();
        if (usuarioRepository.existsByUsuario(nombreUsuario)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", "El usuario '" + nombreUsuario + "' ya existe"));
        }
        if (!tokenService.validarYConsumir(solicitud.token())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Token inválido, expirado o ya utilizado"));
        }

        Rol rol = new Rol();
        rol.setNombre(ROL_SUPERUSER);
        rol.setTipoPermiso(codigos(Set.of(Permiso.values())));
        rolRepository.save(rol);

        usuarioRepository.save(new Usuario(nombreUsuario, passwordEncoder.encode(solicitud.password()), rol));

        return ResponseEntity.ok(new SuperUserRegistroDto(nombreUsuario,
                "SUPERUSER registrado correctamente"));
    }

    private boolean esLocal(HttpServletRequest request) {
        return ORIGENES_LOCALES.contains(request.getRemoteAddr());
    }

    private String codigos(Set<Permiso> permisos) {
        return permisos.stream()
                .map(Permiso::name)
                .sorted()
                .collect(Collectors.joining(","));
    }
}