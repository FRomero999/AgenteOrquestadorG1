package cesur.dam.g1;

import cesur.dam.g1.llm.LlmProvider;
import cesur.dam.g1.llm.LlmUtils;
import cesur.dam.g1.orquestador.HerramientasAlumno;
import cesur.dam.g1.orquestador.OrquestadorService;
import cesur.dam.g1.repository.AlumnoRepository;
import cesur.dam.g1.repository.HibernateAlumnoRepository;
import cesur.dam.g1.service.AlumnoService;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

/**
 * Chat de consola que envía las peticiones del usuario al servicio orquestador.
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

        AlumnoRepository repository = new HibernateAlumnoRepository();
        AlumnoService alumnoService = new AlumnoService(repository);
        HerramientasAlumno herramientas = new HerramientasAlumno(alumnoService);
        OrquestadorService orquestador = new OrquestadorService(modelo, herramientas);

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

            try {
                String respuesta = orquestador.procesar(entrada);
                System.out.println("IA: " + respuesta);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
        SessionFactoryProvider.shutdown();
        System.out.println("Chat finalizado.");
    }
}
