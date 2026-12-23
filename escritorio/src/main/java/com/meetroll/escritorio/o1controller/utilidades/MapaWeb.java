package com.meetroll.escritorio.o1controller.utilidades;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.meetroll.escritorio.App;
import com.meetroll.escritorio.o0dto.EventoDTO;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

/**
 * Mapa de Leaflet dentro de un WebView.
 *
 * JavaFX no tiene ningún componente de mapas, pero sí un navegador (WebView) que puede abrir una
 * página con uno: resources/com/meetroll/escritorio/mapa/mapa.html. Java y la página se comunican
 * en los dos sentidos:
 *  - De Java a JavaScript: ventana.call("mostrarRadio", 20) ejecuta mostrarRadio(20) en mapa.js.
 *  - De JavaScript a Java: mapa.js llama a los métodos del objeto "puente" (clase Puente).
 */
public class MapaWeb {

    // OpenStreetMap pide que los programas que usan sus imágenes se identifiquen.
    private static final String AGENTE = "AplicacionEscritorio/1.0 (JavaFX)";

    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule());

    // Tiene que ser un atributo. Si solo lo conociera la página, Java lo borraría de la memoria
    // (recolector de basura) y el mapa dejaría de avisar al cabo de un rato.
    private final Puente puente = new Puente();

    // Objeto window de la página, o null mientras se carga.
    private JSObject ventana;

    // Qué hacer cuando la página avisa de algo. Por defecto, nada.
    private BiConsumer<Double, Double> alMover = (latitud, longitud) -> { };
    private BiConsumer<Double, Double> alPulsar = (latitud, longitud) -> { };
    private IntConsumer alPulsarMarcador = idEvento -> { };

    /**
     * Abre el mapa.
     *
     * @param vista     WebView donde se muestra
     * @param zoom      de 0 (el mundo entero) a 19 (una calle)
     * @param alCargar  se ejecuta cuando la página está lista; hasta entonces no se puede usar el mapa
     */
    public MapaWeb(WebView vista, double latitud, double longitud, int zoom, Runnable alCargar) {
        vista.setContextMenuEnabled(false); // el menú del botón derecho permite recargar la página
        WebEngine motor = vista.getEngine();
        motor.setUserAgent(AGENTE);

        // La página se carga en segundo plano. SUCCEEDED: ya ha terminado.
        // ventana == null: solo se conecta con Java la primera página, que es la del programa. Si
        // el navegador abriera otra, no tendría acceso al puente.
        motor.getLoadWorker().stateProperty().addListener((observable, antes, estado) -> {
            if (estado == Worker.State.SUCCEEDED && ventana == null) {
                ventana = (JSObject) motor.executeScript("window");
                ventana.setMember("puente", puente);
                ventana.call("iniciar", latitud, longitud, zoom);
                alCargar.run();
            }
        });
        motor.load(App.class.getResource("mapa/mapa.html").toExternalForm());
    }

    /**
     * Indica qué hacer cuando el usuario mueve el mapa. Recibe las coordenadas del centro.
     */
    public void setAlMover(BiConsumer<Double, Double> alMover) {
        this.alMover = alMover;
    }

    /**
     * Indica qué hacer cuando el usuario pulsa en el mapa. Recibe las coordenadas del punto.
     */
    public void setAlPulsar(BiConsumer<Double, Double> alPulsar) {
        this.alPulsar = alPulsar;
    }

    /**
     * Indica qué hacer cuando el usuario pulsa un marcador. Recibe el id de uno de sus eventos.
     */
    public void setAlPulsarMarcador(IntConsumer alPulsarMarcador) {
        this.alPulsarMarcador = alPulsarMarcador;
    }

    /**
     * Pone un marcador por cada lugar con eventos y quita los anteriores.
     */
    public void mostrarEventos(List<EventoDTO> eventos) {
        try {
            ventana.call("mostrarEventos", JSON.writeValueAsString(eventos));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudieron pasar los eventos al mapa", e);
        }
    }

    /**
     * Pone un solo marcador en el punto indicado.
     */
    public void mostrarPunto(double latitud, double longitud) {
        ventana.call("mostrarPunto", latitud, longitud);
    }

    /**
     * Dibuja un círculo alrededor del centro del mapa. Con 0 kilómetros, lo quita.
     */
    public void mostrarRadio(int km) {
        ventana.call("mostrarRadio", km);
    }

    /**
     * Métodos que llama la página. La clase y sus métodos tienen que ser public.
     */
    public class Puente {

        public void mapaMovido(double latitud, double longitud) {
            // runLater: primero termina el código de la página y después se ejecuta el de Java.
            Platform.runLater(() -> alMover.accept(latitud, longitud));
        }

        public void mapaPulsado(double latitud, double longitud) {
            Platform.runLater(() -> alPulsar.accept(latitud, longitud));
        }

        public void marcadorPulsado(int idEvento) {
            Platform.runLater(() -> alPulsarMarcador.accept(idEvento));
        }
    }
}
