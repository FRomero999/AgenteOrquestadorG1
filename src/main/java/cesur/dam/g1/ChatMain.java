package cesur.dam.g1;

import cesur.dam.g1.llm.LlmProvider;
import cesur.dam.g1.llm.LlmUtils;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.util.Scanner;

/**
 * Chat de consola que conversa con el modelo de lenguaje configurado y recuerda los
 * últimos mensajes de la conversación.
 */
public class ChatMain {

    /**
     * Inicia el chat por consola hasta que el usuario escribe "salir".
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    static void main(String[] args) {
        LlmProvider proveedor = LlmUtils.buildLlmProvider();
        ChatModel modelo = proveedor.createChatModel();
        ChatMemory memoria = LlmUtils.crearMemoria();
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

            memoria.add(UserMessage.from(entrada));
            ChatResponse respuesta = modelo.chat(memoria.messages());
            AiMessage mensajeIa = respuesta.aiMessage();
            memoria.add(mensajeIa);
            System.out.println("IA: " + mensajeIa.text());
        }

        scanner.close();
        System.out.println("Chat finalizado.");
    }
}
