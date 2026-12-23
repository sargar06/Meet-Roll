package com.meetroll.escritorio.o1controller.utilidades;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/**
 * Ventanas de aviso.
 */
public final class Dialogos {

    private Dialogos() {
    }

    public static void error(Window ventana, String cabecera, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.initOwner(ventana);
        alerta.setTitle("Error");
        alerta.setHeaderText(cabecera);
        alerta.showAndWait();
    }

    /**
     * Pregunta antes de hacer algo que no se puede deshacer.
     *
     * @param textoAceptar texto del botón que lo confirma, por ejemplo «Eliminar»
     * @return true si el usuario ha aceptado, o false si ha cancelado o ha cerrado la ventana
     */
    public static boolean confirmar(Window ventana, String pregunta, String detalle, String textoAceptar) {
        ButtonType aceptar = new ButtonType(textoAceptar, ButtonData.OK_DONE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, detalle, aceptar, ButtonType.CANCEL);
        alerta.initOwner(ventana);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(pregunta);

        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == aceptar;
    }
}
