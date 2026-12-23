package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.Lugar;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla LUGAR. Se usa en el Sprint 2 (crear eventos y filtrar el mapa).
 */
public interface LugarRepository extends JpaRepository<Lugar, Integer> {
}
