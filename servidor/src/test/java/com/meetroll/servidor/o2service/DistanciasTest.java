package com.meetroll.servidor.o2service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Pruebas del cálculo de distancias que usa el filtro del mapa (CU-03).
 * El último número de assertEquals es el error que se admite, en kilómetros.
 */
class DistanciasTest {

    @Test
    void deUnPuntoASiMismoHayCeroKilometros() {
        assertEquals(0, Distancias.enKm(38.9861, -3.9273, 38.9861, -3.9273), 0.001);
    }

    @Test
    void deCiudadRealAMadridHayUnos160Kilometros() {
        assertEquals(160, Distancias.enKm(38.9861, -3.9273, 40.4168, -3.7038), 1);
    }

    @Test
    void laDistanciaEsLaMismaEnLosDosSentidos() {
        double ida = Distancias.enKm(38.9861, -3.9273, 40.4168, -3.7038);
        double vuelta = Distancias.enKm(40.4168, -3.7038, 38.9861, -3.9273);

        assertEquals(ida, vuelta, 0.001);
    }

    // Con el teorema de Pitágoras saldría lo mismo en los dos casos.
    @Test
    void unGradoDeLongitudMideMenosLejosDelEcuador() {
        assertEquals(111, Distancias.enKm(0, 0, 0, 1), 1);
        assertEquals(56, Distancias.enKm(60, 0, 60, 1), 1);
    }

    @Test
    void entreDosPuntosOpuestosHayMediaVueltaALaTierra() {
        assertEquals(20015, Distancias.enKm(38.9861, -3.9273, -38.9861, 176.0727), 1);
    }
}
