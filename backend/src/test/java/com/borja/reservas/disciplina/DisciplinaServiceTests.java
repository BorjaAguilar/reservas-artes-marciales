package com.borja.reservas.disciplina;

import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class DisciplinaServiceTests {

    @Autowired
    private DisciplinaService servicio;

    @Test
    public void devuelveMmaCuandoBuscaElIdCinco(){
        Optional<Disciplina> resultado = servicio.buscarPorId(5L);

        assertTrue(resultado.isPresent());
        assertEquals(5L, resultado.get().getId());
        assertEquals("MMA", resultado.get().getNombre());
    }

    @Test
    public void devuelveVacioCuandoElIdNoExiste(){
        Optional<Disciplina> resultado = servicio.buscarPorId(999L);

        assertTrue(resultado.isEmpty());
    }
}
