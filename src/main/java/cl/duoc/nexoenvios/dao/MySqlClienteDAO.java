package cl.duoc.nexoenvios.dao;

import cl.duoc.nexoenvios.conexion.ConexionBD;
import cl.duoc.nexoenvios.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a los datos de Cliente usando MySQL y JDBC.
 * Implementa el contrato ClienteDAO y encapsula errores en PersistenciaException.
 */
public class MySqlClienteDAO implements ClienteDAO {

    private static final String SQL_INSERTAR = """
            INSERT INTO cliente (rut, nombre_completo, correo, telefono)
            VALUES (?, ?, ?, ?)
            """;

    private static final String SQL_LISTAR_TODOS = """
            SELECT id_cliente, rut, nombre_completo, correo, telefono
              FROM cliente
             ORDER BY nombre_completo ASC
            """;

    @Override
    public void guardar(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new PersistenciaException("No se pudo guardar: cliente no informado.");
        }

        String correoPorDefecto = cliente.getRut().toLowerCase() + "@nexoenvios.cl";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {

            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombre());
            sentencia.setString(3, correoPorDefecto);
            sentencia.setString(4, cliente.getTelefono());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo guardar el cliente en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible guardar el cliente en la base de datos: " + e.getMessage(), e
            );
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultados = sentencia.executeQuery()) {

            while (resultados.next()) {
                Cliente cliente = new Cliente(
                        resultados.getString("rut"),
                        resultados.getString("nombre_completo"),
                        resultados.getString("telefono")
                );
                clientes.add(cliente);
            }
            return clientes;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "No fue posible obtener los clientes desde la base de datos: " + e.getMessage(), e
            );
        }
    }
}