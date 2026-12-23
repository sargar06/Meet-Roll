package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.Lugar;
import com.meetroll.servidor.o3repository.entidades.Organizador;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla EVENTO. Las consultas de los filtros del mapa (CU-03) todavía no están.
 */
public interface EventoRepository extends JpaRepository<Evento, Integer> {

    // «Mis eventos»: los que ha creado un organizador, del más próximo al más lejano.
    // Spring lee el nombre: WHERE organizador_id = ? ORDER BY fecha_hora
    List<Evento> findByOrganizadorIdOrderByFechaHora(Integer idOrganizador);

    // ¿Hay eventos de otros organizadores en este lugar? Not significa "distinto de".
    boolean existsByLugarAndOrganizadorNot(Lugar lugar, Organizador organizador);
}
