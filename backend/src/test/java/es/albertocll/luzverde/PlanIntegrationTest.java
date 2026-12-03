package es.albertocll.luzverde;

import es.albertocll.luzverde.ia.UsoIa;
import es.albertocll.luzverde.ia.UsoIaRepository;
import es.albertocll.luzverde.plan.CompraNoValidaException;
import es.albertocll.luzverde.plan.EstadoCompra;
import es.albertocll.luzverde.plan.GooglePlayClient;
import es.albertocll.luzverde.plan.Suscripcion;
import es.albertocll.luzverde.plan.SuscripcionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Google Play está simulado: no se hace ninguna compra real. */
class PlanIntegrationTest extends TestBase {

    static final String PRODUCTO = "luzverde_premium";

    @MockitoBean
    GooglePlayClient googlePlay;

    @Autowired
    SuscripcionRepository suscripciones;

    @Autowired
    UsoIaRepository usosIa;

    record Cuenta(String token, long id, String cuentaCompra) {
    }

    private Cuenta cuenta() throws Exception {
        var login = leer(registrarYEntrar(emailUnico(), "contrasena-segura"));
        String token = login.get("token").asText();
        String cuentaCompra = leer(mvc.perform(get("/api/v1/plan").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk()).andReturn()).get("cuentaCompra").asText();
        return new Cuenta(token, login.get("usuarioId").asLong(), cuentaCompra);
    }

    private static EstadoCompra activa(String cuentaOfuscada) {
        return new EstadoCompra(PRODUCTO, "SUBSCRIPTION_STATE_ACTIVE",
                Instant.now().plus(Duration.ofDays(30)), false, cuentaOfuscada);
    }

