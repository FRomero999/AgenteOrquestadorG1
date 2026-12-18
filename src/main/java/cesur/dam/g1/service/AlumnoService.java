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
