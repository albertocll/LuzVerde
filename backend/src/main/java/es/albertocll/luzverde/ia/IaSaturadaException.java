package es.albertocll.luzverde.ia;

/** El servidor ha llegado a su tope diario de usos de IA entre todos los usuarios. */
public class IaSaturadaException extends RuntimeException {

    public IaSaturadaException() {
        super("La IA ha llegado a su tope de hoy entre todos los usuarios. Vuelve a intentarlo mañana.");
    }
}
