import Ionicons from '@expo/vector-icons/Ionicons';
import { useFocusEffect } from 'expo-router';
import { useCallback, useState } from 'react';
import { Linking, Text, View } from 'react-native';
import { api, ErrorApi } from '@/api';
import { CompraPremium } from '@/componentes/CompraPremium';
import { AvisoError, Boton, Cargando, Pantalla, Seccion, Tarjeta } from '@/componentes/ui';
import { textoPlan, textoUsos, urlGestionarSuscripcion } from '@/premium';
import { color, espacio, texto } from '@/tema';
import type { PlanInfo } from '@/tipos';

const VENTAJAS = [
  'Hasta 30 evaluaciones y CV al día, en vez de 3',
  'Evalúa todas las ofertas que encuentres antes de aplicar',
  'Un CV y una carta a medida para cada candidatura',
];

export default function PantallaPremium() {
  const [plan, setPlan] = useState<PlanInfo | null>(null);
  const [error, setError] = useState<string | null>(null);

  useFocusEffect(
    useCallback(() => {
      api
        .plan()
        .then(setPlan)
        .catch((e) => setError(e instanceof ErrorApi ? e.message : 'No se ha podido cargar tu plan.'));
    }, []),
  );

  if (!plan) {
    return error ? (
      <Pantalla titulo="Premium">
        <AvisoError mensaje={error} />
      </Pantalla>
    ) : (
      <Cargando />
    );
  }

  const premium = plan.plan === 'PREMIUM';

  return (
    <Pantalla titulo={premium ? 'Eres Premium' : 'LuzVerde Premium'} subtitulo={textoPlan(plan)}>
      <Tarjeta estilo={{ marginBottom: espacio.l }}>
        <Text style={texto.etiqueta}>Hoy</Text>
        <Text style={[texto.cuerpo, { marginTop: espacio.xs }]}>{textoUsos(plan)}</Text>
      </Tarjeta>

      <Seccion titulo={premium ? 'Lo que tienes' : 'Lo que ganas'}>
        <View style={{ gap: espacio.s, marginBottom: espacio.l }}>
          {VENTAJAS.map((v) => (
            <View key={v} style={{ flexDirection: 'row', gap: espacio.s, alignItems: 'center' }}>
              <Ionicons name="checkmark-circle" size={20} color={color.primario} />
              <Text style={[texto.cuerpo, { flex: 1 }]}>{v}</Text>
            </View>
          ))}
        </View>
      </Seccion>

      {premium ? (
        <Boton
          titulo="Gestionar o cancelar en Google Play"
          variante="secundario"
          icono="open-outline"
          alPulsar={() => Linking.openURL(urlGestionarSuscripcion(plan.productoId))}
        />
      ) : (
        <CompraPremium plan={plan} alActivar={setPlan} />
      )}
    </Pantalla>
  );
}
