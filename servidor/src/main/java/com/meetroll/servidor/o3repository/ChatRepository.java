package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla CHAT. Las consultas se añaden en el Sprint 3.
 */
public interface ChatRepository extends JpaRepository<Chat, Integer> {
}
