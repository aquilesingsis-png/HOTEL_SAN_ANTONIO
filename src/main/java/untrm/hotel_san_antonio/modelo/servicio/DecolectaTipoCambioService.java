package untrm.hotel_san_antonio.modelo.servicio;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.concurrent.Task;
import untrm.hotel_san_antonio.modelo.TipoCambio;
import untrm.hotel_san_antonio.modelo.util.ApiConfig;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * API 3 (una de las 3 del documento): Tipo de cambio SUNAT via Decolecta.
 * Se muestra como widget informativo en el Dashboard.
 */
public class DecolectaTipoCambioService {

    private static final String ENDPOINT = "https://api.decolecta.com/v1/tipo-cambio/sunat";

    /** El tipo de cambio de la SUNAT cambia una vez al día: se guarda un rato para no consultar a cada rato. */
    private static final long VIGENCIA_MS = 2L * 60 * 60 * 1000;
    private static volatile TipoCambio ultimo;
    private static volatile long consultadoEn;

    /** El último valor consultado hace menos de 2 horas, o null si hay que volver a consultar. */
    public static TipoCambio vigente() {
        return ultimo != null && System.currentTimeMillis() - consultadoEn < VIGENCIA_MS ? ultimo : null;
    }

    /** El último valor consultado, aunque ya sea viejo (sirve de respaldo si no hay internet). */
    public static TipoCambio ultimoConocido() {
        return ultimo;
    }

    public static Task<TipoCambio> consultarHoy() {
        return new Task<>() {
            @Override
            protected TipoCambio call() throws Exception {
                String token = ApiConfig.exigir("decolecta.token", "Decolecta");
                HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT))
                        .header("Accept", "application/json")
                        .header("Authorization", "Bearer " + token)
                        .timeout(Duration.ofSeconds(8))
                        .GET()
                        .build();

                HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 401 || response.statusCode() == 403) {
                    throw new IllegalStateException("El token de Decolecta es inválido o venció.");
                }
                if (response.statusCode() == 429) {
                    throw new IllegalStateException("Decolecta alcanzó el límite de consultas. Intente más tarde.");
                }
                if (response.statusCode() != 200) {
                    throw new java.io.IOException("La API de tipo de cambio no está disponible.");
                }

                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();

                TipoCambio tc = new TipoCambio();
                tc.setCompra(new BigDecimal(json.get("buy_price").getAsString()));
                tc.setVenta(new BigDecimal(json.get("sell_price").getAsString()));
                tc.setMonedaBase(json.get("base_currency").getAsString());
                tc.setMonedaDestino(json.get("quote_currency").getAsString());
                tc.setFecha(json.get("date").getAsString());
                ultimo = tc;
                consultadoEn = System.currentTimeMillis();
                return tc;
            }
        };
    }
}
