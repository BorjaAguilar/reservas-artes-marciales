package com.borja.reservas.usuario;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UsuarioAutenticacionTests {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Test
    void autenticaUnUsuarioActivoConPasswordCorrecta() throws Exception {
        usuarioService.crearUsuario(
                "Usuario de prueba",
                "acceso@example.com",
                "ClaveFicticia123!"
        );

        Authentication resultado = autenticar(
                " ACCESO@EXAMPLE.COM ",
                "ClaveFicticia123!"
        );

        assertTrue(resultado.isAuthenticated());
        assertEquals("acceso@example.com", resultado.getName());

        assertTrue(resultado.getAuthorities().contains(
                new SimpleGrantedAuthority("ROLE_USER")
        ));

        assertFalse(resultado.getAuthorities().contains(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        ));
    }

    @Test
    void rechazaUnaPasswordIncorrecta() {
        usuarioService.crearUsuario(
                "Usuario de prueba",
                "incorrecta@example.com",
                "ClaveFicticia123!"
        );

        assertThrows(
                BadCredentialsException.class,
                () -> autenticar(
                        "incorrecta@example.com",
                        "OtraClaveFicticia123!"
                )
        );
    }

    @Test
    void rechazaUnUsuarioInactivoAunqueLaPasswordSeaCorrecta() {
        Usuario usuario = usuarioService.crearUsuario(
                "Usuario inactivo",
                "inactivo@example.com",
                "ClaveFicticia123!"
        );

        jdbcTemplate.update(
                "UPDATE reservas.usuario SET activo = false WHERE id = ?",
                usuario.getId()
        );

        entityManager.clear();

        assertThrows(
                DisabledException.class,
                () -> autenticar(
                        "inactivo@example.com",
                        "ClaveFicticia123!"
                )
        );
    }

    private Authentication autenticar(
            String identificador,
            String password
    ) throws Exception {
        return authenticationConfiguration
                .getAuthenticationManager()
                .authenticate(
                        UsernamePasswordAuthenticationToken.unauthenticated(
                                identificador,
                                password
                        )
                );
    }

}
