package com.meetroll.servidor.o2service;

import com.meetroll.servidor.o0dto.DatosEventoDTO;
import com.meetroll.servidor.o0dto.EventoDTO;
import com.meetroll.servidor.o0dto.LugarDTO;
import com.meetroll.servidor.o0dto.TipoEventoDTO;
import com.meetroll.servidor.o3repository.EventoRepository;
import com.meetroll.servidor.o3repository.InscripcionRepository;
import com.meetroll.servidor.o3repository.LugarRepository;
import com.meetroll.servidor.o3repository.OrganizadorRepository;
import com.meetroll.servidor.o3repository.TipoEventoRepository;
import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.Lugar;
import com.meetroll.servidor.o3repository.entidades.Organizador;
import com.meetroll.servidor.o3repository.entidades.TipoEvento;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de los eventos: crear (CU-05), editar (CU-06) y eliminar (CU-07).
 *
 * Errores:
 *  - IllegalArgumentException -> los datos no son válidos (el controlador responde 400).
 *  - SecurityException        -> el usuario no tiene permiso (el controlador responde 403).
 *  - IllegalStateException    -> el aforo no llega para los que ya están inscritos (el controlador responde 409).
 *
 * @Transactional: todo lo que hace el método en la base de datos es una sola transacción.
 * Spring la abre al empezar y la confirma al terminar, como begin() y commit() en los
 * JpaController de clase. Si el método lanza una de estas excepciones, no se guarda nada.
 */
@Service
public class EventoService {

    private final EventoRepository eventoRepository;
    private final OrganizadorRepository organizadorRepository;
    private final TipoEventoRepository tipoEventoRepository;
    private final LugarRepository lugarRepository;
    private final InscripcionRepository inscripcionRepository;

