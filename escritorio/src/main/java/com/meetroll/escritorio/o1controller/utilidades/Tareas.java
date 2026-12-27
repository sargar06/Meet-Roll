package com.meetroll.escritorio.o1controller.utilidades;

import com.meetroll.escritorio.o4repository.ApiException;
import javafx.concurrent.Task;

/**
 * Ejecución de tareas en segundo plano.
 */
public final class Tareas {

    private Tareas() {
    }

    /**
     * Ejecuta una tarea en otro hilo. Todas las peticiones al servidor se lanzan así: si se
     * hicieran en el hilo de JavaFX, la ventana se quedaría bloqueada hasta recibir la respuesta.
     */
    public static void lanzar(Task<?> tarea) {
        // Una Task no escribe sus errores en la consola. Los del servidor se enseñan en pantalla,
        // pero cualquier otro es un fallo del programa y hay que poder verlo.
        tarea.exceptionProperty().addListener((observable, antes, error) -> {
            if (error != null && !(error instanceof ApiException)) {
                System.getLogger(Tareas.class.getName())
                        .log(System.Logger.Level.WARNING, "Ha fallado una tarea", error);
            }
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true); // no impide que el programa se cierre
        hilo.start();
    }
}
