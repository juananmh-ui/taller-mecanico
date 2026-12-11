package com.dam.taller.service;

import com.dam.taller.data.jdbc.ConnectionFactory;
import com.dam.taller.model.CitaRecord;
import com.dam.taller.model.ClienteRecord;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {
    private static final String BUSCAR_CLIENTE = """
            SELECT id FROM cliente WHERE nombre = ? AND persona_contacto = ? LIMIT 1
            """;
    private final ConnectionFactory conexiones;

    public JdbcService(ConnectionFactory conexiones) {
        this.conexiones = conexiones;
    }

    public int importarClientes(List<ClienteRecord> clientes) throws SQLException {
        return importarMascotas(clientes);
    }

    public int importarMascotas(List<ClienteRecord> clientes) throws SQLException {
        String insertar = """
                INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexion = conexiones.abrirConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(BUSCAR_CLIENTE);
                 PreparedStatement alta = conexion.prepareStatement(insertar)) {
                int insertados = 0;
                for (ClienteRecord cliente : clientes) {
                    if (buscarIdCliente(consulta, cliente) != null) {
                        continue;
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
                revertir(conexion, error);
                throw error;
            }
        }
    }

    public Integer buscarIdCliente(ClienteRecord cliente) throws SQLException {
        try (Connection conexion = conexiones.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(BUSCAR_CLIENTE)) {
            return buscarIdCliente(consulta, cliente);
        }
    }

    private Integer buscarIdCliente(PreparedStatement consulta, ClienteRecord cliente) throws SQLException {
        consulta.setString(1, cliente.nombre());
        consulta.setString(2, cliente.personaContacto());
        try (ResultSet resultado = consulta.executeQuery()) {
            return resultado.next() ? resultado.getInt("id") : null;
        }
    }

    public void registrarCita(int clienteId, CitaRecord cita) throws SQLException {
        String insertar = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";
        String actualizar = "UPDATE cliente SET ultima_cita = ? WHERE id = ?";
        try (Connection conexion = conexiones.abrirConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement alta = conexion.prepareStatement(insertar);
                 PreparedStatement cambio = conexion.prepareStatement(actualizar)) {
                alta.setObject(1, cita.fecha(), Types.DATE);
                alta.setString(2, cita.motivo());
                alta.setBigDecimal(3, cita.importe());
                alta.setInt(4, clienteId);
                alta.executeUpdate();

                cambio.setObject(1, cita.fecha(), Types.DATE);
                cambio.setInt(2, clienteId);
                cambio.executeUpdate();
                conexion.commit();
            } catch (SQLException error) {
                revertir(conexion, error);
                throw error;
            }
        }
    }

    public Map<Integer, BigDecimal> facturacionPorCliente() throws SQLException {
        String sql = """
                SELECT cl.id, COALESCE(SUM(ci.importe), 0.00) AS total
                FROM cliente cl LEFT JOIN cita ci ON ci.cliente_id = cl.id
                GROUP BY cl.id ORDER BY cl.id
                """;
        Map<Integer, BigDecimal> totales = new LinkedHashMap<>();
        try (Connection conexion = conexiones.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                totales.put(resultado.getInt("id"), resultado.getBigDecimal("total"));
            }
        }
        return totales;
    }

    private void revertir(Connection conexion, SQLException error) {
        try {
            conexion.rollback();
        } catch (SQLException errorRollback) {
            error.addSuppressed(errorRollback);
        }
    }
}
