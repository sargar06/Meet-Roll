package com.meetroll.escritorio.o4repository;

import com.meetroll.escritorio.App;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Lee aplicacion.properties, que está en la carpeta resources.
 */
public final class Configuracion {

    private static final Properties PROPIEDADES = leer();

    private Configuracion() {
    }

    private static Properties leer() {
        Properties propiedades = new Properties();
        try (InputStream archivo = App.class.getResourceAsStream("aplicacion.properties")) {
            propiedades.load(archivo);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer aplicacion.properties", e);
        }
        return propiedades;
    }

    /**
     * Dirección del servidor. También se puede indicar al arrancar el programa, sin tocar el
     * archivo: java -Dservidor.url=http://192.168.1.20:8080 ...
     */
    public static String urlServidor() {
        return System.getProperty("servidor.url", PROPIEDADES.getProperty("servidor.url"));
    }

    public static double latitudInicial() {
        return Double.parseDouble(PROPIEDADES.getProperty("mapa.latitud"));
    }

    public static double longitudInicial() {
        return Double.parseDouble(PROPIEDADES.getProperty("mapa.longitud"));
    }
}
