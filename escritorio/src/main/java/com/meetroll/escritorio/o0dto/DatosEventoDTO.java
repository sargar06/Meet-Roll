package com.meetroll.escritorio.o0dto;

import java.time.LocalDateTime;

/**
 * Datos que se envían para crear (CU-05) o editar (CU-06) un evento.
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
