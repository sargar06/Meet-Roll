package com.meetroll.escritorio.o0dto;

/**
 * Datos de un usuario. El servidor envía más (foto, biografía...), pero esta aplicación todavía no
 * los usa: Jackson ignora los que no están aquí.
 */
public record UsuarioDTO(
        Integer id,
        String nombre,
        String email,
        boolean organizador) {
}
