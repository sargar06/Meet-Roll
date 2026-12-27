package com.meetroll.escritorio;

/**
 * Punto de entrada del programa.
 *
 * No hereda de Application a propósito: si la clase que se ejecuta hereda de ella, Java exige que
 * JavaFX esté instalado como módulo. Al pasar por aquí, basta con las librerías que descarga Maven.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
