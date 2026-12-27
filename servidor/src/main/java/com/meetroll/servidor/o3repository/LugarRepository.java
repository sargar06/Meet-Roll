package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.Lugar;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla LUGAR.
 */
public interface LugarRepository extends JpaRepository<Lugar, Integer> {

    // Para no guardar dos veces el mismo sitio. Son las tres columnas del UNIQUE de schema.sql.
    Optional<Lugar> findByNombreAndDireccionAndCiudad(String nombre, String direccion, String ciudad);
}
