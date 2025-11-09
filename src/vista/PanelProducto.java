package vista;

import dao.ProductoDAO;
import dao.CategoriaDAO;
import modelo.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Date;
import java.util.List;

public class PanelProducto extends JPanel {

    private JTextField txtNombre, txtDescripcion, txtPrecio, txtStock;
    private JDateChooser dateChooser;
    private JComboBox<String> cboCategoria;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;

    private ProductoDAO productoDAO;
    private CategoriaDAO categoriaDAO;

    public PanelProducto() {
        setLayout(new BorderLayout());
        setBackground(new Color(250, 250, 250));

        try {
            productoDAO = new ProductoDAO();
            categoriaDAO = new CategoriaDAO();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al inicializar DAOs: " + e.getMessage());
            return;
        }

        initComponentes();
        cargarCategorias();
        cargarProductos();
    }
    
    private void initComponentes() {
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Gestión de Producto"));
        panelFormulario.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblNombre = new JLabel("Nombre:");
        txtNombre = new JTextField(20);
        JLabel lblDescripcion = new JLabel("Descripción:");
        txtDescripcion = new JTextField(20);
        JLabel lblPrecio = new JLabel("Precio:");
        txtPrecio = new JTextField(10);
        JLabel lblStock = new JLabel("Stock:");
        txtStock = new JTextField(5);
        JLabel lblFecha = new JLabel("Fecha Registro:");
        dateChooser = new JDateChooser();

        // Configurar el JDateChooser
        dateChooser.setDateFormatString("yyyy-MM-dd");
        dateChooser.setDate(new java.util.Date()); // Fecha actual

        // Personalizar apariencia del campo de fecha
        JTextField editor = (JTextField) dateChooser.getDateEditor().getUiComponent();
        editor.setFont(new Font("Times New Roman", Font.PLAIN, 12));

        JLabel lblCategoria = new JLabel("Categoría:");
        cboCategoria = new JComboBox<>();

        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        int fila = 0;

        gbc.gridx = 0; gbc.gridy = fila; panelFormulario.add(lblNombre, gbc);
        gbc.gridx = 1; panelFormulario.add(txtNombre, gbc);

        fila++;
        gbc.gridx = 0; gbc.gridy = fila; panelFormulario.add(lblDescripcion, gbc);
        gbc.gridx = 1; panelFormulario.add(txtDescripcion, gbc);

        fila++;
        gbc.gridx = 0; gbc.gridy = fila; panelFormulario.add(lblPrecio, gbc);
        gbc.gridx = 1; panelFormulario.add(txtPrecio, gbc);

        fila++;
        gbc.gridx = 0; gbc.gridy = fila; panelFormulario.add(lblStock, gbc);
        gbc.gridx = 1; panelFormulario.add(txtStock, gbc);

        fila++;
        gbc.gridx = 0; gbc.gridy = fila; panelFormulario.add(lblFecha, gbc);
        gbc.gridx = 1; panelFormulario.add(dateChooser, gbc);

        fila++;
        gbc.gridx = 0; gbc.gridy = fila; panelFormulario.add(lblCategoria, gbc);
        gbc.gridx = 1; panelFormulario.add(cboCategoria, gbc);

        fila++;
        gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 2;
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelFormulario.add(panelBotones, gbc);

        // Tabla
        modeloTabla = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción", "Precio", "Stock", "Fecha", "Categoría"}, 0);
        tablaProductos = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaProductos);

        // Eventos
        btnGuardar.addActionListener(this::guardarProducto);
        btnActualizar.addActionListener(this::actualizarProducto);
        btnEliminar.addActionListener(this::eliminarProducto);
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        tablaProductos.getSelectionModel().addListSelectionListener(e -> seleccionarProducto());

