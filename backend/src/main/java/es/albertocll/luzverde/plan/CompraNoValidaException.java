package es.albertocll.luzverde.plan;

public class CompraNoValidaException extends RuntimeException {

    public CompraNoValidaException(String mensaje) {
        super(mensaje);
    }
}