    private ResultActions comprar(Cuenta c, String producto, String tokenCompra) throws Exception {
        return mvc.perform(post("/api/v1/plan/google-play")
                .header(HttpHeaders.AUTHORIZATION, bearer(c.token()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"productoId": "%s", "tokenCompra": "%s"}
                        """.formatted(producto, tokenCompra)));
    }

    @Test
    void sinCompraElPlanEsGratis() throws Exception {
        Cuenta c = cuenta();
        mvc.perform(get("/api/v1/plan").header(HttpHeaders.AUTHORIZATION, bearer(c.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plan").value("GRATIS"))
                .andExpect(jsonPath("$.limiteDiario").value(10))
                .andExpect(jsonPath("$.restantesHoy").value(10))
                .andExpect(jsonPath("$.premiumHasta").doesNotExist())
                .andExpect(jsonPath("$.productoId").value(PRODUCTO))
                .andExpect(jsonPath("$.pagosActivos").value(false));
        assertThat(c.cuentaCompra()).hasSize(64).doesNotContain(String.valueOf(c.id()));
    }

    @Test
    void elPlanPideToken() throws Exception {
        mvc.perform(get("/api/v1/plan")).andExpect(status().isUnauthorized());
    }

    @Test
    void sinCredencialesDeGoogleNoSeActiva() throws Exception {
        Cuenta c = cuenta();
        comprar(c, PRODUCTO, "token-" + UUID.randomUUID())
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("BILLING_NOT_CONFIGURED"));
    }

    @Test
    void unaCompraValidaActivaPremiumYSubeElLimite() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta c = cuenta();
        String token = "token-" + UUID.randomUUID();
        when(googlePlay.consultar(token)).thenReturn(activa(c.cuentaCompra()));
        for (int i = 0; i < 10; i++) {
            usosIa.save(new UsoIa(c.id(), "EVALUACION"));
        }

        comprar(c, PRODUCTO, token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plan").value("PREMIUM"))
                .andExpect(jsonPath("$.limiteDiario").value(20))
                .andExpect(jsonPath("$.restantesHoy").value(10))
                .andExpect(jsonPath("$.premiumHasta").exists());
        verify(googlePlay).reconocer(PRODUCTO, token);
    }

    @Test
    void unaCompraYaReconocidaNoSeReconoceOtraVez() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta c = cuenta();
        String token = "token-" + UUID.randomUUID();
        when(googlePlay.consultar(token)).thenReturn(new EstadoCompra(PRODUCTO, "SUBSCRIPTION_STATE_ACTIVE",
                Instant.now().plus(Duration.ofDays(30)), true, null));

        comprar(c, PRODUCTO, token).andExpect(status().isOk());
        verify(googlePlay, never()).reconocer(anyString(), anyString());
    }

    @Test
    void laCompraDeUnaCuentaNoSirveParaOtra() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta ana = cuenta();
        Cuenta luis = cuenta();
        String token = "token-" + UUID.randomUUID();
        when(googlePlay.consultar(token)).thenReturn(activa(null));

        comprar(ana, PRODUCTO, token).andExpect(status().isOk());
        comprar(luis, PRODUCTO, token)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PURCHASE_OTHER_ACCOUNT"));
    }

    @Test
    void unaCompraHechaDesdeOtraCuentaSeRechaza() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta ana = cuenta();
        Cuenta luis = cuenta();
        String token = "token-" + UUID.randomUUID();
        when(googlePlay.consultar(token)).thenReturn(activa(ana.cuentaCompra()));

        comprar(luis, PRODUCTO, token)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PURCHASE_OTHER_ACCOUNT"));
    }

    @Test
    void otroProductoNoActivaPremium() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta c = cuenta();
        comprar(c, "otro_producto", "token-" + UUID.randomUUID())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PURCHASE_INVALID"));

        String token = "token-" + UUID.randomUUID();
        when(googlePlay.consultar(token)).thenReturn(new EstadoCompra("otro_producto", "SUBSCRIPTION_STATE_ACTIVE",
                Instant.now().plus(Duration.ofDays(30)), true, null));
        comprar(c, PRODUCTO, token)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PURCHASE_INVALID"));
    }

    @Test
    void unaSuscripcionCaducadaOFalsaNoActivaPremium() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta c = cuenta();
        String caducada = "token-" + UUID.randomUUID();
        when(googlePlay.consultar(caducada)).thenReturn(new EstadoCompra(PRODUCTO, "SUBSCRIPTION_STATE_EXPIRED",
                Instant.now().minus(Duration.ofDays(1)), true, null));
        comprar(c, PRODUCTO, caducada)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PURCHASE_INVALID"));

        String falsa = "token-" + UUID.randomUUID();
        when(googlePlay.consultar(falsa)).thenThrow(new CompraNoValidaException("Google Play no reconoce esta compra."));
        comprar(c, PRODUCTO, falsa)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PURCHASE_INVALID"));
        assertThat(suscripciones.findByUsuarioId(c.id())).isEmpty();
    }

    @Test
    void alVencerSePreguntaAGoogleSiSeRenovo() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta c = cuenta();
        String token = "token-" + UUID.randomUUID();
        Suscripcion s = new Suscripcion(c.id());
        Instant haceDosHoras = Instant.now().minus(Duration.ofHours(2));
        s.actualizar(PRODUCTO, token, new EstadoCompra(PRODUCTO, "SUBSCRIPTION_STATE_ACTIVE",
                haceDosHoras, true, null), haceDosHoras);
        suscripciones.save(s);
        when(googlePlay.consultar(token)).thenReturn(activa(null));

        mvc.perform(get("/api/v1/plan").header(HttpHeaders.AUTHORIZATION, bearer(c.token())))
                .andExpect(jsonPath("$.plan").value("PREMIUM"));
    }

    @Test
    void siGoogleDiceQueSeCanceloVuelveAGratis() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta c = cuenta();
        String token = "token-" + UUID.randomUUID();
        Suscripcion s = new Suscripcion(c.id());
        Instant ayer = Instant.now().minus(Duration.ofDays(2));
        s.actualizar(PRODUCTO, token, activa(null), ayer);
        suscripciones.save(s);
        // Reembolso: Google la da por caducada.
        when(googlePlay.consultar(token)).thenReturn(new EstadoCompra(PRODUCTO, "SUBSCRIPTION_STATE_EXPIRED",
                Instant.now().minus(Duration.ofMinutes(1)), true, null));

        mvc.perform(get("/api/v1/plan").header(HttpHeaders.AUTHORIZATION, bearer(c.token())))
                .andExpect(jsonPath("$.plan").value("GRATIS"));
    }

    @Test
    void borrarLaCuentaBorraLaSuscripcion() throws Exception {
        when(googlePlay.configurado()).thenReturn(true);
        Cuenta c = cuenta();
        String token = "token-" + UUID.randomUUID();
        when(googlePlay.consultar(token)).thenReturn(activa(null));
        comprar(c, PRODUCTO, token).andExpect(status().isOk());

        mvc.perform(get("/api/v1/cuenta/exportacion").header(HttpHeaders.AUTHORIZATION, bearer(c.token())))
                .andExpect(jsonPath("$.suscripcion.productoId").value(PRODUCTO))
                .andExpect(jsonPath("$.suscripcion.tokenCompra").doesNotExist());

        mvc.perform(delete("/api/v1/cuenta").header(HttpHeaders.AUTHORIZATION, bearer(c.token())))
                .andExpect(status().isNoContent());
        assertThat(suscripciones.findByUsuarioId(c.id())).isEmpty();
    }
}