        add(panelFormulario, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void cargarCategorias() {
        try {
            List<String> categorias = categoriaDAO.listarNombres();
            cboCategoria.removeAllItems();
            for (String cat : categorias) {
                cboCategoria.addItem(cat);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar categorías: " + e.getMessage());
        }
    }

    private void cargarProductos() {
        modeloTabla.setRowCount(0);
        try {
            List<Producto> lista = productoDAO.listarConCategoria();
            for (Producto p : lista) {
                modeloTabla.addRow(new Object[]{
                    p.getIdProducto(),
                    p.getNombre(),
                    p.getDescripcion(),
                    p.getPrecio(),
                    p.getStock(),
                    p.getFechaRegistro(),
                    p.getCategoriaNombre() // Usar categoriaNombre en lugar de getCategoria()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + e.getMessage());
        }
    }

    private void guardarProducto(ActionEvent e) {
        if (!validarCampos()) return;

        try {
            Producto p = new Producto();
            p.setNombre(txtNombre.getText().trim());
            p.setDescripcion(txtDescripcion.getText().trim());
            p.setPrecio(Double.parseDouble(txtPrecio.getText().trim()));
            p.setStock(Integer.parseInt(txtStock.getText().trim()));
            p.setFechaRegistro(new Date(dateChooser.getDate().getTime()));
            p.setEstado(true); // Por defecto activo
            
            String categoria = (String) cboCategoria.getSelectedItem();
            int idCategoria = categoriaDAO.obtenerIdPorNombre(categoria);
            p.setIdCategoria(idCategoria);

            if (productoDAO.guardar(p)) {
                JOptionPane.showMessageDialog(this, "Producto guardado exitosamente");
                limpiarFormulario();
                cargarProductos();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar producto");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar producto: " + ex.getMessage());
        }
    }

    private void actualizarProducto(ActionEvent e) {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto para actualizar");
            return;
        }

        if (!validarCampos()) return;

        try {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            
            Producto p = new Producto();
            p.setIdProducto(id);
            p.setNombre(txtNombre.getText().trim());
            p.setDescripcion(txtDescripcion.getText().trim());
            p.setPrecio(Double.parseDouble(txtPrecio.getText().trim()));
            p.setStock(Integer.parseInt(txtStock.getText().trim()));
            p.setFechaRegistro(new Date(dateChooser.getDate().getTime()));
            p.setEstado(true); // Mantener activo
            
            String categoria = (String) cboCategoria.getSelectedItem();
            int idCategoria = categoriaDAO.obtenerIdPorNombre(categoria);
            p.setIdCategoria(idCategoria);

            if (productoDAO.actualizar(p)) {
                JOptionPane.showMessageDialog(this, "Producto actualizado exitosamente");
                limpiarFormulario();
                cargarProductos();
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar producto");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar producto: " + ex.getMessage());
        }
    }

    private void eliminarProducto(ActionEvent e) {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto para eliminar");
            return;
        }

        int id = (int) modeloTabla.getValueAt(fila, 0);
        String nombre = (String) modeloTabla.getValueAt(fila, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de eliminar el producto '" + nombre + "'?", 
            "Confirmar eliminación", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (productoDAO.eliminar(id)) {
                    JOptionPane.showMessageDialog(this, "Producto eliminado exitosamente");
                    limpiarFormulario();
                    cargarProductos();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al eliminar producto");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar producto: " + ex.getMessage());
            }
        }
    }

    private void seleccionarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila != -1) {
            try {
                txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
                txtDescripcion.setText((String) modeloTabla.getValueAt(fila, 2));
                txtPrecio.setText(String.valueOf(modeloTabla.getValueAt(fila, 3)));
                txtStock.setText(String.valueOf(modeloTabla.getValueAt(fila, 4)));
                
                // Manejar la fecha de forma segura
                Object fechaObj = modeloTabla.getValueAt(fila, 5);
                if (fechaObj != null) {
                    if (fechaObj instanceof Date) {
                        dateChooser.setDate((Date) fechaObj);
                    } else {
                        dateChooser.setDate(Date.valueOf(fechaObj.toString()));
                    }
                }
                
                // Seleccionar la categoría
                String categoria = (String) modeloTabla.getValueAt(fila, 6);
                cboCategoria.setSelectedItem(categoria);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al cargar datos del producto: " + ex.getMessage());
            }
        }
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        dateChooser.setDate(new java.util.Date()); // Fecha actual por defecto
        if (cboCategoria.getItemCount() > 0) {
            cboCategoria.setSelectedIndex(0);
        }
        tablaProductos.clearSelection();
    }

    private boolean validarCampos() {
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String precioStr = txtPrecio.getText().trim();
        String stockStr = txtStock.getText().trim();
        java.util.Date fecha = dateChooser.getDate();
        int categoriaIndex = cboCategoria.getSelectedIndex();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el nombre del producto.");
            txtNombre.requestFocus();
            return false;
        }
        if (nombre.length() < 3 || nombre.length() > 100) {
            JOptionPane.showMessageDialog(this, "El nombre debe tener entre 3 y 100 caracteres.");
            txtNombre.requestFocus();
            return false;
        }

        if (descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la descripción del producto.");
            txtDescripcion.requestFocus();
            return false;
        }
        if (descripcion.length() < 5 || descripcion.length() > 255) {
            JOptionPane.showMessageDialog(this, "La descripción debe tener entre 5 y 255 caracteres.");
            txtDescripcion.requestFocus();
            return false;
        }

        if (precioStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el precio del producto.");
            txtPrecio.requestFocus();
            return false;
        }
        try {
            double precio = Double.parseDouble(precioStr);
            if (precio <= 0) {
                JOptionPane.showMessageDialog(this, "El precio debe ser mayor que 0.");
                txtPrecio.requestFocus();
                return false;
            }
            if (!precioStr.matches("\\d+(\\.\\d{1,2})?")) {
                JOptionPane.showMessageDialog(this, "El precio debe tener como máximo 2 decimales.");
                txtPrecio.requestFocus();
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número válido para el precio.");
            txtPrecio.requestFocus();
            return false;
        }

        if (stockStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el stock del producto.");
            txtStock.requestFocus();
            return false;
        }
        try {
            int stock = Integer.parseInt(stockStr);
            if (stock < 0) {
                JOptionPane.showMessageDialog(this, "El stock no puede ser negativo.");
                txtStock.requestFocus();
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número entero válido para el stock.");
            txtStock.requestFocus();
            return false;
        }

        if (fecha == null) {
            JOptionPane.showMessageDialog(this, "Seleccione la fecha de registro.");
            dateChooser.requestFocus();
            return false;
        }
        if (fecha.after(new java.util.Date())) {
            JOptionPane.showMessageDialog(this, "La fecha no puede ser futura.");
            dateChooser.requestFocus();
            return false;
        }

        if (categoriaIndex == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una categoría.");
            cboCategoria.requestFocus();
            return false;
        }

        return true;
    }
}