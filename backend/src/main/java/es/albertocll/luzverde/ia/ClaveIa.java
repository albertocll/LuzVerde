package es.albertocll.luzverde.ia;

import java.util.regex.Pattern;

/**
 * Clave de IA que manda el usuario en la petición, para pagar sus consultas con su propia cuenta.
 *
 * <p>El servidor no la guarda ni la escribe en los logs: solo la usa para esa llamada.
 * {@link #toString()} la oculta para que no aparezca por error en una traza.</p>
 *
 * @param proveedor a qué API va la consulta
 * @param clave     la clave tal cual la da el proveedor
 */
public record ClaveIa(ProveedorIa proveedor, String clave) {

    /** Letras, números y los signos que usan las claves reales. Sin espacios ni saltos de línea. */
    private static final Pattern FORMATO = Pattern.compile("[A-Za-z0-9_\\-.:]{16,300}");

    public ClaveIa {
        if (proveedor == null) {
            throw new ClaveIaNoValidaException("Falta el proveedor de IA");
        }
        if (clave == null || !FORMATO.matcher(clave).matches()) {
            throw new ClaveIaNoValidaException("La clave de IA no tiene un formato válido");
        }
    }

    /**
     * Lee las cabeceras de la petición. Si no llega ninguna, devuelve null y se usa la IA del servidor.
     * Si llega solo una de las dos, es un error del cliente.
     */
    public static ClaveIa desdeCabeceras(String proveedor, String clave) {
        boolean sinProveedor = proveedor == null || proveedor.isBlank();
        boolean sinClave = clave == null || clave.isBlank();
        if (sinProveedor && sinClave) {
            return null;
        }
        if (sinClave) {
            throw new ClaveIaNoValidaException("Falta la clave de IA");
        }
        return new ClaveIa(ProveedorIa.desde(proveedor), clave.trim());
    }

    @Override
    public String toString() {
        return "ClaveIa[" + proveedor + ", ****]";
    }
}
