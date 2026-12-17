package cesur.dam.g1;

import cesur.dam.g1.model.Alumno;
import cesur.dam.g1.model.Nota;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Crea y devuelve el SessionFactory de Hibernate para la base de datos local.
 */
public final class SessionFactoryProvider {

    private static final String DB_URL = "jdbc:mysql://localhost:3307/ad";

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    /**
     * Evita crear objetos de esta clase de utilidad.
     */
    private SessionFactoryProvider() {
    }

    /**
     * Devuelve el SessionFactory configurado para la base de datos ad.
     *
     * @return SessionFactory de Hibernate
     */
    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    /**
     * Cierra el SessionFactory al terminar la aplicación.
     */
    public static void shutdown() {
        SESSION_FACTORY.close();
    }

    /**
     * Construye el SessionFactory con la configuración de MySQL y las entidades.
     *
     * @return SessionFactory listo para usar
     */
    private static SessionFactory buildSessionFactory() {
        String user = System.getenv("DB_USER");
        if (user == null || user.isBlank()) {
            throw new IllegalStateException(
                    "Falta la variable de entorno DB_USER. Defínela antes de ejecutar la app.");
        }
        String password = System.getenv("DB_PASSWORD");
        if (password == null) {
            password = "";
        }

        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
        configuration.setProperty("hibernate.connection.url", DB_URL);
        configuration.setProperty("hibernate.connection.username", user);
        configuration.setProperty("hibernate.connection.password", password);
        configuration.setProperty("hibernate.hbm2ddl.auto", "update");
        configuration.setProperty("hibernate.current_session_context_class", "thread");

        configuration.addAnnotatedClass(Alumno.class);
        configuration.addAnnotatedClass(Nota.class);

        return configuration.buildSessionFactory();
    }
}
