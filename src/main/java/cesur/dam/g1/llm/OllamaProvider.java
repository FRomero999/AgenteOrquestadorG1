package cesur.dam.g1.llm;

/**
 * Proveedor que conecta con un Ollama local usando su API compatible con OpenAI.
 */
public class OllamaProvider implements LlmProvider {

    private final String baseUrl;
    private final String apiKey;
    private final String modelo;

    /**
     * Crea el proveedor con los datos necesarios para conectar con Ollama.
     *
     * @param baseUrl URL base de la API compatible con OpenAI, por ejemplo
     *                {@code http://localhost:11434/v1}
     * @param apiKey clave de acceso; Ollama local no la comprueba, así que puede ser cualquier texto
     * @param modelo nombre del modelo que se va a usar en Ollama
     */
    public OllamaProvider(String baseUrl, String apiKey, String modelo) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.modelo = modelo;
    }

    /**
     * Devuelve la URL base de Ollama recibida en el constructor.
     *
     * @return URL base de Ollama
     */
    @Override
    public String baseUrl() {
        return baseUrl;
    }

    /**
     * Devuelve la clave recibida en el constructor.
     *
     * @return clave de relleno para la API compatible con OpenAI
     */
    @Override
    public String apiKey() {
        return apiKey;
    }

    /**
     * Devuelve el modelo de Ollama recibido en el constructor.
     *
     * @return nombre del modelo de Ollama
     */
    @Override
    public String modelo() {
        return modelo;
    }
}
