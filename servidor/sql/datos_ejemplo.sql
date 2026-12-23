-- Datos de ejemplo para probar y enseñar el mapa: 3 organizadores, 6 usuarios y 13 eventos.
--
-- Se ejecuta en Workbench después de schema.sql, y se puede repetir las veces que haga falta:
-- las fechas se calculan a partir del día de hoy, así que los eventos siempre son futuros.
-- Solo borra y crea las cuentas que terminan en @ejemplo.local. No toca las demás.
--
-- Con estas cuentas no se puede iniciar sesión, porque 'sin-acceso' no es una contraseña cifrada.
-- Para crear eventos o unirse a ellos hay que registrar una cuenta desde la aplicación.

USE meetroll;

-- Workbench no deja borrar filas buscándolas por una columna que no es clave (modo seguro).
SET @modo_seguro = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

-- 1. Quitar los datos de ejemplo anteriores
DELETE e FROM evento e
    JOIN usuario u ON u.id = e.organizador_id
    WHERE u.email LIKE '%@ejemplo.local';
DELETE i FROM inscripcion i
    JOIN usuario u ON u.id = i.usuario_id
    WHERE u.email LIKE '%@ejemplo.local';
DELETE FROM usuario WHERE email LIKE '%@ejemplo.local';
-- Chats de los eventos borrados: ya no son de ningún evento ni de dos usuarios.
DELETE FROM chat
    WHERE id NOT IN (SELECT chat_id FROM evento)
      AND id NOT IN (SELECT chat_id FROM participante);

SET SQL_SAFE_UPDATES = @modo_seguro;

-- 2. Organizadores: una fila en usuario y otra en organizador con el mismo id
INSERT INTO usuario (nombre, email, password_hash) VALUES ('Tienda Rol&Dados', 'tienda@ejemplo.local', 'sin-acceso');
SET @tienda = LAST_INSERT_ID();
INSERT INTO usuario (nombre, email, password_hash) VALUES ('Asociación El Dado Cúbico', 'asociacion@ejemplo.local', 'sin-acceso');
SET @asociacion = LAST_INSERT_ID();
INSERT INTO usuario (nombre, email, password_hash) VALUES ('Club La Torre', 'club@ejemplo.local', 'sin-acceso');
SET @club = LAST_INSERT_ID();
INSERT INTO organizador (usuario_id, telefono, web) VALUES (@tienda, NULL, NULL), (@asociacion, NULL, NULL), (@club, NULL, NULL);

-- 3. Usuarios que se han inscrito en algún evento
INSERT INTO usuario (nombre, email, password_hash) VALUES
    ('Ana', 'ana@ejemplo.local', 'sin-acceso'),
    ('Luis', 'luis@ejemplo.local', 'sin-acceso'),
    ('Marta', 'marta@ejemplo.local', 'sin-acceso'),
    ('Pablo', 'pablo@ejemplo.local', 'sin-acceso'),
    ('Sara', 'sara@ejemplo.local', 'sin-acceso'),
    ('Diego', 'diego@ejemplo.local', 'sin-acceso');

-- 4. Lugares. INSERT IGNORE: si el lugar ya existe, no hace nada.
INSERT IGNORE INTO lugar (nombre, direccion, ciudad, latitud, longitud) VALUES
    ('Tienda Rol&Dados', 'Calle Toledo', 'Ciudad Real', 38.990200, -3.930500),
    ('Biblioteca municipal', 'Avenida del Ferrocarril', 'Ciudad Real', 38.984600, -3.918000),
    ('Centro joven', 'Ronda de Granada', 'Ciudad Real', 38.978900, -3.932400),
    ('Centro cultural', 'Plaza de España', 'Miguelturra', 38.964100, -3.891400),
    ('Casa de cultura', 'Calle Mayor', 'Daimiel', 39.070000, -3.614000),
    ('Corral de comedias', 'Plaza Mayor', 'Almagro', 38.888900, -3.711900),
    ('Recinto ferial', 'Paseo de San Gregorio', 'Puertollano', 38.687100, -4.107300),
    ('Local La Torre', 'Calle de Atocha', 'Madrid', 40.411800, -3.699500);

