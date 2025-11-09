
package vista;

/**
 *
 * Fernando
 */

import com.toedter.calendar.JDateChooser;
import dao.ClienteDAO;
import dao.PersonaDAO;
import dao.ProveedorDAO;
import modelo.Persona;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PanelPersona_cli extends JPanel {

    private final VentaPrincipal ventanaPrincipal;

    private JTextField txtNombres, txtApellidos, txtTipoDoc, txtNumeroDoc, txtDireccion,
            txtTelefono, txtCorreo;
    private JDateChooser fechaRegistro;
    private JCheckBox chkEstado;
    private JCheckBox chkProveedor;
    private JTable tablaPersonas;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private JLabel lblNombres, lblApellidos, lblTipoDoc, lblNumeroDoc, lblDireccion,
            lblTelefono, lblCorreo, lblFechaRegistro, lblEstado;
    private int idPersonaSeleccionada = -1;
    PersonaDAO dao = new PersonaDAO();

    public PanelPersona_cli(VentaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        inicializarComponentes();
        armarDiseño();
        listarPersonasEnTabla(); 
    }

    private void inicializarComponentes() {
        setBackground(Color.WHITE);

        txtNombres = new JTextField(20);
        txtApellidos = new JTextField(20);
        txtTipoDoc = new JTextField(20);
        txtNumeroDoc = new JTextField(20);
        txtDireccion = new JTextField(20);
        txtTelefono = new JTextField(20);
        txtCorreo = new JTextField(20);

        fechaRegistro = new JDateChooser();
        fechaRegistro.setDateFormatString("yyyy-MM-dd");
        fechaRegistro.setDate(new Date());

        // Actualizar fecha automáticamente cada día
        Timer timer = new Timer(86400000, e -> fechaRegistro.setDate(new Date()));
        timer.start();

        chkEstado = new JCheckBox("Activo");
        chkEstado.setBackground(Color.WHITE);
        chkEstado.setSelected(true);
 
        chkProveedor = new JCheckBox("¿Desea crear un Cliente?");
        chkProveedor.setBackground(Color.WHITE);
        chkProveedor.setSelected(true);

        lblNombres = new JLabel("Nombres:");
        lblApellidos = new JLabel("Apellidos:");
        lblTipoDoc = new JLabel("Tipo Documento:");
        lblNumeroDoc = new JLabel("Número Documento:");
        lblDireccion = new JLabel("Dirección:");
        lblTelefono = new JLabel("Teléfono:");
        lblCorreo = new JLabel("Correo:");
        lblFechaRegistro = new JLabel("Fecha Registro:");
        lblEstado = new JLabel("Estado:");

        tablaPersonas = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID","Nombres", "Apellidos", "Tipo Doc", "Nro Doc", "Dirección", "Teléfono", "Correo", "Fecha", "Estado"}
        ));
        
        tablaPersonas.getSelectionModel().addListSelectionListener(e -> {
    if (!e.getValueIsAdjusting()) {
        cargarDatosPersonaSeleccionada();
    }
});
        tablaPersonas.addMouseListener(new MouseAdapter() {
        @Override
public void mouseClicked(MouseEvent e) {
    int fila = tablaPersonas.getSelectedRow();
    if (fila != -1) {
        // Cargar ID (solo como variable, no lo muestres en campos visibles)
        int id = Integer.parseInt(tablaPersonas.getValueAt(fila, 0).toString());

        // Cargar datos en campos
        txtNombres.setText(tablaPersonas.getValueAt(fila, 1).toString());
        txtApellidos.setText(tablaPersonas.getValueAt(fila, 2).toString());
        txtTipoDoc.setText(tablaPersonas.getValueAt(fila, 3).toString());
        txtNumeroDoc.setText(tablaPersonas.getValueAt(fila, 4).toString());
        txtDireccion.setText(tablaPersonas.getValueAt(fila, 5).toString());
        txtTelefono.setText(tablaPersonas.getValueAt(fila, 6).toString());
        txtCorreo.setText(tablaPersonas.getValueAt(fila, 7).toString());

        // Cargar fecha
        try {
            java.util.Date fecha = new SimpleDateFormat("yyyy-MM-dd")
                .parse(tablaPersonas.getValueAt(fila, 8).toString());
            fechaRegistro.setDate(fecha);
        } catch (Exception ex) {
            fechaRegistro.setDate(null);
        }

        // Cargar estado
        String estado = tablaPersonas.getValueAt(fila, 9).toString();
        chkEstado.setSelected(estado.equalsIgnoreCase("Activo"));

        // Validar si es proveedor y bloquear checkbox si lo es
        if (dao.personaEsProveedor(id)) {
            chkProveedor.setSelected(true);
            chkProveedor.setEnabled(false); // Bloquear si ya es proveedor
        } else {
            chkProveedor.setSelected(false);
            chkProveedor.setEnabled(true);  // Desbloquear si no lo es
        }
        // Guarda ID por si se va a actualizar o eliminar
        idPersonaSeleccionada = id;
    }
}
});
        
        tablaPersonas.getSelectionModel().addListSelectionListener(e -> {
    if (!e.getValueIsAdjusting()) {
        int fila = tablaPersonas.getSelectedRow();
        if (fila != -1) {
            int idPersona = Integer.parseInt(tablaPersonas.getValueAt(fila, 0).toString());
            verificarProveedorExistente(idPersona);
        }
    }
});

        
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        btnGuardar.addActionListener(e -> guardarPersona());
        btnActualizar.addActionListener(e -> actualizarPersona());
        btnEliminar.addActionListener(e -> eliminarPersona());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        Botones();
        
        configurarCampos();
    }

    private void configurarCampos(){
    
    txtNombres.setToolTipText("Ingrese Nombre");
    
    txtApellidos.setToolTipText("Ingrese Apellidos");
    
    txtTipoDoc.setToolTipText("Ingrese el Tipo de Documento");
            
    txtNumeroDoc.setToolTipText("Ingrese el numero de Documento");

    txtDireccion.setToolTipText("Ingrese la Dirección");
            
    txtTelefono.setToolTipText("Ingrese Numero");
            
    txtCorreo.setToolTipText("Ingrese un correo");
    
    fechaRegistro.setDate(new java.util.Date());

    }
    
    private void Botones() {
        JButton[] botones = {btnGuardar, btnActualizar, btnEliminar, btnLimpiar};
        Color[] colores = {
                new Color(40, 167, 69),
                new Color(255, 193, 7),
                new Color(220, 53, 69),
                new Color(108, 117, 125)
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
        }
    }

    private void armarDiseño() {
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("Gestión de Personas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(33, 37, 41));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(Color.WHITE);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel panelFormulario = new JPanel();
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos de la Persona"));

        GroupLayout layout = new GroupLayout(panelFormulario);
        panelFormulario.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);

        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                                        .addComponent(lblNombres)
                                        .addComponent(lblApellidos)
                                        .addComponent(lblTipoDoc)
                                        .addComponent(lblNumeroDoc)
                                        .addComponent(lblDireccion)
                                        .addComponent(lblTelefono)
                                        .addComponent(lblCorreo)
                                        .addComponent(lblFechaRegistro)
                                        .addComponent(lblEstado))
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addComponent(txtNombres)
                                        .addComponent(txtApellidos)
                                        .addComponent(txtTipoDoc)
                                        .addComponent(txtNumeroDoc)
                                        .addComponent(txtDireccion)
                                        .addComponent(txtTelefono)
                                        .addComponent(txtCorreo)
                                        .addComponent(fechaRegistro)
                                        .addComponent(chkEstado)))
                        .addComponent(chkProveedor)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(btnGuardar)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnActualizar)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnEliminar)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnLimpiar))
        );

        layout.setVerticalGroup(
                layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(lblNombres)
                                .addComponent(txtNombres))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(lblApellidos)
                                .addComponent(txtApellidos))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(lblTipoDoc)
                                .addComponent(txtTipoDoc))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(lblNumeroDoc)
                                .addComponent(txtNumeroDoc))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(lblDireccion)
                                .addComponent(txtDireccion))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(lblTelefono)
                                .addComponent(txtTelefono))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(lblCorreo)
                                .addComponent(txtCorreo))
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
                                .addComponent(btnLimpiar))
        );

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(Color.WHITE);
        panelTabla.setBorder(BorderFactory.createTitledBorder("Lista de Personas"));

        JScrollPane scrollTabla = new JScrollPane(tablaPersonas);
        scrollTabla.setPreferredSize(new Dimension(0, 200));
        panelTabla.add(scrollTabla, BorderLayout.CENTER);

        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);
        panelPrincipal.add(panelTabla, BorderLayout.CENTER);

        add(panelPrincipal, BorderLayout.CENTER);
    }
        
    private void limpiarCampos() {
    txtNombres.setText("");
    txtApellidos.setText("");
    txtTipoDoc.setText("");
    txtNumeroDoc.setText("");
    txtDireccion.setText("");
    txtTelefono.setText("");
    txtCorreo.setText("");
    fechaRegistro.setDate(new Date()); // Fecha por defecto hoy
    chkEstado.setSelected(true);       // Por defecto activo
    chkProveedor.setSelected(false);
    chkProveedor.setEnabled(true);     // Volver a habilitar en caso estuviera bloqueado
}

