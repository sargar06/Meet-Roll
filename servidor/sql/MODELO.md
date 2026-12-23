# Modelo de datos

Base de datos `meetroll` en MySQL 8.4. La crea el script [`schema.sql`](schema.sql).

## 1. Diagrama entidad/relación

```mermaid
flowchart TB
    USUARIO["<b>USUARIO</b><br/><u>id</u>, nombre, email,<br/>contraseña, foto, biografía,<br/>fecha de registro"]
    ORGANIZADOR["<b>ORGANIZADOR</b><br/>teléfono, web"]
    EVENTO["<b>EVENTO</b><br/><u>id</u>, título, descripción,<br/>imagen, fecha y hora, aforo"]
    MENSAJE["<b>MENSAJE</b><br/><u>id</u>, contenido,<br/>fecha de envío"]
    TIPO["<b>TIPO DE EVENTO</b><br/><u>id</u>, nombre"]
    LUGAR["<b>LUGAR</b><br/><u>id</u>, nombre, dirección,<br/>ciudad, latitud, longitud"]
    CHAT["<b>CHAT</b><br/><u>id</u>, fecha de creación"]

    USUARIO --- esUn[/"es un"\] --- ORGANIZADOR
    ORGANIZADOR ---|"(1,1)"| organiza{"organiza"} ---|"(0,n)"| EVENTO
    USUARIO ---|"(0,n)"| inscribe{"se inscribe<br/>(fecha)"} ---|"(0,n)"| EVENTO
    USUARIO ---|"(0,2)"| participa{"participa"} ---|"(0,n)"| CHAT
    USUARIO ---|"(1,1)"| envia{"envía"} ---|"(0,n)"| MENSAJE
    EVENTO ---|"(0,n)"| esDeTipo{"es de tipo"} ---|"(1,1)"| TIPO
    EVENTO ---|"(0,n)"| celebra{"se celebra en"} ---|"(1,1)"| LUGAR
    EVENTO ---|"(0,1)"| tiene{"tiene"} ---|"(1,1)"| CHAT
    MENSAJE ---|"(0,n)"| contiene{"contiene"} ---|"(1,1)"| CHAT
```

La clave primaria de cada entidad va subrayada. El par (mínimo, máximo) junto a una entidad indica cuántas
ocurrencias de esa entidad se relacionan con una de la otra: a un evento le corresponde un organizador (1,1), y a un
organizador, entre cero y muchos eventos (0,n).

| Relación | Tipo | Descripción |
|---|---|---|
| Organizador **es un** Usuario | Subtipo | Un organizador es un usuario con datos propios (teléfono y web). No todos los usuarios son organizadores |
| Organizador **organiza** Evento | 1:N | Solo los organizadores crean eventos, y cada evento tiene un único organizador |
| Usuario **se inscribe** en Evento | N:M | Se guarda la fecha de la inscripción |
| Evento **es de tipo** Tipo de evento | N:1 | Manga y cómic, TCG, juegos de mesa, wargames, rol u otros |
| Evento **se celebra en** Lugar | N:1 | Un mismo lugar sirve para muchos eventos |
| Evento **tiene** Chat | 1:1 | Todo evento tiene un chat. Los chats privados no son de ningún evento |
| Usuario **participa** en Chat | N:M | Solo en los chats privados, que tienen dos participantes. El chat de un evento lo usan sus inscritos y su organizador |
| Chat **contiene** Mensaje | 1:N | Todos los mensajes pertenecen a un chat, sea privado o de un evento |
| Usuario **envía** Mensaje | 1:N | Todos los mensajes tienen un remitente |

## 2. Paso a tablas

Las siete entidades y las dos relaciones N:M dan lugar a nueve tablas.

| En el diagrama E/R | En MySQL |
|---|---|
| Subtipo: Organizador es un Usuario | Tabla `organizador`. Su clave primaria, `usuario_id`, es también clave foránea a `usuario` |
| Relación 1:N | Clave foránea en la tabla del lado N. Por ejemplo, `evento.lugar_id` |
| Relación N:M | Tabla intermedia (`inscripcion` y `participante`) con las dos claves foráneas como clave primaria |
| Relación 1:1: Evento tiene Chat | `evento.chat_id`, clave foránea con `UNIQUE`. Está en `evento` y no en `chat` para que nunca quede vacía: todo evento tiene chat, pero no todo chat es de un evento |

