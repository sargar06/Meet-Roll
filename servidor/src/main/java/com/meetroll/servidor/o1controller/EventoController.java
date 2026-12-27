package com.meetroll.servidor.o1controller;

import com.meetroll.servidor.o0dto.DatosEventoDTO;
import com.meetroll.servidor.o0dto.ErrorDTO;
import com.meetroll.servidor.o0dto.EventoDTO;
import com.meetroll.servidor.o0dto.FichaDTO;
import com.meetroll.servidor.o0dto.FiltroEventosDTO;
import com.meetroll.servidor.o0dto.TipoEventoDTO;
import com.meetroll.servidor.o2service.EventoService;
import com.meetroll.servidor.o2service.InscripcionService;
import com.meetroll.servidor.o2service.SesionService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mapa con filtros (CU-03), crear (CU-05), editar (CU-06) y eliminar (CU-07) eventos, y unirse a
 * uno (CU-08).
 *
 * El mapa, la ficha de un evento y la lista de tipos son públicos. Para lo demás hay que iniciar
 * sesión: el usuario se saca siempre del token, como en PerfilController.
 */
@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoService eventoService;
    private final InscripcionService inscripcionService;
    private final SesionService sesionService;

    public EventoController(EventoService eventoService, InscripcionService inscripcionService,
                            SesionService sesionService) {
        this.eventoService = eventoService;
        this.inscripcionService = inscripcionService;
        this.sesionService = sesionService;
    }

    /**
     * CU-03. Eventos del mapa. GET http://localhost:8080/api/eventos?tipoId=3&latitud=38.98&longitud=-3.92&radioKm=20
     *
     * Spring rellena el FiltroEventosDTO con los parámetros que van detrás de la interrogación.
     *  - 200 OK: próximos eventos que cumplen los filtros (lista vacía si no hay ninguno)
     *  - 400 Bad Request: filtros no válidos
     */
    @GetMapping
    public ResponseEntity<?> buscar(FiltroEventosDTO filtro) {
        try {
            return ResponseEntity.ok(eventoService.buscar(filtro));
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * GET http://localhost:8080/api/eventos/tipos
     *  - 200 OK: tipos de evento que se pueden elegir
     */
    @GetMapping("/tipos")
    public List<TipoEventoDTO> tipos() {
        return eventoService.listarTipos();
    }

    /**
     * «Mis eventos». GET http://localhost:8080/api/eventos/mios
     *  - 200 OK: eventos creados por el usuario (lista vacía si no tiene)
     *  - 401 Unauthorized: sin token o token no válido
     */
    @GetMapping("/mios")
    public ResponseEntity<?> mios(@RequestHeader(value = "Authorization", required = false) String cabecera) {
        Integer idUsuario = sesionService.usuarioDeLaCabecera(cabecera);
        if (idUsuario == null) {
            return sinSesion();
        }
        return ResponseEntity.ok(eventoService.misEventos(idUsuario));
    }

    /**
     * Ficha de un evento. GET http://localhost:8080/api/eventos/5
     *
     * @PathVariable: lee el id que viene en la ruta (en el ejemplo, 5).
     *
     * El token es opcional: sin él la ficha es la misma, pero "inscrito" vale siempre false.
     *  - 200 OK: datos del evento y número de inscritos
     *  - 404 Not Found: no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> ver(@RequestHeader(value = "Authorization", required = false) String cabecera,
                                 @PathVariable("id") Integer id) {
        FichaDTO ficha = eventoService.ficha(id, sesionService.usuarioDeLaCabecera(cabecera));
        if (ficha == null) {
            return noExiste();
        }
        return ResponseEntity.ok(ficha);
    }

    /**
     * CU-05. POST http://localhost:8080/api/eventos
     *  - 201 Created: evento creado (devuelve sus datos)
     *  - 400 Bad Request: datos no válidos
     *  - 401 Unauthorized: sin token o token no válido
     *  - 403 Forbidden: el usuario no es organizador
     */
    @PostMapping
    public ResponseEntity<?> crear(@RequestHeader(value = "Authorization", required = false) String cabecera,
                                   @RequestBody DatosEventoDTO datos) {
        Integer idUsuario = sesionService.usuarioDeLaCabecera(cabecera);
        if (idUsuario == null) {
            return sinSesion();
        }

        try {
            EventoDTO creado = eventoService.crear(idUsuario, datos);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (SecurityException e) {
            return error(HttpStatus.FORBIDDEN, e.getMessage());
        }
    }

    /**
     * CU-06. PUT http://localhost:8080/api/eventos/5
     *  - 200 OK: evento actualizado (devuelve los datos nuevos)
     *  - 400 Bad Request: datos no válidos
     *  - 401 Unauthorized: sin token o token no válido
     *  - 403 Forbidden: el evento es de otro organizador
     *  - 404 Not Found: no existe
     *  - 409 Conflict: hay más inscritos que plazas en el aforo nuevo
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@RequestHeader(value = "Authorization", required = false) String cabecera,
                                    @PathVariable("id") Integer id,
                                    @RequestBody DatosEventoDTO datos) {
        Integer idUsuario = sesionService.usuarioDeLaCabecera(cabecera);
        if (idUsuario == null) {
            return sinSesion();
        }

        try {
            EventoDTO editado = eventoService.editar(idUsuario, id, datos);
            if (editado == null) {
                return noExiste();
            }
            return ResponseEntity.ok(editado);
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (SecurityException e) {
            return error(HttpStatus.FORBIDDEN, e.getMessage());
        } catch (IllegalStateException e) {
            return error(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    /**
     * CU-07. DELETE http://localhost:8080/api/eventos/5
     *  - 204 No Content: evento eliminado
     *  - 401 Unauthorized: sin token o token no válido
     *  - 403 Forbidden: el evento es de otro organizador
     *  - 404 Not Found: no existe
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@RequestHeader(value = "Authorization", required = false) String cabecera,
                                      @PathVariable("id") Integer id) {
        Integer idUsuario = sesionService.usuarioDeLaCabecera(cabecera);
        if (idUsuario == null) {
            return sinSesion();
        }

        try {
            if (!eventoService.eliminar(idUsuario, id)) {
                return noExiste();
            }
            return ResponseEntity.noContent().build();
        } catch (SecurityException e) {
            return error(HttpStatus.FORBIDDEN, e.getMessage());
        }
    }

    /**
     * CU-08. POST http://localhost:8080/api/eventos/5/inscripcion (sin cuerpo)
     *  - 201 Created: inscrito (devuelve la ficha, ya con un inscrito más)
     *  - 401 Unauthorized: sin token o token no válido
     *  - 404 Not Found: el evento no existe
     *  - 409 Conflict: ya está inscrito, el aforo está completo, el evento ha empezado o es suyo
     */
    @PostMapping("/{id}/inscripcion")
    public ResponseEntity<?> unirse(@RequestHeader(value = "Authorization", required = false) String cabecera,
                                    @PathVariable("id") Integer id) {
        Integer idUsuario = sesionService.usuarioDeLaCabecera(cabecera);
        if (idUsuario == null) {
            return sinSesion();
        }

        try {
            if (!inscripcionService.unirse(idUsuario, id)) {
                return noExiste();
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.ficha(id, idUsuario));
        } catch (IllegalStateException e) {
            return error(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    private ResponseEntity<ErrorDTO> sinSesion() {
        return error(HttpStatus.UNAUTHORIZED, "Hay que iniciar sesión");
    }

    private ResponseEntity<ErrorDTO> noExiste() {
        return error(HttpStatus.NOT_FOUND, "Ese evento no existe");
    }

    // Respuesta de error: el código HTTP y el motivo en JSON.
    private ResponseEntity<ErrorDTO> error(HttpStatus codigo, String motivo) {
        return ResponseEntity.status(codigo).body(new ErrorDTO(motivo));
    }
}
