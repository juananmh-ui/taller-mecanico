package com.dam.taller.data.hibernate;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public final class SessionFactoryProvider {
    private static SessionFactory sessionFactory;

    private SessionFactoryProvider() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            Configuration configuracion = new Configuration().configure("hibernate.cfg.xml");
            aplicarVariable(configuracion, "TALLER_DB_URL", "hibernate.connection.url");
            aplicarVariable(configuracion, "TALLER_DB_USER", "hibernate.connection.username");
            aplicarVariable(configuracion, "TALLER_DB_PASSWORD", "hibernate.connection.password");
            sessionFactory = configuracion.buildSessionFactory();
        }
        return sessionFactory;
    }

    private static void aplicarVariable(Configuration configuracion, String variable, String propiedad) {
        String valor = System.getenv(variable);
        if (valor != null) {
            configuracion.setProperty(propiedad, valor);
        }
    }

    public static synchronized void cerrar() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
