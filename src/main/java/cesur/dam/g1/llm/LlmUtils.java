package cesur.dam.g1.llm;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;

import java.util.Locale;

/**
 * Utilidades para crear el proveedor de LLM y la memoria del chat.
 */
public final class LlmUtils {

    private static final int MAX_MENSAJES_MEMORIA = 20;
    private static final String MENSAJE_SISTEMA =
            "Eres un asistente didáctico. Responde en español, de forma clara y breve.";

    /**
     * Evita crear objetos de esta clase de utilidad.
     */
    private LlmUtils() {
    }

    /**
     * Crea el proveedor elegido mediante variables de entorno.
     *
     * <p>Lee {@code PROVIDER} para decidir el proveedor y {@code MODEL} para
     * sobrescribir el modelo de cualquiera de ellos. Si no se indica proveedor, se usa
     * Ollama. Para Groq y OpenRouter hay que definir {@code TOKEN}.</p>
     *
     * @return proveedor configurado listo para crear su modelo de chat
     * @throws IllegalArgumentException si {@code PROVIDER} no es un proveedor conocido
     * @throws IllegalStateException si falta una variable de entorno obligatoria
     */
    public static LlmProvider buildLlmProvider() {
        String nombre = env("PROVIDER", "ollama").toLowerCase(Locale.ROOT);
        return switch (nombre) {
            case "ollama" -> new OllamaProvider(
                    "http://localhost:11434/v1",
                    "ollama",
                    env("MODEL", "mistral:7b"));
            case "groq" -> new GroqProvider(
                    "https://api.groq.com/openai/v1",
                    envRequerido("TOKEN"),
                    env("MODEL", "llama-3.3-70b-versatile"));
            case "openrouter" -> new OpenRouterProvider(
                    "https://openrouter.ai/api/v1",
                    envRequerido("TOKEN"),
                    env("MODEL", "openai/gpt-4o-mini"));
            default -> throw new IllegalArgumentException(
                    "Proveedor LLM desconocido: " + nombre + ". Usa ollama, groq u openrouter.");
        };
    }

    /**
     * Crea la memoria de la conversación y añade el mensaje de sistema inicial.
     *
     * <p>La memoria guarda como máximo {@value #MAX_MENSAJES_MEMORIA} mensajes: cuando
     * se supera el límite, se eliminan los más antiguos. El mensaje de sistema se añade
     * primero para que el modelo conozca su papel durante toda la conversación.</p>
     *
     * @return memoria lista para guardar los mensajes del chat
     */
    public static ChatMemory crearMemoria() {
        ChatMemory memoria = MessageWindowChatMemory.withMaxMessages(MAX_MENSAJES_MEMORIA);
        memoria.add(SystemMessage.from(MENSAJE_SISTEMA));
        return memoria;
    }

    /**
     * Lee una variable de entorno y devuelve un valor por defecto si no existe.
     *
     * <p>También devuelve el valor por defecto cuando la variable existe pero está
     * vacía, para evitar configuraciones incompletas.</p>
     *
     * @param nombre nombre de la variable de entorno
     * @param valorPorDefecto valor que se devuelve si la variable no existe o está vacía
     * @return valor de la variable de entorno o el valor por defecto
     */
    private static String env(String nombre, String valorPorDefecto) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            return valorPorDefecto;
        }
        return valor;
    }

    /**
     * Lee una variable de entorno obligatoria y falla si no está definida.
     *
     * <p>Se usa para claves de API: es mejor detener la aplicación con un mensaje claro
     * que intentar llamar al proveedor sin autenticación.</p>
     *
     * @param nombre nombre de la variable de entorno
     * @return valor de la variable de entorno
     * @throws IllegalStateException si la variable no existe o está vacía
     */
    private static String envRequerido(String nombre) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException(
                    "Falta la variable de entorno " + nombre + ". Defínela antes de ejecutar la app.");
        }
        return valor;
    }
}
