package com.meetroll.escritorio.o3service;

import com.meetroll.escritorio.o0dto.SesionDTO;
import com.meetroll.escritorio.o0dto.UsuarioDTO;
import com.meetroll.escritorio.o4repository.ClienteApi;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

/**
 * Sesión del usuario en esta aplicación. Solo hay una (singleton) y la comparten todas las pantallas.
 *
 * El usuario es una propiedad de JavaFX para que el menú cambie solo al iniciar y cerrar sesión.
 * Por eso abrir y cerrar se llaman siempre desde el hilo de la interfaz.
 */
public final class Sesion {

    private static final Sesion INSTANCIA = new Sesion();

    private final ReadOnlyObjectWrapper<UsuarioDTO> usuario = new ReadOnlyObjectWrapper<>();

    private Sesion() {
    }

    public static Sesion getInstancia() {
        return INSTANCIA;
    }

    public void abrir(SesionDTO sesion) {
        ClienteApi.setToken(sesion.token());
        usuario.set(sesion.usuario());
    }

    public void cerrar() {
        ClienteApi.setToken(null);
        usuario.set(null);
    }

    /**
     * Usuario que ha iniciado sesión, o null si no hay ninguno.
     */
    public UsuarioDTO getUsuario() {
        return usuario.get();
    }

    public ReadOnlyObjectProperty<UsuarioDTO> usuarioProperty() {
        return usuario.getReadOnlyProperty();
    }
}
