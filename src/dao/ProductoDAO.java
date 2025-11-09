
package dao;

import modelo.Producto;
import java.sql.*;
import java.util.*;
import javax.swing.JOptionPane;
import util.ConexionBD;

/**
*
* @author user
 */
public class ProductoDAO {
    private Connection conexion;

    public ProductoDAO(Connection conexion) {
        this.conexion = conexion;
    }
    
    public ProductoDAO() {
        conexion = ConexionBD.getConexion();
    }

    public Producto buscarPorId(int idProducto) {
        String sql = "SELECT * FROM producto WHERE id_producto=?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Producto p = new Producto();
                    p.setIdProducto(rs.getInt("id_producto"));
                    p.setNombre(rs.getString("nombre"));
                    p.setDescripcion(rs.getString("descripcion"));
                    p.setPrecio(rs.getDouble("precio"));
                    p.setStock(rs.getInt("stock"));
                    p.setFechaRegistro(rs.getDate("fecha_registro"));
                    p.setEstado(rs.getBoolean("estado"));
                    p.setIdCategoria(rs.getInt("id_categoria"));
                    return p;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar producto: " + e.getMessage());
        }
        return null;
    }

    public boolean guardar(Producto producto) {
        String sql = "INSERT INTO producto (nombre, descripcion, precio, stock, fecha_registro, estado, id_categoria) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, producto.getNombre());
            stmt.setString(2, producto.getDescripcion());
            stmt.setDouble(3, producto.getPrecio());
            stmt.setInt(4, producto.getStock());
            stmt.setDate(5, new java.sql.Date(producto.getFechaRegistro().getTime()));
            stmt.setBoolean(6, producto.isEstado());
            stmt.setInt(7, producto.getIdCategoria());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar producto: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizar(Producto producto) {
        String sql = "UPDATE producto SET nombre=?, descripcion=?, precio=?, stock=?, fecha_registro=?, estado=?, id_categoria=? WHERE id_producto=?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, producto.getNombre());
            stmt.setString(2, producto.getDescripcion());
            stmt.setDouble(3, producto.getPrecio());
            stmt.setInt(4, producto.getStock());
            stmt.setDate(5, new java.sql.Date(producto.getFechaRegistro().getTime()));
            stmt.setBoolean(6, producto.isEstado());
            stmt.setInt(7, producto.getIdCategoria());
            stmt.setInt(8, producto.getIdProducto());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar producto: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int idProducto) {
        String sql = "DELETE FROM producto WHERE id_producto=?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar producto: " + e.getMessage());
        }
        return false;
    }

    public List<Producto> listar() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM producto";
        try (PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setPrecio(rs.getDouble("precio"));
                p.setStock(rs.getInt("stock"));
                p.setFechaRegistro(rs.getDate("fecha_registro"));
                p.setEstado(rs.getBoolean("estado"));
                p.setIdCategoria(rs.getInt("id_categoria"));
                lista.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar productos: " + e.getMessage());
        }
        return lista;
    }

    // Método para listar productos con el nombre de la categoría
    public List<Producto> listarConCategoria() {
        List<Producto> lista = new ArrayList<>();
         String sql = "SELECT p.*, c.nombre AS categoria_nombre " +
                 "FROM producto p " +
                 "INNER JOIN categoria c ON p.id_categoria = c.id_categoria " +
                 "WHERE p.estado = 1 AND c.estado = 1";
        try (PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setPrecio(rs.getDouble("precio"));
                p.setStock(rs.getInt("stock"));
                p.setFechaRegistro(rs.getDate("fecha_registro"));
                p.setEstado(rs.getBoolean("estado"));
                p.setIdCategoria(rs.getInt("id_categoria"));
                p.setCategoriaNombre(rs.getString("categoria_nombre"));
                lista.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar productos con categoría: " + e.getMessage());
        }
        return lista;
    }

    // Método auxiliar para obtener nombre de la categoría por ID
    public String getCategoriaNombre(int idCategoria) {
        String sql = "SELECT nombre FROM categoria WHERE id_categoria = ?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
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

    // Método unificado para insertar (usa la misma lógica que guardar)
    public boolean insertar(Producto p) {
        // Establecer estado por defecto si no está definido
        if (!p.isEstado()) {
            p.setEstado(true);
        }
        return guardar(p);
    }



    

}