package cesur.dam.g1.llm;

/**
 * Proveedor que conecta con OpenRouter usando su API compatible con OpenAI.
 */
public class OpenRouterProvider implements LlmProvider {

    private final String baseUrl;
    private final String apiKey;
    private final String modelo;

    /**
     * Crea el proveedor con los datos necesarios para conectar con OpenRouter.
     *
     * @param baseUrl URL base de la API compatible con OpenAI
     * @param apiKey clave de API de OpenRouter, leída de la variable de entorno
     *               {@code OPENROUTER_API_KEY}
     * @param modelo nombre del modelo que se va a usar en OpenRouter
     */
    public OpenRouterProvider(String baseUrl, String apiKey, String modelo) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.modelo = modelo;
    }

    /**
     * Devuelve la URL base de OpenRouter recibida en el constructor.
     *
     * @return URL base de la API de OpenRouter
     */
    @Override
    public String baseUrl() {
        return baseUrl;
    }

    /**
     * Devuelve la clave de OpenRouter recibida en el constructor.
     *
     * @return clave de API de OpenRouter
     */
    @Override
    public String apiKey() {
        return apiKey;
    }

    /**
     * Devuelve el modelo de OpenRouter recibido en el constructor.
     *
     * @return nombre del modelo de OpenRouter
     */
    @Override
    public String modelo() {
        return modelo;
    }
}
