package com.meetroll.escritorio.o1controller.utilidades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los textos que se enseñan en las tarjetas y en la ficha.
 */
class FormatosTest {

    @Test
    void escribeLaFechaEnEspanol() {
        assertEquals("Sáb. 7 marzo 2020 · 17:00 h", Formatos.fechaHora(LocalDateTime.of(2020, 3, 7, 17, 0)));
    }

    @Test
    void noRepiteElAnioActual() {
        int anioActual = LocalDate.now().getYear();

        assertFalse(Formatos.fechaHora(LocalDateTime.of(anioActual, 3, 7, 17, 0)).contains("" + anioActual));
    }
}
