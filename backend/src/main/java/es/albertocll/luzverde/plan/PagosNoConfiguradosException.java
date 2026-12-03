package es.albertocll.luzverde.plan;

public class PagosNoConfiguradosException extends RuntimeException {

    public PagosNoConfiguradosException() {
        super("Los pagos no están activados en este servidor.");
    }
}
