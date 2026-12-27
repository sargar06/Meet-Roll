package com.meetroll.servidor.o2service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.meetroll.servidor.o0dto.PerfilDTO;
import com.meetroll.servidor.o0dto.RegistroDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Pruebas de las comprobaciones del registro (CU-01) y del perfil (CU-04).
 * No necesitan base de datos: los datos se rechazan antes de usar el repositorio, que es null.
 */
class UsuarioServiceTest {

    private final UsuarioService usuarios = new UsuarioService(null);

    @Test
    void elNombreEsObligatorio() {
        assertEquals("El nombre es obligatorio y tiene como máximo 100 caracteres",
                motivo(() -> usuarios.registrar(new RegistroDTO("  ", "ana@correo.es", "12345678", false))));
    }

    @Test
    void elCorreoTieneQueLlevarArroba() {
        assertEquals("El correo no es válido",
                motivo(() -> usuarios.registrar(new RegistroDTO("Ana", "ana.correo.es", "12345678", false))));
    }

    @Test
    void laContrasenaTieneEntre8Y72Caracteres() {
        String motivo = "La contraseña debe tener entre 8 y 72 caracteres";

        assertEquals(motivo, motivo(() -> usuarios.registrar(conContrasena("1234567"))));
        assertEquals(motivo, motivo(() -> usuarios.registrar(conContrasena("a".repeat(73)))));
        assertEquals(motivo, motivo(() -> usuarios.registrar(conContrasena("ñ".repeat(37))))); // 74 bytes
    }

    @Test
    void lasDireccionesDelPerfilTienenQueSerDeInternet() {
        assertEquals("La dirección de la foto tiene que empezar por http:// o https://",
                motivo(() -> usuarios.actualizarPerfil(1, new PerfilDTO("Ana", "file:///C:/foto.png", null, null, null))));
        assertEquals("La dirección de la web tiene que empezar por http:// o https://",
                motivo(() -> usuarios.actualizarPerfil(1, new PerfilDTO("Ana", null, null, null, "javascript:alert(1)"))));
    }

    private RegistroDTO conContrasena(String contrasena) {
        return new RegistroDTO("Ana", "ana@correo.es", contrasena, false);
    }

    // Comprueba que los datos se rechazan y devuelve el motivo.
    private String motivo(Executable operacion) {
        return assertThrows(IllegalArgumentException.class, operacion).getMessage();
    }
}
