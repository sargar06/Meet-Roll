package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.Lugar;
import com.meetroll.servidor.o3repository.entidades.Organizador;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/**
 * Acceso a la tabla EVENTO.
 *
 * @EntityGraph: trae en la misma consulta (con JOIN) los datos de esas tablas. Sin él, Hibernate
 * haría una consulta para la lista y después otra más por cada organizador, tipo y lugar.
 */
public interface EventoRepository extends JpaRepository<Evento, Integer> {

    // Eventos del mapa (CU-03): los que no han empezado, del más próximo al más lejano.
    // Spring lee el nombre: WHERE fecha_hora > ? ORDER BY fecha_hora
    @EntityGraph(attributePaths = {"organizador", "tipo", "lugar"})
    List<Evento> findByFechaHoraAfterOrderByFechaHora(LocalDateTime momento);

    // «Mis eventos»: los que ha creado un organizador.
    // WHERE organizador_id = ? ORDER BY fecha_hora
    @EntityGraph(attributePaths = {"organizador", "tipo", "lugar"})
    List<Evento> findByOrganizadorIdOrderByFechaHora(Integer idOrganizador);

    // Como findById, pero bloquea la fila hasta que termina la transacción (SELECT ... FOR UPDATE):
    // si otra petición quiere bloquear el mismo evento, espera. "ConBloqueo" es solo descriptivo,
    // Spring no tiene en cuenta lo que hay entre find y By.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Evento> findConBloqueoById(Integer id);

    // ¿Hay eventos de otros organizadores en este lugar? Not significa "distinto de".
    boolean existsByLugarAndOrganizadorNot(Lugar lugar, Organizador organizador);
}
