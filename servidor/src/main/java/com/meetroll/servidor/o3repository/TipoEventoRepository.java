package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.TipoEvento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla TIPO_EVENTO.
 */
public interface TipoEventoRepository extends JpaRepository<TipoEvento, Integer> {

    // Todos los tipos, en el orden en que los inserta schema.sql («Otros» es el último).
    List<TipoEvento> findAllByOrderById();
}
