package es.albertocll.luzverde.ia;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración de la IA. Las claves solo llegan por variables de entorno.
 *
 * @param proveedor          proveedor que usa el servidor cuando el usuario no trae su clave
 * @param maxTokens          tope de tokens de salida por llamada
 * @param limiteGlobalDiario usos al día entre todos los usuarios que van con la clave del servidor
 * @param claude             conexión con Anthropic
 * @param gemini             conexión con Google Gemini
 * @param deepseek           conexión con DeepSeek
 * @param qwen               conexión con Qwen (Alibaba Cloud Model Studio)
 */
@ConfigurationProperties(prefix = "luzverde.ia")
public record IaProperties(ProveedorIa proveedor, int maxTokens, int limiteGlobalDiario,
                           Conexion claude, Conexion gemini, Conexion deepseek, Conexion qwen) {

    /**
     * @param url    endpoint de la API
     * @param modelo modelo a usar
     * @param apiKey clave del servidor para este proveedor (vacía si no tiene)
     */
    public record Conexion(String url, String modelo, String apiKey) {
    }

    public Conexion de(ProveedorIa p) {
        return switch (p) {
            case CLAUDE -> claude;
            case GEMINI -> gemini;
            case DEEPSEEK -> deepseek;
            case QWEN -> qwen;
        };
    }
}