private void guardarPersona() {
    // Primero validar
    if (!validarCampos()) {
        return; // Si falla, no continúa
    }

    // Crear objeto Persona solo si todo es válido
    Persona persona = new Persona();
    persona.setNombres(txtNombres.getText().trim());
    persona.setApellidos(txtApellidos.getText().trim());
    persona.setTipoDocumento(txtTipoDoc.getText().trim());
    persona.setNumeroDocumento(txtNumeroDoc.getText().trim());
    persona.setDireccion(txtDireccion.getText().trim());
    persona.setTelefono(txtTelefono.getText().trim());
    persona.setCorreo(txtCorreo.getText().trim());
    persona.setFechaRegistro(fechaRegistro.getDate());
    persona.setEstado(chkEstado.isSelected());

    // Guardar usando DAO
    PersonaDAO dao = new PersonaDAO();

    // Verificar duplicado de documento
    if (dao.existeNumeroDocumento(persona.getNumeroDocumento())) {
        JOptionPane.showMessageDialog(this, "Este número de documento ya está registrado.");
        return;
    }

    // Registrar en BD
    if (dao.registrarPersona(persona)) {
        JOptionPane.showMessageDialog(this, "Persona registrada correctamente.");

        // Registrar como proveedor si corresponde
        if (chkProveedor.isSelected()) {
            int idPersona = dao.obtenerUltimoIdPersona();
            ProveedorDAO proveedorDAO = new ProveedorDAO();

            if (!proveedorDAO.existeProveedorPorIdPersona(idPersona)) {
                persona.setIdPersona(idPersona);
                mostrarDialogoClientePersona(persona);
            } else {
                JOptionPane.showMessageDialog(this, "Esta persona ya está registrada como proveedor.");
            }
        }

        limpiarCampos();
        listarPersonasEnTabla();
    } else {
        JOptionPane.showMessageDialog(this, "Error al registrar persona.");
    }
}
    
    
    
  private boolean validarCampos() {
    // Validar nombres
    String nombres = txtNombres.getText().trim();
    if (nombres.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Los Nombres son obligatorios", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtNombres.requestFocus();
        return false;
    }
    if (!nombres.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")) {
        JOptionPane.showMessageDialog(this, "Los Nombres solo deben contener letras", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtNombres.requestFocus();
        return false;
    }

    // Validar apellidos
    String apellidos = txtApellidos.getText().trim();
    if (apellidos.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Los Apellidos son obligatorios", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtApellidos.requestFocus();
        return false;
    }
    if (!apellidos.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")) {
        JOptionPane.showMessageDialog(this, "Los Apellidos solo deben contener letras", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtApellidos.requestFocus();
        return false;
    }

    // Validar tipo de documento
    String tipoDoc = txtTipoDoc.getText().trim();
    if (tipoDoc.isEmpty()) {
        JOptionPane.showMessageDialog(this, "El Tipo de Documento es obligatorio", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtTipoDoc.requestFocus();
        return false;
    }

    // Validar número de documento (ejemplo: 8 para DNI o 11 para RUC)
    String numeroDoc = txtNumeroDoc.getText().trim();
    if (numeroDoc.isEmpty()) {
        JOptionPane.showMessageDialog(this, "El Número de Documento es obligatorio", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtNumeroDoc.requestFocus();
        return false;
    }
    if (!numeroDoc.matches("\\d+")) {
        JOptionPane.showMessageDialog(this, "El Número de Documento solo debe contener dígitos", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtNumeroDoc.requestFocus();
        return false;
    }
    if (!(numeroDoc.length() == 8 || numeroDoc.length() == 11)) { // puedes ajustar
        JOptionPane.showMessageDialog(this, "El Número de Documento debe tener 8 (DNI) o 11 (RUC) dígitos", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtNumeroDoc.requestFocus();
        return false;
    }

    // Validar dirección
    String direccion = txtDireccion.getText().trim();
    if (direccion.isEmpty()) {
        JOptionPane.showMessageDialog(this, "La Dirección es obligatoria", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtDireccion.requestFocus();
        return false;
    }

    // Validar teléfono
    String telefono = txtTelefono.getText().trim();
    if (telefono.isEmpty()) {
        JOptionPane.showMessageDialog(this, "El Teléfono es obligatorio", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtTelefono.requestFocus();
        return false;
    }
    if (!telefono.matches("\\d{9}")) {
        JOptionPane.showMessageDialog(this, "El Teléfono debe tener exactamente 9 dígitos numéricos", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtTelefono.requestFocus();
        return false;
    }

    // Validar correo
    String correo = txtCorreo.getText().trim();
    if (correo.isEmpty()) {
        JOptionPane.showMessageDialog(this, "El Correo es obligatorio", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtCorreo.requestFocus();
        return false;
    }
    if (!correo.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
        JOptionPane.showMessageDialog(this, "El Correo no tiene un formato válido", "Validación de Persona", JOptionPane.WARNING_MESSAGE);
        txtCorreo.requestFocus();
        return false;
    }

    return true; // Todo validado correctamente
}
    
    private void cargarDatosPersonaSeleccionada() {
    int fila = tablaPersonas.getSelectedRow();
    if (fila >= 0) {
        int id = (int) tablaPersonas.getValueAt(fila, 0); // Asegúrate que la primera columna es el ID

        PersonaDAO dao = new PersonaDAO();
        Persona persona = dao.obtenerPersonaPorId(id);

        if (persona != null) {
            // Datos personales
            txtNombres.setText(persona.getNombres());
            txtApellidos.setText(persona.getApellidos());
            txtTipoDoc.setText(persona.getTipoDocumento());
            txtNumeroDoc.setText(persona.getNumeroDocumento());
            txtDireccion.setText(persona.getDireccion());
            txtTelefono.setText(persona.getTelefono());
            txtCorreo.setText(persona.getCorreo());
            fechaRegistro.setDate(persona.getFechaRegistro());

            // Estado
            chkEstado.setSelected(persona.isEstado());

            // Proveedor
            boolean esProveedor = dao.personaEsProveedor(id);
            chkProveedor.setSelected(esProveedor);
            chkProveedor.setEnabled(!esProveedor); // Bloqueado si ya es proveedor
        }
    }
}

    private void listarPersonasEnTabla() {
    PersonaDAO dao = new PersonaDAO();
    List<Persona> lista = dao.listarPersonas();
    DefaultTableModel modelo = (DefaultTableModel) tablaPersonas.getModel();
    modelo.setRowCount(0); // Limpiar tabla antes de llenarla

    for (Persona p : lista) {
        modelo.addRow(new Object[]{
            p.getIdPersona(), // Agregar el ID en la primera columna
            p.getNombres(),
            p.getApellidos(),
            p.getTipoDocumento(),
            p.getNumeroDocumento(),
            p.getDireccion(),
            p.getTelefono(),
            p.getCorreo(),
            p.getFechaRegistro(),
            p.isEstado() ? "Activo" : "Inactivo"
        });
    }
}

    private void eliminarPersona() {
    int fila = tablaPersonas.getSelectedRow();
    if (fila >= 0) {
        int id = Integer.parseInt(tablaPersonas.getValueAt(fila, 0).toString()); // ✅ Corrección aquí

        PersonaDAO dao = new PersonaDAO();

        if (dao.personaTieneRelacion(id)) {
            JOptionPane.showMessageDialog(this,
                    "Esta persona está afiliada a otro rol (cliente, proveedor o personal).\n" +
                    "No se puede eliminar. Se recomienda cambiar su estado a inactivo.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);
        } else {
            int confirmar = JOptionPane.showConfirmDialog(this,
                    "¿Deseas eliminar esta persona permanentemente?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION);

            if (confirmar == JOptionPane.YES_OPTION) {
                if (dao.eliminarPersona(id)) {
                    JOptionPane.showMessageDialog(this, "Persona eliminada correctamente.");
                    listarPersonasEnTabla(); // Recarga la tabla
                } else {
                    JOptionPane.showMessageDialog(this, "Error al eliminar persona.");
                }
            }
        }
    } else {
        JOptionPane.showMessageDialog(this, "Selecciona una persona para eliminar.");
    }
}

    private void actualizarPersona() {
    int fila = tablaPersonas.getSelectedRow();
    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Selecciona una persona para actualizar.");
        return;
    }

    int id = Integer.parseInt(tablaPersonas.getValueAt(fila, 0).toString());

    if (fechaRegistro.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Debe seleccionar una fecha de registro.");
        return;
    }

    Persona persona = new Persona();
    persona.setIdPersona(id);
    persona.setNombres(txtNombres.getText());
    persona.setApellidos(txtApellidos.getText());
    persona.setTipoDocumento(txtTipoDoc.getText());
    persona.setNumeroDocumento(txtNumeroDoc.getText());
    persona.setDireccion(txtDireccion.getText());
    persona.setTelefono(txtTelefono.getText());
    persona.setCorreo(txtCorreo.getText());
    persona.setFechaRegistro(fechaRegistro.getDate());
    persona.setEstado(chkEstado.isSelected());

    PersonaDAO dao = new PersonaDAO();

    // Validar número de documento duplicado
    if (dao.existeNumeroDocumentoEnOtraPersona(persona.getNumeroDocumento(), persona.getIdPersona())) {
        JOptionPane.showMessageDialog(this, "Este número de documento ya está registrado por otra persona.");
        return;
    }
    if (dao.actualizarPersona(persona)) {
    JOptionPane.showMessageDialog(this, "Persona actualizada correctamente.");

    if (chkProveedor.isSelected()) {
        int idPersona = persona.getIdPersona(); // YA lo tienes

        ProveedorDAO proveedorDAO = new ProveedorDAO();

        if (!proveedorDAO.existeProveedorPorIdPersona(idPersona)) {
            mostrarDialogoClientePersona(persona);
        } else {
            JOptionPane.showMessageDialog(this, "Esta persona ya está registrada como proveedor.");
        }
    }

    limpiarCampos();
    listarPersonasEnTabla();

} else {
    JOptionPane.showMessageDialog(this, "Error al actualizar persona.");
}

}
    
private void mostrarDialogoClientePersona(Persona persona) {
    Frame framePadre = (Frame) SwingUtilities.getWindowAncestor(this);
    DlgPersona_cli dialogo = new DlgPersona_cli(framePadre, persona);
    dialogo.setAccionRegistrar(e -> {
        ClienteDAO clienteDAO = new ClienteDAO();
        boolean registrado = clienteDAO.registrarClientePersona(persona.getIdPersona());
        if (registrado) {
            JOptionPane.showMessageDialog(this, "Cliente registrado exitosamente.");
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar cliente.");
        }
        dialogo.dispose();
    });
    dialogo.setVisible(true);
}

private void verificarProveedorExistente(int idPersona) {
    ProveedorDAO proveedorDAO = new ProveedorDAO();
    boolean yaEsProveedor = proveedorDAO.existeProveedorPorIdPersona(idPersona);

    if (yaEsProveedor) {
        chkProveedor.setSelected(true);
        chkProveedor.setEnabled(false); // ← desactiva si ya es proveedor
    } else {
        chkProveedor.setSelected(false);
        chkProveedor.setEnabled(true);  // ← activa si aún no es proveedor
    }
}



}
