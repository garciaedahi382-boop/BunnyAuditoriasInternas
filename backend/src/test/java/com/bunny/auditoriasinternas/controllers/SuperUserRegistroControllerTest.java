package com.bunny.auditoriasinternas.controllers;

import com.bunny.auditoriasinternas.models.Permiso;
import com.bunny.auditoriasinternas.models.Rol;
import com.bunny.auditoriasinternas.models.Usuario;
import com.bunny.auditoriasinternas.repositories.RolRepository;
import com.bunny.auditoriasinternas.repositories.UsuarioRepository;
import com.bunny.auditoriasinternas.services.SuperUserTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SuperUserRegistroControllerTest {

    private static final String URL = "/superuser/registro";

    @Mock
    private RolRepository rolRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private SuperUserTokenService tokenService;
    private MockMvc mockMvc;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        tokenService = new SuperUserTokenService();
        mockMvc = MockMvcBuilders.standaloneSetup(new SuperUserRegistroController(
                rolRepository, usuarioRepository, tokenService)).build();
    }

    @Test
    void deberiaRechazarPeticionesQueNoVenganDeLocalhost() throws Exception {
        mockMvc.perform(get(URL)
                        .param("token", "cualquiera")
                        .param("password", "Secreta123")
                        .with(req -> {
                            ((org.springframework.mock.web.MockHttpServletRequest) req).setRemoteAddr("10.0.0.1");
                            return req;
                        }))
                .andExpect(status().isForbidden());

        verify(rolRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarSiSuperUserYaExiste() throws Exception {
        when(rolRepository.findByNombre("SUPERUSER")).thenReturn(Optional.of(new Rol()));

        mockMvc.perform(local().param("token", "cualquiera").param("password", "Secreta123"))
                .andExpect(status().isConflict());

        verify(rolRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarTokenInvalido() throws Exception {
        when(rolRepository.findByNombre("SUPERUSER")).thenReturn(Optional.empty());
        when(usuarioRepository.existsByUsuario("admin")).thenReturn(false);

        mockMvc.perform(local().param("token", "invalido").param("password", "Secreta123"))
                .andExpect(status().isUnauthorized());

        verify(rolRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarSinToken() throws Exception {
        mockMvc.perform(local())
                .andExpect(status().isBadRequest());

        verify(rolRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarUsuarioMuyCorto() throws Exception {
        mockMvc.perform(local().param("token", "cualquiera").param("usuario", "ab").param("password", "Secreta123"))
                .andExpect(status().isBadRequest());

        verify(rolRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarSinPassword() throws Exception {
        mockMvc.perform(local().param("token", "cualquiera").param("usuario", "admin"))
                .andExpect(status().isBadRequest());

        verify(rolRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarPasswordCorta() throws Exception {
        mockMvc.perform(local().param("token", "cualquiera").param("usuario", "admin").param("password", "corta"))
                .andExpect(status().isBadRequest());

        verify(rolRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarUsuarioDuplicado() throws Exception {
        String token = tokenService.generarToken();
        when(rolRepository.findByNombre("SUPERUSER")).thenReturn(Optional.empty());
        when(usuarioRepository.existsByUsuario("admin")).thenReturn(true);

        mockMvc.perform(local().param("token", token).param("password", "Secreta123"))
                .andExpect(status().isConflict());

        verify(rolRepository, never()).save(any());
    }

    @Test
    void deberiaCrearRolYSuperUserConTokenValido() throws Exception {
        String token = tokenService.generarToken();
        when(rolRepository.findByNombre("SUPERUSER")).thenReturn(Optional.empty());
        when(usuarioRepository.existsByUsuario("admin")).thenReturn(false);

        mockMvc.perform(local().param("token", token).param("password", "Secreta123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario").value("admin"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        ArgumentCaptor<Rol> rolCaptor = ArgumentCaptor.forClass(Rol.class);
        verify(rolRepository).save(rolCaptor.capture());
        Rol rolGuardado = rolCaptor.getValue();
        assertEquals("SUPERUSER", rolGuardado.getNombre());
        assertEquals(Permiso.values().length, rolGuardado.getTipoPermiso().split(",").length);

        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuarioCaptor.capture());
        Usuario usuarioGuardado = usuarioCaptor.getValue();
        assertEquals("admin", usuarioGuardado.getUsuario());
        assertTrue(usuarioGuardado.getPassword().startsWith("$2"));
        assertTrue(passwordEncoder.matches("Secreta123", usuarioGuardado.getPassword()));
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder local() {
        return get(URL).with(req -> {
            ((MockHttpServletRequest) req).setRemoteAddr("127.0.0.1");
            return req;
        });
    }
}