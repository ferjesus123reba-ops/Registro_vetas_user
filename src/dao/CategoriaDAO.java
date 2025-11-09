
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import modelo.Categoria;
import util.ConexionBD;

public class CategoriaDAO {
    private Connection connection;

    public CategoriaDAO(Connection connection) {
        this.connection = connection;
    }

    public CategoriaDAO() {
        try {
            this.connection = ConexionBD.obtenerConexion();
        } catch (SQLException e) {
            throw new RuntimeException("Error al conectar con la base de datos: " + e.getMessage(), e);
        }
    }

    public int obtenerIdPorNombre(String nombre) {
        String sql = "SELECT id_categoria FROM categoria WHERE nombre = ? AND estado = 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nombre);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_categoria");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar categoría por nombre: " + e.getMessage());
        }
        return -1;
    }

    public String obtenerNombrePorId(int idCategoria) {
        String sql = "SELECT nombre FROM categoria WHERE id_categoria = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCategoria);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nombre");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener nombre de categoría: " + e.getMessage());
        }
        return "";
    }

    public List<String> listarNombres() {
        List<String> nombres = new ArrayList<>();
        String sql = "SELECT nombre FROM categoria WHERE estado = 1 ORDER BY nombre";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                nombres.add(rs.getString("nombre"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar nombres de categorías: " + e.getMessage());
        }

        return nombres;
    }

    // Método adicional para compatibilidad
    public List<String> listarNombresCategorias() {
        return listarNombres();
    }

    // INSERTAR
    public boolean insertar(Categoria categoria) {
        String sql = "INSERT INTO categoria (nombre, descripcion, estado) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            stmt.setBoolean(3, categoria.isEstado());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al insertar categoría: " + e.getMessage());
            return false;
        }
    }

    // GUARDAR (alias de insertar para compatibilidad)
    public boolean guardar(Categoria categoria) {
        return insertar(categoria);
    }

    // ACTUALIZAR
    public boolean actualizar(Categoria categoria) {
        String sql = "UPDATE categoria SET nombre = ?, descripcion = ?, estado = ? WHERE id_categoria = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            stmt.setBoolean(3, categoria.isEstado());
            stmt.setInt(4, categoria.getIdCategoria());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar categoría: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR
    public boolean eliminar(int idCategoria) {
        // Verificar si la categoría está siendo usada por algún producto
        if (tieneProductosAsociados(idCategoria)) {
            JOptionPane.showMessageDialog(null, 
                "No se puede eliminar la categoría porque tiene productos asociados.\n" +
                "Primero elimine o reasigne los productos.");
            return false;
        }

        String sql = "DELETE FROM categoria WHERE id_categoria = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCategoria);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar categoría: " + e.getMessage());
            return false;
        }
    }

    // LISTAR TODAS LAS CATEGORÍAS
    public List<Categoria> listar() {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM categoria ORDER BY nombre";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Categoria categoria = new Categoria(
                    rs.getInt("id_categoria"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getBoolean("estado")
                );
                lista.add(categoria);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar categorías: " + e.getMessage());
        }
        return lista;
    }

    // LISTAR SOLO CATEGORÍAS ACTIVAS
    public List<Categoria> listarActivas() {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM categoria WHERE estado = 1 ORDER BY nombre";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Categoria categoria = new Categoria(
                    rs.getInt("id_categoria"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getBoolean("estado")
                );
                lista.add(categoria);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar categorías activas: " + e.getMessage());
        }
        return lista;
    }

    // BUSCAR POR ID
    public Categoria buscarPorId(int idCategoria) {
        String sql = "SELECT * FROM categoria WHERE id_categoria = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCategoria);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Categoria(
                        rs.getInt("id_categoria"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getBoolean("estado")
                    );
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar categoría: " + e.getMessage());
        }
        return null;
    }

    // VERIFICAR SI UNA CATEGORÍA TIENE PRODUCTOS ASOCIADOS
    private boolean tieneProductosAsociados(int idCategoria) {
        String sql = "SELECT COUNT(*) FROM producto WHERE id_categoria = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCategoria);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            // Si hay error, por seguridad asumimos que sí tiene productos
            return true;
        }
        return false;
    }

    // CAMBIAR ESTADO (activar/desactivar sin eliminar)
    public boolean cambiarEstado(int idCategoria, boolean nuevoEstado) {
        String sql = "UPDATE categoria SET estado = ? WHERE id_categoria = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBoolean(1, nuevoEstado);
            stmt.setInt(2, idCategoria);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cambiar estado de categoría: " + e.getMessage());
            return false;
        }
    }

    // VERIFICAR SI EXISTE UNA CATEGORÍA CON EL MISMO NOMBRE
    public boolean existeNombre(String nombre, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM categoria WHERE nombre = ? AND id_categoria != ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nombre);
            stmt.setInt(2, idExcluir);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar nombre de categoría: " + e.getMessage());
        }
        return false;
    }

    public boolean existeNombre(String nombre) {
        return existeNombre(nombre, -1);
    }
}