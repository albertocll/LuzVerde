package es.albertocll.luzverde.plan;

import java.time.Instant;

/**
 * Lo que Google Play dice de una compra de suscripción.
 *
 * @param productoId     id del producto en Play Console
 * @param estado         subscriptionState de Google, por ejemplo SUBSCRIPTION_STATE_ACTIVE
 * @param caducaEn       fin del periodo pagado
 * @param reconocida     si la compra ya se reconoció (Google la reembolsa a los 3 días si no)
 * @param cuentaOfuscada id de cuenta que la app pasó al comprar, o null
 */
public record EstadoCompra(String productoId, String estado, Instant caducaEn, boolean reconocida,
                           String cuentaOfuscada) {
}
