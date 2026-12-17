# Plan: Persistence layer (Hibernate API + local MySQL, no LLM changes)

## Assumptions to confirm

- Hardcoded `DB_URL = "jdbc:mysql://localhost:3306/ad"` (no query params).
- Use `hibernate.hbm2ddl.auto=update` so tables are auto-created in existing database `ad`.
- `buscarPorNombre` uses exact match on `nombre`; might switch to case-insensitive `like` for the demo.
- Versions already in local `.m2`: `hibernate-core 7.4.16.Final`, `mysql-connector-j 9.5.0`.

## 1. Dependencies — `pom.xml`

Add:

- `org.hibernate.orm:hibernate-core:7.4.16.Final`
- `com.mysql:mysql-connector-j:9.5.0`
- `org.projectlombok:lombok:1.18.48` (also configure `maven-compiler-plugin` `annotationProcessorPaths` for Lombok)

Leave existing LangChain4j dependencies untouched; add no LLM code. Use Lombok for boilerplate (getters/setters/constructors) where it keeps classes simple; still add Javadoc on classes and manually written methods.

## 2. Entities — `cesur.dam.g1.model`

All classes/methods with concise Spanish Javadoc.

- `Alumno`: `@Entity`, `Long id` (`@Id`, `@GeneratedValue(IDENTITY)`), `String nombre`, `String clase`, `String email`, `List<Nota> notas` with `@OneToMany(mappedBy = "alumno", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)` so `Nota`s are readable after the session closes.
- `Nota`: `@Entity`, `Long id`, `String asignatura`, `Double valor`, `Alumno alumno` with `@ManyToOne`.
- Use Lombok (`@Getter`, `@Setter`, `@NoArgsConstructor`; manual convenience constructor or `@AllArgsConstructor` if useful) to avoid boilerplate; optional simple `addNota` helper keeping both sides in sync.

## 3. Hibernate setup — `cesur.dam.g1.SessionFactoryProvider`

- Build one static `SessionFactory` using Hibernate `Configuration`:
  - `addAnnotatedClass(Alumno.class)`, `addAnnotatedClass(Nota.class)`
  - driver `com.mysql.cj.jdbc.Driver`
  - hardcoded `DB_URL`
  - `DB_USER` and `DB_PASSWORD` from `System.getenv` (missing password treated as empty string; clear error if user missing)
  - `hibernate.hbm2ddl.auto=update`
  - `hibernate.current_session_context_class=thread` so `getCurrentSession()` uses the session bound to the current thread
- Expose `getSessionFactory()` and `shutdown()`.

## 4. Repository — interface `cesur.dam.g1.repository.AlumnoRepository`

Define `AlumnoRepository` as an interface with only the required methods:

- `void guardar(Alumno alumno)`
- `List<Alumno> listarTodos()`
- `List<Alumno> buscarPorNombre(String nombre)`

Implement it in `cesur.dam.g1.repository.HibernateAlumnoRepository`; each method obtains the thread-bound session with `SessionFactoryProvider.getSessionFactory().getCurrentSession()` and runs only simple Hibernate operations — no session lifecycle or transactions here:

- `guardar` — `session.persist(alumno)` (cascade saves `Nota`s).
- `listarTodos` — `session.createQuery("from Alumno", Alumno.class).getResultList()`.
- `buscarPorNombre` — HQL with named parameter.

## 5. Service — `cesur.dam.g1.service.AlumnoService`

- Constructor receives the `AlumnoRepository` interface (explicit constructor with Javadoc, assigning a `final AlumnoRepository` field) and seeds sample data if there are no alumnos yet.
- Owns transaction boundaries for every operation only: begin transaction on the thread-bound session, call repository, commit; rollback on error. It does not open/close sessions or run Hibernate queries itself.
- Constructor seeding runs in a transaction: if `listarTodos()` returns empty, save sample `Alumno`s with `Nota`s via repository `guardar`, then commit.
  - Sample: the class list of 23 students in `1º DAM`, each with 2 subject grades.
- `listarTodos()` only returns the repository list inside a transaction.
- `guardar(Alumno alumno)` delegates to repository inside a transaction.
- `buscarPorNombre(String nombre)` delegates to repository inside a transaction.

## 6. Test in `Main`

Keep flexible `static void main(String[] args)`; Javadoc class/method. No LLM code:

1. Create `AlumnoRepository repository = new HibernateAlumnoRepository()` and `AlumnoService service = new AlumnoService(repository)`.
2. Call `listarTodos()` and print every student with id, name, class, email and notes (service constructor seeds data via `guardar` on first run).
3. Call `buscarPorNombre("Ana")` and print matches.
4. Call `SessionFactoryProvider.shutdown()`.

This exercises `guardar` (on seeding), `listarTodos`, and `buscarPorNombre`.

## 7. Optional doc sync

Update `AGENTS.md` “Current state” after implementation to reflect that persistence exists while LLM is still pending.

## Verification

- User runs `Main` in IntelliJ with `DB_USER`/`DB_PASSWORD` set and MySQL running with database `ad`.
- Expected: tables created/updated, seed rows inserted once, list and search output shown.
- Do not run Maven compile/tests automatically, per `AGENTS.md`.
