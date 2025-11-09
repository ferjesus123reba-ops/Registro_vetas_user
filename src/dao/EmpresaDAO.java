package dao;

import java.sql.*;
import java.util.*;
import modelo.Empresa;
import util.ConexionBD;

public class EmpresaDAO {

    public int guardarEmpresa(Empresa empresa) {
    String sql = "INSERT INTO empresa (razon_social, ruc, direccion, telefono, correo, representante, fecha_registro, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setString(1, empresa.getRazonSocial());
        ps.setString(2, empresa.getRuc());
        ps.setString(3, empresa.getDireccion());
        ps.setString(4, empresa.getTelefono());
        ps.setString(5, empresa.getCorreo());
        ps.setString(6, empresa.getRepresentante());
        ps.setDate(7, new java.sql.Date(empresa.getFechaRegistro().getTime()));
        ps.setBoolean(8, empresa.isEstado());

        int filas = ps.executeUpdate();
        if (filas > 0) {
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1); // ID generado
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return -1; // Indica error
}


    public boolean actualizarEmpresa(Empresa e) {
        String sql = "UPDATE empresa SET razon_social=?, ruc=?, direccion=?, telefono=?, correo=?, representante=?, fecha_registro=?, estado=? " +
                     "WHERE id_empresa=?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, e.getRazonSocial());
            ps.setString(2, e.getRuc());
            ps.setString(3, e.getDireccion());
            ps.setString(4, e.getTelefono());
            ps.setString(5, e.getCorreo());
            ps.setString(6, e.getRepresentante());
            ps.setDate(7, new java.sql.Date(e.getFechaRegistro().getTime()));
            ps.setBoolean(8, e.isEstado());
            ps.setInt(9, e.getIdEmpresa());

            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean eliminarEmpresa(int idEmpresa) {
        String sql = "DELETE FROM empresa WHERE id_empresa=?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, idEmpresa);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public List<Empresa> listarEmpresas() {
        List<Empresa> lista = new ArrayList<>();
        String sql = "SELECT * FROM empresa";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Empresa e = new Empresa();
                e.setIdEmpresa(rs.getInt("id_empresa"));
                e.setRazonSocial(rs.getString("razon_social"));
                e.setRuc(rs.getString("ruc"));
                e.setDireccion(rs.getString("direccion"));
                e.setTelefono(rs.getString("telefono"));
                e.setCorreo(rs.getString("correo"));
                e.setRepresentante(rs.getString("representante"));
                e.setFechaRegistro(rs.getDate("fecha_registro"));
                e.setEstado(rs.getBoolean("estado"));
                lista.add(e);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    public Empresa buscarPorRuc(String ruc) {
        String sql = "SELECT * FROM empresa WHERE ruc = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, ruc);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Empresa e = new Empresa();
                e.setIdEmpresa(rs.getInt("id_empresa"));
                e.setRazonSocial(rs.getString("razon_social"));
                e.setRuc(rs.getString("ruc"));
                e.setDireccion(rs.getString("direccion"));
                e.setTelefono(rs.getString("telefono"));
                e.setCorreo(rs.getString("correo"));
                e.setRepresentante(rs.getString("representante"));
                e.setFechaRegistro(rs.getDate("fecha_registro"));
                e.setEstado(rs.getBoolean("estado"));
                return e;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
}
