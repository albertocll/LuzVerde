package es.albertocll.luzverde.plan;

public class CompraDeOtraCuentaException extends RuntimeException {

    public CompraDeOtraCuentaException() {
        super("Esta compra ya está asociada a otra cuenta de LuzVerde.");
    }
}
