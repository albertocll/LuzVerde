package es.albertocll.luzverde.ia;

import es.albertocll.luzverde.plan.Plan;
import es.albertocll.luzverde.plan.PlanService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Límite de usos de IA por día natural (hora de Madrid).
 *
 * <p>Hay dos topes. Uno por usuario, que depende de su plan (gratis o Premium) y comparten las
 * evaluaciones y los CV. Y otro para todo el servidor, que frena la factura de la IA del servidor si alguien
 * crea muchas cuentas.</p>
 */
@Service
public class LimiteUsoService {

    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");
    /** Número fijo para el candado de PostgreSQL que ordena las comprobaciones del límite. */
    private static final long CANDADO = 7_340_001L;

    private final UsoIaRepository usos;
    private final PlanService planes;
    private final Clock reloj;
    private final JdbcTemplate jdbc;
    private final int limiteGlobalDiario;

    public LimiteUsoService(UsoIaRepository usos, PlanService planes, Clock reloj, JdbcTemplate jdbc,
                            @Value("${luzverde.ia.limite-global-diario:300}") int limiteGlobalDiario) {
        this.usos = usos;
        this.planes = planes;
        this.reloj = reloj;
        this.jdbc = jdbc;
        this.limiteGlobalDiario = limiteGlobalDiario;
    }

    /**
     * Comprueba los límites y apunta el uso. Se guarda en su propia transacción para que cuente
     * aunque luego la llamada a la IA falle: el gasto ya se habrá producido.
     *
     * <p>Sin el candado, varias peticiones a la vez leerían el mismo contador antes de que ninguna
     * apuntase su uso, y todas pasarían. El candado se suelta solo al cerrar la transacción. El plan
     * se mira antes de cogerlo, porque puede tener que preguntar a Google Play.</p>
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void consumir(Long usuarioId, String tipo) {
        Plan plan = planes.plan(usuarioId);
        int limite = planes.limiteDiario(plan);
        jdbc.queryForList("SELECT pg_advisory_xact_lock(?)", CANDADO);
        if (usadosHoy(usuarioId) >= limite) {
            throw new LimiteSuperadoException(limite, plan);
        }
        if (usos.countByCreadoEnGreaterThanEqual(inicioDelDia()) >= limiteGlobalDiario) {
            throw new IaSaturadaException();
        }
        usos.save(new UsoIa(usuarioId, tipo));
    }

    @Transactional(readOnly = true)
    public long usadosHoy(Long usuarioId) {
        return usos.countByUsuarioIdAndCreadoEnGreaterThanEqual(usuarioId, inicioDelDia());
    }

    @Transactional
    public long restantesHoy(Long usuarioId) {
        return Math.max(0, planes.limiteDiario(planes.plan(usuarioId)) - usadosHoy(usuarioId));
    }

    private Instant inicioDelDia() {
        return LocalDate.now(reloj.withZone(ZONA)).atStartOfDay(ZONA).toInstant();
    }
}
