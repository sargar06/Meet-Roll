package com.meetroll.escritorio.o1controller;

import com.meetroll.escritorio.o0dto.UsuarioDTO;
import com.meetroll.escritorio.o1controller.utilidades.Tareas;
import com.meetroll.escritorio.o2viewmodel.RegistroViewModel;
import com.meetroll.escritorio.o3service.UsuariosService;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Registro de una cuenta nueva (CU-01).
 */
public class RegistroController implements Initializable {

    @FXML
    private VBox formulario;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private PasswordField txtRepetida;
    @FXML
    private CheckBox chkOrganizador;
    @FXML
    private Label lblError;
    @FXML
    private Button btnCrear;

    private final RegistroViewModel viewModel = new RegistroViewModel(new UsuariosService());
    private PrincipalController principalController;

    public void setPrincipalController(PrincipalController principalController) {
        this.principalController = principalController;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        txtNombre.textProperty().bindBidirectional(viewModel.nombreProperty());
        txtEmail.textProperty().bindBidirectional(viewModel.emailProperty());
        txtPassword.textProperty().bindBidirectional(viewModel.passwordProperty());
        txtRepetida.textProperty().bindBidirectional(viewModel.passwordRepetidaProperty());
        chkOrganizador.selectedProperty().bindBidirectional(viewModel.organizadorProperty());

        btnCrear.disableProperty().bind(
                txtNombre.textProperty().isEmpty()
                        .or(txtEmail.textProperty().isEmpty())
                        .or(txtPassword.textProperty().isEmpty())
                        .or(txtRepetida.textProperty().isEmpty()));

        // runLater: el cursor solo se puede poner cuando la pantalla ya está en la ventana.
        Platform.runLater(txtNombre::requestFocus);
    }

    @FXML
    private void crearCuenta() {
        if (!viewModel.coincidenLasContrasenas()) {
            lblError.setText("Las contraseñas no coinciden");
            return;
        }
        lblError.setText("");

        Task<UsuarioDTO> tarea = viewModel.registrarAsync();
        tarea.setOnSucceeded(e -> principalController.mostrarLogin(
                "Cuenta creada. Ya puedes iniciar sesión.", tarea.getValue().email()));
        tarea.setOnFailed(e -> lblError.setText(tarea.getException().getMessage()));

        formulario.disableProperty().bind(tarea.runningProperty());
        Tareas.lanzar(tarea);
    }

    @FXML
    private void irALogin() {
        principalController.mostrarLogin("", "");
    }

    @FXML
    private void volverAlMapa() {
        principalController.mostrarMapa();
    }
}
