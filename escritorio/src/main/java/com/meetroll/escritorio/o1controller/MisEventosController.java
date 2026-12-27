package com.meetroll.escritorio.o1controller;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o1controller.utilidades.Dialogos;
import com.meetroll.escritorio.o1controller.utilidades.TarjetaEvento;
import com.meetroll.escritorio.o1controller.utilidades.Tareas;
import com.meetroll.escritorio.o2viewmodel.MisEventosViewModel;
import com.meetroll.escritorio.o3service.EventosService;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.binding.BooleanBinding;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

/**
 * «Mis eventos»: los eventos del organizador, para verlos, editarlos (CU-06) o eliminarlos (CU-07).
 */
public class MisEventosController implements Initializable {

    @FXML
    private ListView<EventoDTO> lista;
    @FXML
    private Label lblVacio;
    @FXML
    private Button btnVer;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;

    private final MisEventosViewModel viewModel = new MisEventosViewModel(new EventosService());
    private PrincipalController principalController;

    public void setPrincipalController(PrincipalController principalController) {
        this.principalController = principalController;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lista.setItems(viewModel.getEventos());
        lista.setCellFactory(lv -> new TarjetaEvento(evento -> { })); // pulsar solo selecciona
        lblVacio.textProperty().bind(viewModel.mensajeProperty());

        BooleanBinding nadaElegido = lista.getSelectionModel().selectedItemProperty().isNull();
        btnVer.disableProperty().bind(nadaElegido);
        btnEditar.disableProperty().bind(nadaElegido);
        btnEliminar.disableProperty().bind(nadaElegido);
    }

    public void cargar() {
        Task<List<EventoDTO>> tarea = viewModel.cargarAsync();
        tarea.setOnFailed(e ->
                principalController.sesionCaducada(tarea.getException(), principalController::mostrarMisEventos));
        Tareas.lanzar(tarea);
    }

    private EventoDTO elegido() {
        return lista.getSelectionModel().getSelectedItem();
    }

    @FXML
    private void crear() {
        principalController.mostrarCrearEvento();
    }

    @FXML
    private void ver() {
        principalController.mostrarFicha(elegido().id());
    }

    @FXML
    private void editar() {
        principalController.mostrarEditarEvento(elegido());
    }

    @FXML
    private void eliminar() {
        EventoDTO evento = elegido();
        boolean aceptado = Dialogos.confirmar(lista.getScene().getWindow(),
                "¿Eliminar «" + evento.titulo() + "»?",
                "Se borrarán también sus inscripciones y su chat. No se puede deshacer.",
                "Eliminar");
        if (!aceptado) {
            return;
        }

        Task<Void> tarea = viewModel.eliminarAsync(evento);
        tarea.setOnFailed(e -> {
            Throwable error = tarea.getException();
            if (!principalController.sesionCaducada(error, principalController::mostrarMisEventos)) {
                Dialogos.error(lista.getScene().getWindow(), "No se ha podido eliminar el evento", error.getMessage());
                cargar();
            }
        });
        Tareas.lanzar(tarea);
    }
}
