package es.albertocll.luzverde;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.albertocll.luzverde.ia.ClaveIa;
import es.albertocll.luzverde.ia.ClaveIaNoValidaException;
import es.albertocll.luzverde.ia.ClienteIa;
import es.albertocll.luzverde.ia.CuotaProveedorException;
import es.albertocll.luzverde.ia.IaException;
import es.albertocll.luzverde.ia.IaNoConfiguradaException;
import es.albertocll.luzverde.ia.IaProperties;
import es.albertocll.luzverde.ia.IaProperties.Conexion;
import es.albertocll.luzverde.ia.ProveedorIa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Prueba el cliente contra un servidor simulado. No sale nada a internet ni gasta créditos.
 */
class ClienteIaTest {

    private static final String URL_CLAUDE = "https://claude.ejemplo.test/v1/messages";
    private static final String URL_GEMINI = "https://gemini.ejemplo.test/chat/completions";
    private static final String URL_DEEPSEEK = "https://deepseek.ejemplo.test/chat/completions";
    private static final String URL_QWEN = "https://qwen.ejemplo.test/chat/completions";
    private static final Map<String, Object> ESQUEMA = Map.of("type", "object", "properties", Map.of());
    private static final String CLAVE_PROPIA = "clave-del-usuario-1234567890";

    private MockRestServiceServer servidor;
    private ClienteIa cliente;

