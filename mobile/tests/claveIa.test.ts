import * as SecureStore from 'expo-secure-store';
import { api } from '@/api';
import {
  _reiniciarClaveIa,
  borrarClaveIa,
  cabecerasClaveIa,
  cargarClaveIa,
  claveOculta,
  esClaveValida,
  guardarClaveIa,
} from '@/claveIa';

const mockGuardado = new Map<string, string>();

jest.mock('expo-secure-store', () => ({
  getItemAsync: jest.fn(async (k: string) => mockGuardado.get(k) ?? null),
  setItemAsync: jest.fn(async (k: string, v: string) => void mockGuardado.set(k, v)),
  deleteItemAsync: jest.fn(async (k: string) => void mockGuardado.delete(k)),
}));

jest.mock('expo-file-system', () => ({ File: jest.fn(), Paths: { cache: '/cache' } }));

const fetchSimulado = jest.fn(async () => ({ ok: true, status: 201, text: async () => '{}' }) as unknown as Response);
globalThis.fetch = fetchSimulado as unknown as typeof fetch;

const CLAVE = 'AIzaSyClaveDePrueba1234567890';

beforeEach(() => {
  mockGuardado.clear();
  _reiniciarClaveIa();
});

describe('clave de IA propia', () => {
  it('sin clave no manda cabeceras', async () => {
    expect(await cargarClaveIa()).toBeNull();
    expect(await cabecerasClaveIa()).toEqual({});
  });

  it('guarda la clave en SecureStore y la manda en las cabeceras', async () => {
    await guardarClaveIa('gemini', `  ${CLAVE} `);

    expect(SecureStore.setItemAsync).toHaveBeenCalled();
    _reiniciarClaveIa();
    expect(await cabecerasClaveIa()).toEqual({ 'X-IA-Proveedor': 'gemini', 'X-IA-Clave': CLAVE });
  });

  it('rechaza claves con espacios o demasiado cortas', async () => {
    expect(esClaveValida('corta')).toBe(false);
    expect(esClaveValida('dos palabras 1234567890')).toBe(false);
    await expect(guardarClaveIa('qwen', 'corta')).rejects.toThrow();
    expect(await cargarClaveIa()).toBeNull();
  });

  it('borrar la clave quita las cabeceras', async () => {
    await guardarClaveIa('deepseek', CLAVE);
    await borrarClaveIa();
    expect(await cabecerasClaveIa()).toEqual({});
  });

  it('ignora lo mockGuardado si está roto', async () => {
    mockGuardado.set('luzverde.claveIa', '{"proveedor":"openai","clave":"x"}');
    expect(await cargarClaveIa()).toBeNull();
  });

  it('solo enseña el final de la clave', () => {
    expect(claveOculta(CLAVE)).toBe('••••7890');
  });

  it('la evaluación y el CV llevan la clave propia; el resto de peticiones no', async () => {
    await guardarClaveIa('qwen', CLAVE);

    await api.evaluar('oferta');
    await api.generarCv('oferta');
    await api.evaluaciones();

    const cabeceras = fetchSimulado.mock.calls.map((c) => (c as unknown as [string, RequestInit])[1].headers as Record<string, string>);
    expect(cabeceras[0]['X-IA-Clave']).toBe(CLAVE);
    expect(cabeceras[0]['X-IA-Proveedor']).toBe('qwen');
    expect(cabeceras[1]['X-IA-Clave']).toBe(CLAVE);
    expect(cabeceras[2]['X-IA-Clave']).toBeUndefined();
  });
});
