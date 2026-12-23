package com.meetroll.escritorio.o0dto;

/**
 * Tipo de evento: manga y cómic, juegos de mesa, rol...
 */
public record TipoEventoDTO(Integer id, String nombre) {

    // Los ComboBox muestran el toString de cada elemento.
    @Override
    public String toString() {
        return nombre;
    }
}
