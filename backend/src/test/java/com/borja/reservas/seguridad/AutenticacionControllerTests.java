package com.borja.reservas.seguridad;

import com.borja.reservas.usuario.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.Matchers.hasItem;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AutenticacionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioService usuarioService;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Test
    void devuelveLaIdentidadDelUsuarioAutenticado() throws Exception {
        usuarioService.crearUsuario(
                "Usuario de prueba",
                "identidad@example.com",
                "ClaveFicticia123!"
        );

        mockMvc.perform(
                        get("/api/auth/me")
                                .with(httpBasic(
                                        "identidad@example.com",
                                        "ClaveFicticia123!"
                                ))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identificador")
                        .value("identidad@example.com"))
                .andExpect(jsonPath("$.permisos")
                        .value(hasItem("ROLE_USER")))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void rechazaUnaPasswordIncorrecta() throws Exception {
        usuarioService.crearUsuario(
                "Usuario de prueba",
                "incorrecta.http@example.com",
                "ClaveFicticia123!"
        );

        mockMvc.perform(
                        get("/api/auth/me")
                                .with(httpBasic(
                                        "incorrecta.http@example.com",
                                        "OtraClaveFicticia123!"
                                ))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rechazaUnaPeticionSinCredenciales() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void conservaElAccesoDelAdministrador() throws Exception {
        mockMvc.perform(
                        get("/api/auth/me")
                                .with(httpBasic(adminUsername, adminPassword))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identificador")
                        .value(adminUsername))
                .andExpect(jsonPath("$.permisos")
                        .value(hasItem("ROLE_ADMIN")));
    }
}
