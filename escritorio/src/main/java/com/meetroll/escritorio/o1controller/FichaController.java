package com.meetroll.escritorio.o1controller;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.FichaDTO;
import com.meetroll.escritorio.o1controller.utilidades.Formatos;
import com.meetroll.escritorio.o1controller.utilidades.Tareas;
import com.meetroll.escritorio.o2viewmodel.FichaViewModel;
import com.meetroll.escritorio.o3service.EventosService;
import com.meetroll.escritorio.o3service.Sesion;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

/**
 * Ficha de un evento, con el botón para unirse (CU-08).
 */
public class FichaController implements Initializable {

    private static final int ANCHO_IMAGEN = 580;
    private static final int ALTO_IMAGEN = 280;

    @FXML
    private VBox datos;
    @FXML
    private ImageView imgEvento;
    @FXML
    private Label lblTipo;
    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblDescripcion;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblLugar;
    @FXML
    private Label lblAforo;
    @FXML
    private Label lblOrganizador;
    @FXML
    private Button btnUnirse;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblError;

    private final FichaViewModel viewModel = new FichaViewModel(new EventosService());
    private PrincipalController principalController;
    private int idEvento;

    public void setPrincipalController(PrincipalController principalController) {
        this.principalController = principalController;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Los datos aparecen cuando llega la respuesta del servidor.
        datos.visibleProperty().bind(viewModel.fichaProperty().isNotNull());

        // managed = false: lo que está vacío no deja un hueco.
        lblError.managedProperty().bind(lblError.textProperty().isNotEmpty());
        imgEvento.managedProperty().bind(imgEvento.imageProperty().isNotNull());
        lblDescripcion.managedProperty().bind(lblDescripcion.textProperty().isNotEmpty());

        viewModel.fichaProperty().addListener((observable, antes, ficha) -> mostrar(ficha));
    }

    public void cargar(int idEvento) {
        this.idEvento = idEvento;

        Task<FichaDTO> tarea = viewModel.cargarAsync(idEvento);
        tarea.setOnFailed(e -> lblError.setText(tarea.getException().getMessage()));
        Tareas.lanzar(tarea);
    }

    private void mostrar(FichaDTO ficha) {
        EventoDTO evento = ficha.evento();
        lblTipo.setText(evento.tipo().nombre());
        lblTitulo.setText(evento.titulo());
        lblDescripcion.setText(evento.descripcion());
        lblFecha.setText(Formatos.fechaHora(evento.fechaHora()));
        lblLugar.setText(evento.lugar().nombre() + " · " + evento.lugar().direccion() + ", " + evento.lugar().ciudad());
        lblAforo.setText(viewModel.textoAforo());
        lblOrganizador.setText("Organiza: " + evento.organizadorNombre());
        mostrarImagen(evento.imagenUrl());

        String motivo = viewModel.motivoParaNoUnirse(Sesion.getInstancia().getUsuario());
        btnUnirse.setDisable(motivo != null);
        lblEstado.setText(motivo);
    }

    private void mostrarImagen(String direccion) {
        // Solo imágenes de internet: la dirección la escribe otro usuario y no debe abrir archivos
        // de este equipo (file:...). El último true hace que se descargue en segundo plano.
        if (direccion != null && direccion.matches("https?://.+")) {
            imgEvento.setImage(new Image(direccion, ANCHO_IMAGEN, ALTO_IMAGEN, true, true, true));
        }
    }

    @FXML
    private void unirse() {
        if (Sesion.getInstancia().getUsuario() == null) {
            principalController.pedirSesion("Inicia sesión para unirte al evento", this::volverALaFicha);
            return;
        }
        btnUnirse.setDisable(true);

        Task<FichaDTO> tarea = viewModel.unirseAsync(idEvento);
        tarea.setOnFailed(e -> {
            if (!principalController.sesionCaducada(tarea.getException(), this::volverALaFicha)) {
                lblEstado.setText(tarea.getException().getMessage());
                btnUnirse.setDisable(false);
                cargar(idEvento); // el evento puede haber cambiado mientras se miraba la ficha
            }
        });
        Tareas.lanzar(tarea);
    }

    private void volverALaFicha() {
        principalController.mostrarFicha(idEvento);
    }

    @FXML
    private void volverAlMapa() {
        principalController.mostrarMapa();
    }
}
