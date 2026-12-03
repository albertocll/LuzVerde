import { fechaCorta } from './formato';
import type { PlanInfo } from './tipos';

/** Paquete de la app en Google Play. Coincide con android.package de app.json. */
export const PAQUETE_ANDROID = 'es.albertocll.luzverde';

/** Lo que usamos de una oferta de suscripción de Google Play. */
export interface OfertaSuscripcion {
  id: string;
  basePlanIdAndroid?: string | null;
  offerTokenAndroid?: string | null;
  displayPrice: string;
  price: number;
}

/**
 * Elige la oferta con la que se compra. Google exige un offerToken. Si hay varias (plan base y
 * promociones), se coge la más barata que tenga token, que es la que Google dejaría al usuario.
 */
export function elegirOferta(ofertas: OfertaSuscripcion[] | null | undefined): OfertaSuscripcion | null {
  const validas = (ofertas ?? []).filter((o) => !!o.offerTokenAndroid);
  if (!validas.length) return null;
  return validas.reduce((barata, o) => (o.price < barata.price ? o : barata));
}

/** Frase corta con los usos de hoy. */
export function textoUsos(plan: PlanInfo): string {
  if (plan.restantesHoy === 0) return `Has gastado los ${plan.limiteDiario} usos de IA de hoy.`;
  const uso = plan.restantesHoy === 1 ? 'uso' : 'usos';
  return `Te quedan ${plan.restantesHoy} ${uso} de IA hoy de ${plan.limiteDiario}.`;
}

export function textoPlan(plan: PlanInfo): string {
  if (plan.plan === 'PREMIUM') {
    return plan.premiumHasta ? `Premium hasta el ${fechaCorta(plan.premiumHasta)}` : 'Premium';
  }
  return 'Plan gratis';
}

/** Página de Play Store donde el usuario cancela o cambia la suscripción. */
export function urlGestionarSuscripcion(productoId: string): string {
  return `https://play.google.com/store/account/subscriptions?sku=${encodeURIComponent(productoId)}&package=${PAQUETE_ANDROID}`;
}
