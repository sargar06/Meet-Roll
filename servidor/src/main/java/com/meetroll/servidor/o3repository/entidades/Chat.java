package com.meetroll.servidor.o3repository.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa una fila de la tabla CHAT. Todos los mensajes pertenecen a un chat.
 *
 * Hay dos clases de chat:
 *  - De un evento: se crea a la vez que el evento (ver Evento). Lo usan sus inscritos y su
 *    organizador, así que su lista de participantes está vacía.
 *  - Privado: tiene dos participantes. Que sean exactamente dos lo comprobará el servicio
 *    del chat (Sprint 3).
 */
@Entity
@Table(name = "chat")
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // Relación N:M: un chat tiene varios usuarios y un usuario está en varios chats.
    // En la base de datos es la tabla participante. Como solo tiene las dos claves foráneas,
    // no necesita una clase propia: Hibernate inserta y borra sus filas a partir de esta lista.
    @ManyToMany
    @JoinTable(name = "participante",
            joinColumns = @JoinColumn(name = "chat_id"),
            inverseJoinColumns = @JoinColumn(name = "usuario_id"))
    private List<Usuario> participantes = new ArrayList<>();

    public Chat() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public List<Usuario> getParticipantes() {
        return participantes;
    }

    public void setParticipantes(List<Usuario> participantes) {
        this.participantes = participantes;
    }
}
