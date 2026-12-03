package com.borja.reservas.claseprogramada;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class ClaseProgramadaServiceTests {

    @Autowired
    private ClaseProgramadaService servicio;

    @Test
    void incluyeLasClasesCuandoAmbasFechasCoincidenConSuDia(){
        List<ClaseProgramada> resultado = servicio.listarClasesEntre(
                LocalDate.of(2026, 11, 23),
                LocalDate.of(2026, 11, 23)
        );

        assertEquals(3, resultado.size());
    }

    @Test
    void devuelveListaVaciaCuandoNoHayClasesEnElIntervalo(){
        List<ClaseProgramada> resultado = servicio.listarClasesEntre(
                LocalDate.of(2026, 11, 24),
                LocalDate.of(2026,11,30)
        );

        assertTrue(resultado.isEmpty());
    }

    @Test
    void rechazaUnIntervaloConLaFechaInicialPostereiorALaFinal(){
        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.listarClasesEntre(
                        LocalDate.of(2026, 11, 24),
                        LocalDate.of(2026, 11, 23)
                )
        );
    }
}
