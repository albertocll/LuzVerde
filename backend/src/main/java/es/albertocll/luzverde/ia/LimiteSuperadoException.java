package es.albertocll.luzverde.ia;

import es.albertocll.luzverde.plan.Plan;

public class LimiteSuperadoException extends RuntimeException {

    private final Plan plan;

    public LimiteSuperadoException(int limite, Plan plan) {
        super(plan == Plan.GRATIS
                ? "Has usado los " + limite + " usos de IA gratis de hoy. Vuelve mañana o pásate a Premium."
                : "Has llegado al límite de " + limite + " usos de IA por hoy. Vuelve a intentarlo mañana.");
        this.plan = plan;
    }

    public Plan getPlan() {
        return plan;
    }
}
