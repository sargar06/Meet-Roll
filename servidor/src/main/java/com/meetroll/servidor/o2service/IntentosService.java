package com.meetroll.servidor.o2service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * Limita los intentos de inicio de sesión: cinco por minuto con el mismo correo.
 *
 * Sin este límite, un programa podría probar miles de contraseñas seguidas hasta acertar.
 * Los intentos se guardan en memoria, igual que las sesiones.
 */
@Service
public class IntentosService {

    private static final int MAXIMO = 5;
    private static final Duration PLAZO = Duration.ofMinutes(1);
    private static final int LARGO_MAXIMO = 150; // el de la columna email

    // Cuántos intentos lleva un correo y cuándo hizo el primero.
    private record Intentos(int cantidad, Instant primero) {
    }

    private final Map<String, Intentos> intentos = new ConcurrentHashMap<>();

    private final Duration plazo;

    public IntentosService() {
        this(PLAZO);
    }

    // Sin public: solo lo usa IntentosServiceTest, para no tener que esperar un minuto.
    IntentosService(Duration plazo) {
        this.plazo = plazo;
    }

    /**
     * Anota un intento de inicio de sesión.
     *
     * @return true si se puede hacer, o false si ese correo ya ha gastado los intentos del minuto
     */
    public boolean permitir(String email) {
        // Un correo más largo no puede ser de nadie. No se anota, para que no llene la memoria.
        String clave = clave(email);
        if (clave.length() > LARGO_MAXIMO) {
            return true;
        }

        // Pasado un minuto desde el primer intento, se empieza a contar otra vez.
        Instant ahora = Instant.now();
        intentos.values().removeIf(anteriores -> ahora.isAfter(anteriores.primero().plus(plazo)));

        // merge: si el correo no está en el mapa, guarda el primer intento; si está, le suma uno.
        // Es una sola operación, así que dos peticiones a la vez no se pisan.
        Intentos actuales = intentos.merge(clave, new Intentos(1, ahora),
                (anteriores, nuevo) -> new Intentos(anteriores.cantidad() + 1, anteriores.primero()));
        return actuales.cantidad() <= MAXIMO;
    }

    /**
     * Olvida los intentos de un correo. Se llama cuando inicia sesión correctamente.
     */
    public void olvidar(String email) {
        intentos.remove(clave(email));
    }

    // "Ana@Correo.es" y "ana@correo.es" son la misma cuenta.
    private String clave(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
