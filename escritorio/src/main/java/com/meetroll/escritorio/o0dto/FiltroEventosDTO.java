package com.meetroll.escritorio.o0dto;

import java.time.LocalDate;

/**
 * Filtros del mapa (CU-03). Los que valen null no se aplican.
 * El radio se mide desde el punto (latitud, longitud).
 */
public record FiltroEventosDTO(
        Integer tipoId,
        String texto,
        LocalDate desde,
        LocalDate hasta,
        Double latitud,
        Double longitud,
        Integer radioKm) {
}
