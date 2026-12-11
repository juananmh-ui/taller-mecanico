package com.dam.taller.service;

import com.dam.taller.data.jdbc.ConnectionFactory;
import com.dam.taller.model.ClienteRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

public class JdbcService {
    private final ConnectionFactory conexiones;

    public JdbcService(ConnectionFactory conexiones) {
        this.conexiones = conexiones;
    }

    public int importarClientes(List<ClienteRecord> clientes) throws SQLException {
        String consultar = """
                SELECT 1 FROM cliente
                WHERE nombre = ? AND persona_contacto = ?
                LIMIT 1
                """;
        String insertar = """
                INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexion = conexiones.abrirConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(consultar);
                 PreparedStatement alta = conexion.prepareStatement(insertar)) {
                int insertados = 0;
                for (ClienteRecord cliente : clientes) {
                    consulta.setString(1, cliente.nombre());
                    consulta.setString(2, cliente.personaContacto());
                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (resultado.next()) {
                            continue;
                        }
                    }
                    alta.setString(1, cliente.nombre());
                    alta.setString(2, cliente.tipo());
                    alta.setObject(3, cliente.fechaAlta(), Types.DATE);
                    alta.setString(4, cliente.personaContacto());
                    alta.setString(5, cliente.telefonoContacto());
                    insertados += alta.executeUpdate();
                }
                conexion.commit();
                return insertados;
            } catch (SQLException error) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    error.addSuppressed(errorRollback);
                }
                throw error;
            }
        }
    }
}
