# AGENTS.md

Class demo app: a simple orchestrator agent in Java using LangChain4j with an LLM via Ollama, Grok (xAI) or OpenRouter, plus Hibernate persistence against local MySQL. Single Maven module (`cesur.dam.g1:AgenteOrquestadorG1`), IntelliJ-based; no tests, lint/format config, CI, or README.

## Build & run

- Toolchain: Java 27 (`pom.xml` source/target 27). Entry point `src/main/java/cesur/dam/g1/Main.java` uses Java 25+ flexible `static void main(String[] args)` (no `public`) — do not "fix" it.
- No Maven wrapper and `mvn` is not on `PATH` here; IntelliJ 2026.2.3 bundles Maven at `C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd`. Build with `mvn compile`; run the app with `mvn compile exec:java` (`exec-maven-plugin` has `mainClass` configured; pass `-Dexec.args="..."` to override the default demo task).
- Do NOT compile or test automatically after making code changes; the user will do it in IntelliJ.
- Only standard layout: code in `src/main/java`, build output in `target/` (gitignored).

## LLM providers & config

All three providers go through `langchain4j-open-ai` (`OpenAiChatModel`) using their OpenAI-compatible endpoints — no separate provider modules. Use a `LlmProvider` interface with implementations `OllamaProvider`, `GrokProvider` and `OpenRouterProvider` (do not introduce a `ModelFactory`); select with `LlmProvider.fromEnv()`. The interface provides a default `createChatModel()` plus static env helpers.

- `LLM_PROVIDER=ollama|grok|openrouter` (default `ollama`).
- Ollama: `OLLAMA_BASE_URL` (default `http://localhost:11434/v1`), `OLLAMA_MODEL` (default `llama3.2`), dummy key; needs Ollama running locally.
- Groqk: `GROQ_TOKEN` required, `GROQ_MODEL`.
- OpenRouter: `OPENROUTER_API_KEY` required, `OPENROUTER_MODEL` (default `openai/gpt-4o-mini`), base URL `https://openrouter.ai/api/v1`.
- `LLM_MODEL` overrides the provider-specific model for any provider.

## Persistence & domain (planned: Hibernate ORM + local MySQL)

- Use the Hibernate API (`SessionFactory`/`Session`/transactions), not JPA `EntityManager` or JPA repositories.
- Database: `ad`. `DB_URL` is hardcoded (not read from env); `DB_USER` and `DB_PASSWORD` come from env vars.
- Entities in `cesur.dam.g1.model`; an `Alumno` has many `Notas` (1:N):
  - `Alumno`: `Long id`, `String nombre`, `String clase`,`String email`, `List<Nota> notas` with `@OneToMany(mappedBy = "alumno", cascade = CascadeType.ALL, orphanRemoval = true)`.
  - `Nota`: `Long id`, `String asignatura`, `Double valor`, `Alumno alumno` with `@ManyToOne`.
- `AlumnoRepository` is an interface exposing only the required methods: `guardar`, `listarTodos`, `buscarPorNombre(String nombre)` (returns `List<Alumno>`); implement it with Hibernate in `HibernateAlumnoRepository`.
- `AlumnoService` uses `AlumnoRepository` and owns all transaction boundaries only (begins/commits/rolls back). The repository obtains the thread-bound session via `SessionFactoryProvider.getSessionFactory().getCurrentSession()` and only performs Hibernate operations on it (`hibernate.current_session_context_class=thread`). The service constructor seeds sample `Alumno`s (with sample `Nota`s) via `guardar` if the database has no alumnos, so the class demo always has data.

## Architecture (planned)

- `Main` -> `LlmProvider.fromEnv()` -> `provider.createChatModel()` -> `OrchestratorAgent.run(task)`.
- Persistence layer: `AlumnoService` (transactions only: begin/commit/rollback) -> `AlumnoRepository`/`HibernateAlumnoRepository` (thread-bound `getCurrentSession()`) -> Hibernate API -> local MySQL database `ad`; entities `Alumno` and `Nota` live in `cesur.dam.g1.model`.
- `OrchestratorAgent` demonstrates orchestration in plain Java, not LangChain4j AI Services: one shared `ChatModel` plays three roles via `SystemMessage` + `UserMessage` calls — planner (numbered steps, parsed, capped at 5), worker (once per step with prior results), synthesizer (final answer).
- Prompts and console output are in Spanish (classroom audience); keep them short and readable since the code is teaching material.
- Default demo task is in `Main`; CLI args join into a custom task.

## Code style

- Every class and method must have Javadoc (concise, in Spanish, written for students).
- Keep methods short and simple; prefer clear, readable teaching code over optimized or clever code.
- Use Lombok where it simplifies boilerplate (getters/setters, constructors); keep manually written methods simple and documented.
