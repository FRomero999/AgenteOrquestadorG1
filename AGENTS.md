# AGENTS.md

Class demo app: a simple orchestrator agent in Java using LangChain4j with an LLM via Ollama, Groq or OpenRouter, plus Hibernate persistence against local MySQL. Single Maven module (`cesur.dam.g1:AgenteOrquestadorG1`), IntelliJ-based; no tests, lint/format config, CI, or README.

## Build & run

- Toolchain: Java 27 (`pom.xml` source/target 27). Entry points `src/main/java/cesur/dam/g1/Main.java` (persistence demo) and `ChatMain.java` (console orchestrator chat) use Java 25+ flexible `static void main(String[] args)` (no `public`) — do not "fix" it.
- No Maven wrapper and `mvn` is not on `PATH` here; IntelliJ 2026.2.3 bundles Maven at `C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd`. Build with `mvn compile`; `mvn compile exec:java` runs `Main` (`exec-maven-plugin` has `mainClass` configured; pass `-Dexec.args="..."` to override the default demo task). Run `ChatMain` from IntelliJ.
- `pom.xml` declares both `langchain4j-open-ai` and `langchain4j` (for `LlmUtils` chat memory helpers). Do not edit `pom.xml` unless the user asks.
- Do NOT compile or test automatically after making code changes; the user will do it in IntelliJ.
- Only standard layout: code in `src/main/java`, build output in `target/` (gitignored).

## LLM providers & config

All three providers go through `langchain4j-open-ai` (`OpenAiChatModel`) using their OpenAI-compatible endpoints — no separate provider modules. `LlmProvider` is a pure contract: abstract getters `baseUrl()`, `apiKey()`, `modelo()` act like configuration attributes, plus a default `createChatModel()` that builds the model from them. Implementations `OllamaProvider`, `GroqProvider` and `OpenRouterProvider` receive those values via constructor (no static helpers in the interface). `LlmUtils.buildLlmProvider()` reads the env vars directly and selects the provider.

- `PROVIDER=ollama|groq|openrouter` (default `ollama`).
- Ollama: base URL `http://localhost:11434/v1`, model `mistral:7b` by default, dummy key; needs Ollama running locally.
- Groq: `TOKEN` required, model `llama-3.3-70b-versatile` by default, base URL `https://api.groq.com/openai/v1`.
- OpenRouter: `TOKEN` required, model `openai/gpt-4o-mini` by default, base URL `https://openrouter.ai/api/v1`.
- `MODEL` overrides the provider-specific model for any provider.
- `ChatMain` runs a console loop through `OrquestadorService`: each non-blank line is processed (intent detection + tool execution), blank lines are ignored, errors show `Error: ...`, and `salir` exits and shuts down Hibernate. `LlmUtils.crearMemoria()` exists for chat memory but the orchestrator does not use it.

## Persistence & domain (planned: Hibernate ORM + local MySQL)

- Use the Hibernate API (`SessionFactory`/`Session`/transactions), not JPA `EntityManager` or JPA repositories.
- Database: `ad`. `DB_URL` is hardcoded (not read from env); `DB_USER` and `DB_PASSWORD` come from env vars.
- Entities in `cesur.dam.g1.model`; an `Alumno` has many `Notas` (1:N):
  - `Alumno`: `Long id`, `String nombre`, `String clase`,`String email`, `List<Nota> notas` with `@OneToMany(mappedBy = "alumno", cascade = CascadeType.ALL, orphanRemoval = true)`.
  - `Nota`: `Long id`, `String asignatura`, `Double valor`, `Alumno alumno` with `@ManyToOne`.
- `AlumnoRepository` is an interface exposing only the required methods: `guardar`, `listarTodos`, `buscarPorNombre(String nombre)` (returns `List<Alumno>`); implement it with Hibernate in `HibernateAlumnoRepository`, where the search is partial and case-insensitive (`lower(nombre) like :nombre`).
- `AlumnoService` uses `AlumnoRepository` and owns all transaction boundaries only (begins/commits/rolls back). Its public methods are `registrar`, `listarAlumnos`, `buscarAlumnos` and `modificarNota`. The repository obtains the thread-bound session via `SessionFactoryProvider.getSessionFactory().getCurrentSession()` and only performs Hibernate operations on it (`hibernate.current_session_context_class=thread`). The service constructor seeds sample `Alumno`s (with sample `Nota`s) via `registrar` if the database has no alumnos, so the class demo always has data.

## Architecture

- Implemented: `ChatMain` -> `LlmUtils.buildLlmProvider()` -> `provider.createChatModel()` -> `OrquestadorService.procesar(mensaje)` -> `AlumnoService` -> `AlumnoRepository` -> Hibernate -> MySQL.
- Persistence layer: `AlumnoService` (transactions only: begin/commit/rollback) -> `AlumnoRepository`/`HibernateAlumnoRepository` (thread-bound `getCurrentSession()`) -> Hibernate API -> local MySQL database `ad`; entities `Alumno` and `Nota` live in `cesur.dam.g1.model`.
- `orquestador/Decision` is `record Decision(String tool, Map<String, String> parametros)`. `orquestador/OrquestadorService` asks the shared `ChatModel` to classify the request into JSON (`buscar_alumno`, `listar_alumnos`, `modificar_nota`, `ninguna`), parses it with Jackson and dispatches to `orquestador/HerramientasAlumno`, which executes the selected tool against `AlumnoService` in plain Java (no LangChain4j AI Services, no conversation memory). `modificar_nota` updates the managed `Nota` inside `AlumnoService.modificarNota`'s transaction (Hibernate dirty checking; no repository update method). For `ninguna`, it sends the original request directly to the model and appends a note saying it can help with student management. `procesar` prints `[decisión] tool=... parametros=...` and returns the formatted result.
- Prompts and console output are in Spanish (classroom audience); keep them short and readable since the code is teaching material.
- Default persistence demo is in `Main`; `ChatMain` is the orchestrator console entry point.

## Code style

- Every class and method must have Javadoc (concise, in Spanish, written for students).
- Keep methods short and simple; prefer clear, readable teaching code over optimized or clever code.
- Use Lombok where it simplifies boilerplate (getters/setters, constructors); keep manually written methods simple and documented.
