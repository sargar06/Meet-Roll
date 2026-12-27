package com.meetroll.escritorio.o0dto;

/**
 * Respuesta del servidor cuando algo falla. Ejemplo: { "error": "El aforo está completo" }
 */
public record ErrorDTO(String error) {
}
