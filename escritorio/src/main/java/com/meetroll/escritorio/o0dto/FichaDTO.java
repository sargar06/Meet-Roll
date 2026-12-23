package com.meetroll.escritorio.o0dto;

/**
 * Ficha de un evento: sus datos, cuántos inscritos tiene y si el usuario es uno de ellos.
 */
public record FichaDTO(EventoDTO evento, long inscritos, boolean inscrito) {
}
