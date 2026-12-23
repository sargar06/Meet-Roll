package com.meetroll.servidor.o2service;

/**
 * Comprueba las direcciones que escriben los usuarios: la imagen de un evento, la foto del perfil y
 * la web de un organizador.
 */
final class Direcciones {

    private Direcciones() {
    }

    /**
     * Solo valen las direcciones de internet. Otras, como "javascript:..." o "file:...", podrían
     * ejecutar código o abrir archivos en el equipo de quien viera el evento.
     */
    static boolean esWeb(String direccion) {
        return direccion.startsWith("https://") || direccion.startsWith("http://");
    }
}
