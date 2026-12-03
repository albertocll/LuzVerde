package es.albertocll.luzverde.plan;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

/**
 * Cliente mínimo de la API Google Play Developer. Comprueba una compra de suscripción y la reconoce.
 * Se autentica con una cuenta de servicio: firma un JWT con su clave privada y lo cambia por un
 * token de acceso de una hora.
 */
@Component
public class GooglePlayClient {

    private static final Logger log = LoggerFactory.getLogger(GooglePlayClient.class);
    private static final String API = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/";
    private static final String ALCANCE = "https://www.googleapis.com/auth/androidpublisher";

    private final PlanesProperties.GooglePlay config;
    private final RestClient http;
    private final ObjectMapper json;
    private final Clock reloj;

    private String tokenAcceso;
    private Instant tokenCaduca = Instant.EPOCH;

    public GooglePlayClient(PlanesProperties propiedades, RestClient.Builder builder, ObjectMapper json, Clock reloj) {
        this.config = propiedades.googlePlay();
        this.http = builder.build();
        this.json = json;
        this.reloj = reloj;
    }

    public boolean configurado() {
        return config != null && config.credenciales() != null && !config.credenciales().isBlank();
    }

    /** Consulta la compra en Google. Lanza {@link CompraNoValidaException} si Google no la conoce. */
    public EstadoCompra consultar(String tokenCompra) {
        JsonNode r;
        try {
            r = http.get()
                    .uri(API + "{paquete}/purchases/subscriptionsv2/tokens/{token}", config.paquete(), tokenCompra)
                    .header("Authorization", "Bearer " + tokenAcceso())
                    .retrieve()
                    .body(JsonNode.class);
        } catch (HttpClientErrorException e) {
            log.info("Google Play rechaza el token de compra: {}", e.getStatusCode());
            throw new CompraNoValidaException("Google Play no reconoce esta compra.");
        } catch (RestClientException e) {
            throw new GooglePlayException("No se ha podido contactar con Google Play", e);
        }
        if (r == null) {
            throw new GooglePlayException("Google Play no ha devuelto nada", null);
        }
        JsonNode linea = r.path("lineItems").path(0);
        String caduca = linea.path("expiryTime").asText("");
        return new EstadoCompra(
                linea.path("productId").asText(""),
                r.path("subscriptionState").asText("SUBSCRIPTION_STATE_UNSPECIFIED"),
                caduca.isEmpty() ? Instant.EPOCH : Instant.parse(caduca),
                "ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED".equals(r.path("acknowledgementState").asText()),
                r.path("externalAccountIdentifiers").path("obfuscatedExternalAccountId").asText(null));
    }

    /** Sin reconocer, Google anula la compra y devuelve el dinero a los 3 días. */
    public void reconocer(String productoId, String tokenCompra) {
        try {
            http.post()
                    .uri(API + "{paquete}/purchases/subscriptions/{producto}/tokens/{token}:acknowledge",
                            config.paquete(), productoId, tokenCompra)
                    .header("Authorization", "Bearer " + tokenAcceso())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of())
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new GooglePlayException("No se ha podido reconocer la compra en Google Play", e);
        }
    }

    private synchronized String tokenAcceso() {
        Instant ahora = reloj.instant();
        if (tokenAcceso != null && ahora.isBefore(tokenCaduca.minus(Duration.ofMinutes(5)))) {
            return tokenAcceso;
        }
        try {
            JsonNode cuenta = json.readTree(Base64.getDecoder().decode(config.credenciales().trim()));
            String uriToken = cuenta.path("token_uri").asText("https://oauth2.googleapis.com/token");
            String asercion = Jwts.builder()
                    .issuer(cuenta.path("client_email").asText())
                    .audience().add(uriToken).and()
                    .claim("scope", ALCANCE)
                    .issuedAt(Date.from(ahora))
                    .expiration(Date.from(ahora.plus(Duration.ofHours(1))))
                    .signWith(clavePrivada(cuenta.path("private_key").asText()), Jwts.SIG.RS256)
                    .compact();

            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "urn:ietf:params:oauth:grant-type:jwt-bearer");
            form.add("assertion", asercion);
            JsonNode r = http.post().uri(uriToken)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(JsonNode.class);
            if (r == null || r.path("access_token").asText("").isEmpty()) {
                throw new GooglePlayException("Google no ha dado token de acceso", null);
            }
            tokenAcceso = r.path("access_token").asText();
            tokenCaduca = ahora.plusSeconds(r.path("expires_in").asLong(3600));
            return tokenAcceso;
        } catch (GooglePlayException e) {
            throw e;
        } catch (Exception e) {
            // El mensaje no se registra entero: podría llevar parte de la credencial.
            log.warn("Fallo autenticando con Google Play: {}", e.getClass().getSimpleName());
            throw new GooglePlayException("No se ha podido autenticar con Google Play", e);
        }
    }

    private static PrivateKey clavePrivada(String pem) throws Exception {
        String base64 = pem.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(base64.getBytes(StandardCharsets.US_ASCII));
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    }
}
