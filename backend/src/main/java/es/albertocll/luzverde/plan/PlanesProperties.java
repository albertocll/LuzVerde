package es.albertocll.luzverde.plan;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Planes y cobro con Google Play.
 *
 * @param limiteGratis  usos de IA al día en el plan gratis
 * @param limitePremium usos de IA al día en Premium (un tope alto para que nadie dispare el gasto)
 * @param googlePlay    datos para comprobar las compras con la API de Google Play
 */
@ConfigurationProperties(prefix = "luzverde.planes")
public record PlanesProperties(int limiteGratis, int limitePremium, GooglePlay googlePlay) {

    /**
     * @param paquete      nombre del paquete Android (applicationId)
     * @param productoId   id de la suscripción Premium en Play Console
     * @param credenciales JSON de la cuenta de servicio de Google Cloud, en Base64. Vacío desactiva el cobro.
     */
    public record GooglePlay(String paquete, String productoId, String credenciales) {
    }
}
