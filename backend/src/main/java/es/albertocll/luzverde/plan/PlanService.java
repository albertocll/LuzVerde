package es.albertocll.luzverde.plan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Set;

/**
 * Decide si un usuario es Premium y activa la suscripción comprada en Google Play.
 * Google es la fuente de verdad: el backend guarda hasta cuándo está pagado y lo vuelve a
 * preguntar cuando vence (renovación) y una vez al día (reembolsos y cancelaciones).
 */
@Service
public class PlanService {

    private static final Logger log = LoggerFactory.getLogger(PlanService.class);

    /** Estados en los que el periodo pagado sigue dando acceso. CANCELED quiere decir que no se renovará. */
    private static final Set<String> ESTADOS_CON_ACCESO = Set.of(
            "SUBSCRIPTION_STATE_ACTIVE", "SUBSCRIPTION_STATE_IN_GRACE_PERIOD", "SUBSCRIPTION_STATE_CANCELED");

    private static final Duration REVISAR_CADA = Duration.ofHours(24);
    private static final Duration REVISAR_CADUCADA_CADA = Duration.ofHours(1);

    private final SuscripcionRepository suscripciones;
    private final GooglePlayClient googlePlay;
    private final PlanesProperties propiedades;
    private final Clock reloj;

    public PlanService(SuscripcionRepository suscripciones, GooglePlayClient googlePlay,
                       PlanesProperties propiedades, Clock reloj) {
        this.suscripciones = suscripciones;
        this.googlePlay = googlePlay;
        this.propiedades = propiedades;
        this.reloj = reloj;
    }

    @Transactional
    public Optional<Suscripcion> suscripcionVigente(Long usuarioId) {
        Instant ahora = reloj.instant();
        return suscripciones.findByUsuarioId(usuarioId)
                .map(s -> revisarSiToca(s, ahora))
                .filter(s -> tieneAcceso(s.getEstado(), s, ahora));
    }

    @Transactional
    public Plan plan(Long usuarioId) {
        return suscripcionVigente(usuarioId).isPresent() ? Plan.PREMIUM : Plan.GRATIS;
    }

    public int limiteDiario(Plan plan) {
        return plan == Plan.PREMIUM ? propiedades.limitePremium() : propiedades.limiteGratis();
    }

    /**
     * Activa Premium con una compra hecha en la app. Comprueba la compra con Google, que sea de esta
     * cuenta y del producto Premium, y la reconoce para que Google no la reembolse.
     */
    @Transactional
    public void activarGooglePlay(Long usuarioId, String productoId, String tokenCompra) {
        if (!googlePlay.configurado()) {
            throw new PagosNoConfiguradosException();
        }
        String productoPremium = propiedades.googlePlay().productoId();
        if (!productoPremium.equals(productoId)) {
            throw new CompraNoValidaException("Ese producto no es la suscripción Premium.");
        }
        suscripciones.findByTokenCompra(tokenCompra)
                .filter(s -> !s.getUsuarioId().equals(usuarioId))
                .ifPresent(s -> {
                    throw new CompraDeOtraCuentaException();
                });

        EstadoCompra compra = googlePlay.consultar(tokenCompra);
        if (!productoPremium.equals(compra.productoId())) {
            throw new CompraNoValidaException("Ese producto no es la suscripción Premium.");
        }
        if (compra.cuentaOfuscada() != null && !compra.cuentaOfuscada().equals(cuentaCompra(usuarioId))) {
            throw new CompraDeOtraCuentaException();
        }
        Instant ahora = reloj.instant();
        if (!tieneAcceso(compra.estado(), compra.caducaEn(), ahora)) {
            throw new CompraNoValidaException("La suscripción no está activa.");
        }
        if (!compra.reconocida()) {
            googlePlay.reconocer(productoId, tokenCompra);
        }
        Suscripcion s = suscripciones.findByUsuarioId(usuarioId).orElseGet(() -> new Suscripcion(usuarioId));
        s.actualizar(productoId, tokenCompra, compra, ahora);
        suscripciones.save(s);
    }

    /**
     * Identificador que la app pasa a Google al comprar (obfuscatedAccountId). Así una compra queda
     * atada a esta cuenta. Es un hash: Google no recibe el id ni el correo del usuario.
     */
    public String cuentaCompra(Long usuarioId) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(("luzverde-cuenta-" + usuarioId).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private Suscripcion revisarSiToca(Suscripcion s, Instant ahora) {
        boolean caducada = !s.activaEn(ahora);
        Duration intervalo = caducada ? REVISAR_CADUCADA_CADA : REVISAR_CADA;
        if (!googlePlay.configurado() || s.getComprobadoEn().plus(intervalo).isAfter(ahora)) {
            return s;
        }
        try {
            s.actualizar(s.getProductoId(), s.getTokenCompra(), googlePlay.consultar(s.getTokenCompra()), ahora);
        } catch (CompraNoValidaException e) {
            s.actualizar(s.getProductoId(), s.getTokenCompra(),
                    new EstadoCompra(s.getProductoId(), "SUBSCRIPTION_STATE_EXPIRED", ahora, true, null), ahora);
        } catch (GooglePlayException e) {
            // Si Google no responde, se mantiene lo último que sabíamos y se reintenta en la siguiente petición.
            log.warn("No se ha podido revisar la suscripción {} en Google Play", s.getId());
        }
        return s;
    }

    private static boolean tieneAcceso(String estado, Suscripcion s, Instant ahora) {
        return tieneAcceso(estado, s.getCaducaEn(), ahora);
    }

    private static boolean tieneAcceso(String estado, Instant caducaEn, Instant ahora) {
        return ESTADOS_CON_ACCESO.contains(estado) && caducaEn != null && caducaEn.isAfter(ahora);
    }
}
