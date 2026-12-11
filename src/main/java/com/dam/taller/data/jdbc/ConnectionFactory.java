package com.dam.taller.data.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    public Connection abrirConexion() throws SQLException {
        String url = System.getenv().getOrDefault("TALLER_DB_URL", "jdbc:mysql://127.0.0.1:3306/taller_clientes");
        String usuario = System.getenv().getOrDefault("TALLER_DB_USER", "root");
        String contrasena = System.getenv().getOrDefault("TALLER_DB_PASSWORD", "");
        return DriverManager.getConnection(url, usuario, contrasena);
    }
}
