package cesur.dam.g1.orquestador;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.util.List;
import java.util.Map;

/**
 * Servicio que decide qué herramienta usar y delega su ejecución.
 */
public class OrquestadorService {

    private static final String PROMPT_SISTEMA = """
            Eres un clasificador de intenciones para una aplicación de gestión de alumnos.
            Debes responder ÚNICAMENTE con un objeto JSON válido, sin texto adicional ni marcas de código.
            El JSON tiene esta forma: {"tool": "nombre_tool", "parametros": {...}}

            Herramientas disponibles:
            - buscar_alumno: busca alumnos por nombre. Parámetros: {"nombre": "..."}.
            - listar_alumnos: lista todos los alumnos. Parámetros: {}.
            - modificar_nota: modifica la nota de una asignatura de un alumno. Parámetros: {"nombre": "...", "asignatura": "...", "valor": "..."}.
            - ninguna: para peticiones que no traten sobre alumnos. Parámetros: {}.

            Ejemplos:
            Usuario: dame los datos de Samuel
            Respuesta: {"tool": "buscar_alumno", "parametros": {"nombre": "Samuel"}}
            Usuario: muéstrame todos los alumnos
            Respuesta: {"tool": "listar_alumnos", "parametros": {}}
            Usuario: cambia la nota de Acceso a Datos de Samuel a 9
            Respuesta: {"tool": "modificar_nota", "parametros": {"nombre": "Samuel", "asignatura": "Acceso a Datos", "valor": "9"}}
            Usuario: ¿qué tiempo hará mañana?
            Respuesta: {"tool": "ninguna", "parametros": {}}
            Usuario: busca a María
            Respuesta: {"tool": "buscar_alumno", "parametros": {"nombre": "María"}}
            """;

    private static final String AYUDA_ALUMNOS =
            "También puedo ayudarte con la gestión de los alumnos: buscar sus datos, listarlos o modificar sus notas.";

    private final ChatModel modelo;
    private final HerramientasAlumno herramientas;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Crea el orquestador con el modelo y las herramientas indicadas.
     *
     * @param modelo modelo de lenguaje que decide la intención
     * @param herramientas herramientas que ejecutan las consultas sobre los alumnos
     */
    public OrquestadorService(ChatModel modelo, HerramientasAlumno herramientas) {
        this.modelo = modelo;
        this.herramientas = herramientas;
    }

    /**
     * Procesa una petición del usuario: detecta la intención y ejecuta la herramienta.
     *
     * <p>Si el modelo no elige ninguna herramienta, responde directamente a la petición
     * y añade un aviso sobre la gestión de alumnos.</p>
     *
     * @param mensaje petición escrita por el usuario
     * @return respuesta en texto para mostrar al usuario
     * @throws IllegalStateException si el modelo no devuelve un JSON válido
     */
    public String procesar(String mensaje) {
        Decision decision = detectarIntencion(mensaje);
        System.out.println("[decisión] tool=" + decision.tool()
                + " parametros=" + decision.parametros());
        return ejecutar(decision, mensaje);
    }

    /**
     * Pide al modelo que decida la herramienta y parsea la respuesta JSON.
     *
     * @param mensaje petición escrita por el usuario
     * @return decisión extraída de la respuesta del modelo
     * @throws IllegalStateException si la respuesta no contiene un JSON válido
     */
    private Decision detectarIntencion(String mensaje) {
        ChatResponse respuesta = modelo.chat(List.of(
                SystemMessage.from(PROMPT_SISTEMA),
                UserMessage.from(mensaje)));
        String texto = respuesta.aiMessage().text();
        try {
            String json = extraerJson(texto);
            return objectMapper.readValue(json, Decision.class);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "El modelo no devolvió un JSON válido. Respuesta original: " + texto, e);
        }
    }

    /**
     * Extrae el primer objeto JSON que aparece en un texto.
     *
     * @param texto respuesta completa del modelo
     * @return fragmento de texto que contiene el objeto JSON
     * @throws IllegalArgumentException si no se encuentra un objeto JSON
     */
    private String extraerJson(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("La respuesta del modelo está vacía.");
        }
        int inicio = texto.indexOf('{');
        int fin = texto.lastIndexOf('}');
        if (inicio < 0 || fin < inicio) {
            throw new IllegalArgumentException("No se encontró un objeto JSON en la respuesta.");
        }
        return texto.substring(inicio, fin + 1);
    }

    /**
     * Ejecuta la herramienta indicada en la decisión.
     *
     * <p>Cuando la herramienta es {@code ninguna}, envía la petición directamente al
     * modelo y añade al final el aviso sobre la gestión de alumnos.</p>
     *
     * @param decision decisión tomada por el modelo
     * @param mensaje petición original del usuario
     * @return respuesta en texto para el usuario
     */
    private String ejecutar(Decision decision, String mensaje) {
        String tool = decision.tool() == null ? "" : decision.tool();
        return switch (tool) {
            case "buscar_alumno" -> ejecutarBuscarAlumno(decision);
            case "listar_alumnos" -> herramientas.listarAlumnos();
            case "modificar_nota" -> ejecutarModificarNota(decision);
            case "ninguna" -> modelo.chat(mensaje) + "\n\n" + AYUDA_ALUMNOS;
            default -> "No sé ejecutar la herramienta: " + tool;
        };
    }

    /**
     * Ejecuta la herramienta de búsqueda de alumnos por nombre.
     *
     * @param decision decisión que contiene el nombre a buscar
     * @return respuesta en texto para el usuario
     */
    private String ejecutarBuscarAlumno(Decision decision) {
        Map<String, String> parametros = decision.parametros();
        String nombre = parametros == null ? null : parametros.get("nombre");
        return herramientas.buscarAlumno(nombre);
    }

    /**
     * Ejecuta la herramienta de modificación de una nota.
     *
     * @param decision decisión que contiene el alumno, la asignatura y el nuevo valor
     * @return respuesta en texto para el usuario
     */
    private String ejecutarModificarNota(Decision decision) {
        Map<String, String> parametros = decision.parametros();
        if (parametros == null) {
            parametros = Map.of();
        }
        return herramientas.modificarNota(
                parametros.get("nombre"),
                parametros.get("asignatura"),
                parametros.get("valor"));
    }
}
