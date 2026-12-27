package com.meetroll.servidor.o0dto;

import com.meetroll.servidor.o3repository.entidades.TipoEvento;

/**
 * Tipo de evento. Los clientes lo usan en el formulario de crear evento y en los filtros del mapa.
 *
 * Ejemplo de JSON: { "id": 3, "nombre": "Juegos de mesa" }
 */
public record TipoEventoDTO(Integer id, String nombre) {

    public TipoEventoDTO(TipoEvento t) {
        this(t.getId(), t.getNombre());
    }
}
