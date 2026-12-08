package es.albertocll.luzverde.ia;

public class IaNoConfiguradaException extends RuntimeException {

    public IaNoConfiguradaException() {
        super("El servidor no tiene clave de IA. Añade la tuya en Perfil para usar la IA.");
    }
}
