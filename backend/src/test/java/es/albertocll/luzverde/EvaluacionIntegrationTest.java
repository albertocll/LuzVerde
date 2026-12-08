package es.albertocll.luzverde;

import com.fasterxml.jackson.databind.JsonNode;
import es.albertocll.luzverde.ia.ClienteIa;
import es.albertocll.luzverde.ia.ClaveIa;
import es.albertocll.luzverde.ia.CuotaProveedorException;
import es.albertocll.luzverde.ia.IaException;
import es.albertocll.luzverde.ia.ProveedorIa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * La API de Claude está simulada: no se gasta ningún crédito.
 */
class EvaluacionIntegrationTest extends TestBase {

    static final String OFERTA = """
            Empresa Ejemplo busca desarrollador Java junior en Sevilla, modalidad híbrida.
            Requisitos: Java, Spring Boot, SQL. Valorable: Kubernetes. Salario 22.000 a 25.000 euros.
            """;

    /** Clave inventada con el formato de una real. */
    static final String CLAVE_PROPIA = "clave-de-prueba-1234567890";

    @MockitoBean
    ClienteIa ia;

    @BeforeEach
    void simularIa() throws Exception {
        JsonNode salida = json.readTree("""
                {
                  "empresa": "Empresa Ejemplo",
                  "puesto": "Desarrollador Java junior",
                  "semaforo": "VERDE",
                  "resumen": "Cumples los requisitos principales y el salario supera tu mínimo.",
                  "pros": ["Java a nivel sólido", "Spring Boot en un proyecto propio"],
                  "huecos": ["Kubernetes"],
                  "banderas_rojas": [],
                  "accion_recomendada": "Aplica esta semana y menciona tu proyecto con Spring Boot."
                }
                """);
        when(ia.llamarHerramienta(any(), anyString(), anyString(), eq("registrar_evaluacion"), anyString(), anyMap()))
                .thenReturn(salida);
    }

    private String cuerpo(String texto) throws Exception {
        return json.writeValueAsString(java.util.Map.of("ofertaTexto", texto));
    }

    @Test
    void devuelveSemaforoProsHuecosYAccion() throws Exception {
        String token = registrar();

        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semaforo").value("VERDE"))
                .andExpect(jsonPath("$.empresa").value("Empresa Ejemplo"))
                .andExpect(jsonPath("$.pros", hasSize(2)))
                .andExpect(jsonPath("$.huecos[0]").value("Kubernetes"))
                .andExpect(jsonPath("$.banderasRojas", hasSize(0)))
                .andExpect(jsonPath("$.accionRecomendada", containsString("Aplica")))
                .andExpect(jsonPath("$.usosRestantesHoy").value(9));

        mvc.perform(get("/api/v1/evaluaciones").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].semaforo").value("VERDE"));
    }

