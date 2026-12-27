package com.meetroll.escritorio.o4repository;

/**
 * El servidor ha rechazado una petición o no se ha podido hacer.
 * El mensaje se puede enseñar directamente al usuario.
 */
public class ApiException extends Exception {

    private static final int NO_AUTORIZADO = 401;

    private final int codigo;

    /**
     * @param codigo código HTTP de la respuesta (400, 404, 409...), o 0 si no ha habido respuesta
     */
    public ApiException(int codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }

    /**
     * true si el servidor no reconoce la sesión. Pasa, por ejemplo, cuando el servidor se reinicia,
     * porque las sesiones están en su memoria.
     */
    public boolean esSesionCaducada() {
        return codigo == NO_AUTORIZADO;
    }
}
