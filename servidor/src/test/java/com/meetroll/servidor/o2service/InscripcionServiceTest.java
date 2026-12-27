package com.meetroll.servidor.o2service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.Organizador;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las condiciones para unirse a un evento (CU-08).
 * No necesitan base de datos: comprobarQueSePuedeUnir recibe ya los datos que hay que comprobar.
 */
class InscripcionServiceTest {

    private static final int ORGANIZADOR = 7;
    private static final int ANA = 20;

    private final InscripcionService inscripciones = new InscripcionService(null, null, null);
    private final LocalDateTime manana = LocalDateTime.now().plusDays(1);

    @Test
    void conPlazasLibresSePuedeUnir() {
        assertDoesNotThrow(() -> inscripciones.comprobarQueSePuedeUnir(evento(manana, 10), ANA, false, 9));
    }

    @Test
    void conElAforoCompletoNoSePuede() {
        assertEquals("El aforo está completo", motivo(evento(manana, 10), ANA, false, 10));
    }

    @Test
    void sinAforoNoHayLimiteDePlazas() {
        assertDoesNotThrow(() -> inscripciones.comprobarQueSePuedeUnir(evento(manana, null), ANA, false, 5000));
    }

    @Test
    void noSePuedeUnirDosVeces() {
        assertEquals("Ya estás inscrito en este evento", motivo(evento(manana, 10), ANA, true, 1));
    }

    @Test
    void aUnEventoQueHaEmpezadoNoSePuede() {
        LocalDateTime haceUnaHora = LocalDateTime.now().minusHours(1);

        assertEquals("El evento ya ha empezado", motivo(evento(haceUnaHora, 10), ANA, false, 0));
    }

    @Test
    void elOrganizadorNoSeUneASuPropioEvento() {
        assertEquals("No puedes unirte a un evento que organizas tú",
                motivo(evento(manana, 10), ORGANIZADOR, false, 0));
    }

    private Evento evento(LocalDateTime fechaHora, Integer aforo) {
        Organizador tienda = new Organizador("Rol&Dados", "tienda@correo.es", "hash");
        tienda.setId(ORGANIZADOR);

        Evento evento = new Evento();
        evento.setOrganizador(tienda);
        evento.setFechaHora(fechaHora);
        evento.setAforo(aforo);
        return evento;
    }

    // Comprueba que no se puede unir y devuelve el motivo.
    private String motivo(Evento evento, int idUsuario, boolean yaInscrito, long inscritos) {
        return assertThrows(IllegalStateException.class,
                () -> inscripciones.comprobarQueSePuedeUnir(evento, idUsuario, yaInscrito, inscritos)).getMessage();
    }
}
