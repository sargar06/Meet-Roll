package com.meetroll.servidor.o2service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del límite de intentos de inicio de sesión (CU-02).
 */
class IntentosServiceTest {

    private final IntentosService intentos = new IntentosService();

    @Test
    void elSextoIntentoSeguidoSeRechaza() {
        gastarLosCinco("ana@correo.es");

        assertFalse(intentos.permitir("ana@correo.es"));
    }

    @Test
    void escribirElCorreoDeOtraFormaNoDaMasIntentos() {
        gastarLosCinco("ana@correo.es");

        assertFalse(intentos.permitir("Ana@Correo.es"));
        assertFalse(intentos.permitir("ana@correo.es" + " ".repeat(200)));
    }

    @Test
    void unCorreoDemasiadoLargoNoSeAnota() {
        String largo = "a".repeat(151);

        for (int i = 0; i < 20; i++) {
            assertTrue(intentos.permitir(largo));
        }
    }

    @Test
    void cadaCorreoTieneSusIntentos() {
        gastarLosCinco("ana@correo.es");

        assertTrue(intentos.permitir("luis@correo.es"));
    }

    @Test
    void alEntrarBienSeEmpiezaDeCero() {
        gastarLosCinco("ana@correo.es");
        intentos.olvidar("ana@correo.es");

        gastarLosCinco("ana@correo.es");
    }

    @Test
    void cuandoPasaElPlazoSePuedeVolverAProbar() {
        // Con un plazo negativo, cada intento encuentra vencido el anterior.
        IntentosService sinEspera = new IntentosService(Duration.ofSeconds(-1));

        for (int i = 0; i < 20; i++) {
            assertTrue(sinEspera.permitir("ana@correo.es"));
        }
    }

    private void gastarLosCinco(String email) {
        for (int i = 0; i < 5; i++) {
            assertTrue(intentos.permitir(email));
        }
    }
}
