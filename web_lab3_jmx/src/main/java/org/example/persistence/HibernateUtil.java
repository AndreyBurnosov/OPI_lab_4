package org.example.persistence;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.Objects;
import java.util.Optional;
import java.util.Properties;

public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {
    }

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration().configure();
            Properties properties = configuration.getProperties();

            overrideIfPresent(properties, "hibernate.connection.url", "PG_URL");
            overrideIfPresent(properties, "hibernate.connection.username", "PG_USERNAME");
            overrideIfPresent(properties, "hibernate.connection.password", "PG_PASSWORD");
            overrideIfPresent(properties, "hibernate.default_schema", "PG_SCHEMA");

            return configuration.buildSessionFactory();
        } catch (Exception ex) {
            throw new ExceptionInInitializerError("Failed to initialize Hibernate SessionFactory: " + ex.getMessage());
        }
    }

    private static void overrideIfPresent(Properties properties, String propertyKey, String envKey) {
        Optional.ofNullable(System.getenv(envKey))
                .filter(value -> !value.isBlank())
                .ifPresent(value -> properties.put(propertyKey, value));
    }

    public static SessionFactory getSessionFactory() {
        return Objects.requireNonNull(SESSION_FACTORY, "SessionFactory is not initialized");
    }
}
