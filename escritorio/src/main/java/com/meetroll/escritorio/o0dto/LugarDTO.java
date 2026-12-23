package com.meetroll.escritorio.o0dto;

/**
 * Sitio donde se celebra un evento, con su punto en el mapa.
 */
public record LugarDTO(
        String nombre,
        String direccion,
        String ciudad,
        Double latitud,
        Double longitud) {
}
