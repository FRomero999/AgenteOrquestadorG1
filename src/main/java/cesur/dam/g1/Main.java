package cesur.dam.g1;

import cesur.dam.g1.model.Alumno;
import cesur.dam.g1.model.Nota;
import cesur.dam.g1.repository.AlumnoRepository;
import cesur.dam.g1.repository.HibernateAlumnoRepository;
import cesur.dam.g1.service.AlumnoService;

import java.util.List;

/**
 * Aplicación de demostración de la capa de persistencia de alumnos.
 */
public class Main {

    /**
     * Ejecuta la demostración: lista los alumnos y busca uno por su nombre.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    static void main(String[] args) {
        AlumnoRepository repository = new HibernateAlumnoRepository();
        AlumnoService service = new AlumnoService(repository);

        System.out.println("=== ALUMNOS ===");
        mostrarAlumnos(service.listarAlumnos());

        System.out.println();
        System.out.println("=== BÚSQUEDA: Samuel ===");
        mostrarAlumnos(service.buscarAlumnos("Samuel"));

        System.out.println();
        System.out.println("=== BÚSQUEDA: sam ===");
        mostrarAlumnos(service.buscarAlumnos("sam"));

        SessionFactoryProvider.shutdown();
    }

    /**
     * Muestra por consola los alumnos y sus notas.
     *
     * @param alumnos alumnos que se quieren mostrar
     */
    private static void mostrarAlumnos(List<Alumno> alumnos) {
        for (Alumno alumno : alumnos) {
            System.out.println(alumno.getId() + " - " + alumno.getNombre()
                    + " (" + alumno.getClase() + ", " + alumno.getEmail() + ")");
            for (Nota nota : alumno.getNotas()) {
                System.out.println("   " + nota.getAsignatura() + ": " + nota.getValor());
            }
        }
    }
}