    private static IaProperties propiedades(ProveedorIa proveedor, String claveClaude) {
        return new IaProperties(proveedor, 512, 300,
                new Conexion(URL_CLAUDE, "modelo-x", claveClaude),
                new Conexion(URL_GEMINI, "gemini-x", ""),
                new Conexion(URL_DEEPSEEK, "deepseek-x", ""),
                new Conexion(URL_QWEN, "qwen-x", ""));
    }

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        cliente = new ClienteIa(propiedades(ProveedorIa.CLAUDE, "clave-falsa"), builder, new ObjectMapper());
    }

    @Test
    void claudeEnviaLaPeticionCorrectaYDevuelveLaEntradaDeLaHerramienta() {
        servidor.expect(requestTo(URL_CLAUDE))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-api-key", "clave-falsa"))
                .andExpect(header("anthropic-version", "2023-06-01"))
                .andExpect(jsonPath("$.model").value("modelo-x"))
                .andExpect(jsonPath("$.max_tokens").value(512))
                .andExpect(jsonPath("$.tool_choice.name").value("mi_herramienta"))
                .andExpect(jsonPath("$.messages[0].content").value("hola"))
                .andRespond(withSuccess("""
                        {"stop_reason": "tool_use",
                         "content": [
                           {"type": "text", "text": "Vale"},
                           {"type": "tool_use", "name": "mi_herramienta", "input": {"semaforo": "VERDE"}}
                         ]}
                        """, MediaType.APPLICATION_JSON));

        JsonNode entrada = cliente.llamarHerramienta(null, "sistema", "hola", "mi_herramienta", "desc", ESQUEMA);

        assertThat(entrada.path("semaforo").asText()).isEqualTo("VERDE");
        servidor.verify();
    }

    @Test
    void geminiConClavePropiaUsaElFormatoDeOpenAi() {
        servidor.expect(requestTo(URL_GEMINI))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer " + CLAVE_PROPIA))
                .andExpect(jsonPath("$.model").value("gemini-x"))
                .andExpect(jsonPath("$.messages[0].role").value("system"))
                .andExpect(jsonPath("$.messages[1].content").value("hola"))
                .andExpect(jsonPath("$.tools[0].function.name").value("mi_herramienta"))
                .andExpect(jsonPath("$.tool_choice.function.name").value("mi_herramienta"))
                .andRespond(withSuccess("""
                        {"choices": [{"finish_reason": "tool_calls", "message": {"tool_calls": [
                          {"type": "function", "function": {"name": "mi_herramienta",
                           "arguments": "{\\"semaforo\\": \\"ROJO\\"}"}}]}}]}
                        """, MediaType.APPLICATION_JSON));

        JsonNode entrada = cliente.llamarHerramienta(new ClaveIa(ProveedorIa.GEMINI, CLAVE_PROPIA),
                "sistema", "hola", "mi_herramienta", "desc", ESQUEMA);

        assertThat(entrada.path("semaforo").asText()).isEqualTo("ROJO");
        servidor.verify();
    }

    @Test
    void deepseekApagaElRazonamientoParaPoderForzarLaHerramienta() {
        servidor.expect(requestTo(URL_DEEPSEEK))
                .andExpect(jsonPath("$.thinking.type").value("disabled"))
                .andRespond(withSuccess("""
                        {"choices": [{"finish_reason": "tool_calls", "message": {"tool_calls": [
                          {"function": {"name": "h", "arguments": "{\\"ok\\": true}"}}]}}]}
                        """, MediaType.APPLICATION_JSON));

        JsonNode entrada = cliente.llamarHerramienta(new ClaveIa(ProveedorIa.DEEPSEEK, CLAVE_PROPIA),
                "s", "m", "h", "d", ESQUEMA);

        assertThat(entrada.path("ok").asBoolean()).isTrue();
        servidor.verify();
    }

    @Test
    void qwenQueContestaElJsonEnElTextoTambienVale() {
        servidor.expect(requestTo(URL_QWEN))
                .andExpect(jsonPath("$.enable_thinking").value(false))
                .andRespond(withSuccess("""
                        {"choices": [{"finish_reason": "stop", "message": {
                          "content": "Aquí va: {\\"semaforo\\": \\"AMARILLO\\"}"}}]}
                        """, MediaType.APPLICATION_JSON));

        JsonNode entrada = cliente.llamarHerramienta(new ClaveIa(ProveedorIa.QWEN, CLAVE_PROPIA),
                "s", "m", "h", "d", ESQUEMA);

        assertThat(entrada.path("semaforo").asText()).isEqualTo("AMARILLO");
    }

    @Test
    void elServidorPuedeUsarOtroProveedorPorDefecto() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer otro = MockRestServiceServer.bindTo(builder).build();
        IaProperties conGemini = new IaProperties(ProveedorIa.GEMINI, 512, 300,
                new Conexion(URL_CLAUDE, "modelo-x", ""),
                new Conexion(URL_GEMINI, "gemini-x", "clave-del-servidor"),
                new Conexion(URL_DEEPSEEK, "deepseek-x", ""),
                new Conexion(URL_QWEN, "qwen-x", ""));
        ClienteIa conServidorGemini = new ClienteIa(conGemini, builder, new ObjectMapper());
        otro.expect(requestTo(URL_GEMINI))
                .andExpect(header("Authorization", "Bearer clave-del-servidor"))
                .andRespond(withSuccess("""
                        {"choices": [{"message": {"tool_calls": [
                          {"function": {"name": "h", "arguments": "{}"}}]}}]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(conServidorGemini.configurado()).isTrue();
        conServidorGemini.llamarHerramienta(null, "s", "m", "h", "d", ESQUEMA);
        otro.verify();
    }

    @Test
    void clavePropiaRechazadaDa400ConMensajeClaro() {
        servidor.expect(requestTo(URL_GEMINI)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> cliente.llamarHerramienta(new ClaveIa(ProveedorIa.GEMINI, CLAVE_PROPIA),
                "s", "m", "h", "d", ESQUEMA))
                .isInstanceOf(ClaveIaNoValidaException.class)
                .hasMessageNotContaining(CLAVE_PROPIA);
    }

    @Test
    void cuotaAgotadaDelUsuarioSeDiceTalCual() {
        servidor.expect(requestTo(URL_DEEPSEEK)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> cliente.llamarHerramienta(new ClaveIa(ProveedorIa.DEEPSEEK, CLAVE_PROPIA),
                "s", "m", "h", "d", ESQUEMA))
                .isInstanceOf(CuotaProveedorException.class);
    }

    @Test
    void conLaClaveDelServidorUn401EsUnFalloGenerico() {
        servidor.expect(requestTo(URL_CLAUDE)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> cliente.llamarHerramienta(null, "s", "m", "h", "d", ESQUEMA))
                .isInstanceOf(IaException.class);
    }

    @Test
    void errorDelServidorSeConvierteEnIaException() {
        servidor.expect(requestTo(URL_CLAUDE)).andRespond(withServerError());

        assertThatThrownBy(() -> cliente.llamarHerramienta(null, "s", "m", "h", "d", ESQUEMA))
                .isInstanceOf(IaException.class);
    }

    @Test
    void respuestaSinHerramientaEsUnError() {
        servidor.expect(requestTo(URL_CLAUDE)).andRespond(withSuccess("""
                {"stop_reason": "end_turn", "content": [{"type": "text", "text": "Hola"}]}
                """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> cliente.llamarHerramienta(null, "s", "m", "h", "d", ESQUEMA))
                .isInstanceOf(IaException.class);
    }

    @Test
    void respuestaOpenAiSinJsonEsUnError() {
        servidor.expect(requestTo(URL_QWEN)).andRespond(withSuccess("""
                {"choices": [{"finish_reason": "stop", "message": {"content": "No sé"}}]}
                """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> cliente.llamarHerramienta(new ClaveIa(ProveedorIa.QWEN, CLAVE_PROPIA),
                "s", "m", "h", "d", ESQUEMA))
                .isInstanceOf(IaException.class);
    }

    @Test
    void respuestaCortadaPorTokensEsUnError() {
        servidor.expect(requestTo(URL_CLAUDE)).andRespond(withSuccess("""
                {"stop_reason": "max_tokens",
                 "content": [{"type": "tool_use", "name": "h", "input": {}}]}
                """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> cliente.llamarHerramienta(null, "s", "m", "h", "d", ESQUEMA))
                .isInstanceOf(IaException.class);
    }

    @Test
    void sinClaveDelServidorNiPropiaNoLlamaANadie() {
        ClienteIa sinClave = new ClienteIa(propiedades(ProveedorIa.CLAUDE, ""), RestClient.builder(),
                new ObjectMapper());

        assertThat(sinClave.configurado()).isFalse();
        assertThatThrownBy(() -> sinClave.llamarHerramienta(null, "s", "m", "h", "d", ESQUEMA))
                .isInstanceOf(IaNoConfiguradaException.class);
    }

    @Test
    void laClaveNoApareceAlImprimirla() {
        assertThat(new ClaveIa(ProveedorIa.GEMINI, CLAVE_PROPIA).toString()).doesNotContain(CLAVE_PROPIA);
    }

    @Test
    void cabecerasValidas() {
        assertThat(ClaveIa.desdeCabeceras(null, null)).isNull();
        assertThat(ClaveIa.desdeCabeceras("Gemini", CLAVE_PROPIA).proveedor()).isEqualTo(ProveedorIa.GEMINI);
        assertThatThrownBy(() -> ClaveIa.desdeCabeceras("gemini", null))
                .isInstanceOf(ClaveIaNoValidaException.class);
        assertThatThrownBy(() -> ClaveIa.desdeCabeceras(null, CLAVE_PROPIA))
                .isInstanceOf(ClaveIaNoValidaException.class);
        assertThatThrownBy(() -> ClaveIa.desdeCabeceras("claude", "con espacio dentro 12345"))
                .isInstanceOf(ClaveIaNoValidaException.class);
    }
}
