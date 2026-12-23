package com.meetroll.escritorio.o2viewmodel;

import com.meetroll.escritorio.o0dto.LoginDTO;
import com.meetroll.escritorio.o0dto.SesionDTO;
import com.meetroll.escritorio.o3service.UsuariosService;
import com.meetroll.escritorio.o4repository.ApiException;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.concurrent.Task;

/**
 * Datos de la pantalla de inicio de sesión (CU-02).
 */
public class LoginViewModel {

    private final StringProperty email = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");

    private final UsuariosService usuariosService;

    public LoginViewModel(UsuariosService usuariosService) {
        this.usuariosService = usuariosService;
    }

    /**
     * Envía el correo y la contraseña al servidor, que devuelve la sesión si son correctos.
     */
    public Task<SesionDTO> iniciarSesionAsync() {
        LoginDTO datos = new LoginDTO(email.get().trim(), password.get());
        return new Task<>() {
            @Override
            protected SesionDTO call() throws ApiException {
                return usuariosService.iniciarSesion(datos);
            }
        };
    }

    public StringProperty emailProperty() {
        return email;
    }

    public StringProperty passwordProperty() {
        return password;
    }
}
