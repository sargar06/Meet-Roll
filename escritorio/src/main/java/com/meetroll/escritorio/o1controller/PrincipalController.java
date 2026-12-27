package com.meetroll.escritorio.o1controller;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.UsuarioDTO;
import com.meetroll.escritorio.o1controller.utilidades.OperacionesFXML;
import com.meetroll.escritorio.o1controller.utilidades.Tareas;
import com.meetroll.escritorio.o3service.Sesion;
import com.meetroll.escritorio.o3service.UsuariosService;
import com.meetroll.escritorio.o4repository.ApiException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.StackPane;

/**
 * Ventana principal: el menú y un contenedor en el que se cambia de pantalla.
 *
 * El resto de controladores reciben este para poder pasar a otra pantalla.
 */
public class PrincipalController implements Initializable {

    @FXML
    private StackPane contenedor;
    @FXML
    private MenuItem itemIniciarSesion;
    @FXML
    private MenuItem itemRegistrarse;
    @FXML
    private MenuItem itemCerrarSesion;
    @FXML
    private MenuItem itemMisEventos;
    @FXML
    private MenuItem itemCrearEvento;
    @FXML
    private Label lblUsuario;

    private final Sesion sesion = Sesion.getInstancia();

    // El mapa se carga una sola vez y se reutiliza: al volver a él conserva la posición y los filtros.
    private Parent vistaMapa;
    private MapaController mapaController;

    // Pantalla a la que se vuelve después de iniciar sesión.
    private Runnable despuesDeEntrar = this::mostrarMapa;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        BooleanBinding sinSesion = sesion.usuarioProperty().isNull();
        itemIniciarSesion.disableProperty().bind(sinSesion.not());
        itemRegistrarse.disableProperty().bind(sinSesion.not());
        itemCerrarSesion.disableProperty().bind(sinSesion);

        // Solo los organizadores tienen eventos propios.
        BooleanBinding noEsOrganizador = Bindings.createBooleanBinding(
                () -> sesion.getUsuario() == null || !sesion.getUsuario().organizador(),
                sesion.usuarioProperty());
        itemMisEventos.disableProperty().bind(noEsOrganizador);
        itemCrearEvento.disableProperty().bind(noEsOrganizador);

        sesion.usuarioProperty().addListener((observable, antes, usuario) -> mostrarUsuario(usuario));
        mostrarUsuario(null);

        mostrarMapa();
    }

    private void mostrarUsuario(UsuarioDTO usuario) {
        if (usuario == null) {
            lblUsuario.setText("Sin iniciar sesión");
        } else if (usuario.organizador()) {
            lblUsuario.setText(usuario.nombre() + " (organizador)");
        } else {
            lblUsuario.setText(usuario.nombre());
        }
    }

    @FXML
    public void mostrarMapa() {
        if (vistaMapa == null) {
            vistaMapa = OperacionesFXML.cargarVista("mapa", (MapaController controlador) -> {
                controlador.setPrincipalController(this);
                mapaController = controlador;
            });
        } else {
            mapaController.buscar(); // puede haber eventos nuevos o cambiados
        }
        mostrar(vistaMapa);
    }

    public void mostrarFicha(int idEvento) {
        cargarVista("ficha", (FichaController controlador) -> {
            controlador.setPrincipalController(this);
            controlador.cargar(idEvento);
        });
    }

    @FXML
    public void mostrarMisEventos() {
        cargarVista("mis-eventos", (MisEventosController controlador) -> {
            controlador.setPrincipalController(this);
            controlador.cargar();
        });
    }

    @FXML
    public void mostrarCrearEvento() {
        cargarVista("formulario-evento", (FormularioEventoController controlador) -> {
            controlador.setPrincipalController(this);
            controlador.crear();
        });
    }

    public void mostrarEditarEvento(EventoDTO evento) {
        cargarVista("formulario-evento", (FormularioEventoController controlador) -> {
            controlador.setPrincipalController(this);
            controlador.editar(evento);
        });
    }

    @FXML
    private void iniciarSesion() {
        pedirSesion("", this::mostrarMapa);
    }

    @FXML
    private void registrarse() {
        despuesDeEntrar = this::mostrarMapa;
        mostrarRegistro();
    }

    /**
     * Abre el inicio de sesión.
     *
     * @param aviso   texto que se enseña encima del formulario
     * @param despues qué hacer cuando el usuario haya entrado, por ejemplo volver a la ficha
     */
    public void pedirSesion(String aviso, Runnable despues) {
        despuesDeEntrar = despues;
        mostrarLogin(aviso, "");
    }

    public void mostrarLogin(String aviso, String email) {
        cargarVista("login", (LoginController controlador) -> {
            controlador.setPrincipalController(this);
            controlador.preparar(aviso, email);
        });
    }

    public void mostrarRegistro() {
        cargarVista("registro", (RegistroController controlador) -> controlador.setPrincipalController(this));
    }

    /**
     * La llama la pantalla de inicio de sesión cuando el usuario ya ha entrado.
     */
    public void sesionIniciada() {
        despuesDeEntrar.run();
    }

    /**
     * Comprueba si una petición ha fallado porque el servidor ya no reconoce la sesión. Pasa, por
     * ejemplo, cuando se reinicia. En ese caso pide volver a entrar.
     *
     * @param despues qué hacer cuando el usuario haya entrado otra vez
     * @return true si era eso, o false si es otro error, que tiene que enseñar quien llama
     */
    public boolean sesionCaducada(Throwable error, Runnable despues) {
        if (error instanceof ApiException errorApi && errorApi.esSesionCaducada()) {
            sesion.cerrar();
            pedirSesion("La sesión ha caducado. Vuelve a entrar.", despues);
            return true;
        }
        return false;
    }

    private <T> void cargarVista(String nombreFXML, Consumer<T> configurarControlador) {
        mostrar(OperacionesFXML.cargarVista(nombreFXML, configurarControlador));
    }

    /**
     * Pone una pantalla ya cargada en la ventana.
     */
    public void mostrar(Parent vista) {
        contenedor.getChildren().setAll(vista);
    }

    @FXML
    private void cerrarSesion() {
        Task<Void> tarea = new Task<>() {
            @Override
            protected Void call() throws Exception {
                new UsuariosService().cerrarSesion();
                return null;
            }
        };
        // Aunque el servidor no responda, la sesión se cierra en esta aplicación.
        tarea.setOnSucceeded(e -> sesionCerrada());
        tarea.setOnFailed(e -> sesionCerrada());
        Tareas.lanzar(tarea);
    }

    private void sesionCerrada() {
        sesion.cerrar();
        mostrarMapa();
    }

    @FXML
    private void salir() {
        Platform.exit();
    }
}
