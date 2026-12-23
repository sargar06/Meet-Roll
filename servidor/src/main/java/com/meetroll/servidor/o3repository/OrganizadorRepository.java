package com.meetroll.servidor.o3repository;

import com.meetroll.servidor.o3repository.entidades.Organizador;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a los organizadores (tablas USUARIO y ORGANIZADOR). Se usa en el Sprint 2 (crear eventos).
 */
public interface OrganizadorRepository extends JpaRepository<Organizador, Integer> {
}
