package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.Inscripcion;
import com.meetroll.servidor.o3repository.entidades.InscripcionId;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla INSCRIPCION. Se usa en el Sprint 2 (unirse a un evento).
 * El segundo tipo es el de la clave primaria: aquí es InscripcionId, porque son dos columnas.
 */
public interface InscripcionRepository extends JpaRepository<Inscripcion, InscripcionId> {
}
