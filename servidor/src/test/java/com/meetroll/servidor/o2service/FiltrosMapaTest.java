package com.meetroll.servidor.o2service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meetroll.servidor.o0dto.FiltroEventosDTO;
import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.Lugar;
import com.meetroll.servidor.o3repository.entidades.TipoEvento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los filtros del mapa (CU-03) sobre un evento de ejemplo: el «Día del Cómic», de tipo 1,
 * el 6 de marzo de 2027 a las 23:30 en Ciudad Real.
 */
class FiltrosMapaTest {

    private final EventoService eventos = new EventoService(null, null, null, null, null);
    private final Evento diaDelComic = crearEvento();
    private final LocalDate seisDeMarzo = LocalDate.of(2027, 3, 6);

    @Test
    void sinFiltrosApareceElEvento() {
        assertTrue(eventos.cumple(diaDelComic, new FiltroEventosDTO(null, null, null, null, null, null, null)));
    }

    @Test
    void filtraPorTipo() {
        assertTrue(eventos.cumple(diaDelComic, tipo(1)));
        assertFalse(eventos.cumple(diaDelComic, tipo(2)));
    }

    @Test
    void buscaEnElTituloSinTildesNiMayusculas() {
        assertTrue(eventos.cumple(diaDelComic, texto("comic")));
        assertTrue(eventos.cumple(diaDelComic, texto(" DÍA ")));
        assertFalse(eventos.cumple(diaDelComic, texto("magic")));
    }

    @Test
    void lasFechasIncluyenElDiaEntero() {
        assertTrue(eventos.cumple(diaDelComic, fechas(seisDeMarzo, seisDeMarzo)));
        assertFalse(eventos.cumple(diaDelComic, fechas(seisDeMarzo.plusDays(1), null)));
        assertFalse(eventos.cumple(diaDelComic, fechas(null, seisDeMarzo.minusDays(1))));
    }

    @Test
    void filtraPorDistancia() {
        // Miguelturra está a unos 4 km de Ciudad Real, y Madrid a unos 160.
        assertTrue(eventos.cumple(diaDelComic, cercaDe(38.9641, -3.8914, 5)));
        assertFalse(eventos.cumple(diaDelComic, cercaDe(38.9641, -3.8914, 3)));
        assertFalse(eventos.cumple(diaDelComic, cercaDe(40.4168, -3.7038, 20)));
    }

    @Test
    void tieneQueCumplirTodosLosFiltros() {
        FiltroEventosDTO filtro = new FiltroEventosDTO(1, "magic", null, null, null, null, null);

        assertFalse(eventos.cumple(diaDelComic, filtro));
    }

    @Test
    void laFechaFinalNoPuedeSerAnteriorALaInicial() {
        assertEquals("La fecha final no puede ser anterior a la inicial",
                motivo(fechas(seisDeMarzo, seisDeMarzo.minusDays(1))));
    }

    @Test
    void laDistanciaNecesitaUnaUbicacion() {
        assertEquals("Para filtrar por distancia hace falta una ubicación",
                motivo(new FiltroEventosDTO(null, null, null, null, 38.9861, null, 20.0)));
    }

    @Test
    void laDistanciaTieneQueSerMayorQueCero() {
        assertEquals("La distancia tiene que ser mayor que cero", motivo(cercaDe(38.9861, -3.9273, 0)));
    }

    private Evento crearEvento() {
        TipoEvento manga = new TipoEvento();
        manga.setId(1);
        manga.setNombre("Manga y cómic");

        Evento evento = new Evento();
        evento.setTitulo("Día del Cómic");
        evento.setTipo(manga);
        evento.setFechaHora(LocalDateTime.of(2027, 3, 6, 23, 30));
        evento.setLugar(new Lugar("Rol&Dados", "Calle Mayor 1", "Ciudad Real",
                new BigDecimal("38.986100"), new BigDecimal("-3.927300")));
        return evento;
    }

    // Cada método crea un filtro con un solo dato. El resto va a null.
    private FiltroEventosDTO tipo(int tipoId) {
        return new FiltroEventosDTO(tipoId, null, null, null, null, null, null);
    }

    private FiltroEventosDTO texto(String texto) {
        return new FiltroEventosDTO(null, texto, null, null, null, null, null);
    }

    private FiltroEventosDTO fechas(LocalDate desde, LocalDate hasta) {
        return new FiltroEventosDTO(null, null, desde, hasta, null, null, null);
    }

    private FiltroEventosDTO cercaDe(double latitud, double longitud, double radioKm) {
        return new FiltroEventosDTO(null, null, null, null, latitud, longitud, radioKm);
    }

    // Comprueba que el filtro se rechaza y devuelve el motivo.
    private String motivo(FiltroEventosDTO filtro) {
        return assertThrows(IllegalArgumentException.class, () -> eventos.comprobarFiltro(filtro)).getMessage();
    }
}
