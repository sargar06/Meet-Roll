package com.meetroll.escritorio.o4repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meetroll.escritorio.o0dto.DatosEventoDTO;
import com.meetroll.escritorio.o0dto.FichaDTO;
import com.meetroll.escritorio.o0dto.LugarDTO;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la comunicación con el servidor.
 *
 * En lugar del servidor de Meet&Roll se usa uno muy pequeño que viene con Java (HttpServer): guarda
 * lo que recibe y responde lo que indica cada test. Así no hacen falta ni Spring ni MySQL.
 */
class ClienteApiTest {

    private final ClienteApi api = new ClienteApi();
    private HttpServer servidor;

    // Lo último que ha recibido el servidor. volatile: las escribe el hilo del servidor.
    private volatile String peticion;
    private volatile String autorizacion;
    private volatile String cuerpo;

    // Lo que va a responder
    private volatile int codigo = 200;
    private volatile String respuesta = "{}";

    @BeforeEach
    void arrancarServidor() throws IOException {
        // Solo acepta conexiones de este equipo (loopback). Puerto 0: uno cualquiera que esté libre.
        servidor = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        servidor.createContext("/", this::responder);
        servidor.start();
        System.setProperty("servidor.url", "http://127.0.0.1:" + servidor.getAddress().getPort());
    }

    @AfterEach
    void pararServidor() {
        servidor.stop(0);
        System.clearProperty("servidor.url");
        ClienteApi.setToken(null);
    }

    @Test
    void enviaElTokenSoloSiHaySesion() throws ApiException {
        api.get("/api/eventos/5", FichaDTO.class);
        assertEquals("GET /api/eventos/5", peticion);
        assertNull(autorizacion);

        ClienteApi.setToken("abc");
        api.get("/api/eventos/5", FichaDTO.class);
        assertEquals("Bearer abc", autorizacion);
    }

    @Test
    void convierteElJsonEnUnDto() throws ApiException {
        respuesta = """
                {"evento": {"id": 5, "titulo": "Día del Cómic", "fechaHora": "2027-03-06T17:00:00", "aforo": null,
                            "datoNuevo": "no está en el DTO"},
                 "inscritos": 24, "inscrito": true}""";

        FichaDTO ficha = api.get("/api/eventos/5", FichaDTO.class);

        assertEquals("Día del Cómic", ficha.evento().titulo());
        assertEquals(LocalDateTime.of(2027, 3, 6, 17, 0), ficha.evento().fechaHora());
        assertNull(ficha.evento().aforo());
        assertEquals(24, ficha.inscritos());
        assertTrue(ficha.inscrito());
    }

    @Test
    void enviaLosDatosEnJson() throws ApiException {
        LugarDTO tienda = new LugarDTO("Rol&Dados", "Calle Mayor 1", "Ciudad Real", 38.99, -3.93);
        LocalDateTime fecha = LocalDateTime.of(2027, 3, 6, 17, 0);

        api.post("/api/eventos", new DatosEventoDTO("Día del Cómic", null, null, fecha, 16, 1, tienda), Void.class);

        assertEquals("POST /api/eventos", peticion);
        assertEquals("""
                {"titulo":"Día del Cómic","descripcion":null,"imagenUrl":null,"fechaHora":"2027-03-06T17:00:00",\
                "aforo":16,"tipoId":1,"lugar":{"nombre":"Rol&Dados","direccion":"Calle Mayor 1",\
                "ciudad":"Ciudad Real","latitud":38.99,"longitud":-3.93}}""", cuerpo);
    }

    @Test
    void eliminarNoDevuelveDatos() throws ApiException {
        codigo = 204;

        api.delete("/api/eventos/5");

        assertEquals("DELETE /api/eventos/5", peticion);
    }

    @Test
    void ensenaElMotivoQueDaElServidor() {
        codigo = 409;
        respuesta = "{\"error\": \"El aforo está completo\"}";

        ApiException error = fallo();

        assertEquals(409, error.getCodigo());
        assertEquals("El aforo está completo", error.getMessage());
        assertFalse(error.esSesionCaducada());
    }

    @Test
    void reconoceUnaSesionCaducada() {
        codigo = 401;
        respuesta = "{\"error\": \"Hay que iniciar sesión\"}";

        assertTrue(fallo().esSesionCaducada());
    }

    @Test
    void noEnsenaLosDetallesDeUnFalloInterno() {
        codigo = 500;
        respuesta = "{\"error\": \"java.lang.NullPointerException at com.meetroll\"}";

        assertEquals("El servidor ha fallado (error 500)", fallo().getMessage());
    }

    @Test
    void avisaSiLaRespuestaNoEsJson() {
        respuesta = "<html>Otra página</html>";

        assertEquals("No se entiende la respuesta del servidor", fallo().getMessage());
    }

    @Test
    void avisaSiElServidorEstaParado() {
        servidor.stop(0);

        assertEquals("No se puede conectar con el servidor. Comprueba que está arrancado", fallo().getMessage());
    }

    private ApiException fallo() {
        return assertThrows(ApiException.class, () -> api.get("/api/eventos/5", FichaDTO.class));
    }

    private void responder(HttpExchange intercambio) throws IOException {
        peticion = intercambio.getRequestMethod() + " " + intercambio.getRequestURI();
        autorizacion = intercambio.getRequestHeaders().getFirst("Authorization");
        cuerpo = new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        byte[] datos = codigo == 204 ? new byte[0] : respuesta.getBytes(StandardCharsets.UTF_8);
        intercambio.sendResponseHeaders(codigo, codigo == 204 ? -1 : datos.length); // -1: sin cuerpo
        intercambio.getResponseBody().write(datos);
        intercambio.close();
    }
}
