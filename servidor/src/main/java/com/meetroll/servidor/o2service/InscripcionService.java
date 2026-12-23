package com.meetroll.servidor.o2service;

import com.meetroll.servidor.o3repository.EventoRepository;
import com.meetroll.servidor.o3repository.InscripcionRepository;
import com.meetroll.servidor.o3repository.UsuarioRepository;
import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.Inscripcion;
import com.meetroll.servidor.o3repository.entidades.InscripcionId;
import com.meetroll.servidor.o3repository.entidades.Usuario;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de las inscripciones: unirse a un evento (CU-08).
 *
 * Errores: IllegalStateException -> el usuario no se puede unir (el controlador responde 409).
 */
@Service
public class InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;

    public InscripcionService(InscripcionRepository inscripcionRepository,
                              EventoRepository eventoRepository,
                              UsuarioRepository usuarioRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * CU-08. Inscribe a un usuario en un evento.
     *
     * @param idUsuario usuario que ha iniciado sesión
     * @return true si queda inscrito, o false si el evento no existe
     */
    @Transactional
    public boolean unirse(Integer idUsuario, Integer idEvento) {
        // Tiene que ser la primera consulta: bloquea la fila del evento hasta que termina la
        // transacción. Si dos personas piden la última plaza a la vez, la segunda espera aquí y,
        // cuando cuenta los inscritos, ya ve a la primera.
        Optional<Evento> encontrado = eventoRepository.findConBloqueoById(idEvento);
        if (encontrado.isEmpty()) {
            return false;
        }

        Evento evento = encontrado.get();
        boolean yaInscrito = inscripcionRepository.existsById(new InscripcionId(idUsuario, idEvento));
        long inscritos = inscripcionRepository.countByEvento(evento);
        comprobarQueSePuedeUnir(evento, idUsuario, yaInscrito, inscritos);

        Usuario usuario = usuarioRepository.findById(idUsuario).orElseThrow();
        inscripcionRepository.save(new Inscripcion(usuario, evento));
        return true;
    }

    // Sin private para poder probarlo desde InscripcionServiceTest, que está en el mismo paquete.
    void comprobarQueSePuedeUnir(Evento evento, Integer idUsuario, boolean yaInscrito, long inscritos) {
        if (evento.getOrganizador().getId().equals(idUsuario)) {
            throw new IllegalStateException("No puedes unirte a un evento que organizas tú");
        }
        if (yaInscrito) {
            throw new IllegalStateException("Ya estás inscrito en este evento");
        }
        if (!evento.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("El evento ya ha empezado");
        }
        // Sin aforo (null) no hay límite de plazas.
        if (evento.getAforo() != null && inscritos >= evento.getAforo()) {
            throw new IllegalStateException("El aforo está completo");
        }
    }
}
