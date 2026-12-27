package com.meetroll.escritorio.o1controller;

import com.meetroll.escritorio.o0dto.SesionDTO;
import com.meetroll.escritorio.o1controller.utilidades.Tareas;
import com.meetroll.escritorio.o2viewmodel.LoginViewModel;
import com.meetroll.escritorio.o3service.Sesion;
import com.meetroll.escritorio.o3service.UsuariosService;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Inicio de sesión (CU-02).
 */
public class LoginController implements Initializable {

    @FXML
    private VBox formulario;
    @FXML
    private Label lblAviso;
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblError;
    @FXML
    private Button btnEntrar;

    private final LoginViewModel viewModel = new LoginViewModel(new UsuariosService());
    private PrincipalController principalController;

    public void setPrincipalController(PrincipalController principalController) {
        this.principalController = principalController;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        txtEmail.textProperty().bindBidirectional(viewModel.emailProperty());
        txtPassword.textProperty().bindBidirectional(viewModel.passwordProperty());

        btnEntrar.disableProperty().bind(
                txtEmail.textProperty().isEmpty().or(txtPassword.textProperty().isEmpty()));
    }

    /**
     * @param aviso texto que se enseña encima del formulario, o "" si no hace falta
     * @param email correo que aparece ya escrito, o ""
     */
    public void preparar(String aviso, String email) {
        lblAviso.setText(aviso);
        txtEmail.setText(email);
        // runLater: el cursor solo se puede poner cuando la pantalla ya está en la ventana.
        Platform.runLater(email.isEmpty() ? txtEmail::requestFocus : txtPassword::requestFocus);
    }

    @FXML
    private void entrar() {
        lblError.setText("");

        Task<SesionDTO> tarea = viewModel.iniciarSesionAsync();
        tarea.setOnSucceeded(e -> {
            Sesion.getInstancia().abrir(tarea.getValue());
            principalController.sesionIniciada();
        });
        tarea.setOnFailed(e -> {
            lblError.setText(tarea.getException().getMessage());
            txtPassword.clear();
            txtPassword.requestFocus();
        });

        // Mientras se espera la respuesta no se puede volver a pulsar.
        formulario.disableProperty().bind(tarea.runningProperty());
        Tareas.lanzar(tarea);
    }

    @FXML
    private void irARegistro() {
        principalController.mostrarRegistro();
    }

    @FXML
    private void volverAlMapa() {
        principalController.mostrarMapa();
    }
}
