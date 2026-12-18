package cesur.dam.g1.llm;

/**
 * Proveedor que conecta con Groq usando su API compatible con OpenAI.
 */
public class GroqProvider implements LlmProvider {

    private final String baseUrl;
    private final String apiKey;
    private final String modelo;

    /**
     * Crea el proveedor con los datos necesarios para conectar con Groq.
     *
     * @param baseUrl URL base de la API compatible con OpenAI
     * @param apiKey clave de API de Groq, leída de la variable de entorno {@code TOKEN}
     * @param modelo nombre del modelo que se va a usar en Groq
     */
    public GroqProvider(String baseUrl, String apiKey, String modelo) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.modelo = modelo;
    }

    /**
     * Devuelve la URL base de Groq recibida en el constructor.
     *
     * @return URL base de la API de Groq
     */
    @Override
    public String baseUrl() {
        return baseUrl;
    }

    /**
     * Devuelve la clave de Groq recibida en el constructor.
     *
     * @return clave de API de Groq
     */
    @Override
    public String apiKey() {
        return apiKey;
    }

    /**
     * Devuelve el modelo de Groq recibido en el constructor.
     *
     * @return nombre del modelo de Groq
     */
    @Override
    public String modelo() {
        return modelo;
    }
}
