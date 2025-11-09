package dao;

import modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import util.ConexionBD;

public class ClienteDAO {

    public boolean registrarClientePersona(int idPersona) {
        String sql = "INSERT INTO cliente (tipo_cliente, id_persona, id_empresa) VALUES ('persona', ?, NULL)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPersona);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al registrar cliente persona: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarClienteEmpresa(int idEmpresa) {
        String sql = "INSERT INTO cliente (tipo_cliente, id_persona, id_empresa) VALUES ('empresa', NULL, ?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEmpresa);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al registrar cliente empresa: " + e.getMessage());
            return false;
        }
    }

    // También puedes tener una versión genérica:
    public boolean registrarCliente(Cliente cliente) {
        String sql = "INSERT INTO cliente (tipo_cliente, id_persona, id_empresa) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getTipoCliente());
            if (cliente.getIdPersona() != null) {
                stmt.setInt(2, cliente.getIdPersona());
            } else {
                stmt.setNull(2, java.sql.Types.INTEGER);
            }

            if (cliente.getIdEmpresa() != null) {
                stmt.setInt(3, cliente.getIdEmpresa());
            } else {
                stmt.setNull(3, java.sql.Types.INTEGER);
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al registrar cliente: " + e.getMessage());
            return false;
        }
    }
}