    @Test
    void enviaElPerfilDelUsuarioALaIa() throws Exception {
        String token = registrar();
        mvc.perform(put("/api/v1/perfil").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"salarioMinimo": 20000, "habilidades": [{"nombre": "Spring Boot", "nivel": "SOLIDO"}]}
                                """))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isCreated());

        verify(ia).llamarHerramienta(any(), anyString(), contains("Spring Boot"), eq("registrar_evaluacion"),
                anyString(), anyMap());
    }

    @Test
    void limiteDeDiezAlDia() throws Exception {
        String token = registrar();
        for (int i = 0; i < 10; i++) {
            mvc.perform(post("/api/v1/evaluaciones")
                            .header(HttpHeaders.AUTHORIZATION, bearer(token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(cuerpo(OFERTA)))
                    .andExpect(status().isCreated());
        }

        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.detail", containsString("10")))
                .andExpect(jsonPath("$.code").value("AI_DAILY_LIMIT"));

        // Otro usuario tiene su propio contador.
        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(registrar()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isCreated());
    }

    @Test
    void conClavePropiaNoGastaElCupoDiario() throws Exception {
        String token = registrar();
        for (int i = 0; i < 12; i++) {
            mvc.perform(post("/api/v1/evaluaciones")
                            .header(HttpHeaders.AUTHORIZATION, bearer(token))
                            .header("X-IA-Proveedor", "gemini")
                            .header("X-IA-Clave", CLAVE_PROPIA)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(cuerpo(OFERTA)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.usosRestantesHoy").value(10));
        }

        verify(ia, times(12)).llamarHerramienta(eq(new ClaveIa(ProveedorIa.GEMINI, CLAVE_PROPIA)), anyString(),
                anyString(), eq("registrar_evaluacion"), anyString(), anyMap());
    }

    @Test
    void sinClavePropiaUsaLaDelServidor() throws Exception {
        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(registrar()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isCreated());

        verify(ia).llamarHerramienta(isNull(), anyString(), anyString(), eq("registrar_evaluacion"),
                anyString(), anyMap());
    }

    @Test
    void clavePropiaMalFormadaDa400SinLlamarALaIa() throws Exception {
        String token = registrar();
        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .header("X-IA-Proveedor", "openai")
                        .header("X-IA-Clave", CLAVE_PROPIA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("AI_KEY_INVALID"));

        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .header("X-IA-Proveedor", "qwen")
                        .header("X-IA-Clave", "corta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("AI_KEY_INVALID"))
                .andExpect(jsonPath("$.detail").value(not(containsString("corta"))));

        verify(ia, never()).llamarHerramienta(any(), anyString(), anyString(), anyString(), anyString(), anyMap());
    }

    @Test
    void cuotaAgotadaDelProveedorDa429() throws Exception {
        when(ia.llamarHerramienta(any(), anyString(), anyString(), eq("registrar_evaluacion"), anyString(), anyMap()))
                .thenThrow(new CuotaProveedorException());

        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(registrar()))
                        .header("X-IA-Proveedor", "deepseek")
                        .header("X-IA-Clave", CLAVE_PROPIA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("AI_PROVIDER_QUOTA"));
    }

    @Test
    void ofertaDemasiadoCortaNoLlamaALaIa() throws Exception {
        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(registrar()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("Busco programador")))
                .andExpect(status().isBadRequest());

        verify(ia, never()).llamarHerramienta(any(), anyString(), anyString(), anyString(), anyString(), anyMap());
    }

    @Test
    void semaforoInventadoDa502() throws Exception {
        when(ia.llamarHerramienta(any(), anyString(), anyString(), eq("registrar_evaluacion"), anyString(), anyMap()))
                .thenReturn(json.readTree("{\"semaforo\": \"MORADO\"}"));

        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(registrar()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isBadGateway());
    }

    @Test
    void falloDeLaIaDa502() throws Exception {
        when(ia.llamarHerramienta(any(), anyString(), anyString(), eq("registrar_evaluacion"), anyString(), anyMap()))
                .thenThrow(new IaException("caída"));

        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(registrar()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isBadGateway());
    }

    @Test
    void lasEvaluacionesSonPrivadas() throws Exception {
        String ana = registrar();
        var resultado = mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(ana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isCreated())
                .andReturn();
        long id = leer(resultado).get("id").asLong();

        mvc.perform(get("/api/v1/evaluaciones/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(registrar())))
                .andExpect(status().isNotFound());
    }

    @Test
    void borrarUnaEvaluacionLaQuitaDelHistorial() throws Exception {
        String ana = registrar();
        var resultado = mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(ana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(status().isCreated())
                .andReturn();
        long id = leer(resultado).get("id").asLong();

        // Otro usuario no puede borrarla: responde como si no existiera.
        mvc.perform(delete("/api/v1/evaluaciones/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(registrar())))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/v1/evaluaciones/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(ana)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/evaluaciones/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(ana)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/evaluaciones").header(HttpHeaders.AUTHORIZATION, bearer(ana)))
                .andExpect(jsonPath("$", hasSize(0)));
        // El uso de IA del día sigue contado.
        mvc.perform(post("/api/v1/evaluaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(ana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(OFERTA)))
                .andExpect(jsonPath("$.usosRestantesHoy").value(8));
    }
}