    public EventoService(EventoRepository eventoRepository,
                         OrganizadorRepository organizadorRepository,
                         TipoEventoRepository tipoEventoRepository,
                         LugarRepository lugarRepository,
                         InscripcionRepository inscripcionRepository) {
        this.eventoRepository = eventoRepository;
        this.organizadorRepository = organizadorRepository;
        this.tipoEventoRepository = tipoEventoRepository;
        this.lugarRepository = lugarRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    /**
     * Devuelve los tipos de evento que se pueden elegir.
     */
    public List<TipoEventoDTO> listarTipos() {
        return tipoEventoRepository.findAllByOrderById()
                .stream()
                .map(TipoEventoDTO::new)
                .toList();
    }

    /**
     * «Mis eventos». Devuelve los eventos que ha creado un usuario.
     * Si no es organizador, la lista está vacía.
     */
    public List<EventoDTO> misEventos(Integer idUsuario) {
        return eventoRepository.findByOrganizadorIdOrderByFechaHora(idUsuario)
                .stream()
                .map(EventoDTO::new)
                .toList();
    }

    /**
     * Devuelve los datos de un evento, o null si no existe.
     */
    public EventoDTO obtener(Integer idEvento) {
        Optional<Evento> encontrado = eventoRepository.findById(idEvento);
        if (encontrado.isEmpty()) {
            return null;
        }
        return new EventoDTO(encontrado.get());
    }

    /**
     * CU-05. Crea un evento.
     *
     * @param idUsuario usuario que ha iniciado sesión: será el organizador del evento
     * @return el evento guardado, ya con su id
     */
    @Transactional
    public EventoDTO crear(Integer idUsuario, DatosEventoDTO datos) {
        // 1. Solo los organizadores tienen fila en la tabla organizador.
        Optional<Organizador> organizador = organizadorRepository.findById(idUsuario);
        if (organizador.isEmpty()) {
            throw new SecurityException("Solo los organizadores pueden crear eventos");
        }

        // 2. Comprobar los datos
        comprobarDatos(datos);

        // 3. Crear la entidad y guardarla. Su chat se guarda a la vez (cascade en Evento).
        Evento evento = new Evento();
        evento.setOrganizador(organizador.get());
        copiarDatos(datos, evento);

        return new EventoDTO(eventoRepository.save(evento));
    }

    /**
     * CU-06. Cambia los datos de un evento.
     *
     * @return el evento actualizado, o null si no existe
     */
    @Transactional
    public EventoDTO editar(Integer idUsuario, Integer idEvento, DatosEventoDTO datos) {
        Optional<Evento> encontrado = eventoRepository.findById(idEvento);
        if (encontrado.isEmpty()) {
            return null;
        }

        Evento evento = encontrado.get();
        comprobarCreador(evento, idUsuario);
        comprobarDatos(datos);

        long inscritos = inscripcionRepository.countByEvento(evento);
        if (datos.aforo() != null && datos.aforo() < inscritos) {
            throw new IllegalStateException("El aforo no puede ser menor que el número de inscritos (" + inscritos + ")");
        }

        copiarDatos(datos, evento);
        return new EventoDTO(eventoRepository.save(evento));
    }

    /**
     * CU-07. Elimina un evento con su chat, sus mensajes y sus inscripciones.
     *
     * Hibernate borra el evento y su chat (cascade en Evento). MySQL borra las inscripciones del
     * evento y los mensajes del chat (ON DELETE CASCADE en schema.sql).
     *
     * @return true si se ha eliminado, o false si no existe
     */
    @Transactional
    public boolean eliminar(Integer idUsuario, Integer idEvento) {
        Optional<Evento> encontrado = eventoRepository.findById(idEvento);
        if (encontrado.isEmpty()) {
            return false;
        }

        Evento evento = encontrado.get();
        comprobarCreador(evento, idUsuario);

        eventoRepository.delete(evento);
        return true;
    }

    // Un evento solo lo puede editar o eliminar el organizador que lo creó.
    private void comprobarCreador(Evento evento, Integer idUsuario) {
        // equals y no ==, porque son objetos Integer.
        if (!evento.getOrganizador().getId().equals(idUsuario)) {
            throw new SecurityException("Solo puede hacerlo el organizador que creó el evento");
        }
    }

    // Sin private para poder probarlo desde EventoServiceTest, que está en el mismo paquete.
    void comprobarDatos(DatosEventoDTO datos) {
        if (datos.titulo() == null || datos.titulo().isBlank() || datos.titulo().length() > 150) {
            throw new IllegalArgumentException("El título es obligatorio y tiene como máximo 150 caracteres");
        }
        if (datos.descripcion() != null && datos.descripcion().length() > 2000) {
            throw new IllegalArgumentException("La descripción tiene como máximo 2000 caracteres");
        }
        if (datos.imagenUrl() != null && datos.imagenUrl().length() > 255) {
            throw new IllegalArgumentException("La dirección de la imagen tiene como máximo 255 caracteres");
        }
        if (datos.fechaHora() == null || !datos.fechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha del evento tiene que ser futura");
        }
        if (datos.aforo() != null && datos.aforo() < 1) {
            throw new IllegalArgumentException("El aforo tiene que ser mayor que cero");
        }
        if (datos.tipoId() == null) {
            throw new IllegalArgumentException("El tipo de evento es obligatorio");
        }
        comprobarLugar(datos.lugar());
    }

    private void comprobarLugar(LugarDTO lugar) {
        if (lugar == null || lugar.latitud() == null || lugar.longitud() == null) {
            throw new IllegalArgumentException("Hay que seleccionar un punto en el mapa");
        }

        double latitud = lugar.latitud().doubleValue();
        double longitud = lugar.longitud().doubleValue();
        if (latitud < -90 || latitud > 90 || longitud < -180 || longitud > 180) {
            throw new IllegalArgumentException("Las coordenadas del lugar no son válidas");
        }

        if (lugar.nombre() == null || lugar.nombre().isBlank() || lugar.nombre().length() > 100) {
            throw new IllegalArgumentException("El nombre del lugar es obligatorio y tiene como máximo 100 caracteres");
        }
        if (lugar.direccion() == null || lugar.direccion().isBlank() || lugar.direccion().length() > 200) {
            throw new IllegalArgumentException("La dirección es obligatoria y tiene como máximo 200 caracteres");
        }
        if (lugar.ciudad() == null || lugar.ciudad().isBlank() || lugar.ciudad().length() > 100) {
            throw new IllegalArgumentException("La ciudad es obligatoria y tiene como máximo 100 caracteres");
        }
    }

    // Pasa los datos recibidos a la entidad. Lo usan crear y editar.
    private void copiarDatos(DatosEventoDTO datos, Evento evento) {
        Optional<TipoEvento> tipo = tipoEventoRepository.findById(datos.tipoId());
        if (tipo.isEmpty()) {
            throw new IllegalArgumentException("Ese tipo de evento no existe");
        }

        evento.setTipo(tipo.get());
        evento.setLugar(buscarOCrearLugar(datos.lugar(), evento.getOrganizador()));
        evento.setTitulo(datos.titulo().trim());
        evento.setDescripcion(datos.descripcion());
        evento.setImagenUrl(datos.imagenUrl());
        evento.setFechaHora(datos.fechaHora());
        evento.setAforo(datos.aforo());
    }

    /**
     * Devuelve el lugar del evento. Si ya hay uno guardado con el mismo nombre, dirección y ciudad,
     * usa ese; si no, lo crea.
     */
    private Lugar buscarOCrearLugar(LugarDTO datos, Organizador organizador) {
        String nombre = datos.nombre().trim();
        String direccion = datos.direccion().trim();
        String ciudad = datos.ciudad().trim();

        Optional<Lugar> encontrado = lugarRepository.findByNombreAndDireccionAndCiudad(nombre, direccion, ciudad);
        if (encontrado.isEmpty()) {
            return lugarRepository.save(new Lugar(nombre, direccion, ciudad, datos.latitud(), datos.longitud()));
        }

        // El punto del mapa solo se puede corregir si ningún otro organizador tiene eventos allí:
        // así nadie mueve los eventos de otro.
        Lugar lugar = encontrado.get();
        if (!eventoRepository.existsByLugarAndOrganizadorNot(lugar, organizador)) {
            lugar.setLatitud(datos.latitud());
            lugar.setLongitud(datos.longitud());
        }
        return lugarRepository.save(lugar);
    }
}
