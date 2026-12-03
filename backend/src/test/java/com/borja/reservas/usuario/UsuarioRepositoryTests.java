package com.borja.reservas.usuario;


import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UsuarioRepositoryTests {

    @Autowired
    private UsuarioRepository repositorio;

    @Test
    void guardaUnUsuarioYLoBuscaPorEmail(){
        Usuario usuario = new Usuario(
                "Usuario de prueba",
                "prueba@example.com",
                "hash_ficticio_para_pruebas"
        );

        repositorio.saveAndFlush(usuario);

        Optional<Usuario> resultado = repositorio.findByEmail("prueba@example.com");

        assertTrue(resultado.isPresent());

        Usuario encontrado = resultado.get();

        assertNotNull(encontrado.getId());
        assertEquals(usuario.getId(), encontrado.getId());
        assertEquals("Usuario de prueba", encontrado.getNombre());
        assertEquals("prueba@example.com", encontrado.getEmail());
        assertTrue(encontrado.isActivo());
    }

    @Test
    void devuelveVacioCuandoElEmailNoExiste(){
        Optional<Usuario> resultado = repositorio.findByEmail("inexistente@example.com");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void compruebaSiUnEmailEstaRegistrado(){
        Usuario usuario = new Usuario(
                "Otro usuario",
                "registrado@example.com",
                "hash-ficticio-para-pruebas"
        );

        repositorio.saveAndFlush(usuario);

        assertTrue(repositorio.existsByEmail("registrado@example.com"));

        assertFalse(repositorio.existsByEmail("sinregistrar@example.com"));
    }

}
