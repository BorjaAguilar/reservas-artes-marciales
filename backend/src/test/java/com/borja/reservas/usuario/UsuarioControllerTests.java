package com.borja.reservas.usuario;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UsuarioControllerTests {

    private static final String SOLICITUD_VALIDA = """
            {
                "nombre": "Usuario de prueba",
                "email": "alta.http@example.com",
                "password": "ClaveFicticia123!"
            }""";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles ="ADMIN")
    void creaUsuarioComoAdministradorConCsrf() throws Exception {
        mockMvc.perform(
                post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD_VALIDA)
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Usuario de prueba"))
                .andExpect(jsonPath("$.email").value("alta.http@example.com"))
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rechazaElAltaSinTokenCsrf() throws Exception {
        mockMvc.perform(
                post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD_VALIDA)
        )
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void rechazaElAltaSinRolAdministrador() throws Exception {
        mockMvc.perform(
                post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD_VALIDA)
        )
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rechazaUnCorreoConFormatoInvalido() throws Exception {
        String solicitudInvalida = SOLICITUD_VALIDA.replace(
                "alta.http@example.com",
                "correo-invalido"
        );

        mockMvc.perform(
                post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(solicitudInvalida)
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(
                        "Revisa los campos obligatorios, el formato del correo y las longitudes"
                ));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rechazaUnCorreoDuplicado() throws Exception {

        mockMvc.perform(
                        post("/api/usuarios")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(SOLICITUD_VALIDA)
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        post("/api/usuarios")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(SOLICITUD_VALIDA)
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(
                        "Ya existe un usuario con ese correo"
                ));
    }

    @Test
    void rechazaElAltaSinAutenticacion() throws Exception {
        mockMvc.perform(
                post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD_VALIDA)
        )
                .andExpect(status().isUnauthorized());
    }

}
