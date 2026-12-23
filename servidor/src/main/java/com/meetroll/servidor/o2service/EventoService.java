package com.meetroll.servidor.o2service;

import com.meetroll.servidor.o0dto.DatosEventoDTO;
import com.meetroll.servidor.o0dto.EventoDTO;
import com.meetroll.servidor.o0dto.FichaDTO;
import com.meetroll.servidor.o0dto.FiltroEventosDTO;
import com.meetroll.servidor.o0dto.LugarDTO;
import com.meetroll.servidor.o0dto.TipoEventoDTO;
import com.meetroll.servidor.o3repository.EventoRepository;
import com.meetroll.servidor.o3repository.InscripcionRepository;
import com.meetroll.servidor.o3repository.LugarRepository;
import com.meetroll.servidor.o3repository.OrganizadorRepository;
import com.meetroll.servidor.o3repository.TipoEventoRepository;
import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.InscripcionId;
import com.meetroll.servidor.o3repository.entidades.Lugar;
import com.meetroll.servidor.o3repository.entidades.Organizador;
import com.meetroll.servidor.o3repository.entidades.TipoEvento;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de los eventos: mapa con filtros (CU-03), crear (CU-05), editar (CU-06) y eliminar (CU-07).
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
     * CU-03. Devuelve los próximos eventos que cumplen los filtros, del más próximo al más lejano.
     */
    public List<EventoDTO> buscar(FiltroEventosDTO filtro) {
        comprobarFiltro(filtro);

        // La base de datos descarta los eventos que ya han empezado. El resto de filtros se aplica aquí.
        return eventoRepository.findByFechaHoraAfterOrderByFechaHora(LocalDateTime.now())
                .stream()
                .filter(evento -> cumple(evento, filtro))
                .map(EventoDTO::new)
                .toList();
    }

    /**
     * Ficha de un evento: sus datos, cuántos inscritos tiene y si el usuario es uno de ellos.
     *
     * @param idUsuario usuario que ha iniciado sesión, o null si es un visitante
     * @return la ficha, o null si el evento no existe
     */
    public FichaDTO ficha(Integer idEvento, Integer idUsuario) {
        Optional<Evento> encontrado = eventoRepository.findById(idEvento);
        if (encontrado.isEmpty()) {
            return null;
        }

        Evento evento = encontrado.get();
        long inscritos = inscripcionRepository.countByEvento(evento);
        boolean inscrito = idUsuario != null
                && inscripcionRepository.existsById(new InscripcionId(idUsuario, idEvento));
        return new FichaDTO(new EventoDTO(evento), inscritos, inscrito);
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
        // Con bloqueo: nadie se puede inscribir mientras se comprueba y se cambia el aforo.
        Optional<Evento> encontrado = eventoRepository.findConBloqueoById(idEvento);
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
        if (datos.imagenUrl() != null && !Direcciones.esWeb(datos.imagenUrl())) {
            throw new IllegalArgumentException("La dirección de la imagen tiene que empezar por http:// o https://");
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

    // También sin private, por la misma razón.
    void comprobarFiltro(FiltroEventosDTO filtro) {
        if (filtro.desde() != null && filtro.hasta() != null && filtro.hasta().isBefore(filtro.desde())) {
            throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial");
        }

        if (filtro.radioKm() != null) {
            // Se comprueba con ! para rechazar también el valor NaN, que no es mayor ni menor que nada.
            if (!(filtro.radioKm() > 0)) {
                throw new IllegalArgumentException("La distancia tiene que ser mayor que cero");
            }
            if (filtro.latitud() == null || filtro.longitud() == null) {
                throw new IllegalArgumentException("Para filtrar por distancia hace falta una ubicación");
            }
            if (!coordenadasValidas(filtro.latitud(), filtro.longitud())) {
                throw new IllegalArgumentException("Las coordenadas de la ubicación no son válidas");
            }
        }
    }

    // Comprueba si un evento cumple todos los filtros. Los que están a null no se aplican.
    boolean cumple(Evento evento, FiltroEventosDTO filtro) {
        if (filtro.tipoId() != null && !filtro.tipoId().equals(evento.getTipo().getId())) {
            return false;
        }

        // Se comparan días completos: "hasta el 7" incluye los eventos del día 7 por la noche.
        LocalDate dia = evento.getFechaHora().toLocalDate();
        if (filtro.desde() != null && dia.isBefore(filtro.desde())) {
            return false;
        }
        if (filtro.hasta() != null && dia.isAfter(filtro.hasta())) {
            return false;
        }

        if (filtro.texto() != null && !simplificar(evento.getTitulo()).contains(simplificar(filtro.texto()))) {
            return false;
        }

        if (filtro.radioKm() != null) {
            Lugar lugar = evento.getLugar();
            double distancia = Distancias.enKm(filtro.latitud(), filtro.longitud(),
                    lugar.getLatitud().doubleValue(), lugar.getLongitud().doubleValue());
            return distancia <= filtro.radioKm();
        }
        return true;
    }

    // Quita las tildes y las mayúsculas para comparar: "Día del Cómic" -> "dia del comic".
    // NFD separa cada letra de su tilde, y replaceAll borra las tildes sueltas (\p{M}).
    private String simplificar(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }

    private boolean coordenadasValidas(double latitud, double longitud) {
        return latitud >= -90 && latitud <= 90 && longitud >= -180 && longitud <= 180;
    }

    private void comprobarLugar(LugarDTO lugar) {
        if (lugar == null || lugar.latitud() == null || lugar.longitud() == null) {
            throw new IllegalArgumentException("Hay que seleccionar un punto en el mapa");
        }
        if (!coordenadasValidas(lugar.latitud().doubleValue(), lugar.longitud().doubleValue())) {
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
