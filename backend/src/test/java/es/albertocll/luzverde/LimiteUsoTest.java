package es.albertocll.luzverde;

import es.albertocll.luzverde.ia.ClaudeProperties;
import es.albertocll.luzverde.ia.IaSaturadaException;
import es.albertocll.luzverde.ia.LimiteSuperadoException;
import es.albertocll.luzverde.ia.LimiteUsoService;
import es.albertocll.luzverde.ia.UsoIaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LimiteUsoTest extends TestBase {

    @Autowired
    private LimiteUsoService limite;

    @Autowired
    private UsoIaRepository usos;

    @Autowired
    private ClaudeProperties propiedades;

    @Autowired
    private Clock reloj;

    @Autowired
    private JdbcTemplate jdbc;

    private static long usuarioNuevo() {
        return ThreadLocalRandom.current().nextLong(1_000_000_000L, Long.MAX_VALUE);
    }

    /** Veinte peticiones a la vez del mismo usuario: solo pasan las diez del límite. */
    @Test
    void elLimitePorUsuarioAguantaPeticionesALaVez() throws Exception {
        long usuario = usuarioNuevo();
        int hilos = 20;
        ExecutorService pool = Executors.newFixedThreadPool(hilos);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<Boolean>> resultados = new ArrayList<>();
        for (int i = 0; i < hilos; i++) {
            resultados.add(pool.submit(() -> {
                salida.await();
                try {
                    limite.consumir(usuario, "EVALUACION");
                    return true;
                } catch (LimiteSuperadoException e) {
                    return false;
                }
            }));
        }
        salida.countDown();
        int aceptadas = 0;
        for (Future<Boolean> r : resultados) {
            if (r.get()) {
                aceptadas++;
            }
        }
        pool.shutdown();

        assertThat(aceptadas).isEqualTo(10);
        assertThat(usos.countByUsuarioIdAndCreadoEnGreaterThanEqual(usuario, Instant.EPOCH)).isEqualTo(10);
    }

    /** El tope global corta aunque el usuario tenga usos libres. */
    @Test
    void elTopeGlobalFrenaATodos() {
        long hoy = usos.countByCreadoEnGreaterThanEqual(Instant.now().minusSeconds(86_400 * 2));
        LimiteUsoService conTope = new LimiteUsoService(usos, propiedades, reloj, jdbc, (int) hoy + 2);

        conTope.consumir(usuarioNuevo(), "CV");
        conTope.consumir(usuarioNuevo(), "CV");

        assertThatThrownBy(() -> conTope.consumir(usuarioNuevo(), "CV"))
                .isInstanceOf(IaSaturadaException.class);
    }
}
