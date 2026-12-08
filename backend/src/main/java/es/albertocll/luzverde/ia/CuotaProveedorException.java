package es.albertocll.luzverde.ia;

/** El proveedor de IA del usuario ha rechazado la consulta porque su cuenta ha llegado a su límite. */
public class CuotaProveedorException extends RuntimeException {

    public CuotaProveedorException() {
        super("Tu proveedor de IA ha rechazado la consulta por límite de uso. "
                + "Espera un poco o revisa la cuota de tu cuenta.");
    }
}
