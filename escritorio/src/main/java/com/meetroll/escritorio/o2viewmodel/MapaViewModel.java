package com.meetroll.escritorio.o2viewmodel;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.FiltroEventosDTO;
import com.meetroll.escritorio.o0dto.LugarDTO;
import com.meetroll.escritorio.o0dto.TipoEventoDTO;
import com.meetroll.escritorio.o3service.EventosService;
import com.meetroll.escritorio.o4repository.ApiException;
import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;

/**
 * Datos de la pantalla del mapa (CU-03): los filtros elegidos y los eventos encontrados.
 */
public class MapaViewModel {

    // Opción «Todos» del filtro de tipo. No tiene id, así que no filtra.
    public static final TipoEventoDTO TODOS = new TipoEventoDTO(null, "Todos");

    // Valor del filtro de distancia que significa «Sin límite».
    public static final int SIN_LIMITE = 0;

    private final ObjectProperty<TipoEventoDTO> tipo = new SimpleObjectProperty<>(TODOS);
    private final ObjectProperty<RangoFechas> rango = new SimpleObjectProperty<>(RangoFechas.CUALQUIERA);
    private final ObjectProperty<LocalDate> desde = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> hasta = new SimpleObjectProperty<>();
    private final ObjectProperty<Integer> distancia = new SimpleObjectProperty<>(20);
    private final StringProperty texto = new SimpleStringProperty("");

    // Centro del mapa: el punto desde el que se mide la distancia.
    private double latitud;
    private double longitud;

    private final ObservableList<TipoEventoDTO> tipos = FXCollections.observableArrayList(TODOS);
    private final ObservableList<EventoDTO> eventos = FXCollections.observableArrayList();

    // Al pulsar un marcador con varios eventos, la lista enseña solo los de ese lugar. FilteredList
    // es una vista de otra lista que deja pasar los elementos que cumplen una condición.
    private final ObjectProperty<LugarDTO> lugar = new SimpleObjectProperty<>();
    private final FilteredList<EventoDTO> eventosLista = new FilteredList<>(eventos);

    // Texto que aparece en la lista cuando no hay eventos.
    private final StringProperty mensaje = new SimpleStringProperty("Buscando eventos…");

    private final EventosService eventosService;

    public MapaViewModel(EventosService eventosService) {
        this.eventosService = eventosService;
        lugar.addListener((observable, antes, elegido) ->
                eventosLista.setPredicate(evento -> elegido == null || estaEn(evento, elegido)));
    }

    /**
     * Pide al servidor los tipos de evento para el filtro.
     */
    public Task<List<TipoEventoDTO>> cargarTiposAsync() {
        return new Task<>() {
            // call se ejecuta en otro hilo...
            @Override
            protected List<TipoEventoDTO> call() throws ApiException {
                return eventosService.listarTipos();
            }

            // ...y succeeded, en el de la interfaz cuando call ha terminado bien.
            @Override
            protected void succeeded() {
                // Se añaden detrás de «Todos». Si se cambiara la lista entera, el ComboBox perdería
                // la opción elegida. La comprobación evita repetirlos si se han pedido dos veces.
                if (faltanTipos()) {
                    tipos.addAll(getValue());
                }
            }
        };
    }

    /**
     * Indica si falta cargar los tipos, por ejemplo porque el servidor estaba parado al abrir.
     */
    public boolean faltanTipos() {
        return tipos.size() == 1;
    }

    /**
     * Pide al servidor los eventos que cumplen los filtros.
     */
    public Task<List<EventoDTO>> buscarAsync() {
        FiltroEventosDTO filtro = crearFiltro();
        return new Task<>() {
            @Override
            protected List<EventoDTO> call() throws ApiException {
                return eventosService.buscar(filtro);
            }

            @Override
            protected void succeeded() {
                mensaje.set("No hay eventos con estos filtros.\nPrueba a ampliar la distancia o las fechas.");
                eventos.setAll(getValue());
                if (eventosLista.isEmpty()) {
                    lugar.set(null); // en el lugar elegido ya no hay eventos: se enseñan todos
                }
            }

            @Override
            protected void failed() {
                mensaje.set(getException().getMessage());
                eventos.clear();
                lugar.set(null);
            }
        };
    }

    // Convierte lo elegido en pantalla en los datos que entiende el servidor. Sin private para
    // poder probarlo desde MapaViewModelTest.
    FiltroEventosDTO crearFiltro() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = null;
        LocalDate fin = null;

        switch (rango.get()) {
            case HOY -> {
                inicio = hoy;
                fin = hoy;
            }
            case SIETE_DIAS -> fin = hoy.plusDays(7);
            case TREINTA_DIAS -> fin = hoy.plusDays(30);
            case ELEGIR -> {
                inicio = desde.get();
                fin = hasta.get();
            }
            case CUALQUIERA -> {
                // sin fechas
            }
        }

        boolean conDistancia = distancia.get() != SIN_LIMITE;
        return new FiltroEventosDTO(
                tipo.get().id(),
                texto.get().isBlank() ? null : texto.get().trim(),
                inicio,
                fin,
                conDistancia ? latitud : null,
                conDistancia ? longitud : null,
                conDistancia ? distancia.get() : null);
    }

    /**
     * Devuelve los eventos que se celebran en el mismo punto que el indicado, incluido él.
     */
    public List<EventoDTO> eventosJuntoA(int idEvento) {
        for (EventoDTO evento : eventos) {
            if (evento.id() == idEvento) {
                return eventos.stream().filter(otro -> estaEn(otro, evento.lugar())).toList();
            }
        }
        return List.of();
    }

    private boolean estaEn(EventoDTO evento, LugarDTO punto) {
        return evento.lugar().latitud().equals(punto.latitud())
                && evento.lugar().longitud().equals(punto.longitud());
    }

    public void setCentro(double latitud, double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public ObjectProperty<TipoEventoDTO> tipoProperty() {
        return tipo;
    }

    public ObjectProperty<RangoFechas> rangoProperty() {
        return rango;
    }

    public ObjectProperty<LocalDate> desdeProperty() {
        return desde;
    }

    public ObjectProperty<LocalDate> hastaProperty() {
        return hasta;
    }

    public ObjectProperty<Integer> distanciaProperty() {
        return distancia;
    }

    public StringProperty textoProperty() {
        return texto;
    }

    public StringProperty mensajeProperty() {
        return mensaje;
    }

    public ObservableList<TipoEventoDTO> getTipos() {
        return tipos;
    }

    public ObjectProperty<LugarDTO> lugarProperty() {
        return lugar;
    }

    /**
     * Todos los eventos encontrados: los que se ven en el mapa.
     */
    public ObservableList<EventoDTO> getEventos() {
        return eventos;
    }

    /**
     * Eventos de la lista: todos o, si se ha elegido un lugar, solo los suyos.
     */
    public ObservableList<EventoDTO> getEventosLista() {
        return eventosLista;
    }
}
