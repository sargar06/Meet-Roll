package com.meetroll.escritorio.o1controller.utilidades;

import com.meetroll.escritorio.o0dto.EventoDTO;
import java.util.function.Consumer;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.VBox;

/**
 * Celda de las listas de eventos: una tarjeta con el tipo, el título, la fecha y el lugar.
 */
public class TarjetaEvento extends ListCell<EventoDTO> {

    private final Label tipo = new Label();
    private final Label titulo = new Label();
    private final Label fecha = new Label();
    private final Label lugar = new Label();
    private final VBox tarjeta = new VBox(4, tipo, titulo, fecha, lugar);

    /**
     * @param alPulsar qué hacer cuando se pulsa la tarjeta. Recibe su evento.
     */
    public TarjetaEvento(Consumer<EventoDTO> alPulsar) {
        tipo.getStyleClass().add("etiqueta-tipo");
        titulo.getStyleClass().add("titulo-tarjeta");
        titulo.setWrapText(true);
        fecha.getStyleClass().add("dato-tarjeta");
        lugar.getStyleClass().add("dato-tarjeta");
        tarjeta.getStyleClass().add("tarjeta");

        // Con un ancho preferido de 0, la tarjeta ocupa el de la lista. Si no, un título largo la
        // ensancharía y aparecería una barra de desplazamiento horizontal.
        setPrefWidth(0);

        tarjeta.setOnMouseClicked(e -> alPulsar.accept(getItem()));
    }

    // JavaFX reutiliza las celdas: al desplazar la lista, llama a este método con otro evento.
    @Override
    protected void updateItem(EventoDTO evento, boolean vacia) {
        super.updateItem(evento, vacia);
        if (vacia || evento == null) {
            setGraphic(null);
            return;
        }

        tipo.setText(evento.tipo().nombre());
        titulo.setText(evento.titulo());
        fecha.setText(Formatos.fechaHora(evento.fechaHora()));
        lugar.setText(evento.lugar().nombre() + ", " + evento.lugar().ciudad());
        setGraphic(tarjeta);
    }
}
