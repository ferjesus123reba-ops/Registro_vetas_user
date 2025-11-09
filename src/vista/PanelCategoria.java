package vista;

import dao.CategoriaDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Categoria;
import java.awt.*;
import java.util.List;

public class PanelCategoria extends JPanel {

    private JTextField txtNombre;
    private JTextArea txtDescripcion;
    private JCheckBox chkEstado;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private CategoriaDAO categoriaDAO;
    private int idCategoriaSeleccionada = -1;

    public PanelCategoria() {
        setLayout(new BorderLayout());
        setBackground(new Color(250, 250, 250));

        try {
            categoriaDAO = new CategoriaDAO();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al conectar con la base de datos: " + e.getMessage());
            return;
        }

        initFormulario();
        initTabla();
        cargarCategorias();
    }

    private void initFormulario() {
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Formulario de Categoría"));
        panelForm.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblNombre = new JLabel("Nombre:");
        txtNombre = new JTextField(20);

        JLabel lblDescripcion = new JLabel("Descripción:");
        txtDescripcion = new JTextArea(3, 20);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescripcion);

        chkEstado = new JCheckBox("Activo");
        chkEstado.setSelected(true);

        JButton btnGuardar = new JButton("Guardar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        // Estilos de botones
        btnGuardar.setBackground(new Color(46, 125, 50));
        btnGuardar.setForeground(Color.WHITE);
        btnActualizar.setBackground(new Color(25, 118, 210));
        btnActualizar.setForeground(Color.WHITE);
        btnEliminar.setBackground(new Color(211, 47, 47));
        btnEliminar.setForeground(Color.WHITE);

        // Eventos
        btnGuardar.addActionListener(e -> guardarCategoria());
        btnActualizar.addActionListener(e -> actualizarCategoria());
        btnEliminar.addActionListener(e -> eliminarCategoria());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        // Layout del formulario
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panelForm.add(lblNombre, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtNombre, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        panelForm.add(lblDescripcion, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        panelForm.add(scrollDesc, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.weighty = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelForm.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 1;
        panelForm.add(chkEstado, gbc);

        // Panel de botones
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelForm.add(panelBotones, gbc);

        add(panelForm, BorderLayout.WEST);
    }

    private void initTabla() {
        modeloTabla = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hace que la tabla no sea editable
            }
        };
        
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(25);

        // Ajustar ancho de columnas
        tabla.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        tabla.getColumnModel().getColumn(1).setPreferredWidth(150); // Nombre
        tabla.getColumnModel().getColumn(2).setPreferredWidth(250); // Descripción
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100); // Estado

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                cargarDatosSeleccionados();
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Lista de Categorías"));
        scrollTabla.setPreferredSize(new Dimension(600, 300));

        add(scrollTabla, BorderLayout.CENTER);
    }

    private void cargarCategorias() {
        modeloTabla.setRowCount(0);
        try {
            List<Categoria> lista = categoriaDAO.listar();
            for (Categoria c : lista) {
                modeloTabla.addRow(new Object[]{
                    c.getIdCategoria(),
                    c.getNombre(),
                    c.getDescripcion(),
                    c.isEstado() ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar categorías: " + e.getMessage());
        }
    }

    private void guardarCategoria() {
        if (!validarCampos()) return;

        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        boolean estado = chkEstado.isSelected();

        // Verificar si ya existe una categoría con ese nombre
        if (categoriaDAO.existeNombre(nombre)) {
            JOptionPane.showMessageDialog(this, "Ya existe una categoría con ese nombre.");
            txtNombre.requestFocus();
            return;
        }

        try {
            Categoria categoria = new Categoria(nombre, descripcion, estado);
            if (categoriaDAO.insertar(categoria)) {
                JOptionPane.showMessageDialog(this, "Categoría guardada correctamente.");
                limpiarFormulario();
                cargarCategorias();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar la categoría.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar categoría: " + e.getMessage());
        }
    }

    private void actualizarCategoria() {
        if (idCategoriaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una categoría de la tabla para actualizar.");
            return;
        }

        if (!validarCampos()) return;

        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        boolean estado = chkEstado.isSelected();

        // Verificar si ya existe otra categoría con ese nombre
        if (categoriaDAO.existeNombre(nombre, idCategoriaSeleccionada)) {
            JOptionPane.showMessageDialog(this, "Ya existe otra categoría con ese nombre.");
            txtNombre.requestFocus();
            return;
        }

        try {
            Categoria categoria = new Categoria(idCategoriaSeleccionada, nombre, descripcion, estado);
            if (categoriaDAO.actualizar(categoria)) {
                JOptionPane.showMessageDialog(this, "Categoría actualizada correctamente.");
                limpiarFormulario();
                cargarCategorias();
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar la categoría.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar categoría: " + e.getMessage());
        }
    }

    private void eliminarCategoria() {
        if (idCategoriaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una categoría de la tabla para eliminar.");
            return;
        }

        String nombreCategoria = txtNombre.getText();
        int confirm = JOptionPane.showConfirmDialog(this, 
            "¿Estás seguro de eliminar la categoría '" + nombreCategoria + "'?\n" +
            "Esta acción no se puede deshacer\n"
            + "Te recomendamos cambiar el estado de categoria.", 
            "Confirmar eliminación", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (categoriaDAO.eliminar(idCategoriaSeleccionada)) {
                    JOptionPane.showMessageDialog(this, "Categoría eliminada correctamente.");
                    limpiarFormulario();
                    cargarCategorias();
                } else {
                    JOptionPane.showMessageDialog(this, "No se pudo eliminar la categoría.");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al eliminar categoría: " + e.getMessage());
            }
        }
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtDescripcion.setText("");
        chkEstado.setSelected(true);
        tabla.clearSelection();
        idCategoriaSeleccionada = -1;
        
        // Devolver el foco al campo nombre
        txtNombre.requestFocus();
    }

    private void cargarDatosSeleccionados() {
        try {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                idCategoriaSeleccionada = (int) tabla.getValueAt(fila, 0);
                txtNombre.setText((String) tabla.getValueAt(fila, 1));
                txtDescripcion.setText((String) tabla.getValueAt(fila, 2));
                String estadoStr = (String) tabla.getValueAt(fila, 3);
                chkEstado.setSelected(estadoStr.equalsIgnoreCase("Activo"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e.getMessage());
        }
    }

    private boolean validarCampos() {
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.");
            txtNombre.requestFocus();
            return false;
        }

        if (nombre.length() < 3) {
            JOptionPane.showMessageDialog(this, "El nombre debe tener al menos 3 caracteres.");
            txtNombre.requestFocus();
            return false;
        }

        if (nombre.length() > 100) {
            JOptionPane.showMessageDialog(this, "El nombre no puede tener más de 100 caracteres.");
            txtNombre.requestFocus();
            return false;
        }

        if (descripcion.length() > 255) {
            JOptionPane.showMessageDialog(this, "La descripción no puede tener más de 255 caracteres.");
            txtDescripcion.requestFocus();
            return false;
        }

        // Validar que el nombre solo contenga letras, números y espacios
        if (!nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ0-9\\s]+")) {
            JOptionPane.showMessageDialog(this, "El nombre solo puede contener letras, números y espacios.");
            txtNombre.requestFocus();
            return false;
        }

        return true;
    }
}