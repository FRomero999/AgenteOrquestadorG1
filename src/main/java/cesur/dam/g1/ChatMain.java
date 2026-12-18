package cesur.dam.g1;

import cesur.dam.g1.llm.GroqProvider;
import cesur.dam.g1.llm.LlmProvider;
import cesur.dam.g1.llm.OllamaProvider;
import cesur.dam.g1.llm.OpenRouterProvider;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Locale;
import java.util.Scanner;

/**
 * Chat de consola que conversa con el modelo de lenguaje configurado.
 */
public class ChatMain {

    /**
     * Inicia el chat por consola hasta que el usuario escribe "salir".
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    static void main(String[] args) {
        LlmProvider proveedor = buildLlmProvider();
        ChatModel modelo = proveedor.createChatModel();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Chat iniciado con el proveedor " + proveedor.getClass().getSimpleName());
        System.out.println("Escribe 'salir' para terminar.");

        while (true) {
            System.out.print("Tú: ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                continue;
            }
            if (entrada.equalsIgnoreCase("salir")) {
                break;
            }

            String respuesta = modelo.chat(entrada);
            System.out.println("IA: " + respuesta);
        }

        scanner.close();
        System.out.println("Chat finalizado.");
    }

    /**
     * Crea el proveedor elegido mediante variables de entorno.
     *
     * <p>Lee {@code LLM_PROVIDER} para decidir el proveedor y {@code LLM_MODEL} para
     * sobrescribir el modelo de cualquiera de ellos. Si no se indica proveedor, se usa
     * Ollama. Para Groq hay que definir {@code TOKEN} y para OpenRouter
     * {@code OPENROUTER_API_KEY}.</p>
     *
     * @return proveedor configurado listo para crear su modelo de chat
     * @throws IllegalArgumentException si {@code LLM_PROVIDER} no es un proveedor conocido
     * @throws IllegalStateException si falta una variable de entorno obligatoria
     */
    private static LlmProvider buildLlmProvider() {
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
