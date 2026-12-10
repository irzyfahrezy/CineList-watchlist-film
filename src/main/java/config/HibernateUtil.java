package config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

// Pengelola singleton SessionFactory Hibernate
public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
        // Mencegah instansiasi kelas utilitas
    }

    // Mengembalikan instance tunggal SessionFactory secara thread-safe
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            try {
                sessionFactory = new Configuration()
                        .configure("hibernate.cfg.xml")
                        .buildSessionFactory();
            } catch (Exception ex) {
                throw new IllegalStateException("Gagal menginisialisasi SessionFactory Hibernate.", ex);
            }
        }
        return sessionFactory;
    }

    // Menutup SessionFactory saat aplikasi berhenti
    public static synchronized void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
