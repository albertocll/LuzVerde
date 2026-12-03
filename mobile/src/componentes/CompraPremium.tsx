import { isUserCancelledError, useIAP, type Purchase } from 'expo-iap';
import { useEffect, useState } from 'react';
import { Text, View } from 'react-native';
import { api, ErrorApi } from '@/api';
import { elegirOferta, type OfertaSuscripcion } from '@/premium';
import { espacio, texto } from '@/tema';
import type { PlanInfo } from '@/tipos';
import { AvisoError, Boton } from './ui';

/**
 * Compra de Premium con Google Play Billing. La app no decide nada: manda el token de compra al
 * servidor, que lo comprueba con Google y activa Premium. Solo después se cierra la compra.
 */
export function CompraPremium({ plan, alActivar }: { plan: PlanInfo; alActivar: (plan: PlanInfo) => void }) {
  const [error, setError] = useState<string | null>(null);
  const [comprando, setComprando] = useState(false);
  const [restaurando, setRestaurando] = useState(false);

  const confirmar = async (compra: Purchase) => {
    if (compra.productId !== plan.productoId || !compra.purchaseToken) return;
    try {
      const nuevo = await api.activarPremium(compra.productId, compra.purchaseToken);
      // El servidor ya la reconoció. Esto solo la cierra en el móvil; si ya estaba cerrada, da igual.
      await finishTransaction({ purchase: compra, isConsumable: false }).catch(() => undefined);
      alActivar(nuevo);
    } catch (e) {
      setError(e instanceof ErrorApi ? e.message : 'No se ha podido activar Premium. Pulsa "Ya pagué" para reintentarlo.');
    }
  };

  const { connected, subscriptions, fetchProducts, requestPurchase, finishTransaction, getAvailablePurchases, availablePurchases } =
    useIAP({
      onPurchaseSuccess: async (compra) => {
        await confirmar(compra);
        setComprando(false);
      },
      onPurchaseError: (e) => {
        setComprando(false);
        if (!isUserCancelledError(e)) setError('Google Play no ha completado la compra. No se te ha cobrado.');
      },
    });

  useEffect(() => {
    if (connected) {
      fetchProducts({ skus: [plan.productoId], type: 'subs' }).catch(() => undefined);
    }
  }, [connected, plan.productoId]);

  const producto = subscriptions.find((s) => s.id === plan.productoId);
  const oferta = producto ? elegirOferta(producto.subscriptionOffers as OfertaSuscripcion[]) : null;

  const comprar = async () => {
    if (!oferta?.offerTokenAndroid) return;
    setError(null);
    setComprando(true);
    try {
      await requestPurchase({
        type: 'subs',
        request: {
          google: {
            skus: [plan.productoId],
            subscriptionOffers: [{ sku: plan.productoId, offerToken: oferta.offerTokenAndroid }],
            obfuscatedAccountId: plan.cuentaCompra,
          },
        },
      });
    } catch {
      setComprando(false);
    }
  };

  /** Para quien pagó y no se activó (sin conexión, app cerrada) o reinstaló la app. */
  const restaurar = async () => {
    setError(null);
    setRestaurando(true);
    try {
      await getAvailablePurchases();
    } catch {
      setError('No se han podido leer tus compras de Google Play.');
      setRestaurando(false);
    }
  };

  useEffect(() => {
    if (!restaurando) return;
    const compra = availablePurchases.find((c) => c.productId === plan.productoId);
    (compra ? confirmar(compra) : Promise.resolve(setError('No hay ninguna suscripción Premium en esta cuenta de Google.'))).finally(() =>
      setRestaurando(false),
    );
  }, [availablePurchases]);

  if (!plan.pagosActivos) {
    return <Text style={texto.suave}>Los pagos aún no están activos. Muy pronto podrás pasarte a Premium.</Text>;
  }

  return (
    <View style={{ gap: espacio.s }}>
      <AvisoError mensaje={error} />
      <Boton
        titulo={oferta ? `Hazte Premium por ${oferta.displayPrice} al mes` : connected ? 'Cargando precio...' : 'Conectando con Google Play...'}
        icono="star"
        alPulsar={comprar}
        cargando={comprando}
        desactivado={!oferta || comprando}
      />
      <Boton titulo="Ya pagué, activar Premium" variante="texto" alPulsar={restaurar} cargando={restaurando} />
      <Text style={[texto.suave, { fontSize: 12, textAlign: 'center' }]}>
        Se renueva cada mes. Puedes cancelar cuando quieras en Play Store, en Pagos y suscripciones.
      </Text>
    </View>
  );
}
