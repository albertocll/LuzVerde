package es.albertocll.luzverde.plan;

import es.albertocll.luzverde.ia.LimiteUsoService;
import es.albertocll.luzverde.seguridad.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/plan")
@Tag(name = "Plan")
public class PlanController {

    /**
     * @param plan          GRATIS o PREMIUM
     * @param limiteDiario  usos de IA al día de ese plan
     * @param usadosHoy     usos de IA gastados hoy
     * @param restantesHoy  usos que quedan hoy
     * @param premiumHasta  fin del periodo pagado, o null en el plan gratis
     * @param productoId    id de la suscripción que la app debe ofrecer
     * @param cuentaCompra  valor que la app pasa a Google Play como obfuscatedAccountId
     * @param pagosActivos  si el servidor puede comprobar compras
     */
    public record PlanResponse(Plan plan, int limiteDiario, long usadosHoy, long restantesHoy, Instant premiumHasta,
                               String productoId, String cuentaCompra, boolean pagosActivos) {
    }

    public record CompraGooglePlay(
            @NotBlank @Size(max = 100) String productoId,
            @NotBlank @Size(max = 1024) String tokenCompra) {
    }

    private final PlanService planes;
    private final LimiteUsoService limite;
    private final GooglePlayClient googlePlay;
    private final PlanesProperties propiedades;

    public PlanController(PlanService planes, LimiteUsoService limite, GooglePlayClient googlePlay,
                          PlanesProperties propiedades) {
        this.planes = planes;
        this.limite = limite;
        this.googlePlay = googlePlay;
        this.propiedades = propiedades;
    }

    @GetMapping
    @Operation(summary = "Plan del usuario y usos de IA que le quedan hoy")
    public PlanResponse obtener(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        Long id = usuario.id();
        Instant hasta = planes.suscripcionVigente(id).map(Suscripcion::getCaducaEn).orElse(null);
        Plan plan = hasta != null ? Plan.PREMIUM : Plan.GRATIS;
        int limiteDiario = planes.limiteDiario(plan);
        long usados = limite.usadosHoy(id);
        return new PlanResponse(plan, limiteDiario, usados, Math.max(0, limiteDiario - usados), hasta,
                propiedades.googlePlay().productoId(), planes.cuentaCompra(id), googlePlay.configurado());
    }

    @PostMapping("/google-play")
    @Operation(summary = "Activa Premium con una compra de Google Play",
            description = "La app llama aquí después de comprar. El servidor comprueba la compra con Google, "
                    + "la reconoce y devuelve el plan actualizado.")
    public PlanResponse activar(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
                                @Valid @RequestBody CompraGooglePlay compra) {
        planes.activarGooglePlay(usuario.id(), compra.productoId(), compra.tokenCompra());
        return obtener(usuario);
    }
}
