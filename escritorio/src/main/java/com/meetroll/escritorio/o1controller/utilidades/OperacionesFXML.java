package com.meetroll.escritorio.o1controller.utilidades;

import com.meetroll.escritorio.App;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

/**
 * Carga de pantallas FXML.
 */
public final class OperacionesFXML {

    private OperacionesFXML() {
    }

    /**
     * Carga una vista y pasa su controlador a configurarControlador, para darle los datos que
     * necesita. Es el loadView del ejemplo de clase, pero devuelve la vista en vez de colocarla.
     *
     * @param nombreFXML nombre del archivo, sin la extensión
     */
    public static <T> Parent cargarVista(String nombreFXML, Consumer<T> configurarControlador) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource(nombreFXML + ".fxml"));
            Parent vista = cargador.load();
            T controlador = cargador.getController();
            configurarControlador.accept(controlador);
            return vista;
        } catch (IOException e) {
            // El archivo no existe o está mal escrito: es un error del programa, no del usuario.
            throw new UncheckedIOException("No se pudo cargar la vista " + nombreFXML, e);
        }
    }
}
