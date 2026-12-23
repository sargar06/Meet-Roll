package com.meetroll.servidor.o3repository.entidades;

import java.io.Serializable;

/**
 * Clave primaria de INSCRIPCION: el id del usuario y el id del evento, juntos.
 * Los nombres tienen que ser los mismos que los de los atributos con @Id de Inscripcion.
 *
 * Ejemplo: inscripcionRepository.existsById(new InscripcionId(idUsuario, idEvento))
 */
public record InscripcionId(Integer usuario, Integer evento) implements Serializable {
}
