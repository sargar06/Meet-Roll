package com.meetroll.escritorio.o3service;

import com.meetroll.escritorio.o0dto.EventoDTO;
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
