package dao;

import modelo.Persona;
import util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {

    public boolean registrarPersona(Persona persona) {
        String sql = "INSERT INTO persona (nombres, apellidos, tipo_documento, numero_documento, direccion, telefono, correo, fecha_registro, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, persona.getNombres());
            stmt.setString(2, persona.getApellidos());
            stmt.setString(3, persona.getTipoDocumento());
            stmt.setString(4, persona.getNumeroDocumento());
            stmt.setString(5, persona.getDireccion());
            stmt.setString(6, persona.getTelefono());
            stmt.setString(7, persona.getCorreo());
            stmt.setDate(8, new java.sql.Date(persona.getFechaRegistro().getTime()));
            stmt.setBoolean(9, persona.isEstado());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al registrar persona: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<Persona> listarPersonas() {
        List<Persona> lista = new ArrayList<>();
        String sql = "SELECT * FROM persona";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Persona p = new Persona();
                p.setIdPersona(rs.getInt("id_persona"));
                p.setNombres(rs.getString("nombres"));
                p.setApellidos(rs.getString("apellidos"));
                p.setTipoDocumento(rs.getString("tipo_documento"));
                p.setNumeroDocumento(rs.getString("numero_documento"));
                p.setDireccion(rs.getString("direccion"));
                p.setTelefono(rs.getString("telefono"));
                p.setCorreo(rs.getString("correo"));
                p.setFechaRegistro(rs.getDate("fecha_registro"));
                p.setEstado(rs.getBoolean("estado"));

                lista.add(p);
            }

        } catch (SQLException e) {
            System.err.println("Error al listar personas: " + e.getMessage());
        }

        return lista;
    }

    public boolean eliminarPersona(int idPersona) {
        String sql = "DELETE FROM persona WHERE id_persona = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idPersona);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar persona: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarPersona(Persona persona) {
        String sql = "UPDATE persona SET nombres=?, apellidos=?, tipo_documento=?, numero_documento=?, direccion=?, telefono=?, correo=?, fecha_registro=?, estado=? WHERE id_persona=?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, persona.getNombres());
            stmt.setString(2, persona.getApellidos());
            stmt.setString(3, persona.getTipoDocumento());
            stmt.setString(4, persona.getNumeroDocumento());
            stmt.setString(5, persona.getDireccion());
            stmt.setString(6, persona.getTelefono());
            stmt.setString(7, persona.getCorreo());
            stmt.setDate(8, new java.sql.Date(persona.getFechaRegistro().getTime()));
            stmt.setBoolean(9, persona.isEstado());
            stmt.setInt(10, persona.getIdPersona());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar persona: " + e.getMessage());
            return false;
        }
    }

    public boolean personaTieneRelacion(int idPersona) {
    String sql = "SELECT " +
                 "(SELECT COUNT(*) FROM cliente WHERE id_persona = ?) + " +
                 "(SELECT COUNT(*) FROM proveedor WHERE id_persona = ?) + " +
                 "(SELECT COUNT(*) FROM personal WHERE id_persona = ?) AS total";

    try (Connection con = ConexionBD.obtenerConexion();
         PreparedStatement stmt = con.prepareStatement(sql)) {

        stmt.setInt(1, idPersona);
        stmt.setInt(2, idPersona);
        stmt.setInt(3, idPersona);

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al verificar relaciones: " + e.getMessage());
    }

    return false;
}

    public boolean personaEsProveedor(int idPersona) {
    String sql = "SELECT COUNT(*) FROM proveedor WHERE id_persona = ?";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, idPersona);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
}
    
    public Persona obtenerPersonaPorId(int idPersona) {
    String sql = "SELECT * FROM persona WHERE id_persona = ?";
    try (Connection con = ConexionBD.obtenerConexion();
         PreparedStatement stmt = con.prepareStatement(sql)) {
        stmt.setInt(1, idPersona);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            Persona p = new Persona();
            p.setIdPersona(rs.getInt("id_persona"));
            p.setNombres(rs.getString("nombres"));
            p.setApellidos(rs.getString("apellidos"));
            p.setTipoDocumento(rs.getString("tipo_documento"));
            p.setNumeroDocumento(rs.getString("numero_documento"));
            p.setDireccion(rs.getString("direccion"));
            p.setTelefono(rs.getString("telefono"));
            p.setCorreo(rs.getString("correo"));
            p.setFechaRegistro(rs.getDate("fecha_registro"));
            p.setEstado(rs.getBoolean("estado"));
            return p;
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener persona por ID: " + e.getMessage());
    }
    return null;


}

    public int obtenerUltimoIdPersona() {
    String sql = "SELECT MAX(id_persona) FROM persona";
    try (Connection con = ConexionBD.getConexion();
         Statement st = con.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        if (rs.next()) {
            return rs.getInt(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return -1;
}

    public boolean existeNumeroDocumentoEnOtraPersona(String numeroDocumento, int idPersona) {
    String sql = "SELECT 1 FROM persona WHERE numero_documento = ? AND id_persona <> ?";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, numeroDocumento);
        ps.setInt(2, idPersona);

        ResultSet rs = ps.executeQuery();
        return rs.next(); // Si hay resultado, está duplicado en otra persona

    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
}

public boolean existeNumeroDocumento(String numeroDocumento) {
    boolean existe = false;
    String sql = "SELECT COUNT(*) FROM persona WHERE numero_documento = ?";
    try (Connection con = ConexionBD.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, numeroDocumento);
        ResultSet rs = ps.executeQuery();
        if (rs.next() && rs.getInt(1) > 0) {
            existe = true;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return existe;
}



}