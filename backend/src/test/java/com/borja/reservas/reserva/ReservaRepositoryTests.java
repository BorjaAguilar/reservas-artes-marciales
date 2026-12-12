package com.borja.reservas.reserva;

import com.borja.reservas.usuario.Usuario;
import com.borja.reservas.usuario.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ReservaRepositoryTests {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void guardaUnaReservaYLaBuscaPorUsuarioYSesion(){
        Usuario usuario = crearUsuarioDePrueba();
        Instant creadaEn = Instant.parse("2026-11-20T10:00:00Z");

        Reserva reserva = reservaRepository.saveAndFlush(
                new Reserva(usuario.getId(), 101L, creadaEn)
        );

        Long reservaId = reserva.getId();

        entityManager.clear();

        Reserva recuperada = reservaRepository
                .findByUsuarioIdAndClaseProgramadaId(
                        usuario.getId(),
                        101L
                )
                .orElseThrow();

        assertNotNull(reservaId);
        assertEquals(reservaId, recuperada.getId());
        assertEquals(usuario.getId().longValue(), recuperada.getUsuarioId());
        assertEquals(101L, recuperada.getClaseProgramadaId());
        assertEquals(EstadoReserva.ACTIVA, recuperada.getEstado());
        assertEquals(creadaEn, recuperada.getCreadaEn());
    }

    @Test
    void rechazaDosReservasDelMismoUsuarioParaLaMismaSesion() {
        Usuario usuario = crearUsuarioDePrueba();
        Instant creadaEn = Instant.parse("2026-11-20T10:00:00Z");

        reservaRepository.saveAndFlush(
                new Reserva(usuario.getId(), 101L, creadaEn)
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> reservaRepository.saveAndFlush(
                        new Reserva(usuario.getId(), 101L, creadaEn)
                )
        );
    }

    @Test
    void cuentaLasReservasActivasDeLaSesionIndicada(){
        Usuario usuario = crearUsuarioDePrueba();
        Instant creadaEn = Instant.parse("2026-11-20T10:00:00Z");

        reservaRepository.saveAndFlush(
                new Reserva(usuario.getId(), 101L, creadaEn)
        );

        assertEquals(
                1L,
                reservaRepository.countByClaseProgramadaIdAndEstado(
                        101L,
                        EstadoReserva.ACTIVA
                )
        );

        assertEquals(
                0L,
                reservaRepository.countByClaseProgramadaIdAndEstado(
                        101L,
                        EstadoReserva.CANCELADA
                )
        );
    }

    private Usuario crearUsuarioDePrueba(){
        return usuarioRepository.saveAndFlush(
                new Usuario(
                        "Usuario de reservas",
                        "reservas.test@example.com",
                        "hash-ficticio-para-pruebas"
                )
        );
    }

}
