package com.meetroll.escritorio.o4repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.meetroll.escritorio.o0dto.ErrorDTO;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

/**
 * Comunicación con el servidor.
 *
 * En el ejemplo de clase, el repositorio habla con la base de datos. Aquí habla con la API REST:
 * envía una petición HTTP y convierte el JSON de la respuesta en un DTO. La aplicación de
 * escritorio nunca se conecta a MySQL.
 *
 * Los métodos esperan a que llegue la respuesta, así que hay que llamarlos desde una Task.
 */
public class ClienteApi {

    private static final HttpClient CLIENTE = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    // Jackson: convierte objetos Java en JSON y al revés. Las fechas se escriben como texto
    // ("2027-03-06T17:00:00") y los datos del servidor que no están en el DTO se ignoran.
    private static final ObjectMapper JSON = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    // Token de la sesión, o null si no se ha iniciado. Es el mismo para toda la aplicación (static)
    // y volatile porque lo leen los hilos que hacen las peticiones.
    private static volatile String token;

    public static void setToken(String nuevoToken) {
        token = nuevoToken;
    }

    public <T> T get(String ruta, Class<T> tipoRespuesta) throws ApiException {
        return enviar("GET", ruta, null, tipoRespuesta);
    }

    /**
     * @param cuerpo objeto que se envía convertido en JSON, o null si la petición no lleva datos
     */
    public <T> T post(String ruta, Object cuerpo, Class<T> tipoRespuesta) throws ApiException {
        return enviar("POST", ruta, cuerpo, tipoRespuesta);
    }

    public <T> T put(String ruta, Object cuerpo, Class<T> tipoRespuesta) throws ApiException {
        return enviar("PUT", ruta, cuerpo, tipoRespuesta);
    }

    public void delete(String ruta) throws ApiException {
        enviar("DELETE", ruta, null, Void.class);
    }

    private <T> T enviar(String metodo, String ruta, Object cuerpo, Class<T> tipoRespuesta) throws ApiException {
        try {
            HttpRequest peticion = crearPeticion(metodo, ruta, cuerpo);
            HttpResponse<String> respuesta = CLIENTE.send(peticion, BodyHandlers.ofString());

            if (respuesta.statusCode() >= 400) {
                throw new ApiException(respuesta.statusCode(), leerError(respuesta));
            }
            // 204 No Content: la respuesta no lleva datos.
            return respuesta.body().isEmpty() ? null : JSON.readValue(respuesta.body(), tipoRespuesta);
        } catch (JsonProcessingException e) {
            throw new ApiException(0, "No se entiende la respuesta del servidor");
        } catch (IOException e) {
            throw new ApiException(0, "No se puede conectar con el servidor. Comprueba que está arrancado");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Se ha cancelado la petición");
        }
    }

    private HttpRequest crearPeticion(String metodo, String ruta, Object cuerpo) throws JsonProcessingException {
        BodyPublisher datos = cuerpo == null
                ? BodyPublishers.noBody()
                : BodyPublishers.ofString(JSON.writeValueAsString(cuerpo));

        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(Configuracion.urlServidor() + ruta))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .method(metodo, datos);

        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        return peticion.build();
    }

    // El servidor explica el motivo en { "error": "..." }, menos en los fallos internos (500).
    private String leerError(HttpResponse<String> respuesta) throws JsonProcessingException {
        if (respuesta.statusCode() >= 500 || respuesta.body().isEmpty()) {
            return "El servidor ha fallado (error " + respuesta.statusCode() + ")";
        }
        return JSON.readValue(respuesta.body(), ErrorDTO.class).error();
    }
}
