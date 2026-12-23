package com.meetroll.servidor.o0dto;

import java.time.LocalDateTime;

/**
 * Datos que envía el organizador para crear (CU-05) o editar (CU-06) un evento.
 *
 * No incluye quién es el organizador: el servidor lo saca del token de la sesión.
 * descripcion, imagenUrl y aforo pueden ser null (sin aforo, el evento no tiene límite de plazas).
 *
 * Ejemplo de JSON:
 * { "titulo": "Torneo de Catan", "descripcion": "Nivel principiante", "imagenUrl": null,
 *   "fechaHora": "2027-03-06T17:00:00", "aforo": 16, "tipoId": 3,
 *   "lugar": { "nombre": "Rol&Dados", "direccion": "Calle Mayor 1", "ciudad": "Ciudad Real",
 *              "latitud": 38.9861, "longitud": -3.9273 } }
 */
public record DatosEventoDTO(
        String titulo,
        String descripcion,
        String imagenUrl,
        LocalDateTime fechaHora,
        Integer aforo,
        Integer tipoId,
        LugarDTO lugar) {
}
