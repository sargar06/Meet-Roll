package com.meetroll.servidor.o0dto;

import com.meetroll.servidor.o3repository.entidades.Lugar;
import java.math.BigDecimal;

/**
 * Sitio donde se celebra un evento. Se usa en los dos sentidos: el cliente lo envía al crear o
 * editar un evento y el servidor lo devuelve en la ficha.
 *
 * Ejemplo de JSON:
 * { "nombre": "Rol&Dados", "direccion": "Calle Mayor 1", "ciudad": "Ciudad Real",
 *   "latitud": 38.9861, "longitud": -3.9273 }
 */
public record LugarDTO(
        String nombre,
        String direccion,
        String ciudad,
        BigDecimal latitud,
        BigDecimal longitud) {

    public LugarDTO(Lugar l) {
        this(l.getNombre(), l.getDireccion(), l.getCiudad(), l.getLatitud(), l.getLongitud());
    }
}
