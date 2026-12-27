package com.meetroll.escritorio.o2viewmodel;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.FichaDTO;
import com.meetroll.escritorio.o0dto.UsuarioDTO;
import com.meetroll.escritorio.o3service.EventosService;
import com.meetroll.escritorio.o4repository.ApiException;
import java.time.LocalDateTime;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;

/**
 * Datos de la ficha de un evento y de la inscripción (CU-08).
 */
public class FichaViewModel {

    // null hasta que llega la respuesta del servidor
    private final ObjectProperty<FichaDTO> ficha = new SimpleObjectProperty<>();

    private final EventosService eventosService;

    public FichaViewModel(EventosService eventosService) {
        this.eventosService = eventosService;
    }

    public Task<FichaDTO> cargarAsync(int idEvento) {
        return new Task<>() {
            @Override
            protected FichaDTO call() throws ApiException {
                return eventosService.ficha(idEvento);
            }

            @Override
            protected void succeeded() {
                ficha.set(getValue());
            }
        };
    }

    /**
     * Inscribe al usuario en el evento. La respuesta es la ficha con un inscrito más.
     */
    public Task<FichaDTO> unirseAsync(int idEvento) {
        return new Task<>() {
            @Override
            protected FichaDTO call() throws ApiException {
                return eventosService.unirse(idEvento);
            }

            @Override
            protected void succeeded() {
                ficha.set(getValue());
            }
        };
    }

    public String textoAforo() {
        Integer aforo = ficha.get().evento().aforo();
        long inscritos = ficha.get().inscritos();
        if (aforo == null) {
            return "Sin límite de plazas (" + inscritos + (inscritos == 1 ? " inscrito)" : " inscritos)");
        }
        return "Aforo: " + inscritos + " / " + aforo + " inscritos";
    }

    /**
     * Motivo por el que el usuario no se puede unir al evento, o null si puede.
     *
     * Sirve para desactivar el botón. Quien decide es el servidor, que lo vuelve a comprobar: entre
     * tanto, otra persona puede haber ocupado la última plaza.
     *
     * @param usuario usuario que ha iniciado sesión, o null si no hay ninguno
     */
    public String motivoParaNoUnirse(UsuarioDTO usuario) {
        EventoDTO evento = ficha.get().evento();

        // equals y no ==, porque son objetos Integer.
        if (usuario != null && usuario.id().equals(evento.organizadorId())) {
            return "Este evento lo organizas tú";
        }
        if (ficha.get().inscrito()) {
            return "Ya estás inscrito en este evento";
        }
        if (!evento.fechaHora().isAfter(LocalDateTime.now())) {
            return "El evento ya ha empezado";
        }
        if (evento.aforo() != null && ficha.get().inscritos() >= evento.aforo()) {
            return "El aforo está completo";
        }
        return null;
    }

    public ObjectProperty<FichaDTO> fichaProperty() {
        return ficha;
    }
}
