package vista;

import com.toedter.calendar.JDateChooser;
import dao.EmpresaDAO;
import dao.ProveedorDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import modelo.Empresa;
import modelo.Proveedor;

public class PanelEmpresa extends JPanel {

    private VentaPrincipal ventanaPrincipal;

    private JTextField txtRazonSocial, txtRuc, txtDireccion, txtTelefono,txtCorreo, txtRepresentante;
    private JDateChooser fechaRegistro;
    private JCheckBox chkEstado;
    private JCheckBox chkProveedor;
    private JTable tablaEmpresas;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    // Labels 
    private JLabel lblRazonSocial, lblRuc, lblDireccion, lblTelefono,
    lblCorreo, lblRepresentante, lblFechaRegistro, lblEstado;
    private int idEmpresaSeleccionada = -1; // Para actualizar y eliminar


    public PanelEmpresa(VentaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        incirComponetes();
        armarDiseño();
        listarEmpresasEnTabla();

    }

    private void incirComponetes() {
        setBackground(Color.WHITE);

        // Inicializar campos de texto
        txtRazonSocial = new JTextField(20);
        txtRuc = new JTextField(20);
        txtDireccion = new JTextField(20);
        txtTelefono = new JTextField(20);
        txtCorreo = new JTextField(20);
        txtRepresentante = new JTextField(20);
        
        fechaRegistro = new JDateChooser();
        fechaRegistro.setDateFormatString("yyyy-MM-dd");
        fechaRegistro.setDate(new Date());

        //Actulizar la fecha de forma automatica
        Timer timer = new Timer(86400000, e -> fechaRegistro.setDate(new Date()));
        timer.start();
        
        chkEstado = new JCheckBox ("Estado");
        chkEstado.setBackground(Color.WHITE);
        chkEstado.setSelected(true);
        chkProveedor = new JCheckBox("¿Desea crear un proveedor?");
        chkProveedor.setBackground(Color.WHITE);
        
        // Agregar evento al checkbox
        chkProveedor.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (chkProveedor.isSelected()) {
                    // Validar que se hayan llenado los campos básicos antes
                    if (validarCampos()) {
                    } else {
                        chkProveedor.setSelected(false);
                        JOptionPane.showMessageDialog(PanelEmpresa.this,
                            "Debe completar los campos básicos (Razón Social, RUC) antes de crear un proveedor",
                            "Campos incompletos",
                            JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        });

        // Inicializar labels
        lblRazonSocial = new JLabel("Razón Social:");
        lblRuc = new JLabel("RUC:");
        lblDireccion = new JLabel("Dirección:");
        lblTelefono = new JLabel("Teléfono:");
        lblCorreo = new JLabel("Correo:");
        lblRepresentante = new JLabel("Representante:");
        lblFechaRegistro = new JLabel("Fecha Registro:");
        lblEstado = new JLabel("Estado:");

        // Tabla
        tablaEmpresas = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Razón Social", "RUC", "Dirección", "Teléfono", "Correo", "Representante", "Fecha", "Estado"}
        ));
        
        tablaEmpresas.addMouseListener(new MouseAdapter() {
    public void mouseClicked(MouseEvent e) {
        int fila = tablaEmpresas.getSelectedRow();
        if (fila != -1) {
            idEmpresaSeleccionada = (int) tablaEmpresas.getValueAt(fila, 0);
            txtRazonSocial.setText((String) tablaEmpresas.getValueAt(fila, 1));
            txtRuc.setText((String) tablaEmpresas.getValueAt(fila, 2));
            txtDireccion.setText((String) tablaEmpresas.getValueAt(fila, 3));
            txtTelefono.setText((String) tablaEmpresas.getValueAt(fila, 4));
            txtCorreo.setText((String) tablaEmpresas.getValueAt(fila, 5));
            txtRepresentante.setText((String) tablaEmpresas.getValueAt(fila, 6));
            fechaRegistro.setDate((Date) tablaEmpresas.getValueAt(fila, 7));
            chkEstado.setSelected("Activo".equals(tablaEmpresas.getValueAt(fila, 8)));
        
                // ✅ Verificar si ya es proveedor
            verificarProveedorExistente(idEmpresaSeleccionada);
        }
    }
});

