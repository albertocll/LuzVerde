import { almacen } from './almacen';

/**
 * Clave de IA propia del usuario. Con ella las evaluaciones y los CV van a su cuenta del proveedor
 * y no gastan los usos gratis del día.
 *
 * La clave se guarda cifrada en el móvil (SecureStore) y viaja al servidor en una cabecera solo
 * cuando se pide una evaluación o un CV. El servidor la usa para esa consulta y no la guarda.
 */
export type ProveedorIa = 'claude' | 'gemini' | 'deepseek' | 'qwen';

export interface ClaveIa {
  proveedor: ProveedorIa;
  clave: string;
}

export interface InfoProveedor {
  id: ProveedorIa;
  nombre: string;
  /** Dónde se crea la clave. */
  url: string;
  /** Una frase sobre el precio, para que el usuario elija sabiendo lo que hay. */
  precio: string;
}

export const PROVEEDORES: InfoProveedor[] = [
  {
    id: 'gemini',
    nombre: 'Gemini',
    url: 'https://aistudio.google.com/apikey',
    precio: 'Tiene cuota gratis al día con una cuenta de Google.',
  },
  {
    id: 'qwen',
    nombre: 'Qwen',
    url: 'https://modelstudio.console.alibabacloud.com/',
    precio: 'Alibaba Cloud regala una cuota inicial. Después es de pago.',
  },
  {
    id: 'deepseek',
    nombre: 'DeepSeek',
    url: 'https://platform.deepseek.com/api_keys',
    precio: 'De pago, pero muy barato: céntimos por cientos de consultas.',
  },
  {
    id: 'claude',
    nombre: 'Claude',
    url: 'https://platform.claude.com/settings/keys',
    precio: 'De pago. Es el modelo con el que se ha afinado la app.',
  },
];

const CLAVE_ALMACEN = 'luzverde.claveIa';
/** Lo mismo que acepta el servidor: sin espacios y de 16 a 300 caracteres. */
const FORMATO = /^[A-Za-z0-9_\-.:]{16,300}$/;

let enMemoria: ClaveIa | null | undefined;

export function esClaveValida(clave: string): boolean {
  return FORMATO.test(clave.trim());
}

function esProveedor(valor: unknown): valor is ProveedorIa {
  return PROVEEDORES.some((p) => p.id === valor);
}

export async function cargarClaveIa(): Promise<ClaveIa | null> {
  if (enMemoria !== undefined) return enMemoria;
  let leida: ClaveIa | null = null;
  try {
    const guardada = await almacen.leer(CLAVE_ALMACEN);
    const datos = guardada ? JSON.parse(guardada) : null;
    if (datos && esProveedor(datos.proveedor) && typeof datos.clave === 'string' && esClaveValida(datos.clave)) {
      leida = { proveedor: datos.proveedor, clave: datos.clave };
    }
  } catch {
    leida = null;
  }
  enMemoria = leida;
  return leida;
}

export async function guardarClaveIa(proveedor: ProveedorIa, clave: string): Promise<void> {
  const limpia = clave.trim();
  if (!esClaveValida(limpia)) {
    throw new Error('La clave no tiene buen formato. Cópiala entera, sin espacios.');
  }
  const nueva = { proveedor, clave: limpia };
  await almacen.guardar(CLAVE_ALMACEN, JSON.stringify(nueva));
  enMemoria = nueva;
}

export async function borrarClaveIa(): Promise<void> {
  await almacen.borrar(CLAVE_ALMACEN);
  enMemoria = null;
}

/** Cabeceras para las peticiones que usan la IA. Vacías si el usuario no tiene clave propia. */
export async function cabecerasClaveIa(): Promise<Record<string, string>> {
  const propia = await cargarClaveIa();
  return propia ? { 'X-IA-Proveedor': propia.proveedor, 'X-IA-Clave': propia.clave } : {};
}

/** Muestra solo el final de la clave: "••••abcd". */
export function claveOculta(clave: string): string {
  return `••••${clave.slice(-4)}`;
}

export function nombreProveedor(id: ProveedorIa): string {
  return PROVEEDORES.find((p) => p.id === id)?.nombre ?? id;
}

/** Solo para tests: olvida lo leído para volver a leer del almacén. */
export function _reiniciarClaveIa() {
  enMemoria = undefined;
}
