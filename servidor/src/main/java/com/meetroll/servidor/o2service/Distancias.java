package com.meetroll.servidor.o2service;

/**
 * Cálculo de la distancia entre dos puntos del mapa.
 */
public final class Distancias {

    private static final double RADIO_TIERRA_KM = 6371;

    private Distancias() {
    }

    /**
     * Distancia en kilómetros entre dos puntos, con la fórmula de Haversine.
     *
     * No vale el teorema de Pitágoras porque la Tierra es una esfera: un grado de longitud mide
     * 111 km en el ecuador y 0 km en los polos. El resultado es la distancia en línea recta sobre
     * la superficie, no la distancia por carretera.
     */
    public static double enKm(double latitud1, double longitud1, double latitud2, double longitud2) {
        // Las funciones de Math trabajan en radianes, no en grados.
        double lat1 = Math.toRadians(latitud1);
        double lat2 = Math.toRadians(latitud2);
        double diferenciaLat = lat2 - lat1;
        double diferenciaLon = Math.toRadians(longitud2 - longitud1);

        double a = Math.pow(Math.sin(diferenciaLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(diferenciaLon / 2), 2);

        // Math.min: con los decimales, a puede quedar un poco por encima de 1 y asin daría NaN.
        return 2 * RADIO_TIERRA_KM * Math.asin(Math.sqrt(Math.min(1, a)));
    }
}