        // Configurar tabla
        tablaEmpresas.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        tablaEmpresas.getColumnModel().getColumn(1).setPreferredWidth(150); // Razón Social
        tablaEmpresas.getColumnModel().getColumn(2).setPreferredWidth(100); // RUC
        tablaEmpresas.getColumnModel().getColumn(3).setPreferredWidth(150); // Dirección
        tablaEmpresas.getColumnModel().getColumn(4).setPreferredWidth(100); // Teléfono
        tablaEmpresas.getColumnModel().getColumn(5).setPreferredWidth(150); // Correo
        tablaEmpresas.getColumnModel().getColumn(6).setPreferredWidth(150); // Representante
        tablaEmpresas.getColumnModel().getColumn(7).setPreferredWidth(100); // Fecha
        tablaEmpresas.getColumnModel().getColumn(8).setPreferredWidth(80);  // Estado

        // Botones
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        
        btnGuardar.addActionListener(e -> guardarEmpresa());
        btnActualizar.addActionListener(e -> actualizarEmpresa());
        btnEliminar.addActionListener(e -> eliminarEmpresa());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        
        
        // Estilizar botones
        estilizarBotones();
        
        // Configurar campos específicos
        configurarCampos();
    }
    
    private void configurarCampos() {
        // RUC solo números y guión
        txtRuc.setToolTipText("Ingrese el RUC (solo números)");
        
        // Teléfono solo números
        txtTelefono.setToolTipText("Ingrese el teléfono (solo números)");
        
        // Correo
        txtCorreo.setToolTipText("Ingrese un correo válido");
        
        // Razón social
        txtRazonSocial.setToolTipText("Ingrese la razón social de la empresa");
        
        // Representante
        txtRepresentante.setToolTipText("Ingrese el nombre del representante legal");
        
        // Fecha por defecto
        fechaRegistro.setDate(new java.util.Date());
        
        //Dirección 
        txtDireccion.setToolTipText("Ingrese la Dirección");
        
        
        
        
    }
    
    private void estilizarBotones() {
        JButton[] botones = {btnGuardar, btnActualizar, btnEliminar, btnLimpiar};
        Color[] colores = {
            new Color(40, 167, 69),  // Verde para Guardar
            new Color(255, 193, 7),  // Amarillo para Actualizar
            new Color(220, 53, 69),  // Rojo para Eliminar
            new Color(108, 117, 125) // Gris para Limpiar
        };
        
        for (int i = 0; i < botones.length; i++) {
            JButton boton = botones[i];
            boton.setBackground(colores[i]);
            boton.setForeground(Color.WHITE);
            boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
            boton.setFocusPainted(false);
            boton.setBorder(BorderFactory.createRaisedSoftBevelBorder());
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            boton.setPreferredSize(new Dimension(100, 35));
            
            // Efecto hover
            final Color colorOriginal = colores[i];
            boton.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    boton.setBackground(colorOriginal.brighter());
                }
                
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    boton.setBackground(colorOriginal);
                }
            });
        }
    }

    private void armarDiseño() {
        setLayout(new BorderLayout());

        // Título
        JLabel lblTitulo = new JLabel("Gestión de Empresas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(33, 37, 41));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(lblTitulo, BorderLayout.NORTH);

        // Panel principal con formulario y tabla
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(Color.WHITE);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Panel del formulario
        JPanel panelFormulario = new JPanel();
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 73, 94), 1), 
            "Datos de la Empresa",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(52, 73, 94)
        ));
        
        GroupLayout layout = new GroupLayout(panelFormulario);
        panelFormulario.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);

        // Configurar GroupLayout
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                        .addComponent(lblRazonSocial)
                        .addComponent(lblRuc)
                        .addComponent(lblDireccion)
                        .addComponent(lblTelefono)
                        .addComponent(lblCorreo)
                        .addComponent(lblRepresentante)
                        .addComponent(lblFechaRegistro)
                        .addComponent(lblEstado)
                    )
                    .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(txtRazonSocial)
                        .addComponent(txtRuc)
                        .addComponent(txtDireccion)
                        .addComponent(txtTelefono)
                        .addComponent(txtCorreo)
                        .addComponent(txtRepresentante)
                        .addComponent(fechaRegistro)
                        .addComponent(chkEstado)
                    )
                )
                .addComponent(chkProveedor)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(btnGuardar)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(btnActualizar)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(btnEliminar)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(btnLimpiar)
                )
        );

        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRazonSocial)
                    .addComponent(txtRazonSocial))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRuc)
                    .addComponent(txtRuc))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDireccion)
                    .addComponent(txtDireccion))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTelefono)
                    .addComponent(txtTelefono))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCorreo)
                    .addComponent(txtCorreo))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRepresentante)
                    .addComponent(txtRepresentante))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(lblFechaRegistro)
                    .addComponent(fechaRegistro))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEstado)
                    .addComponent(chkEstado))
                .addComponent(chkProveedor)
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnActualizar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar)
                )
        );

        // Panel de la tabla
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(Color.WHITE);
        panelTabla.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 73, 94), 1),
            "Lista de Empresas",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(52, 73, 94)
        ));
        
        JScrollPane scrollTabla = new JScrollPane(tablaEmpresas);
        scrollTabla.setPreferredSize(new Dimension(0, 250));
        panelTabla.add(scrollTabla, BorderLayout.CENTER);

        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.add(new JLabel("Buscar:"));
        JTextField txtBuscar = new JTextField(20);
        panelBusqueda.add(txtBuscar);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(new Color(23, 162, 184));
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFocusPainted(false);
        panelBusqueda.add(btnBuscar);
        
        panelTabla.add(panelBusqueda, BorderLayout.NORTH);

        // Agregar componentes al panel principal
        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);
        panelPrincipal.add(panelTabla, BorderLayout.CENTER);
        
        add(panelPrincipal, BorderLayout.CENTER);
    }
            
    private void limpiarCampos() {
        txtRazonSocial.setText("");
        txtRuc.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtRepresentante.setText("");
        fechaRegistro.setDate(new Date());    //Fecha por defecto hoy
        chkEstado.setSelected(true);       // Por defecto activo
        chkProveedor.setSelected(false);
        chkProveedor.setEnabled(true);  //Volver a habilitar si esque esta bloquado
        
    }

    private void guardarEmpresa() {
    if (!validarCampos()) {
        return; // Si falla validación, no sigue
    }
        
    Empresa empresa = new Empresa();
    empresa.setRazonSocial(txtRazonSocial.getText());
    empresa.setRuc(txtRuc.getText());
    empresa.setDireccion(txtDireccion.getText());
    empresa.setTelefono(txtTelefono.getText());
    empresa.setCorreo(txtCorreo.getText());
    empresa.setRepresentante(txtRepresentante.getText());
    empresa.setFechaRegistro(fechaRegistro.getDate());
    empresa.setEstado(chkEstado.isSelected());

    EmpresaDAO dao = new EmpresaDAO();
int idEmpresa = dao.guardarEmpresa(empresa);

if (idEmpresa != -1) {
    empresa.setIdEmpresa(idEmpresa); // Opcional, por si quieres usarlo luego
    JOptionPane.showMessageDialog(this, "Empresa registrada correctamente.");

    if (chkProveedor.isSelected()) {
        mostrarDialogoProveedor(empresa);
        verificarProveedorExistente(idEmpresa); // ✅ Ahora sí
    }

    limpiarCampos();
    listarEmpresasEnTabla();
} else {
    JOptionPane.showMessageDialog(this, "Error al registrar empresa.");
}

}

    private void actualizarEmpresa() {
    
            if (!validarCampos()) {
        return; // Si falla validación, no sigue
    }
        
        int fila = tablaEmpresas.getSelectedRow();
    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Selecciona una empresa para actualizar.");
        return;
    }

    int idEmpresa = Integer.parseInt(tablaEmpresas.getValueAt(fila, 0).toString());

    Empresa empresa = new Empresa();
    empresa.setIdEmpresa(idEmpresa);
    empresa.setRazonSocial(txtRazonSocial.getText());
    empresa.setRuc(txtRuc.getText());
    empresa.setDireccion(txtDireccion.getText());
    empresa.setTelefono(txtTelefono.getText());
    empresa.setCorreo(txtCorreo.getText());
    empresa.setRepresentante(txtRepresentante.getText());
    empresa.setFechaRegistro(fechaRegistro.getDate());
    empresa.setEstado(chkEstado.isSelected());

    EmpresaDAO dao = new EmpresaDAO();
    if (dao.actualizarEmpresa(empresa)) {
        JOptionPane.showMessageDialog(this, "Empresa actualizada correctamente.");

        if (chkProveedor.isSelected()) {
            ProveedorDAO proveedorDAO = new ProveedorDAO();
            if (!proveedorDAO.existeProveedorPorEmpresa(idEmpresa)) {
                mostrarDialogoProveedor(empresa);
            } else {
                JOptionPane.showMessageDialog(this, "Esta empresa ya está registrada como proveedor.");
            }
        }

        limpiarCampos();
        listarEmpresasEnTabla();
    } else {
        JOptionPane.showMessageDialog(this, "Error al actualizar empresa.");
    }
}

    
    private void eliminarEmpresa() {
    int fila = tablaEmpresas.getSelectedRow();
    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Selecciona una empresa para eliminar.");
        return;
    }

    int idEmpresa = Integer.parseInt(tablaEmpresas.getValueAt(fila, 0).toString());

    int confirm = JOptionPane.showConfirmDialog(this, "¿Estás seguro de eliminar esta empresa?", "Confirmar", JOptionPane.YES_NO_OPTION);
    if (confirm == JOptionPane.YES_OPTION) {
        EmpresaDAO dao = new EmpresaDAO();
        if (dao.eliminarEmpresa(idEmpresa)) {
            JOptionPane.showMessageDialog(this, "Empresa eliminada correctamente.");
            limpiarCampos();
            listarEmpresasEnTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al eliminar empresa.");
        }
    }
}

    private void listarEmpresasEnTabla() {
    EmpresaDAO dao = new EmpresaDAO();
        var lista = dao.listarEmpresas();
    DefaultTableModel modelo = (DefaultTableModel) tablaEmpresas.getModel();
    modelo.setRowCount(0); // limpiar tabla

    for (Empresa e : lista) {
        modelo.addRow(new Object[]{
            e.getIdEmpresa(),
            e.getRazonSocial(),
            e.getRuc(),
            e.getDireccion(),
            e.getTelefono(),
            e.getCorreo(),
            e.getRepresentante(),
            e.getFechaRegistro(),
            e.isEstado() ? "Activo" : "Inactivo"
        });
    }
}

    private void mostrarDialogoProveedor(Empresa empresa) {
    JDialog dialogo = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Registrar como proveedor", true);
    dialogo.setLayout(new BorderLayout());

    // Panel de información
    JPanel panelInfo = new JPanel(new GridLayout(0, 1, 10, 5));
    panelInfo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    panelInfo.add(new JLabel("¿Deseas registrar esta empresa como proveedor?"));
    panelInfo.add(new JLabel("Razón Social: " + empresa.getRazonSocial()));
    panelInfo.add(new JLabel("RUC: " + empresa.getRuc()));
    panelInfo.add(new JLabel("Representante: " + empresa.getRepresentante()));
    panelInfo.add(new JLabel("Estado: " + (empresa.isEstado() ? "Activo" : "Inactivo")));

    // Botones
    JButton btnRegistrar = new JButton("Registrar proveedor");
    JButton btnCancelar = new JButton("Cancelar");

    btnRegistrar.addActionListener(e -> {
        Proveedor proveedor = new Proveedor();
        proveedor.setTipoProveedor("empresa");
        proveedor.setIdEmpresa(empresa.getIdEmpresa());

        ProveedorDAO proveedorDAO = new ProveedorDAO();
        if (proveedorDAO.registrarProveedor(proveedor)) {
            JOptionPane.showMessageDialog(this, "Empresa registrada como proveedor.");
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar como proveedor.");
        }
        dialogo.dispose();
    });

    btnCancelar.addActionListener(e -> dialogo.dispose());

    JPanel panelBotones = new JPanel();
    panelBotones.add(btnRegistrar);
    panelBotones.add(btnCancelar);

    dialogo.add(panelInfo, BorderLayout.CENTER);
    dialogo.add(panelBotones, BorderLayout.SOUTH);

    dialogo.pack();
    dialogo.setLocationRelativeTo(this);
    dialogo.setVisible(true);
}

