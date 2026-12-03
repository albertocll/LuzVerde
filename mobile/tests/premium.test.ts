import { elegirOferta, textoPlan, textoUsos, urlGestionarSuscripcion } from '@/premium';
import type { PlanInfo } from '@/tipos';

const gratis: PlanInfo = {
  plan: 'GRATIS',
  limiteDiario: 3,
  usadosHoy: 1,
  restantesHoy: 2,
  premiumHasta: null,
  productoId: 'luzverde_premium',
  cuentaCompra: 'hash',
  pagosActivos: true,
};

describe('premium', () => {
  it('elige la oferta más barata que se puede comprar', () => {
    const oferta = elegirOferta([
      { id: 'mensual', offerTokenAndroid: 'a', displayPrice: '2,99 €', price: 2.99 },
      { id: 'promo', offerTokenAndroid: 'b', displayPrice: '1,99 €', price: 1.99 },
      { id: 'sin-token', offerTokenAndroid: null, displayPrice: '0,99 €', price: 0.99 },
    ]);
    expect(oferta?.id).toBe('promo');
  });

  it('sin ofertas con token no hay nada que comprar', () => {
    expect(elegirOferta([])).toBeNull();
    expect(elegirOferta(undefined)).toBeNull();
    expect(elegirOferta([{ id: 'x', displayPrice: '1 €', price: 1 }])).toBeNull();
  });

  it('cuenta los usos que quedan', () => {
    expect(textoUsos(gratis)).toBe('Te quedan 2 usos de IA hoy de 3.');
    expect(textoUsos({ ...gratis, restantesHoy: 1 })).toBe('Te quedan 1 uso de IA hoy de 3.');
    expect(textoUsos({ ...gratis, restantesHoy: 0 })).toBe('Has gastado los 3 usos de IA de hoy.');
  });

  it('nombra el plan con su fecha de fin', () => {
    expect(textoPlan(gratis)).toBe('Plan gratis');
    expect(textoPlan({ ...gratis, plan: 'PREMIUM', premiumHasta: '2027-01-05T10:00:00Z' })).toMatch(/^Premium hasta el 5 /);
  });

  it('lleva a la suscripción de esta app en Play Store', () => {
    expect(urlGestionarSuscripcion('luzverde_premium')).toBe(
      'https://play.google.com/store/account/subscriptions?sku=luzverde_premium&package=es.albertocll.luzverde',
    );
  });
});
