    package dao;


    import java.sql.*;
    import java.util.Random;
    import javax.swing.JOptionPane;

    public class UsuarioDAO {
        private static final String URL = "jdbc:mysql://localhost:3306/bb";
        private static final String USER = "root";
        private static final String PASS = "25052006";

        
        public static boolean validarLogin(String usuario, String contraseña) {
    String sql = "SELECT * FROM usuario WHERE usuario = ? AND contraseña = ?";
    try (Connection con = DriverManager.getConnection(URL, USER, PASS);
         PreparedStatement stmt = con.prepareStatement(sql)) {
        stmt.setString(1, usuario);
        stmt.setString(2, contraseña);
        ResultSet rs = stmt.executeQuery();
        return rs.next();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(null, "Error de conexión: " + ex.getMessage());
        return false;
    }
}


        public static boolean correoExiste(String correo) {
    String sql = "SELECT * FROM usuario u " +
                 "JOIN personal pe ON u.id_personal = pe.id_personal " +
                 "JOIN persona p ON pe.id_persona = p.id_persona " +
                 "WHERE p.correo = ?";
    try (Connection con = DriverManager.getConnection(URL, USER, PASS);
         PreparedStatement stmt = con.prepareStatement(sql)) {
        stmt.setString(1, correo);
        ResultSet rs = stmt.executeQuery();
        return rs.next();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error al verificar correo: " + e.getMessage());
        return false;
    }
}

    public static void actualizarContrasena(String correo, String nuevaPass) {
    String sql = "UPDATE usuario u " +
                 "JOIN personal pe ON u.id_personal = pe.id_personal " +
                 "JOIN persona p ON pe.id_persona = p.id_persona " +
                 "SET u.contraseña = ? " +
                 "WHERE p.correo = ?";
    try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, nuevaPass);
        stmt.setString(2, correo);
        stmt.executeUpdate();
        JOptionPane.showMessageDialog(null, "Contraseña actualizada correctamente.");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error al actualizar contraseña: " + e.getMessage());
    }
}


        public static String generarCodigo() {
            Random rand = new Random();
            int codigo = 100000 + rand.nextInt(900000);
            return String.valueOf(codigo);
        }
    }
