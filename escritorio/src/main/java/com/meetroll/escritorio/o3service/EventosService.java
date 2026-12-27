package com.meetroll.escritorio.o3service;

import com.meetroll.escritorio.o0dto.DatosEventoDTO;
import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.FichaDTO;
import com.meetroll.escritorio.o0dto.FiltroEventosDTO;
import com.meetroll.escritorio.o0dto.TipoEventoDTO;
import com.meetroll.escritorio.o4repository.ApiException;
import com.meetroll.escritorio.o4repository.ClienteApi;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.StringJoiner;

/**
 * Operaciones de los eventos. Cada método es una petición a la API.
 */
public class EventosService {

    private final ClienteApi api = new ClienteApi();

    public List<TipoEventoDTO> listarTipos() throws ApiException {
        return List.of(api.get("/api/eventos/tipos", TipoEventoDTO[].class));
    }

    /**
     * CU-03. Próximos eventos que cumplen los filtros.
     */
    public List<EventoDTO> buscar(FiltroEventosDTO filtro) throws ApiException {
        return List.of(api.get("/api/eventos" + parametros(filtro), EventoDTO[].class));
    }

    /**
     * Ficha de un evento. Si hay sesión, indica también si el usuario está inscrito.
     */
    public FichaDTO ficha(int idEvento) throws ApiException {
        return api.get("/api/eventos/" + idEvento, FichaDTO.class);
    }

    /**
     * CU-08. Inscribe al usuario de la sesión y devuelve la ficha actualizada.
     */
    public FichaDTO unirse(int idEvento) throws ApiException {
        return api.post("/api/eventos/" + idEvento + "/inscripcion", null, FichaDTO.class);
    }

    /**
     * Eventos creados por el usuario de la sesión.
     */
    public List<EventoDTO> misEventos() throws ApiException {
        return List.of(api.get("/api/eventos/mios", EventoDTO[].class));
    }

    /**
     * CU-05.
     */
    public EventoDTO crear(DatosEventoDTO datos) throws ApiException {
        return api.post("/api/eventos", datos, EventoDTO.class);
    }

    /**
     * CU-06.
     */
    public EventoDTO editar(int idEvento, DatosEventoDTO datos) throws ApiException {
        return api.put("/api/eventos/" + idEvento, datos, EventoDTO.class);
    }

    /**
     * CU-07.
     */
    public void eliminar(int idEvento) throws ApiException {
        api.delete("/api/eventos/" + idEvento);
    }

    // Pasa los filtros a la dirección: ?tipoId=3&texto=catan. Sin private para poder probarlo.
    String parametros(FiltroEventosDTO filtro) {
        StringJoiner parametros = new StringJoiner("&", "?", "");
        parametros.setEmptyValue("");
        agregar(parametros, "tipoId", filtro.tipoId());
        agregar(parametros, "texto", filtro.texto());
        agregar(parametros, "desde", filtro.desde());
        agregar(parametros, "hasta", filtro.hasta());
        agregar(parametros, "latitud", filtro.latitud());
        agregar(parametros, "longitud", filtro.longitud());
        agregar(parametros, "radioKm", filtro.radioKm());
        return parametros.toString();
    }

    private void agregar(StringJoiner parametros, String nombre, Object valor) {
        if (valor != null) {
            // URLEncoder: los espacios, las tildes o un & dentro del texto romperían la dirección.
            parametros.add(nombre + "=" + URLEncoder.encode(valor.toString(), StandardCharsets.UTF_8));
        }
    }
}
