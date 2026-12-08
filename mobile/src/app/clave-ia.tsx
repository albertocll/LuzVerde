import { router, useFocusEffect } from 'expo-router';
import { useCallback, useState } from 'react';
import { Linking, Text, View } from 'react-native';
import { AvisoError, Boton, Campo, Chip, Pantalla, Seccion, Tarjeta } from '@/componentes/ui';
import {
  borrarClaveIa,
  cargarClaveIa,
  claveOculta,
  esClaveValida,
  guardarClaveIa,
  nombreProveedor,
  PROVEEDORES,
  type ClaveIa,
  type ProveedorIa,
} from '@/claveIa';
import { espacio, texto } from '@/tema';

export default function PantallaClaveIa() {
  const [actual, setActual] = useState<ClaveIa | null>(null);
  const [proveedor, setProveedor] = useState<ProveedorIa>('gemini');
  const [clave, setClave] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [guardando, setGuardando] = useState(false);

  useFocusEffect(
    useCallback(() => {
      cargarClaveIa().then((c) => {
        setActual(c);
        if (c) setProveedor(c.proveedor);
      });
    }, []),
  );

  const info = PROVEEDORES.find((p) => p.id === proveedor)!;

  const guardar = async () => {
    setError(null);
    if (!esClaveValida(clave)) {
      setError('La clave no tiene buen formato. Cópiala entera, sin espacios.');
      return;
    }
    setGuardando(true);
    try {
      await guardarClaveIa(proveedor, clave);
      setClave('');
      setActual(await cargarClaveIa());
      router.back();
    } catch (e) {
      setError(e instanceof Error ? e.message : 'No se ha podido guardar la clave.');
    } finally {
      setGuardando(false);
    }
  };

  const quitar = async () => {
    await borrarClaveIa();
    setActual(null);
  };

  return (
    <Pantalla titulo="Tu clave de IA" subtitulo="Opcional. Sin límite diario de la app.">
      <Tarjeta estilo={{ marginBottom: espacio.l }}>
        <Text style={texto.cuerpo}>
          Si tienes una clave de API de Gemini, Qwen, DeepSeek o Claude, pégala aquí. Tus evaluaciones y CV irán a tu
          cuenta y no gastarán los usos gratis del día.
        </Text>
        <Text style={[texto.suave, { marginTop: espacio.s, fontSize: 13 }]}>
          La clave se guarda cifrada en este móvil. El servidor la usa solo para cada consulta y no la guarda. Se borra
          al cerrar sesión.
        </Text>
      </Tarjeta>

      {actual ? (
        <Tarjeta estilo={{ marginBottom: espacio.l }}>
          <Text style={texto.etiqueta}>
            En uso: {nombreProveedor(actual.proveedor)} {claveOculta(actual.clave)}
          </Text>
          <Boton titulo="Quitar mi clave" variante="peligro" icono="trash-outline" alPulsar={quitar} estilo={{ marginTop: espacio.m }} />
        </Tarjeta>
      ) : null}

      <Seccion titulo="Proveedor">
        <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: espacio.s, marginBottom: espacio.s }}>
          {PROVEEDORES.map((p) => (
            <Chip key={p.id} texto={p.nombre} activo={proveedor === p.id} alPulsar={() => setProveedor(p.id)} />
          ))}
        </View>
        <Text style={[texto.suave, { fontSize: 13, marginBottom: espacio.s }]}>{info.precio}</Text>
        <Boton
          titulo={`Conseguir una clave de ${info.nombre}`}
          variante="texto"
          icono="open-outline"
          alPulsar={() => Linking.openURL(info.url)}
        />
      </Seccion>

      <Seccion titulo={actual ? 'Cambiar la clave' : 'Clave'}>
        <Campo
          etiqueta={`Clave de ${info.nombre}`}
          value={clave}
          onChangeText={setClave}
          autoCapitalize="none"
          autoCorrect={false}
          secureTextEntry
          placeholder="Pega aquí tu clave"
        />
        <AvisoError mensaje={error} />
        <Boton titulo="Guardar clave" icono="key-outline" alPulsar={guardar} cargando={guardando} />
      </Seccion>
    </Pantalla>
  );
}
