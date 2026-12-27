package com.meetroll.escritorio.o2viewmodel;

/**
 * Opciones del filtro de fecha del mapa.
 */
public enum RangoFechas {
    CUALQUIERA("Cualquiera"),
    HOY("Hoy"),
    SIETE_DIAS("Próximos 7 días"),
    TREINTA_DIAS("Próximos 30 días"),
    ELEGIR("Elegir fechas");

    private final String texto;

    RangoFechas(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
