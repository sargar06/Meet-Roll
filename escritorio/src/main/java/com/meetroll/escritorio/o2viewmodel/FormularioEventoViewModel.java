package com.meetroll.escritorio.o2viewmodel;

import com.meetroll.escritorio.o0dto.DatosEventoDTO;
import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.LugarDTO;
import com.meetroll.escritorio.o0dto.TipoEventoDTO;
import com.meetroll.escritorio.o3service.EventosService;
import com.meetroll.escritorio.o4repository.ApiException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;

/**
 * Datos del formulario de un evento. Sirve para crear (CU-05) y para editar (CU-06).
 */
public class FormularioEventoViewModel {

    private final StringProperty titulo = new SimpleStringProperty("");
    private final StringProperty descripcion = new SimpleStringProperty("");
    private final StringProperty imagenUrl = new SimpleStringProperty("");
    private final ObjectProperty<TipoEventoDTO> tipo = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> fecha = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalTime> hora = new SimpleObjectProperty<>();
    private final StringProperty aforo = new SimpleStringProperty("");
    private final StringProperty lugar = new SimpleStringProperty("");
    private final StringProperty direccion = new SimpleStringProperty("");
    private final StringProperty ciudad = new SimpleStringProperty("");

    // Punto elegido en el mapa. null mientras no se elige.
    private Double latitud;
    private Double longitud;

    private final ObservableList<TipoEventoDTO> tipos = FXCollections.observableArrayList();

    // Evento que se está editando, o null si se está creando uno.
    private Integer idEvento;

    private final EventosService eventosService;

    public FormularioEventoViewModel(EventosService eventosService) {
        this.eventosService = eventosService;
    }

    /**
     * Rellena el formulario con los datos de un evento para editarlo.
     */
    public void editar(EventoDTO evento) {
        idEvento = evento.id();
        titulo.set(evento.titulo());
        descripcion.set(textoOVacio(evento.descripcion()));
        imagenUrl.set(textoOVacio(evento.imagenUrl()));
        tipo.set(evento.tipo());
        fecha.set(evento.fechaHora().toLocalDate());
        hora.set(evento.fechaHora().toLocalTime());
        aforo.set(evento.aforo() == null ? "" : evento.aforo().toString());
        lugar.set(evento.lugar().nombre());
        direccion.set(evento.lugar().direccion());
        ciudad.set(evento.lugar().ciudad());
        setPunto(evento.lugar().latitud(), evento.lugar().longitud());
    }

    public Task<List<TipoEventoDTO>> cargarTiposAsync() {
        return new Task<>() {
            @Override
            protected List<TipoEventoDTO> call() throws ApiException {
                return eventosService.listarTipos();
            }

            @Override
            protected void succeeded() {
                tipos.addAll(getValue());
            }
        };
    }

    /**
     * Indica si falta la fecha o la hora. Es lo único que se comprueba aquí, porque sin las dos no
     * se puede formar la fecha del evento. El resto de reglas las comprueba el servidor.
     */
    public boolean faltaLaFecha() {
        return fecha.get() == null || hora.get() == null;
    }

    /**
     * Crea el evento, o guarda los cambios si se está editando.
     */
    public Task<EventoDTO> guardarAsync() {
        DatosEventoDTO datos = crearDatos();
        return new Task<>() {
            @Override
            protected EventoDTO call() throws ApiException {
                return idEvento == null
                        ? eventosService.crear(datos)
                        : eventosService.editar(idEvento, datos);
            }
        };
    }

    // Convierte lo que hay en el formulario en los datos que entiende el servidor. Sin private para
    // poder probarlo.
    DatosEventoDTO crearDatos() {
        return new DatosEventoDTO(
                titulo.get().trim(),
                textoONull(descripcion.get()),
                textoONull(imagenUrl.get()),
                LocalDateTime.of(fecha.get(), hora.get()),
                aforo.get().isEmpty() ? null : Integer.valueOf(aforo.get()),
                tipo.get() == null ? null : tipo.get().id(),
                new LugarDTO(lugar.get().trim(), direccion.get().trim(), ciudad.get().trim(), latitud, longitud));
    }

    // Los datos opcionales que no se rellenan se guardan como NULL y no como texto vacío.
    private String textoONull(String texto) {
        return texto.isBlank() ? null : texto.trim();
    }

    private String textoOVacio(String texto) {
        return texto == null ? "" : texto;
    }

    public void setPunto(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public ObservableList<TipoEventoDTO> getTipos() {
        return tipos;
    }

    public StringProperty tituloProperty() {
        return titulo;
    }

    public StringProperty descripcionProperty() {
        return descripcion;
    }

    public StringProperty imagenUrlProperty() {
        return imagenUrl;
    }

    public ObjectProperty<TipoEventoDTO> tipoProperty() {
        return tipo;
    }

    public ObjectProperty<LocalDate> fechaProperty() {
        return fecha;
    }

    public ObjectProperty<LocalTime> horaProperty() {
        return hora;
    }

    public StringProperty aforoProperty() {
        return aforo;
    }

    public StringProperty lugarProperty() {
        return lugar;
    }

    public StringProperty direccionProperty() {
        return direccion;
    }

    public StringProperty ciudadProperty() {
        return ciudad;
    }
}
