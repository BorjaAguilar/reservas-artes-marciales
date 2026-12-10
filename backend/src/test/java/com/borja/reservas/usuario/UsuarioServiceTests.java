package com.borja.reservas.usuario;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UsuarioServiceTests {

    @Autowired
    private UsuarioService servicio;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void crearUsuarioConDatosNormalizadosYPasswordHasheada(){

        String password = "ClaveFicticia123!";

        Usuario usuario = servicio.crearUsuario(" Usuario de prueba ", " PRUEBA@EXAMPLE.COM ", password);

        assertNotNull(usuario.getId());
        assertEquals("Usuario de prueba", usuario.getNombre());
        assertEquals("prueba@example.com", usuario.getEmail());
        assertTrue(usuario.isActivo());

        String hashGuardado = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM reservas.usuario WHERE id = ?",
                String.class,
                usuario.getId()
        );

        assertNotEquals(password, hashGuardado);
        assertTrue(passwordEncoder.matches(password, hashGuardado));
        assertFalse(passwordEncoder.matches("OtraClaveFicticia123!", hashGuardado));
    }

    @Test
    void rechazaUnCorreoYaRegistradoAunqueCambienMayusculasYEspacios(){

        servicio.crearUsuario("Primer usuario", "duplicado@example.com", "ClaveFicticia123!");

        assertThrows(UsuarioYaExisteException.class, () -> servicio.crearUsuario(
                "Segundo usuario", " DUPLICADO@EXAMPLE.COM ", "OtraClaveFicticia123!"
        ));
    }

    @Test
    void rechazaUnaPasswordConMenosDe8Caracteres(){

        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.crearUsuario(
                        "Usuario de prueba",
                        "pruebacorta@example.com",
                        "AbC123!"
                )
        );
    }

    @Test
    void rechazaUnaPasswordQueSuperaLosSetentaYDosBytes(){
        String password = "á".repeat(37);

        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.crearUsuario(
                        "Usuario de prueba",
                        "pruebalarga@example.com",
                        password
                )
        );
    }
}
