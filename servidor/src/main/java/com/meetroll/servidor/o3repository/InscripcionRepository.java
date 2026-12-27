package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.Inscripcion;
import com.meetroll.servidor.o3repository.entidades.InscripcionId;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla INSCRIPCION.
 * El segundo tipo es el de la clave primaria: aquí es InscripcionId, porque son dos columnas.
 */
public interface InscripcionRepository extends JpaRepository<Inscripcion, InscripcionId> {

    // Número de inscritos en un evento.
    long countByEvento(Evento evento);
}
