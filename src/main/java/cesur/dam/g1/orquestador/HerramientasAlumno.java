package cesur.dam.g1.orquestador;

import cesur.dam.g1.model.Alumno;
import cesur.dam.g1.model.Nota;
import cesur.dam.g1.service.AlumnoService;

import java.util.List;

/**
 * Herramientas que el orquestador puede ejecutar sobre los alumnos.
 */
public class HerramientasAlumno {

    private final AlumnoService alumnoService;

    /**
     * Crea las herramientas con el servicio de alumnos indicado.
     *
     * @param alumnoService servicio que ejecuta las consultas sobre los alumnos
     */
    public HerramientasAlumno(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }

    /**
     * Lista todos los alumnos registrados y sus notas.
     *
     * @return respuesta en texto para el usuario
     */
    public String listarAlumnos() {
        return formatearAlumnos(alumnoService.listarAlumnos());
    }

    /**
     * Busca alumnos por nombre y devuelve sus datos y notas.
     *
     * @param nombre nombre que se quiere buscar
     * @return respuesta en texto para el usuario
     */
    public String buscarAlumno(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "Indica el nombre del alumno que quieres buscar.";
        }
        List<Alumno> alumnos = alumnoService.buscarAlumnos(nombre);
        if (alumnos.isEmpty()) {
            return "No se encontró ningún alumno con el nombre: " + nombre;
        }
        return formatearAlumnos(alumnos);
    }

    /**
     * Convierte una lista de alumnos y sus notas en un texto legible.
     *
     * @param alumnos alumnos que se quieren mostrar
     * @return texto con los datos de cada alumno y sus notas
     */
    private String formatearAlumnos(List<Alumno> alumnos) {
        if (alumnos.isEmpty()) {
            return "No hay alumnos registrados.";
        }
        StringBuilder resultado = new StringBuilder();
        for (Alumno alumno : alumnos) {
            resultado.append(alumno.getId()).append(" - ")
                    .append(alumno.getNombre()).append(" (")
                    .append(alumno.getClase()).append(", ")
                    .append(alumno.getEmail()).append(")\n");
            for (Nota nota : alumno.getNotas()) {
                resultado.append("   ")
                        .append(nota.getAsignatura()).append(": ")
                        .append(nota.getValor()).append("\n");
            }
        }
        return resultado.toString().stripTrailing();
    }
}
