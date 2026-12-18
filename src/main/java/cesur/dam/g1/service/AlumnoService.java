package cesur.dam.g1.service;

import cesur.dam.g1.SessionFactoryProvider;
import cesur.dam.g1.model.Alumno;
import cesur.dam.g1.model.Nota;
import cesur.dam.g1.repository.AlumnoRepository;
import org.hibernate.Transaction;

import java.util.List;

/**
 * Servicio que gestiona las operaciones sobre los alumnos y sus transacciones.
 */
public class AlumnoService {

    private static final List<String> NOMBRES_ALUMNOS = List.of(
            "Samuel",
            "María",
            "Ciro",
            "Diego Miguel",
            "Mariana Lucía",
            "Fernando",
            "Pedro",
            "Juan Antonio",
            "Darío",
            "Daniel",
            "Javier",
            "Chakir",
            "Valentín",
            "Rafael",
            "Alejandro",
            "Daniel",
            "Julián",
            "Javier",
            "Jesús Manuel",
            "Romanick Antonio",
            "Hugo",
            "Adrián",
            "Francisco José");

    private final AlumnoRepository repository;

    /**
     * Crea el servicio y guarda alumnos de ejemplo si la base de datos está vacía.
     *
     * @param repository repositorio de alumnos que se usará en el servicio
     */
    public AlumnoService(AlumnoRepository repository) {
        this.repository = repository;
        crearDatosEjemploSiHaceFalta();
    }

    /**
     * Registra un alumno dentro de una transacción.
     *
     * @param alumno alumno que se quiere guardar
     */
    public void registrar(Alumno alumno) {
        Transaction transaction = SessionFactoryProvider.getSessionFactory()
                .getCurrentSession()
                .beginTransaction();
        try {
            repository.guardar(alumno);
            transaction.commit();
        } catch (RuntimeException e) {
            transaction.rollback();
            throw e;
        }
    }

    /**
     * Devuelve todos los alumnos dentro de una transacción.
     *
     * @return lista de alumnos
     */
    public List<Alumno> listarAlumnos() {
        Transaction transaction = SessionFactoryProvider.getSessionFactory()
                .getCurrentSession()
                .beginTransaction();
        try {
            List<Alumno> alumnos = repository.listarTodos();
            transaction.commit();
            return alumnos;
        } catch (RuntimeException e) {
            transaction.rollback();
            throw e;
        }
    }

    /**
     * Busca alumnos por su nombre dentro de una transacción.
     *
     * <p>La búsqueda no distingue mayúsculas de minúsculas y devuelve los alumnos cuyo
     * nombre contiene el texto indicado.</p>
     *
     * @param nombre nombre que se quiere buscar
     * @return lista de alumnos que coinciden con el nombre
     */
    public List<Alumno> buscarAlumnos(String nombre) {
        Transaction transaction = SessionFactoryProvider.getSessionFactory()
                .getCurrentSession()
                .beginTransaction();
        try {
            List<Alumno> alumnos = repository.buscarPorNombre(nombre);
            transaction.commit();
            return alumnos;
        } catch (RuntimeException e) {
            transaction.rollback();
            throw e;
        }
    }

    /**
     * Modifica la nota de una asignatura de un alumno dentro de una transacción.
     *
     * <p>El alumno debe coincidir con un único resultado y la asignatura debe existir
     * entre sus notas. Al modificar la nota gestionada por Hibernate, el cambio se
     * guarda al hacer commit sin necesidad de un método de actualización en el repositorio.</p>
     *
     * @param nombre nombre del alumno
     * @param asignatura asignatura de la nota que se quiere modificar
     * @param valor nuevo valor de la nota
     * @return alumno con la nota ya modificada
     * @throws IllegalArgumentException si el alumno no existe, es ambiguo o no tiene la asignatura
     */
    public Alumno modificarNota(String nombre, String asignatura, Double valor) {
        Transaction transaction = SessionFactoryProvider.getSessionFactory()
                .getCurrentSession()
                .beginTransaction();
        try {
            List<Alumno> alumnos = repository.buscarPorNombre(nombre);
            if (alumnos.isEmpty()) {
                throw new IllegalArgumentException(
                        "No se encontró ningún alumno con el nombre: " + nombre);
            }
            if (alumnos.size() > 1) {
                throw new IllegalArgumentException(
                        "Hay varios alumnos que coinciden con el nombre: " + nombre
                                + ". Indica un nombre más concreto.");
            }
            Alumno alumno = alumnos.get(0);
            Nota nota = buscarNota(alumno, asignatura);
            if (nota == null) {
                throw new IllegalArgumentException(
                        "El alumno " + alumno.getNombre()
                                + " no tiene una nota en la asignatura: " + asignatura);
            }
            nota.setValor(valor);
            transaction.commit();
            return alumno;
        } catch (RuntimeException e) {
            transaction.rollback();
            throw e;
        }
    }

    /**
     * Busca una nota del alumno por su asignatura sin distinguir mayúsculas.
     *
     * @param alumno alumno cuyas notas se quieren revisar
     * @param asignatura asignatura que se quiere encontrar
     * @return nota encontrada o {@code null} si el alumno no tiene esa asignatura
     */
    private Nota buscarNota(Alumno alumno, String asignatura) {
        for (Nota nota : alumno.getNotas()) {
            if (nota.getAsignatura() != null
                    && nota.getAsignatura().equalsIgnoreCase(asignatura)) {
                return nota;
            }
        }
        return null;
    }

    /**
     * Guarda alumnos de ejemplo si todavía no hay ningún alumno en la base de datos.
     */
    private void crearDatosEjemploSiHaceFalta() {
        Transaction transaction = SessionFactoryProvider.getSessionFactory()
                .getCurrentSession()
                .beginTransaction();
        try {
            if (repository.listarTodos().isEmpty()) {
                crearDatosEjemplo();
            }
            transaction.commit();
        } catch (RuntimeException e) {
            transaction.rollback();
            throw e;
        }
    }

    /**
     * Guarda alumnos de ejemplo con sus notas para la demostración en clase.
     */
    private void crearDatosEjemplo() {
        for (int i = 0; i < NOMBRES_ALUMNOS.size(); i++) {
            Alumno alumno = new Alumno(
                    NOMBRES_ALUMNOS.get(i),
                    "2º DAM",
                    "alumno" + (i + 1) + "@example.com");
            alumno.addNota(new Nota("Acceso a Datos", 7.5));
            alumno.addNota(new Nota("Desarrollo de Interfaces", 8.0));
            repository.guardar(alumno);
        }
    }
}
