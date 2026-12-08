package es.albertocll.luzverde.ia;

import java.util.Locale;

/**
 * Proveedores de IA que entiende el servidor.
 *
 * <p>Claude usa la API Messages de Anthropic. Gemini, DeepSeek y Qwen ofrecen una API compatible
 * con la de chat de OpenAI, así que comparten el mismo código.</p>
 */
public enum ProveedorIa {
    CLAUDE(Formato.ANTHROPIC),
    GEMINI(Formato.OPENAI),
    DEEPSEEK(Formato.OPENAI),
    QWEN(Formato.OPENAI);

    public enum Formato { ANTHROPIC, OPENAI }

    private final Formato formato;

    ProveedorIa(Formato formato) {
        this.formato = formato;
    }

    public Formato formato() {
        return formato;
    }

    /**
     * Acepta el nombre sin importar mayúsculas ("gemini", "Gemini", "GEMINI").
     *
     * @throws ClaveIaNoValidaException si el nombre no es de ningún proveedor
     */
    public static ProveedorIa desde(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ClaveIaNoValidaException("Falta el proveedor de IA");
        }
        try {
            return valueOf(nombre.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ClaveIaNoValidaException("Proveedor de IA desconocido. Usa claude, gemini, deepseek o qwen");
        }
    }
}
