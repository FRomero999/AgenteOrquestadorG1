package cesur.dam.g1.repository;

import cesur.dam.g1.model.Alumno;

import java.util.List;

/**
 * Acceso a los datos de los alumnos.
 */
public interface AlumnoRepository {

    /**
     * Guarda un alumno y sus notas.
     *
     * @param alumno alumno que se quiere guardar
     */
    void guardar(Alumno alumno);

    /**
     * Devuelve todos los alumnos guardados.
     *
     * @return lista de alumnos
     */
    List<Alumno> listarTodos();

    /**
     * Busca alumnos por su nombre.
     *
     * @param nombre nombre que se quiere buscar
     * @return lista de alumnos que coinciden con el nombre
     */
    List<Alumno> buscarPorNombre(String nombre);
}
