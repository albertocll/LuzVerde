package es.albertocll.luzverde.ia;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cliente de IA para Claude, Gemini, DeepSeek y Qwen.
 *
 * <p>En todos los casos se obliga al modelo a responder llamando a una herramienta, así la salida
 * llega como JSON con el esquema que pedimos. Si un proveedor contesta con el JSON en el texto en
 * vez de en la herramienta, también se acepta.</p>
 *
 * <p>Si el usuario manda su propia clave, la consulta va a su cuenta. Si no, se usa el proveedor
 * y la clave del servidor.</p>
 */
@Component
public class ClienteIa {

    private static final Logger log = LoggerFactory.getLogger(ClienteIa.class);
    private static final String VERSION_ANTHROPIC = "2023-06-01";

    private final IaProperties propiedades;
    private final RestClient http;
    private final ObjectMapper json;

    public ClienteIa(IaProperties propiedades, RestClient.Builder builder, ObjectMapper json) {
        this.propiedades = propiedades;
        this.http = builder.build();
        this.json = json;
    }

    /** true si el servidor tiene clave para su proveedor por defecto. */
    public boolean configurado() {
        String clave = propiedades.de(propiedades.proveedor()).apiKey();
        return clave != null && !clave.isBlank();
    }

    /**
     * @param propia      clave del usuario, o null para usar la del servidor
     * @param sistema     instrucciones de sistema
     * @param mensaje     mensaje del usuario
     * @param herramienta nombre de la herramienta que el modelo debe llamar
     * @param descripcion descripción de la herramienta
     * @param esquema     JSON Schema de la entrada de la herramienta
     * @return la entrada con la que el modelo llamó a la herramienta
     */
    public JsonNode llamarHerramienta(ClaveIa propia, String sistema, String mensaje, String herramienta,
                                      String descripcion, Map<String, Object> esquema) {
        ProveedorIa proveedor;
        String clave;
        if (propia != null) {
            proveedor = propia.proveedor();
            clave = propia.clave();
        } else {
            if (!configurado()) {
                throw new IaNoConfiguradaException();
            }
            proveedor = propiedades.proveedor();
            clave = propiedades.de(proveedor).apiKey();
        }
        IaProperties.Conexion conexion = propiedades.de(proveedor);

        JsonNode respuesta;
        try {
            respuesta = switch (proveedor.formato()) {
                case ANTHROPIC -> llamarAnthropic(conexion, clave, sistema, mensaje, herramienta, descripcion, esquema);
                case OPENAI -> llamarOpenAi(proveedor, conexion, clave, sistema, mensaje, herramienta, descripcion, esquema);
            };
        } catch (RestClientResponseException e) {
            throw traducir(e.getStatusCode(), proveedor, propia != null, e);
        } catch (RestClientException e) {
            log.warn("Fallo llamando a {}: {}", proveedor, e.getClass().getSimpleName());
            throw new IaException("No se ha podido contactar con el servicio de IA", e);
        }

        if (respuesta == null) {
            throw new IaException("El servicio de IA no ha devuelto nada");
        }
        return switch (proveedor.formato()) {
            case ANTHROPIC -> leerAnthropic(respuesta, herramienta);
            case OPENAI -> leerOpenAi(respuesta, herramienta);
        };
    }

