package com.meetroll.escritorio.o2viewmodel;

import com.meetroll.escritorio.o0dto.RegistroDTO;
import com.meetroll.escritorio.o0dto.UsuarioDTO;
import com.meetroll.escritorio.o3service.UsuariosService;
import com.meetroll.escritorio.o4repository.ApiException;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.concurrent.Task;

/**
 * Datos de la pantalla de registro (CU-01).
 */
public class RegistroViewModel {

    private final StringProperty nombre = new SimpleStringProperty("");
    private final StringProperty email = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final StringProperty passwordRepetida = new SimpleStringProperty("");
    private final BooleanProperty organizador = new SimpleBooleanProperty(false);

    private final UsuariosService usuariosService;

    public RegistroViewModel(UsuariosService usuariosService) {
        this.usuariosService = usuariosService;
    }

    /**
     * Indica si la contraseña está escrita igual las dos veces. Es lo único que se comprueba aquí:
     * el resto de reglas (longitud, correo repetido...) las comprueba el servidor.
     */
    public boolean coincidenLasContrasenas() {
        return password.get().equals(passwordRepetida.get());
    }

    public Task<UsuarioDTO> registrarAsync() {
        RegistroDTO datos = new RegistroDTO(
                nombre.get().trim(), email.get().trim(), password.get(), organizador.get());
        return new Task<>() {
            @Override
            protected UsuarioDTO call() throws ApiException {
                return usuariosService.registrar(datos);
            }
        };
    }

    public StringProperty nombreProperty() {
        return nombre;
    }

    public StringProperty emailProperty() {
        return email;
    }

    public StringProperty passwordProperty() {
        return password;
    }

    public StringProperty passwordRepetidaProperty() {
        return passwordRepetida;
    }

    public BooleanProperty organizadorProperty() {
        return organizador;
    }
}
