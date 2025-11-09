package vista;

import dao.ProveedorDAO;
import modelo.Persona;
import modelo.Proveedor;

import javax.swing.*;
import java.awt.*;

public class DlgPersona extends JDialog {

    public DlgPersona(Frame parent, Persona persona) {
        super(parent, "Registrar como Proveedor", true);
        setLayout(new BorderLayout());

        // Panel de contenido (3 líneas informativas)
        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("¿Desea registrar esta persona como proveedor?"));
        panel.add(new JLabel("Nombre: " + persona.getNombres() + " " + persona.getApellidos()));
        panel.add(new JLabel("Documento: " + persona.getTipoDocumento() + " - " + persona.getNumeroDocumento()));
        add(panel, BorderLayout.CENTER);

        // Botones
        JPanel botones = new JPanel();
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnCancelar = new JButton("Cancelar");

        btnRegistrar.addActionListener(e -> {
            Proveedor proveedor = new Proveedor();
            proveedor.setTipoProveedor("Persona");
            proveedor.setIdPersona(persona.getIdPersona());
            proveedor.setIdEmpresa(null); // No aplica

            ProveedorDAO dao = new ProveedorDAO();
            if (dao.registrarProveedor(proveedor)) {
                JOptionPane.showMessageDialog(this, "Proveedor registrado.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar proveedor.");
            }
        });

        btnCancelar.addActionListener(e -> dispose());

        botones.add(btnRegistrar);
        botones.add(btnCancelar);
        add(botones, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }
}
