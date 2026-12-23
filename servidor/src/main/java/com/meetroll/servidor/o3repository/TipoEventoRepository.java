package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.TipoEvento;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla TIPO_EVENTO. Se usa en el Sprint 2 (crear eventos y filtrar el mapa).
 */
public interface TipoEventoRepository extends JpaRepository<TipoEvento, Integer> {
}
