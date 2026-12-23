package com.meetroll.escritorio.o0dto;

import java.time.LocalDateTime;

/**
 * Datos de un evento, tal como los envía el servidor.
 * descripcion, imagenUrl y aforo pueden ser null.
 */
public record EventoDTO(
        Integer id,
        String titulo,
        String descripcion,
        String imagenUrl,
        LocalDateTime fechaHora,
        Integer aforo,
        TipoEventoDTO tipo,
        LugarDTO lugar,
        Integer organizadorId,
        String organizadorNombre) {
}
