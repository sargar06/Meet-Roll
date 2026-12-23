package com.meetroll.servidor.o2service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.meetroll.servidor.o0dto.DatosEventoDTO;
import com.meetroll.servidor.o0dto.LugarDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las comprobaciones que se hacen al crear y editar un evento (CU-05 y CU-06).
 * No necesitan base de datos: comprobarDatos no usa los repositorios, por eso se pasan como null.
 */
class EventoServiceTest {

    private final EventoService eventos = new EventoService(null, null, null, null, null);

    private final LocalDateTime manana = LocalDateTime.now().plusDays(1);
    private final LugarDTO tienda = lugar("38.9861", "-3.9273");

    @Test
    void losDatosCorrectosSeAceptan() {
        assertDoesNotThrow(() -> eventos.comprobarDatos(datos("Torneo de Catan", manana, 16, tienda)));
    }

    @Test
    void elAforoEsOpcional() {
        assertDoesNotThrow(() -> eventos.comprobarDatos(datos("Torneo de Catan", manana, null, tienda)));
    }

    @Test
    void elTituloEsObligatorio() {
        assertEquals("El título es obligatorio y tiene como máximo 150 caracteres",
                motivo(datos("   ", manana, 16, tienda)));
    }

    @Test
    void laFechaNoPuedeSerPasada() {
        LocalDateTime ayer = LocalDateTime.now().minusDays(1);

        assertEquals("La fecha del evento tiene que ser futura",
                motivo(datos("Torneo de Catan", ayer, 16, tienda)));
    }

    @Test
    void elAforoNoPuedeSerCero() {
        assertEquals("El aforo tiene que ser mayor que cero",
                motivo(datos("Torneo de Catan", manana, 0, tienda)));
    }

    @Test
    void laImagenTieneQueSerUnaDireccionDeInternet() {
        assertDoesNotThrow(() -> eventos.comprobarDatos(conImagen("https://ejemplo.es/catan.png")));

        String motivo = "La dirección de la imagen tiene que empezar por http:// o https://";
        assertEquals(motivo, motivo(conImagen("javascript:alert(1)")));
        assertEquals(motivo, motivo(conImagen("file:///C:/foto.png")));
    }

    @Test
    void sinLugarHayQueSeleccionarUnPuntoEnElMapa() {
        assertEquals("Hay que seleccionar un punto en el mapa",
                motivo(datos("Torneo de Catan", manana, 16, null)));
    }

    @Test
    void laLatitudNoPuedePasarDe90() {
        assertEquals("Las coordenadas del lugar no son válidas",
                motivo(datos("Torneo de Catan", manana, 16, lugar("90.5", "-3.9273"))));
    }

    // Datos de un evento. Cada test cambia solo lo que quiere comprobar.
    private DatosEventoDTO datos(String titulo, LocalDateTime fechaHora, Integer aforo, LugarDTO lugar) {
        return new DatosEventoDTO(titulo, "Nivel principiante", null, fechaHora, aforo, 3, lugar);
    }

    private DatosEventoDTO conImagen(String direccion) {
        return new DatosEventoDTO("Torneo de Catan", null, direccion, manana, 16, 3, tienda);
    }

    private LugarDTO lugar(String latitud, String longitud) {
        return new LugarDTO("Rol&Dados", "Calle Mayor 1", "Ciudad Real",
                new BigDecimal(latitud), new BigDecimal(longitud));
    }

    // Comprueba que los datos se rechazan y devuelve el motivo.
    private String motivo(DatosEventoDTO datos) {
        return assertThrows(IllegalArgumentException.class, () -> eventos.comprobarDatos(datos)).getMessage();
    }
}
