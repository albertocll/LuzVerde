import { Text } from 'react-native';
import { Tarjeta } from './ui';
import { texto } from '@/tema';
import type { PlanInfo } from '@/tipos';

/** En la web no hay Google Play. Premium se compra desde la app de Android. */
export function CompraPremium(_: { plan: PlanInfo; alActivar: (plan: PlanInfo) => void }) {
  return (
    <Tarjeta>
      <Text style={texto.suave}>Premium se compra desde la app de Android, con tu cuenta de Google Play.</Text>
    </Tarjeta>
  );
}
