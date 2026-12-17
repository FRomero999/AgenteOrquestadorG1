package cesur.dam.g1.repository;

import cesur.dam.g1.SessionFactoryProvider;
import cesur.dam.g1.model.Alumno;
import org.hibernate.Session;

import java.util.List;

/**
 * Implementación de AlumnoRepository usando la API de Hibernate.
 */
public class HibernateAlumnoRepository implements AlumnoRepository {

    /**
     * Guarda un alumno en la sesión actual de la base de datos.
     *
     * @param alumno alumno que se quiere guardar
     */
    @Override
    public void guardar(Alumno alumno) {
        Session session = SessionFactoryProvider.getSessionFactory().getCurrentSession();
        session.persist(alumno);
    }

    /**
     * Devuelve todos los alumnos de la base de datos.
     *
     * @return lista de alumnos
     */
    @Override
    public List<Alumno> listarTodos() {
        Session session = SessionFactoryProvider.getSessionFactory().getCurrentSession();
        return session.createQuery("from Alumno", Alumno.class).getResultList();
    }

    /**
     * Busca alumnos por su nombre en la base de datos.
     *
     * @param nombre nombre que se quiere buscar
     * @return lista de alumnos que coinciden con el nombre
     */
    @Override
    public List<Alumno> buscarPorNombre(String nombre) {
        Session session = SessionFactoryProvider.getSessionFactory().getCurrentSession();
        return session.createQuery("from Alumno where nombre = :nombre", Alumno.class)
                .setParameter("nombre", nombre)
                .getResultList();
    }
}
