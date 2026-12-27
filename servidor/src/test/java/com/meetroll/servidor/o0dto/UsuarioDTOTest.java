package com.meetroll.servidor.o0dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meetroll.servidor.o3repository.entidades.Organizador;
import com.meetroll.servidor.o3repository.entidades.Usuario;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la conversión de usuario y organizador a UsuarioDTO.
 * No necesitan base de datos: los objetos se crean con new.
 */
class UsuarioDTOTest {

    @Test
    void unUsuarioNormalNoTieneDatosDeOrganizador() {
        Usuario ana = new Usuario("Ana", "ana@correo.es", "hash");

        UsuarioDTO dto = new UsuarioDTO(ana);

        assertFalse(dto.organizador());
        assertNull(dto.telefono());
        assertNull(dto.web());
    }

    @Test
    void unOrganizadorIncluyeSuTelefonoYSuWeb() {
        Organizador tienda = new Organizador("Rol&Dados", "tienda@correo.es", "hash");
        tienda.setTelefono("926000000");
        tienda.setWeb("https://roldados.example");

        UsuarioDTO dto = new UsuarioDTO(tienda);

        assertTrue(dto.organizador());
        assertEquals("Rol&Dados", dto.nombre());
        assertEquals("926000000", dto.telefono());
        assertEquals("https://roldados.example", dto.web());
    }
}
