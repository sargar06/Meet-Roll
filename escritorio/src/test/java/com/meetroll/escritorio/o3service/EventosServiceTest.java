package com.meetroll.escritorio.o3service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.meetroll.escritorio.o0dto.FiltroEventosDTO;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la dirección que se pide al servidor al buscar eventos.
 */
class EventosServiceTest {

    private final EventosService eventos = new EventosService();

    @Test
    void sinFiltrosNoHayParametros() {
        assertEquals("", eventos.parametros(new FiltroEventosDTO(null, null, null, null, null, null, null)));
    }

    @Test
    void escribeLosFiltrosElegidos() {
        FiltroEventosDTO filtro = new FiltroEventosDTO(
                3, "catan", LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 31), 38.9861, -3.9273, 20);

        assertEquals("?tipoId=3&texto=catan&desde=2027-03-01&hasta=2027-03-31"
                + "&latitud=38.9861&longitud=-3.9273&radioKm=20", eventos.parametros(filtro));
    }

    @Test
    void codificaElTextoDeLaBusqueda() {
        FiltroEventosDTO filtro = new FiltroEventosDTO(null, "rol & cómic", null, null, null, null, null);

        assertEquals("?texto=rol+%26+c%C3%B3mic", eventos.parametros(filtro));
    }
}
