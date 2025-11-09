
package dao;
/**
 *
 * @fernando
 */

import java.sql.*;
import modelo.Proveedor;
import util.ConexionBD;

public class ProveedorDAO {

    public boolean registrarProveedor(Proveedor proveedor) {
    String sql = "INSERT INTO proveedor (tipo_proveedor, id_persona, id_empresa) VALUES (?, ?, ?)";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, proveedor.getTipoProveedor());

        if (proveedor.getIdPersona() != null) {
            ps.setInt(2, proveedor.getIdPersona());
        } else {
            ps.setNull(2, Types.INTEGER);
        }

        if (proveedor.getIdEmpresa() != null) {
            ps.setInt(3, proveedor.getIdEmpresa());
        } else {
            ps.setNull(3, Types.INTEGER);
        }

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

    // ProveedorDAO.java
public boolean existeProveedorPorEmpresa(int idEmpresa) {
    String sql = "SELECT 1 FROM proveedor WHERE tipo_proveedor = 'empresa' AND id_empresa = ?";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idEmpresa);
        ResultSet rs = ps.executeQuery();
        return rs.next(); // true si existe
    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
}

    public boolean registrarProveedorEmpresa(int idEmpresa) {
    String sql = "INSERT INTO proveedor (tipo_proveedor, id_empresa) VALUES (?, ?)";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, "empresa");
        ps.setInt(2, idEmpresa);

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

    public boolean existeProveedorPorIdPersona(int idPersona) {
    String sql = "SELECT COUNT(*) FROM proveedor WHERE id_persona = ?";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, idPersona);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

    public boolean registrarProveedorPersona(Proveedor proveedor) {
    String sql = "INSERT INTO proveedor (tipo_proveedor, id_persona) VALUES (?, ?)";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, proveedor.getTipoProveedor());
        ps.setInt(2, proveedor.getIdPersona());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}
    
}
