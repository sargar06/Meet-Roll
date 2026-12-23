package com.meetroll.escritorio.o1controller.utilidades;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Textos que se repiten en varias pantallas.
 */
public final class Formatos {

    private static final Locale ESPANOL = Locale.of("es", "ES");

    // Lo que va entre comillas simples se escribe tal cual.
    private static final DateTimeFormatter ESTE_ANIO =
            DateTimeFormatter.ofPattern("EEE'.' d MMMM · HH:mm 'h'", ESPANOL);
    private static final DateTimeFormatter OTRO_ANIO =
            DateTimeFormatter.ofPattern("EEE'.' d MMMM yyyy · HH:mm 'h'", ESPANOL);

    private Formatos() {
    }

    /**
     * Fecha y hora de un evento: «Sáb. 6 marzo · 17:00 h». El año solo aparece si no es el actual.
     */
    public static String fechaHora(LocalDateTime fecha) {
        boolean esteAnio = fecha.getYear() == LocalDate.now().getYear();
        String texto = fecha.format(esteAnio ? ESTE_ANIO : OTRO_ANIO);
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}
