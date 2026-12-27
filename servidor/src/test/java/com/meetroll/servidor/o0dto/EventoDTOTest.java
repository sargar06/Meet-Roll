package com.meetroll.servidor.o0dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.meetroll.servidor.o3repository.entidades.Evento;
import com.meetroll.servidor.o3repository.entidades.Lugar;
import com.meetroll.servidor.o3repository.entidades.Organizador;
import com.meetroll.servidor.o3repository.entidades.TipoEvento;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la conversión de Evento a EventoDTO.
 */
class EventoDTOTest {

    private Evento crearEvento() {
        Organizador tienda = new Organizador("Rol&Dados", "tienda@correo.es", "hash");
        tienda.setId(7);

        TipoEvento tipo = new TipoEvento();
        tipo.setId(3);
        tipo.setNombre("Juegos de mesa");

        Evento evento = new Evento();
        evento.setOrganizador(tienda);
        evento.setTipo(tipo);
        evento.setLugar(new Lugar("Rol&Dados", "Calle Mayor 1", "Ciudad Real",
                new BigDecimal("38.986100"), new BigDecimal("-3.927300")));
        evento.setTitulo("Torneo de Catan");
        return evento;
    }

    @Test
    void incluyeElTipoElLugarYElOrganizador() {
        EventoDTO dto = new EventoDTO(crearEvento());

        assertEquals("Torneo de Catan", dto.titulo());
        assertEquals("Juegos de mesa", dto.tipo().nombre());
        assertEquals("Ciudad Real", dto.lugar().ciudad());
        assertEquals(7, dto.organizadorId());
        assertEquals("Rol&Dados", dto.organizadorNombre());
    }

    @Test
    void noIncluyeElCorreoDelOrganizador() {
        EventoDTO dto = new EventoDTO(crearEvento());

        assertFalse(dto.toString().contains("tienda@correo.es"));
    }
}