SELECT id INTO @l_tienda FROM lugar WHERE nombre = 'Tienda Rol&Dados' AND direccion = 'Calle Toledo' AND ciudad = 'Ciudad Real';
SELECT id INTO @l_biblioteca FROM lugar WHERE nombre = 'Biblioteca municipal' AND direccion = 'Avenida del Ferrocarril' AND ciudad = 'Ciudad Real';
SELECT id INTO @l_joven FROM lugar WHERE nombre = 'Centro joven' AND direccion = 'Ronda de Granada' AND ciudad = 'Ciudad Real';
SELECT id INTO @l_miguelturra FROM lugar WHERE nombre = 'Centro cultural' AND direccion = 'Plaza de España' AND ciudad = 'Miguelturra';
SELECT id INTO @l_daimiel FROM lugar WHERE nombre = 'Casa de cultura' AND direccion = 'Calle Mayor' AND ciudad = 'Daimiel';
SELECT id INTO @l_almagro FROM lugar WHERE nombre = 'Corral de comedias' AND direccion = 'Plaza Mayor' AND ciudad = 'Almagro';
SELECT id INTO @l_puertollano FROM lugar WHERE nombre = 'Recinto ferial' AND direccion = 'Paseo de San Gregorio' AND ciudad = 'Puertollano';
SELECT id INTO @l_madrid FROM lugar WHERE nombre = 'Local La Torre' AND direccion = 'Calle de Atocha' AND ciudad = 'Madrid';

SELECT id INTO @manga FROM tipo_evento WHERE nombre = 'Manga y cómic';
SELECT id INTO @tcg FROM tipo_evento WHERE nombre = 'TCG';
SELECT id INTO @mesa FROM tipo_evento WHERE nombre = 'Juegos de mesa';
SELECT id INTO @wargames FROM tipo_evento WHERE nombre = 'Wargames';
SELECT id INTO @rol FROM tipo_evento WHERE nombre = 'Rol';
SELECT id INTO @otros FROM tipo_evento WHERE nombre = 'Otros';

-- 5. Eventos. Cada uno tiene su chat: se crea antes y LAST_INSERT_ID() devuelve su id.
INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @tienda, @tcg, @l_tienda, 'Torneo de Magic: The Gathering',
     'Formato estándar a cinco rondas. Hay que traer el mazo preparado. Premios para los ocho primeros.',
     TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '17:00:00'), 30);
SET @magic = LAST_INSERT_ID();

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @tienda, @mesa, @l_tienda, 'Noche de Catan',
     'Una sola mesa de cuatro jugadores. No hace falta saber jugar.',
     TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '19:30:00'), 4);
SET @catan = LAST_INSERT_ID();

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @tienda, @rol, @l_tienda, 'Iniciación a Dungeons & Dragons',
     'Partida corta para quien no ha jugado nunca. Los personajes ya están hechos.',
     TIMESTAMP(CURDATE() + INTERVAL 12 DAY, '18:00:00'), 6);
SET @dungeons = LAST_INSERT_ID();

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @tienda, @wargames, @l_tienda, 'Taller de pintura de miniaturas',
     'Pinceles y pinturas incluidos. Cada persona trae su miniatura.',
     TIMESTAMP(CURDATE() + INTERVAL 22 DAY, '11:00:00'), 10);

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @asociacion, @manga, @l_biblioteca, 'Club de lectura de manga',
     'Este mes se comenta el primer tomo de Fullmetal Alchemist.',
     TIMESTAMP(CURDATE() + INTERVAL 9 DAY, '18:30:00'), NULL);
