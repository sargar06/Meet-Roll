package com.meetroll.servidor.o0dto;

/**
 * Datos del perfil que el usuario puede cambiar (CU-04).
 * El correo y el rol de organizador no se cambian desde el perfil.
 *
 * Ejemplo de JSON: { "nombre": "Ana", "fotoUrl": null, "bio": "Juego a Catan y a Magic" }
 *
 * telefono y web solo se guardan si el usuario es organizador. Si no vienen en el JSON, son null.
 * Ejemplo: { "nombre": "Rol&Dados", "bio": null, "telefono": "926000000", "web": "https://roldados.example" }
 */
public record PerfilDTO(String nombre, String fotoUrl, String bio, String telefono, String web) {
}
