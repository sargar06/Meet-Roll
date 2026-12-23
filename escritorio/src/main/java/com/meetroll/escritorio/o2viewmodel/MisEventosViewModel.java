package com.meetroll.escritorio.o2viewmodel;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o3service.EventosService;
import com.meetroll.escritorio.o4repository.ApiException;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;

/**
 * Eventos que ha creado el organizador.
 */
public class MisEventosViewModel {

    private final ObservableList<EventoDTO> eventos = FXCollections.observableArrayList();

    // Texto que aparece en la lista cuando no hay eventos.
    private final StringProperty mensaje = new SimpleStringProperty("Cargando…");

    private final EventosService eventosService;

    public MisEventosViewModel(EventosService eventosService) {
        this.eventosService = eventosService;
    }

    public Task<List<EventoDTO>> cargarAsync() {
        return new Task<>() {
            @Override
            protected List<EventoDTO> call() throws ApiException {
                return eventosService.misEventos();
            }

            @Override
            protected void succeeded() {
                mensaje.set("Todavía no has creado ningún evento");
                eventos.setAll(getValue());
            }

            @Override
            protected void failed() {
                mensaje.set(getException().getMessage());
            }
        };
    }

    /**
     * CU-07. Elimina un evento en el servidor y lo quita de la lista.
     */
    public Task<Void> eliminarAsync(EventoDTO evento) {
        return new Task<>() {
            @Override
            protected Void call() throws ApiException {
                eventosService.eliminar(evento.id());
                return null;
            }

            @Override
            protected void succeeded() {
                eventos.remove(evento);
            }
        };
    }

    public ObservableList<EventoDTO> getEventos() {
        return eventos;
    }

    public StringProperty mensajeProperty() {
        return mensaje;
    }
}
