package com.meetroll.servidor.o3repository.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * Entidad que representa una fila de la tabla ORGANIZADOR: un usuario que puede crear eventos
 * (tienda, asociación o particular).
 *
 * Hereda de Usuario: el nombre, el correo y el resto de datos están en la tabla usuario, y aquí
 * solo los que son propios de un organizador. Al guardar un Organizador, Hibernate inserta una
 * fila en cada tabla con el mismo id.
 */
@Entity
@Table(name = "organizador")
@PrimaryKeyJoinColumn(name = "usuario_id") // clave primaria de esta tabla y clave foránea a usuario.id
public class Organizador extends Usuario {

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "web")
    private String web;

    public Organizador() {
    }

    public Organizador(String nombre, String email, String passwordHash) {
        super(nombre, email, passwordHash);
    }

    @Override
    public boolean isOrganizador() {
        return true;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getWeb() {
        return web;
    }

    public void setWeb(String web) {
        this.web = web;
    }
}
