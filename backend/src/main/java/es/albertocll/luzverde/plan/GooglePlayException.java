package es.albertocll.luzverde.plan;

public class GooglePlayException extends RuntimeException {

    public GooglePlayException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
