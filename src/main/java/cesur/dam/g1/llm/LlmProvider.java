package cesur.dam.g1.llm;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.time.Duration;

/**
 * Interfaz común para todos los proveedores de modelos de lenguaje.
 *
 * <p>Ollama, Groq y OpenRouter ofrecen una API compatible con la de OpenAI, por lo que
 * todos pueden usar la misma clase {@link OpenAiChatModel}. Lo único que cambia entre
 * proveedores son tres datos: la URL base, la clave de acceso y el nombre del modelo.</p>
 *
 * <p>Un interfaz no puede guardar valores como hace un atributo de clase. Para
 * simularlo, esta interfaz declara los métodos {@link #baseUrl()}, {@link #apiKey()} y
 * {@link #modelo()}. Cada implementación devuelve su propio valor, como si rellenara ese
 * atributo, y el método {@link #createChatModel()} los usa para construir el modelo.</p>
 *
 * <p>Ejemplo de uso:</p>
 * <pre>{@code
 * LlmProvider proveedor = new OllamaProvider(url, clave, modelo);
 * ChatModel chat = proveedor.createChatModel();
 * String respuesta = chat.chat("Hola, ¿qué tal?");
 * }</pre>
 */
public interface LlmProvider {

    /**
     * Construye el modelo de chat usando los datos del proveedor concreto.
     *
     * <p>Al ser un método {@code default}, todas las implementaciones lo heredan y no
     * tienen que repetir el código de configuración. Dentro del método se llama a
     * {@link #baseUrl()}, {@link #apiKey()} y {@link #modelo()} para leer la
     * configuración, igual que si fueran atributos del objeto. Se fija
     * {@code temperature(0.0)} para que las respuestas sean lo más deterministas
     * posible durante las demos.</p>
     *
     * @return modelo de chat listo para conversar
     */
    default ChatModel createChatModel() {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl())
                .apiKey(apiKey())
                .modelName(modelo())
                .timeout(Duration.ofMinutes(2))
                .temperature(0.0)
                .build();
    }

    /**
     * Devuelve la URL base del proveedor.
     *
     * <p>Actúa como el atributo que guarda la dirección de la API. La implementación
     * devuelve el valor que {@link #createChatModel()} usará como {@code baseUrl}.
     * Por ejemplo, {@code http://localhost:11434/v1} para Ollama o
     * {@code https://api.groq.com/openai/v1} para Groq.</p>
     *
     * @return URL base de la API compatible con OpenAI
     */
    String baseUrl();

    /**
     * Devuelve la clave de acceso del proveedor.
     *
     * <p>Actúa como el atributo que guarda la clave de la API. La implementación
     * devuelve el valor que {@link #createChatModel()} enviará en las peticiones.
     * Normalmente se obtiene de una variable de entorno para no escribir secretos en el
     * código. Ollama no necesita autenticación, así que puede devolver un texto
     * cualquiera.</p>
     *
     * @return clave de API que se envía en las peticiones
     */
    String apiKey();

    /**
     * Devuelve el nombre del modelo que se va a usar.
     *
     * <p>Actúa como el atributo que guarda el identificador del modelo. La
     * implementación devuelve el valor que {@link #createChatModel()} usará como
     * {@code modelName}. Por ejemplo, {@code mistral:7b} en Ollama o
     * {@code llama-3.3-70b-versatile} en Groq.</p>
     *
     * @return nombre del modelo de chat
     */
    String modelo();
}