private void verificarProveedorExistente(int idEmpresa) {
    ProveedorDAO proveedorDAO = new ProveedorDAO();
    if (proveedorDAO.existeProveedorPorEmpresa(idEmpresa)) {
        chkProveedor.setSelected(false);
        chkProveedor.setEnabled(false);
        JOptionPane.showMessageDialog(this, "Esta empresa ya está registrada como proveedor.");
    } else {
        chkProveedor.setEnabled(true);
    }
}

private boolean validarCampos() {
    // Validar razón social
    if (txtRazonSocial.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "La razón social es obligatoria", "Validación", JOptionPane.WARNING_MESSAGE);
        txtRazonSocial.requestFocus();
        return false;
    }

    // Validar RUC
    String ruc = txtRuc.getText().trim();
    if (ruc.isEmpty()) {
        JOptionPane.showMessageDialog(this, "El RUC es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
        txtRuc.requestFocus();
        return false;
    }
    if (!ruc.matches("\\d{11}")) {
        JOptionPane.showMessageDialog(this, "El RUC debe tener exactamente 11 dígitos numéricos", "Validación", JOptionPane.WARNING_MESSAGE);
        txtRuc.requestFocus();
        return false;
    }

    // Validar teléfono
    String telefono = txtTelefono.getText().trim();
    if (telefono.isEmpty()) {
        JOptionPane.showMessageDialog(this, "El teléfono es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
        txtTelefono.requestFocus();
        return false;
    }
    if (!telefono.matches("\\d{9}")) {
        JOptionPane.showMessageDialog(this, "El teléfono debe tener exactamente 9 dígitos numéricos", "Validación", JOptionPane.WARNING_MESSAGE);
        txtTelefono.requestFocus();
        return false;
    }

    // Validar correo
    String correo = txtCorreo.getText().trim();
    if (correo.isEmpty()) {
        JOptionPane.showMessageDialog(this, "El correo es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
        txtCorreo.requestFocus();
        return false;
    }
    if (!correo.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
        JOptionPane.showMessageDialog(this, "El correo no tiene un formato válido", "Validación", JOptionPane.WARNING_MESSAGE);
        txtCorreo.requestFocus();
        return false;
    }

    // Validar responsable
    if (txtRepresentante.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "El responsable es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
        txtRepresentante.requestFocus();
        return false;
    }

    // Validar fecha de registro
    if (fechaRegistro.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Debe seleccionar una fecha de registro", "Validación", JOptionPane.WARNING_MESSAGE);
        fechaRegistro.requestFocus();
        return false;
    }

    return true; // Todo validado correctamente
}


}