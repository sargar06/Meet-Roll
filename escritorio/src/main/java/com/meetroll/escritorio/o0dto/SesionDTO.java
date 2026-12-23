package com.meetroll.escritorio.o0dto;

/**
 * Respuesta del servidor al iniciar sesión. El token se envía después en cada petición para que
 * el servidor sepa quién la hace.
 */
public record SesionDTO(String token, UsuarioDTO usuario) {
}
