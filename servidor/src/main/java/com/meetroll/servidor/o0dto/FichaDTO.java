package com.meetroll.servidor.o0dto;

/**
 * Ficha de un evento: sus datos, cuántas personas se han inscrito y si quien la consulta es una
 * de ellas (false si no ha iniciado sesión).
 *
 * Con esto el cliente puede escribir "24 / 30 inscritos" y saber si muestra el botón de unirse.
 */
public record FichaDTO(
        EventoDTO evento,
        long inscritos,
        boolean inscrito) {
}
