# Meet&Roll

Aplicación para encontrar y organizar eventos de rol, juegos de mesa, cartas coleccionables y wargames.
Proyecto intermodular de 2º de Desarrollo de Aplicaciones Multiplataforma.

| Carpeta | Contenido |
|---|---|
| `servidor/` | API REST con Spring Boot y JPA |
| `servidor/sql/` | Esquema de MySQL, datos de ejemplo y [modelo de datos](servidor/sql/MODELO.md) |
| `servidor/postman/` | Colecciones para probar la API |
| `escritorio/` | Aplicación de escritorio con JavaFX |
| `DOCUMENTACIÓN/` | Memoria y documentación de cada sprint |

## Requisitos

- Java 21
- Maven 3.9
- MySQL 8.4

## Puesta en marcha

1. **Base de datos.** En MySQL Workbench, conectado como `root`, abrir `servidor/sql/schema.sql`, cambiar `'CAMBIAR'`
   por una contraseña y ejecutarlo, sin guardar el cambio en el archivo. Después se puede ejecutar
   `servidor/sql/datos_ejemplo.sql`, que añade trece eventos para probar el mapa.
2. **Contraseña del servidor.** Copiar `servidor/config/application.properties.example` como
   `servidor/config/application.properties` y escribir en él esa misma contraseña. Ese archivo no se sube a GitHub.
3. **Servidor.** Desde la carpeta `servidor/`:

   ```
   mvn spring-boot:run
   ```

4. **Aplicación de escritorio.** Con el servidor arrancado, desde la carpeta `escritorio/`:

   ```
   mvn javafx:run
   ```

El mapa necesita conexión a internet para mostrar las imágenes de OpenStreetMap.

## Pruebas

`mvn test`, en `servidor/` y en `escritorio/`, ejecuta las pruebas unitarias. No hace falta tener MySQL en marcha.
Las colecciones de `servidor/postman/` prueban la API completa con el servidor arrancado.

## Seguridad

- Las contraseñas se guardan cifradas con BCrypt y nunca se devuelven.
- El servidor identifica al usuario por el token de su sesión, que caduca a las 12 horas.
- Solo se admiten cinco intentos de inicio de sesión por minuto con el mismo correo.
- El servidor solo atiende al equipo en el que se ejecuta (`server.address=127.0.0.1`). Antes de exponerlo fuera de la
  red local hay que activar HTTPS.

## Licencias de terceros

- [Leaflet](https://leafletjs.com) 1.9.4, licencia BSD de 2 cláusulas (incluida en
  `escritorio/src/main/resources/com/meetroll/escritorio/mapa/leaflet/LICENSE`).
- Datos e imágenes del mapa: © colaboradores de [OpenStreetMap](https://www.openstreetmap.org/copyright), licencia ODbL.