    private JsonNode llamarAnthropic(IaProperties.Conexion conexion, String clave, String sistema, String mensaje,
                                     String herramienta, String descripcion, Map<String, Object> esquema) {
        Map<String, Object> cuerpo = Map.of(
                "model", conexion.modelo(),
                "max_tokens", propiedades.maxTokens(),
                "system", sistema,
                "messages", List.of(Map.of("role", "user", "content", mensaje)),
                "tools", List.of(Map.of(
                        "name", herramienta,
                        "description", descripcion,
                        "input_schema", esquema)),
                "tool_choice", Map.of("type", "tool", "name", herramienta));
        return http.post()
                .uri(conexion.url())
                .header("x-api-key", clave)
                .header("anthropic-version", VERSION_ANTHROPIC)
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo)
                .retrieve()
                .body(JsonNode.class);
    }

    private JsonNode llamarOpenAi(ProveedorIa proveedor, IaProperties.Conexion conexion, String clave,
                                  String sistema, String mensaje, String herramienta, String descripcion,
                                  Map<String, Object> esquema) {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("model", conexion.modelo());
        cuerpo.put("max_tokens", propiedades.maxTokens());
        cuerpo.put("messages", List.of(
                Map.of("role", "system", "content", sistema),
                Map.of("role", "user", "content", mensaje)));
        cuerpo.put("tools", List.of(Map.of(
                "type", "function",
                "function", Map.of(
                        "name", herramienta,
                        "description", descripcion,
                        "parameters", esquema))));
        cuerpo.put("tool_choice", Map.of("type", "function", "function", Map.of("name", herramienta)));
        // DeepSeek y Qwen no admiten forzar la herramienta con el modo de razonamiento encendido.
        if (proveedor == ProveedorIa.DEEPSEEK) {
            cuerpo.put("thinking", Map.of("type", "disabled"));
        } else if (proveedor == ProveedorIa.QWEN) {
            cuerpo.put("enable_thinking", false);
        }
        return http.post()
                .uri(conexion.url())
                .header("Authorization", "Bearer " + clave)
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo)
                .retrieve()
                .body(JsonNode.class);
    }

    private static JsonNode leerAnthropic(JsonNode respuesta, String herramienta) {
        if ("max_tokens".equals(respuesta.path("stop_reason").asText())) {
            throw new IaException("La respuesta de la IA se ha cortado por el tope de tokens");
        }
        for (JsonNode bloque : respuesta.path("content")) {
            if ("tool_use".equals(bloque.path("type").asText())
                    && herramienta.equals(bloque.path("name").asText())) {
                return bloque.path("input");
            }
        }
        throw new IaException("La respuesta de la IA no tiene el formato esperado");
    }

    private JsonNode leerOpenAi(JsonNode respuesta, String herramienta) {
        JsonNode eleccion = respuesta.path("choices").path(0);
        if ("length".equals(eleccion.path("finish_reason").asText())) {
            throw new IaException("La respuesta de la IA se ha cortado por el tope de tokens");
        }
        JsonNode mensaje = eleccion.path("message");
        for (JsonNode llamada : mensaje.path("tool_calls")) {
            JsonNode funcion = llamada.path("function");
            if (herramienta.equals(funcion.path("name").asText())) {
                return aJson(funcion.path("arguments"));
            }
        }
        // Algunos modelos contestan con el JSON en el texto aunque se les pida la herramienta.
        String texto = mensaje.path("content").asText("");
        int inicio = texto.indexOf('{');
        int fin = texto.lastIndexOf('}');
        if (inicio >= 0 && fin > inicio) {
            return aJson(json.getNodeFactory().textNode(texto.substring(inicio, fin + 1)));
        }
        throw new IaException("La respuesta de la IA no tiene el formato esperado");
    }

    /** En el formato de OpenAI los argumentos llegan como texto con JSON dentro. */
    private JsonNode aJson(JsonNode argumentos) {
        if (argumentos.isObject()) {
            return argumentos;
        }
        try {
            JsonNode leido = json.readTree(argumentos.asText());
            if (leido != null && leido.isObject()) {
                return leido;
            }
        } catch (JsonProcessingException e) {
            // cae al error de abajo
        }
        throw new IaException("La respuesta de la IA no tiene el formato esperado");
    }

    /**
     * Con la clave del usuario, un 401/403 significa que su clave no vale y un 429 que su cuenta
     * llegó a su límite: son cosas que el usuario puede arreglar, así que se le dicen tal cual.
     * Con la clave del servidor, todo es un fallo genérico de la IA.
     */
    private static RuntimeException traducir(HttpStatusCode estado, ProveedorIa proveedor, boolean propia,
                                              RestClientResponseException e) {
        log.warn("{} ha respondido {}", proveedor, estado.value());
        if (propia && (estado.value() == 401 || estado.value() == 403)) {
            return new ClaveIaNoValidaException("Tu proveedor de IA ha rechazado la clave. Revisa que esté bien copiada.");
        }
        if (propia && estado.value() == 429) {
            return new CuotaProveedorException();
        }
        return new IaException("No se ha podido contactar con el servicio de IA", e);
    }
}
