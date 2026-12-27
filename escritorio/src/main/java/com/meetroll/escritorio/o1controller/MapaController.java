package com.meetroll.escritorio.o1controller;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.LugarDTO;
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
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebView;
import javafx.util.StringConverter;

/**
 * Pantalla principal: mapa de eventos con filtros (CU-03).
 */
public class MapaController implements Initializable {

    private static final int ZOOM_INICIAL = 11;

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
    private Hyperlink lnkTodos;
    @FXML
    private ListView<EventoDTO> lista;
    @FXML
    private Label lblVacio;

    private final MapaViewModel viewModel = new MapaViewModel(new EventosService());
    private PrincipalController principalController;
    private MapaWeb mapa;
    private Task<?> busqueda; // la última que se ha lanzado

    public void setPrincipalController(PrincipalController principalController) {
        this.principalController = principalController;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        prepararFiltros();
        prepararLista();

        double latitud = Configuracion.latitudInicial();
        double longitud = Configuracion.longitudInicial();
        viewModel.setCentro(latitud, longitud);
        mapa = new MapaWeb(webMapa, latitud, longitud, ZOOM_INICIAL, this::mapaCargado);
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

    private void prepararLista() {
        lista.setItems(viewModel.getEventosLista());
        lista.setCellFactory(lv -> new TarjetaEvento(this::abrirFicha));
        lblVacio.textProperty().bind(viewModel.mensajeProperty());

        // Con el teclado: flechas para moverse por la lista e Intro para abrir la ficha.
        lista.setOnKeyPressed(tecla -> {
            EventoDTO elegido = lista.getSelectionModel().getSelectedItem();
            if (tecla.getCode() == KeyCode.ENTER && elegido != null) {
                abrirFicha(elegido);
            }
        });

        viewModel.getEventosLista().addListener((ListChangeListener<EventoDTO>) cambio -> mostrarTitulo());
        lnkTodos.visibleProperty().bind(viewModel.lugarProperty().isNotNull());
    }

    // Título de la lista: «Eventos cercanos (8)» o, si se ha elegido un lugar, «Biblioteca (2)».
    private void mostrarTitulo() {
        LugarDTO lugar = viewModel.lugarProperty().get();
        int cantidad = viewModel.getEventosLista().size();
        lblTitulo.setText((lugar == null ? "Eventos cercanos" : lugar.nombre())
                + (cantidad == 0 ? "" : " (" + cantidad + ")"));
    }

    // La página del mapa ya está lista: se conecta con los filtros y con los eventos encontrados.
    private void mapaCargado() {
        viewModel.getEventos().addListener(
                (ListChangeListener<EventoDTO>) cambio -> mapa.mostrarEventos(viewModel.getEventos()));
        mapa.setAlPulsarMarcador(this::marcadorPulsado);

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

    // Al pulsar un marcador se abre la ficha. Si en ese punto hay varios eventos, la lista enseña
    // solo los de ese lugar para elegir uno.
    private void marcadorPulsado(int idEvento) {
        List<EventoDTO> eventos = viewModel.eventosJuntoA(idEvento);
        if (eventos.size() == 1) {
            abrirFicha(eventos.get(0));
        } else if (eventos.size() > 1) {
            viewModel.lugarProperty().set(eventos.get(0).lugar());
        }
    }

    private void abrirFicha(EventoDTO evento) {
        principalController.mostrarFicha(evento.id());
    }

    @FXML
    private void verTodos() {
        viewModel.lugarProperty().set(null);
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