## 3. Diagrama relacional

```mermaid
erDiagram
    usuario ||--o| organizador : "puede ser"
    organizador ||--o{ evento : "organiza"
    tipo_evento ||--o{ evento : "clasifica"
    lugar ||--o{ evento : "acoge"
    usuario ||--o{ inscripcion : "hace"
    evento ||--o{ inscripcion : "recibe"
    evento |o--|| chat : "tiene"
    usuario ||--o{ participante : "es"
    participante }o--|| chat : "participa en"
    usuario ||--o{ mensaje : "envía"
    mensaje }o--|| chat : "pertenece a"

    usuario {
        INT id PK
        VARCHAR nombre
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR foto_url "NULL"
        VARCHAR bio "NULL"
        DATETIME fecha_registro
    }
    organizador {
        INT usuario_id PK, FK
        VARCHAR telefono "NULL"
        VARCHAR web "NULL"
    }
    tipo_evento {
        INT id PK
        VARCHAR nombre UK
    }
    lugar {
        INT id PK
        VARCHAR nombre
        VARCHAR direccion
        VARCHAR ciudad
        DECIMAL latitud
        DECIMAL longitud
    }
    chat {
        INT id PK
        DATETIME fecha_creacion
    }
    evento {
        INT id PK
        INT organizador_id FK
        INT tipo_evento_id FK
        INT lugar_id FK
        INT chat_id FK, UK
        VARCHAR titulo
        TEXT descripcion "NULL"
        VARCHAR imagen_url "NULL"
        DATETIME fecha_hora
        INT aforo "NULL"
    }
    inscripcion {
        INT usuario_id PK, FK
        INT evento_id PK, FK
        DATETIME fecha_inscripcion
    }
    participante {
        INT chat_id PK, FK
        INT usuario_id PK, FK
    }
    mensaje {
        INT id PK
        INT chat_id FK
        INT remitente_id FK
        TEXT contenido
        DATETIME fecha_envio
    }
```

PK: clave primaria. FK: clave foránea. UK: valor único. `NULL`: columna que puede quedar vacía. En `lugar`, además,
no se puede repetir la combinación de nombre, dirección y ciudad.

## 4. Reglas

### Las que cumple la base de datos

| Regla | Restricción |
|---|---|
| No hay dos usuarios con el mismo correo | `UNIQUE` en `usuario.email` |
| Solo un organizador puede tener eventos | `evento.organizador_id` apunta a `organizador`, no a `usuario` |
| Un usuario no se inscribe dos veces en el mismo evento | Clave primaria (`usuario_id`, `evento_id`) |
| Cada evento tiene su propio chat | `UNIQUE` en `evento.chat_id` |
| No se repite un lugar | `UNIQUE` (`nombre`, `direccion`, `ciudad`) |
| El aforo es mayor que cero, o `NULL` si no hay límite de plazas | `CHECK` en `evento.aforo` |
| La latitud está entre −90 y 90, y la longitud, entre −180 y 180 | `CHECK` en `lugar` |
| Al borrar un evento se borran sus inscripciones; al borrar un chat, sus participantes y sus mensajes | `ON DELETE CASCADE` |

### Las que comprueba el servidor

Las restricciones de las tablas no bastan, porque estas reglas dependen de varias filas o de quién hace la petición:

- Un evento no admite más inscripciones que plazas (Sprint 2).
- Al borrar un evento se borra también su chat (Sprint 2). La clave foránea está en `evento`, y `ON DELETE CASCADE` solo
  actúa en el otro sentido.
- Un chat privado tiene dos participantes distintos, y solo hay un chat por pareja (Sprint 3).
- En el chat de un evento escriben sus inscritos y su organizador; en uno privado, sus dos participantes (Sprint 3).

## 5. Normalización

- **Primera forma normal.** Cada columna guarda un solo valor.
- **Segunda forma normal.** Solo `inscripcion` tiene una clave compuesta y otra columna: `fecha_inscripcion` depende
  del usuario y del evento a la vez.
- **Tercera forma normal.** Los datos del lugar y el nombre del tipo están en sus tablas, no repetidos en cada evento.
