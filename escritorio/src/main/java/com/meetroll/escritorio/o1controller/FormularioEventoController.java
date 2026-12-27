package com.meetroll.escritorio.o1controller;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.TipoEventoDTO;
import com.meetroll.escritorio.o1controller.utilidades.MapaWeb;
import com.meetroll.escritorio.o1controller.utilidades.Tareas;
import com.meetroll.escritorio.o2viewmodel.FormularioEventoViewModel;
import com.meetroll.escritorio.o3service.EventosService;
import com.meetroll.escritorio.o4repository.Configuracion;
import java.net.URL;
import java.time.LocalTime;
import java.util.List;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;

/**
 * Formulario para crear (CU-05) y editar (CU-06) un evento.
 *
 * Después de cargarlo hay que llamar a crear() o a editar().
 */
public class FormularioEventoController implements Initializable {

    private static final int ZOOM_CIUDAD = 13;
    private static final int ZOOM_CALLE = 16;

    @FXML
    private BorderPane raiz;
    @FXML
    private VBox formulario;
    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtTitulo;
    @FXML
    private ComboBox<TipoEventoDTO> cmbTipo;
    @FXML
    private TextField txtAforo;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private ComboBox<LocalTime> cmbHora;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextField txtImagen;
    @FXML
    private TextField txtLugar;
    @FXML
    private TextField txtDireccion;
    @FXML
    private TextField txtCiudad;
    @FXML
    private WebView webMapa;
    @FXML
    private Label lblError;
    @FXML
    private Button btnGuardar;

    private final FormularioEventoViewModel viewModel = new FormularioEventoViewModel(new EventosService());
    private PrincipalController principalController;
    private MapaWeb mapa;

    public void setPrincipalController(PrincipalController principalController) {
        this.principalController = principalController;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Horas para elegir: de 00:00 a 23:45, cada cuarto de hora.
        for (int minuto = 0; minuto < 24 * 60; minuto += 15) {
            cmbHora.getItems().add(LocalTime.MIDNIGHT.plusMinutes(minuto));
        }

        // El aforo solo admite cifras (hasta seis).
        txtAforo.setTextFormatter(new TextFormatter<>(
                cambio -> cambio.getControlNewText().matches("\\d{0,6}") ? cambio : null));

        txtTitulo.textProperty().bindBidirectional(viewModel.tituloProperty());
        cmbTipo.setItems(viewModel.getTipos());
        cmbTipo.valueProperty().bindBidirectional(viewModel.tipoProperty());
        txtAforo.textProperty().bindBidirectional(viewModel.aforoProperty());
        dpFecha.valueProperty().bindBidirectional(viewModel.fechaProperty());
        cmbHora.valueProperty().bindBidirectional(viewModel.horaProperty());
        txtDescripcion.textProperty().bindBidirectional(viewModel.descripcionProperty());
        txtImagen.textProperty().bindBidirectional(viewModel.imagenUrlProperty());
        txtLugar.textProperty().bindBidirectional(viewModel.lugarProperty());
        txtDireccion.textProperty().bindBidirectional(viewModel.direccionProperty());
        txtCiudad.textProperty().bindBidirectional(viewModel.ciudadProperty());

        Task<List<TipoEventoDTO>> tarea = viewModel.cargarTiposAsync();
        tarea.setOnFailed(e -> lblError.setText(tarea.getException().getMessage()));
        Tareas.lanzar(tarea);
    }

    /**
     * Prepara el formulario para un evento nuevo.
     */
    public void crear() {
        lblTitulo.setText("Crear evento");
        btnGuardar.setText("Crear evento");
        abrirMapa(Configuracion.latitudInicial(), Configuracion.longitudInicial(), ZOOM_CIUDAD, () -> { });
    }

    /**
     * Prepara el formulario con los datos de un evento que ya existe.
     */
    public void editar(EventoDTO evento) {
        lblTitulo.setText("Editar evento");
        btnGuardar.setText("Guardar cambios");
        viewModel.editar(evento);

        double latitud = evento.lugar().latitud();
        double longitud = evento.lugar().longitud();
        abrirMapa(latitud, longitud, ZOOM_CALLE, () -> mapa.mostrarPunto(latitud, longitud));
    }

    private void abrirMapa(double latitud, double longitud, int zoom, Runnable alCargar) {
        mapa = new MapaWeb(webMapa, latitud, longitud, zoom, alCargar);
        mapa.setAlPulsar((lat, lon) -> {
            viewModel.setPunto(lat, lon);
            mapa.mostrarPunto(lat, lon);
        });
    }

    @FXML
    private void guardar() {
        if (viewModel.faltaLaFecha()) {
            lblError.setText("Elige la fecha y la hora del evento");
            return;
        }
        lblError.setText("");

        Task<EventoDTO> tarea = viewModel.guardarAsync();
        tarea.setOnSucceeded(e -> principalController.mostrarMisEventos());
        tarea.setOnFailed(e -> {
            // Si hay que volver a entrar, después se vuelve a este mismo formulario sin perder nada.
            if (!principalController.sesionCaducada(tarea.getException(), () -> principalController.mostrar(raiz))) {
                lblError.setText(tarea.getException().getMessage());
            }
        });

        formulario.disableProperty().bind(tarea.runningProperty());
        Tareas.lanzar(tarea);
    }

    @FXML
    private void cancelar() {
        principalController.mostrarMisEventos();
    }
}
