# Plan: agente orquestador en Java con LangChain4j

## Objetivo

Aplicación Java de consola, con fines didácticos, que recibe mensajes en lenguaje natural, detecta la intención con un LLM y ejecuta una tool contra una base de datos de alumnos.

El LLM solo decide: responde con un JSON `{"tool": "...", "parametros": {...}}`. Quien ejecuta la tool es el código Java.

## Reglas

- Código sencillo y legible, pensado para explicarse en clase.
- Sin optimizaciones, sin frameworks extra (no Spring), sin sobreingeniería.
- Comentarios breves donde ayuden a entender.
- Cada fase debe compilar y poder ejecutarse antes de pasar a la siguiente.

## Stack

- Java 17+ y Maven
- Hibernate 6 (`hibernate-core`) con `hibernate.cfg.xml` y H2 en modo fichero (`./data/alumnos`)
- LangChain4j 1.x (usar `langchain4j-bom`) con `langchain4j-ollama` y `langchain4j-open-ai`
- Jackson para parsear el JSON
- Groq se usa a través de `OpenAiChatModel` con `baseUrl` `https://api.groq.com/openai/v1` y la API key en la variable de entorno `GROQ_API_KEY`

## Estructura

```
src/main/java/es/clase/agente/
  model/Alumno.java
  model/Nota.java
  repository/AlumnoRepository.java
  service/AlumnoService.java
  DatosPrueba.java
  Main.java
  llm/LlmFactory.java
  ChatMain.java
  orquestador/Decision.java
  orquestador/OrquestadorService.java
src/main/resources/hibernate.cfg.xml
```

## Fase 1: capa de datos (sin LLM)

1. Crear el `pom.xml` con las dependencias.
2. Entidades `Alumno` (id, nombre, apellidos, curso) y `Nota` (id, asignatura, valor), relación 1 a N: `@OneToMany(mappedBy = "alumno", cascade = ALL)` en `Alumno` y `@ManyToOne` en `Nota`. Incluir un método `anadirNota` que mantenga ambos lados sincronizados y un `toString` que muestre las notas.
3. `hibernate.cfg.xml` con H2 en fichero, `hbm2ddl.auto=update` y las dos entidades mapeadas.
4. `AlumnoRepository` con solo tres métodos: `guardar`, `listarTodos` y `buscarPorNombre` (nombre o apellidos, sin distinguir mayúsculas). Usar `left join fetch a.notas` para evitar `LazyInitializationException`.
5. `AlumnoService` que delega en el repositorio: `registrar`, `listarAlumnos`, `buscarAlumnos`.
6. `DatosPrueba.cargar(servicio)`: 4 alumnos con 2 o 3 notas cada uno (incluir dos llamados "Ana"). No inserta nada si ya hay datos.
7. `Main` que carga los datos e imprime todos los alumnos y la búsqueda de "ana".

**Listo cuando:** `Main` muestra los 4 alumnos con sus notas, la búsqueda "ana" devuelve 2 y una segunda ejecución no duplica datos.

## Fase 2: chat con LangChain4j (sin base de datos)

1. `LlmFactory` con `ollama()` (`http://localhost:11434`, modelo `llama3.1`) y `groq()` (modelo `llama-3.3-70b-versatile`). Ambos devuelven `ChatModel` con `temperature(0.0)`.
2. `ChatMain` con un bucle por consola: lee una línea, la envía con `model.chat(...)` e imprime la respuesta. Termina con `salir` e ignora líneas vacías.

**Listo cuando:** se puede conversar con el modelo y cambiar de Ollama a Groq modificando una sola línea.

## Fase 3: servicio orquestador

1. `record Decision(String tool, Map<String, String> parametros)`.
2. `OrquestadorService` con constructor `(ChatModel, AlumnoService)` y un único método público `String procesar(String mensaje)`.
3. Prompt del sistema (text block) con tres partes: rol y regla de "responder solo con JSON", catálogo de tools y 4 ejemplos.
   - `buscar_alumno` con el parámetro `nombre`
   - `listar_alumnos` sin parámetros
   - `ninguna` para peticiones no relacionadas con alumnos
4. `detectarIntencion`: llama al modelo con `SystemMessage` y `UserMessage`, extrae el JSON entre la primera `{` y la última `}`, y lo convierte en `Decision` con Jackson. Si falla, lanza una excepción con la respuesta original del modelo.
5. `ejecutar`: un `switch` sobre `decision.tool()` que llama a `AlumnoService`, con un `default` para tools desconocidas.
6. `procesar` imprime la decisión (`[decisión] ...`) y devuelve el resultado de `ejecutar`.
7. Modificar `ChatMain` para crear `SessionFactory`, servicios y datos de prueba, y llamar a `orquestador.procesar(entrada)` en lugar de al modelo directamente.

**Listo cuando:**

- "dame los datos de Ana" ejecuta `buscar_alumno`.
- "muéstrame todos" ejecuta `listar_alumnos`.
- "¿qué tiempo hará?" devuelve un aviso de que solo se atienden consultas sobre alumnos.

## Fase 4: memoria del chat y mensaje de sistema

1. Añadir la dependencia `langchain4j` al `pom.xml` para usar `ChatMemory`.
2. En `ChatMain`, crear una `MessageWindowChatMemory` con `withMaxMessages(20)` y añadir al inicio un `SystemMessage` con el rol del asistente.
3. En cada turno: añadir el `UserMessage` a la memoria, llamar a `modelo.chat(memoria.messages())`, añadir el `AiMessage` a la memoria e imprimir su texto.
4. Mantener el bucle actual: ignorar líneas vacías y salir con `salir`.
5. Documentar con Javadoc la memoria y el mensaje de sistema.

**Listo cuando:**

- El chat recuerda datos de turnos anteriores (por ejemplo, el nombre indicado antes).
- El modelo sigue la instrucción del mensaje de sistema al inicio.
- `salir` termina y las líneas vacías se ignoran.

## Al terminar cada fase

Comprobar que compila (`mvn compile`) y ejecutar la clase principal de esa fase.
