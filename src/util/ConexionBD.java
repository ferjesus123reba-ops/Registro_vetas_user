
package util;

/**
 *
 * @author fernando
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/bb";
    private static final String USER = "root";
    private static final String PASS = "25052006";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static Connection getConexion() {
    try {
        return obtenerConexion();
    } catch (SQLException e) {
        System.err.println("Error al obtener la conexión: " + e.getMessage());
        return null;
    }
}

}

