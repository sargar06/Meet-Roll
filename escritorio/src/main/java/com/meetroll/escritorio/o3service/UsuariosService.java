package com.meetroll.escritorio.o3service;

import com.meetroll.escritorio.o0dto.LoginDTO;
import com.meetroll.escritorio.o0dto.RegistroDTO;
import com.meetroll.escritorio.o0dto.SesionDTO;
import com.meetroll.escritorio.o0dto.UsuarioDTO;
import com.meetroll.escritorio.o4repository.ApiException;
import com.meetroll.escritorio.o4repository.ClienteApi;

/**
 * Operaciones de las cuentas: registro (CU-01) e inicio y cierre de sesión (CU-02).
 */
public class UsuariosService {

    private final ClienteApi api = new ClienteApi();

    public UsuarioDTO registrar(RegistroDTO datos) throws ApiException {
        return api.post("/api/auth/registro", datos, UsuarioDTO.class);
    }

    public SesionDTO iniciarSesion(LoginDTO datos) throws ApiException {
        return api.post("/api/auth/login", datos, SesionDTO.class);
    }

    public void cerrarSesion() throws ApiException {
        api.post("/api/auth/logout", null, Void.class);
    }
}
