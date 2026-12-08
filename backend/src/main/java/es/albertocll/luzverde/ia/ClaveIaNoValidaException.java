package es.albertocll.luzverde.ia;

/** La clave de IA que manda el usuario falta, tiene un formato raro o el proveedor la rechaza. */
public class ClaveIaNoValidaException extends RuntimeException {

    public ClaveIaNoValidaException(String mensaje) {
        super(mensaje);
    }
}
