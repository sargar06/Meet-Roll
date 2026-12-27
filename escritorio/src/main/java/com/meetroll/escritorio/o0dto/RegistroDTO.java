package com.meetroll.escritorio.o0dto;

/**
 * Datos que se envían para crear una cuenta (CU-01).
 */
public record RegistroDTO(
        String nombre,
        String email,
        String password,
        boolean organizador) {
}
