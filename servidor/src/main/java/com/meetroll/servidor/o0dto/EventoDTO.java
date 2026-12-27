package com.meetroll.servidor.o0dto;

import com.meetroll.servidor.o3repository.entidades.Evento;
import java.time.LocalDateTime;

/**
 * Datos de un evento que el servidor devuelve a los clientes (ficha del evento y «Mis eventos»).
 *
 * La ficha es pública, por eso del organizador solo lleva el id y el nombre, y no el correo.
 */
public record EventoDTO(
        Integer id,
        String titulo,
        String descripcion,
        String imagenUrl,
        LocalDateTime fechaHora,
        Integer aforo,
        TipoEventoDTO tipo,
        LugarDTO lugar,
        Integer organizadorId,
        String organizadorNombre) {

    /**
     * Constructor de conversión: crea el DTO a partir de la entidad.
     */
    public EventoDTO(Evento e) {
        this(e.getId(),
                e.getTitulo(),
                e.getDescripcion(),
                e.getImagenUrl(),
                e.getFechaHora(),
                e.getAforo(),
                new TipoEventoDTO(e.getTipo()),
                new LugarDTO(e.getLugar()),
                e.getOrganizador().getId(),
                e.getOrganizador().getNombre());
    }
}
