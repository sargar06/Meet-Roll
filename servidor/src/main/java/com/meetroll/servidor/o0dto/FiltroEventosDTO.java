package com.meetroll.servidor.o0dto;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Filtros del mapa (CU-03). Llegan en la dirección de la petición, detrás de la interrogación:
 * GET /api/eventos?tipoId=3&desde=2027-03-01&hasta=2027-03-31&latitud=38.98&longitud=-3.92&radioKm=20
 *
 * Todos son opcionales: el que no se envía llega como null y no se aplica.
 * El radio se mide desde el punto (latitud, longitud), así que necesita los dos.
 */
public record FiltroEventosDTO(
        Integer tipoId,
        String texto,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        Double latitud,
        Double longitud,
        Double radioKm) {
}
