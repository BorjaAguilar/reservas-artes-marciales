package com.borja.reservas.claseprogramada;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ClaseProgramadaRepository extends JpaRepository<ClaseProgramada, Long> {

    List<ClaseProgramada> findByFechaBetween(
            LocalDate desde,
            LocalDate hasta,
            Sort orden
    );
}
