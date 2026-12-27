-- =====================================================================
-- Meet&Roll - Base de datos (MySQL 8.4)
--
-- Crea la base de datos, un usuario para la aplicación y las 9 tablas.
-- Se ejecuta una sola vez, conectado como root.
-- Los diagramas y la explicación de cada tabla están en MODELO.md.
--
-- SI LA BASE DE DATOS YA EXISTE hay que borrarla antes con
--     DROP DATABASE meetroll;
-- Se pierden los datos guardados. El usuario meetroll conserva su contraseña,
-- así que no hay que cambiar nada más en este archivo.
--
-- SI ES LA PRIMERA VEZ, cambia 'CAMBIAR' (más abajo) por la contraseña
-- que quieras para el usuario meetroll. No subas esa contraseña a GitHub.
-- =====================================================================

-- 1. Base de datos.
--    utf8mb4 permite guardar cualquier carácter (tildes, ñ, emojis).
CREATE DATABASE IF NOT EXISTS meetroll
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

-- 2. Usuario de la aplicación.
--    El servidor no se conecta como root: usa este usuario, que solo puede
--    leer, insertar, modificar y borrar filas de la base meetroll.
--    No puede borrar tablas ni tocar otras bases de datos.
CREATE USER IF NOT EXISTS 'meetroll'@'localhost' IDENTIFIED BY 'CAMBIAR';
GRANT SELECT, INSERT, UPDATE, DELETE ON meetroll.* TO 'meetroll'@'localhost';

USE meetroll;

-- 3. Tablas.
--    Se crean en este orden porque cada tabla solo puede apuntar (FOREIGN KEY)
--    a tablas que ya existan.

-- Usuarios registrados.
CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,          -- nunca la contraseña en claro
    foto_url VARCHAR(255),
    bio VARCHAR(500),
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Usuarios que pueden crear eventos (tienda, asociación o particular).
-- Un organizador es un usuario: su clave primaria es la del usuario.
-- ON DELETE CASCADE: si se borra el usuario, se borra también esta fila.
CREATE TABLE organizador (
    usuario_id INT PRIMARY KEY,
    telefono VARCHAR(20),
    web VARCHAR(255),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- Tipos de evento. Para añadir uno basta con insertar otra fila.
CREATE TABLE tipo_evento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

-- Sitios donde se celebran los eventos. Un mismo sitio sirve para muchos eventos.
-- latitud y longitud con 6 decimales (precisión de ~10 cm).
CREATE TABLE lugar (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    latitud DECIMAL(9,6) NOT NULL,
    longitud DECIMAL(9,6) NOT NULL,
    UNIQUE (nombre, direccion, ciudad),
    CONSTRAINT chk_lugar_latitud CHECK (latitud BETWEEN -90 AND 90),
    CONSTRAINT chk_lugar_longitud CHECK (longitud BETWEEN -180 AND 180)
);

-- Chats. Un chat es de un evento (evento.chat_id apunta a él) o privado entre
-- dos usuarios (tabla participante).
CREATE TABLE chat (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Eventos del mapa.
--   - organizador_id apunta a organizador, no a usuario: MySQL rechaza un evento
--     creado por alguien que no es organizador.
--   - chat_id es UNIQUE: cada evento tiene su propio chat.
--   - aforo puede ser NULL: evento sin límite de plazas.
CREATE TABLE evento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    organizador_id INT NOT NULL,
    tipo_evento_id INT NOT NULL,
    lugar_id INT NOT NULL,
    chat_id INT NOT NULL UNIQUE,
    titulo VARCHAR(150) NOT NULL,
    descripcion TEXT,
    imagen_url VARCHAR(255),
    fecha_hora DATETIME NOT NULL,
    aforo INT,
    FOREIGN KEY (organizador_id) REFERENCES organizador(usuario_id),
    FOREIGN KEY (tipo_evento_id) REFERENCES tipo_evento(id),
    FOREIGN KEY (lugar_id) REFERENCES lugar(id),
    FOREIGN KEY (chat_id) REFERENCES chat(id),
    CONSTRAINT chk_evento_aforo CHECK (aforo > 0)
);

-- Qué usuario se ha unido a qué evento.
-- La clave primaria son las dos columnas: nadie puede apuntarse dos veces al mismo evento.
-- ON DELETE CASCADE: al borrar un evento se borran sus inscripciones.
CREATE TABLE inscripcion (
    usuario_id INT NOT NULL,
    evento_id INT NOT NULL,
    fecha_inscripcion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (usuario_id, evento_id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    FOREIGN KEY (evento_id) REFERENCES evento(id) ON DELETE CASCADE
);

-- Los dos usuarios de cada chat privado.
-- El chat de un evento no tiene filas aquí: lo usan sus inscritos y su organizador.
CREATE TABLE participante (
    chat_id INT NOT NULL,
    usuario_id INT NOT NULL,
    PRIMARY KEY (chat_id, usuario_id),
    FOREIGN KEY (chat_id) REFERENCES chat(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

-- Mensajes de todos los chats, privados y de evento.
-- ON DELETE CASCADE: al borrar un chat se borran sus mensajes.
CREATE TABLE mensaje (
    id INT AUTO_INCREMENT PRIMARY KEY,
    chat_id INT NOT NULL,
    remitente_id INT NOT NULL,
    contenido TEXT NOT NULL,
    fecha_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (chat_id) REFERENCES chat(id) ON DELETE CASCADE,
    FOREIGN KEY (remitente_id) REFERENCES usuario(id)
);

-- 4. Datos iniciales: los tipos de evento que aparecen en los filtros del mapa.
INSERT INTO tipo_evento (nombre) VALUES
    ('Manga y cómic'),
    ('TCG'),
    ('Juegos de mesa'),
    ('Wargames'),
    ('Rol'),
    ('Otros');