SET @lectura = LAST_INSERT_ID();

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @asociacion, @tcg, @l_joven, 'Intercambio de cartas Pokémon',
     'Para todas las edades. Entrada libre.',
     TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '17:30:00'), NULL);

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @asociacion, @wargames, @l_miguelturra, 'Liga de Warhammer 40.000',
     'Primera jornada. Ejércitos de 1000 puntos.',
     TIMESTAMP(CURDATE() + INTERVAL 15 DAY, '10:00:00'), 16);
SET @liga = LAST_INSERT_ID();

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @asociacion, @mesa, @l_miguelturra, 'Tarde de juegos de mesa en familia',
     'Ludoteca con más de cincuenta juegos y gente que explica las reglas.',
     TIMESTAMP(CURDATE() + INTERVAL 20 DAY, '17:00:00'), 40);

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @asociacion, @otros, @l_daimiel, 'Concurso de cosplay',
     'Categorías individual y de grupo. Inscripción hasta media hora antes.',
     TIMESTAMP(CURDATE() + INTERVAL 18 DAY, '19:00:00'), 50);

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @asociacion, @rol, @l_almagro, 'Rol en vivo: la taberna del dragón',
     'Se recomienda venir con ropa de época.',
     TIMESTAMP(CURDATE() + INTERVAL 25 DAY, '20:00:00'), 25);

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @asociacion, @manga, @l_puertollano, 'Salón del manga',
     'Dos plantas con tiendas, talleres y proyecciones.',
     TIMESTAMP(CURDATE() + INTERVAL 40 DAY, '10:00:00'), 500);

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @club, @mesa, @l_madrid, 'Maratón de juegos de mesa',
     'Doce horas seguidas de partidas. Se puede entrar y salir.',
     TIMESTAMP(CURDATE() + INTERVAL 10 DAY, '11:00:00'), 80);

INSERT INTO chat () VALUES ();
INSERT INTO evento (chat_id, organizador_id, tipo_evento_id, lugar_id, titulo, descripcion, fecha_hora, aforo) VALUES
    (LAST_INSERT_ID(), @club, @rol, @l_madrid, 'Mesa abierta de La llamada de Cthulhu',
     'Aventura de una sesión para cinco investigadores.',
     TIMESTAMP(CURDATE() + INTERVAL 13 DAY, '18:00:00'), 5);

-- 6. Inscripciones. La «Noche de Catan» queda con el aforo completo.
INSERT INTO inscripcion (usuario_id, evento_id)
    SELECT id, @magic FROM usuario WHERE email IN
        ('ana@ejemplo.local', 'luis@ejemplo.local', 'marta@ejemplo.local', 'pablo@ejemplo.local', 'sara@ejemplo.local', 'diego@ejemplo.local');
INSERT INTO inscripcion (usuario_id, evento_id)
    SELECT id, @catan FROM usuario WHERE email IN
        ('ana@ejemplo.local', 'luis@ejemplo.local', 'marta@ejemplo.local', 'pablo@ejemplo.local');
INSERT INTO inscripcion (usuario_id, evento_id)
    SELECT id, @dungeons FROM usuario WHERE email IN
        ('marta@ejemplo.local', 'sara@ejemplo.local', 'diego@ejemplo.local');
INSERT INTO inscripcion (usuario_id, evento_id)
    SELECT id, @lectura FROM usuario WHERE email IN
        ('ana@ejemplo.local', 'sara@ejemplo.local');
INSERT INTO inscripcion (usuario_id, evento_id)
    SELECT id, @liga FROM usuario WHERE email IN
        ('luis@ejemplo.local', 'diego@ejemplo.local');

-- Resumen
SELECT e.titulo, t.nombre AS tipo, l.ciudad, e.fecha_hora, e.aforo,
       (SELECT COUNT(*) FROM inscripcion i WHERE i.evento_id = e.id) AS inscritos
    FROM evento e
    JOIN tipo_evento t ON t.id = e.tipo_evento_id
    JOIN lugar l ON l.id = e.lugar_id
    ORDER BY e.fecha_hora;
