package cesur.dam.g1.repository;

import cesur.dam.g1.SessionFactoryProvider;
import cesur.dam.g1.model.Alumno;
import org.hibernate.Session;

import java.util.List;
import java.util.Locale;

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
     * Busca alumnos cuyo nombre contenga el texto indicado, sin distinguir mayúsculas.
     *
     * @param nombre texto que se quiere buscar dentro del nombre
     * @return lista de alumnos que coinciden con el texto
     */
    @Override
    public List<Alumno> buscarPorNombre(String nombre) {
        Session session = SessionFactoryProvider.getSessionFactory().getCurrentSession();
        String patron = "%" + nombre.trim().toLowerCase(Locale.ROOT) + "%";
        return session.createQuery(
                        "from Alumno where lower(nombre) like :nombre", Alumno.class)
                .setParameter("nombre", patron)
                .getResultList();
    }
}
