package com.borja.reservas.reserva;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByUsuarioIdAndClaseProgramadaId(
            long usuarioId,
            long claseProgramadaId
    );

    long countByClaseProgramadaIdAndEstado(
            long claseProgramadaId,
            EstadoReserva estado
    );
}
