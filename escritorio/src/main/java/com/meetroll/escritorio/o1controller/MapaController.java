package com.meetroll.escritorio.o1controller;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.TipoEventoDTO;
import com.meetroll.escritorio.o1controller.utilidades.MapaWeb;
import com.meetroll.escritorio.o1controller.utilidades.TarjetaEvento;
import com.meetroll.escritorio.o1controller.utilidades.Tareas;
import com.meetroll.escritorio.o2viewmodel.MapaViewModel;
import com.meetroll.escritorio.o2viewmodel.RangoFechas;
import com.meetroll.escritorio.o3service.EventosService;
import com.meetroll.escritorio.o4repository.Configuracion;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.ListChangeListener;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebView;
import javafx.util.StringConverter;

/**
 * Pantalla principal: mapa de eventos con filtros (CU-03).
 */
public class MapaController implements Initializable {

    @FXML
    private ComboBox<TipoEventoDTO> cmbTipo;
    @FXML
    private ComboBox<RangoFechas> cmbFecha;
    @FXML
    private HBox cajaFechas;
    @FXML
    private DatePicker dpDesde;
    @FXML
    private DatePicker dpHasta;
    @FXML
    private ComboBox<Integer> cmbDistancia;
    @FXML
    private TextField txtBuscar;
    @FXML
    private WebView webMapa;
    @FXML
    private Label lblTitulo;
    @FXML
    private ListView<EventoDTO> lista;
    @FXML
    private Label lblVacio;

    private final MapaViewModel viewModel = new MapaViewModel(new EventosService());
    private MapaWeb mapa;
    private Task<?> busqueda; // la última que se ha lanzado

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        prepararFiltros();

        lista.setItems(viewModel.getEventos());
        lista.setCellFactory(lv -> new TarjetaEvento());
        lblVacio.textProperty().bind(viewModel.mensajeProperty());

        double latitud = Configuracion.latitudInicial();
        double longitud = Configuracion.longitudInicial();
        viewModel.setCentro(latitud, longitud);
        mapa = new MapaWeb(webMapa, latitud, longitud, this::mapaCargado);
    }

    private void prepararFiltros() {
        cmbTipo.setItems(viewModel.getTipos());
        cmbFecha.getItems().setAll(RangoFechas.values());
        cmbDistancia.getItems().setAll(5, 10, 20, 50, 100, 200, MapaViewModel.SIN_LIMITE);
        cmbDistancia.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer km) {
                return km == null || km == MapaViewModel.SIN_LIMITE ? "Sin límite" : km + " km";
            }

            @Override
            public Integer fromString(String texto) {
                return null; // solo hace falta si se pudiera escribir en el ComboBox
            }
        });

        ponerPrefijo(cmbTipo, "Tipo: ");
        ponerPrefijo(cmbFecha, "Fecha: ");
        ponerPrefijo(cmbDistancia, "Distancia: ");

        cmbTipo.valueProperty().bindBidirectional(viewModel.tipoProperty());
        cmbFecha.valueProperty().bindBidirectional(viewModel.rangoProperty());
        dpDesde.valueProperty().bindBidirectional(viewModel.desdeProperty());
        dpHasta.valueProperty().bindBidirectional(viewModel.hastaProperty());
        cmbDistancia.valueProperty().bindBidirectional(viewModel.distanciaProperty());
        txtBuscar.textProperty().bindBidirectional(viewModel.textoProperty());

        // Los calendarios solo aparecen con «Elegir fechas». managed = false: no ocupan sitio.
        cajaFechas.visibleProperty().bind(cmbFecha.valueProperty().isEqualTo(RangoFechas.ELEGIR));
        cajaFechas.managedProperty().bind(cajaFechas.visibleProperty());
    }

    // Cerrado, el ComboBox muestra «Tipo: Todos»; desplegado, solo «Todos».
    private <T> void ponerPrefijo(ComboBox<T> combo, String prefijo) {
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : prefijo + combo.getConverter().toString(valor));
            }
        });
    }

    // La página del mapa ya está lista: se conecta con los filtros y con la lista de eventos.
    private void mapaCargado() {
        viewModel.getEventos().addListener((ListChangeListener<EventoDTO>) cambio -> mostrarEventos());

        mapa.setAlMover((latitud, longitud) -> {
            viewModel.setCentro(latitud, longitud);
            buscar();
        });
        mapa.mostrarRadio(viewModel.distanciaProperty().get());

        viewModel.distanciaProperty().addListener((observable, antes, km) -> {
            mapa.mostrarRadio(km);
            buscar();
        });
        viewModel.tipoProperty().addListener((observable, antes, ahora) -> buscar());
        viewModel.rangoProperty().addListener((observable, antes, ahora) -> buscar());
        viewModel.desdeProperty().addListener((observable, antes, ahora) -> buscar());
        viewModel.hastaProperty().addListener((observable, antes, ahora) -> buscar());

        buscar();
    }

    private void mostrarEventos() {
        List<EventoDTO> eventos = viewModel.getEventos();
        mapa.mostrarEventos(eventos);
        lblTitulo.setText(eventos.isEmpty() ? "Eventos cercanos" : "Eventos cercanos (" + eventos.size() + ")");
    }

    /**
     * Pide los eventos al servidor con los filtros actuales. Se llama al pulsar «Ir», al cambiar un
     * filtro y al mover el mapa.
     */
    @FXML
    public void buscar() {
        if (viewModel.faltanTipos()) {
            Tareas.lanzar(viewModel.cargarTiposAsync());
        }

        // Si todavía no ha llegado la respuesta de la búsqueda anterior, ya no interesa.
        if (busqueda != null) {
            busqueda.cancel();
        }
        busqueda = viewModel.buscarAsync();
        Tareas.lanzar(busqueda);
    }
}
