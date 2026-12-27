package com.meetroll.servidor.o3repository.entidades;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pruebas de la relación 1:1 entre un evento y su chat.
 */
class EventoTest {

    @Test
    void unEventoNuevoYaTieneSuChatSinParticipantes() {
        Evento evento = new Evento();

        assertNotNull(evento.getChat());
        assertTrue(evento.getChat().getParticipantes().isEmpty());
    }

    @Test
    void cadaEventoTieneUnChatDistinto() {
        assertNotSame(new Evento().getChat(), new Evento().getChat());
    }
}
