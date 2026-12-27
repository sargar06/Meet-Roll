package com.meetroll.escritorio.o2viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.meetroll.escritorio.o0dto.FiltroEventosDTO;
import com.meetroll.escritorio.o0dto.TipoEventoDTO;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los filtros del mapa (CU-03): lo que se elige en pantalla tiene que llegar bien al servidor.
 */
class MapaViewModelTest {

    private final MapaViewModel mapa = new MapaViewModel(null);
    private final LocalDate hoy = LocalDate.now();

    @Test
    void alAbrirSoloSeFiltraPorDistancia() {
        mapa.setCentro(38.9861, -3.9273);

        assertEquals(new FiltroEventosDTO(null, null, null, null, 38.9861, -3.9273, 20), mapa.crearFiltro());
    }

    @Test
    void enviaElTipoElegido() {
        mapa.tipoProperty().set(new TipoEventoDTO(3, "Juegos de mesa"));

        assertEquals(3, mapa.crearFiltro().tipoId());
    }

    @Test
    void quitaLosEspaciosDelTexto() {
        mapa.textoProperty().set("  catan ");
        assertEquals("catan", mapa.crearFiltro().texto());

        mapa.textoProperty().set("   ");
        assertNull(mapa.crearFiltro().texto());
    }

    @Test
    void sinLimiteNoSeEnviaLaUbicacion() {
        mapa.setCentro(38.9861, -3.9273);
        mapa.distanciaProperty().set(MapaViewModel.SIN_LIMITE);

        FiltroEventosDTO filtro = mapa.crearFiltro();
        assertNull(filtro.radioKm());
        assertNull(filtro.latitud());
        assertNull(filtro.longitud());
    }

    @Test
    void calculaLasFechasDeCadaOpcion() {
        comprobarFechas(RangoFechas.CUALQUIERA, null, null);
        comprobarFechas(RangoFechas.HOY, hoy, hoy);
        comprobarFechas(RangoFechas.SIETE_DIAS, null, hoy.plusDays(7));
        comprobarFechas(RangoFechas.TREINTA_DIAS, null, hoy.plusDays(30));
    }

    @Test
    void losCalendariosSoloCuentanConElegirFechas() {
        LocalDate manana = hoy.plusDays(1);
        LocalDate pasado = hoy.plusDays(2);
        mapa.desdeProperty().set(manana);
        mapa.hastaProperty().set(pasado);

        comprobarFechas(RangoFechas.ELEGIR, manana, pasado);
        comprobarFechas(RangoFechas.CUALQUIERA, null, null);
    }

    private void comprobarFechas(RangoFechas rango, LocalDate desde, LocalDate hasta) {
        mapa.rangoProperty().set(rango);

        assertEquals(desde, mapa.crearFiltro().desde());
        assertEquals(hasta, mapa.crearFiltro().hasta());
    }
}
