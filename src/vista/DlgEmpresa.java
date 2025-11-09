
package vista;

import dao.ProveedorDAO;
import javax.swing.*;
import java.awt.*;
import modelo.Empresa;
   

public class DlgEmpresa extends JDialog {

    public DlgEmpresa(Frame parent, Empresa empresa) {
        super(parent, "Registrar como Proveedor", true);
        setLayout(new BorderLayout());

        // Panel de contenido
        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("¿Desea registrar esta empresa como proveedor?"));
        panel.add(new JLabel("Empresa: " + empresa.getRazonSocial()));
        panel.add(new JLabel("RUC: " + empresa.getRuc()));
        add(panel, BorderLayout.CENTER);

        // Botones
        JPanel botones = new JPanel();
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnCancelar = new JButton("Cancelar");

        btnRegistrar.addActionListener(e -> {
            ProveedorDAO dao = new ProveedorDAO();
            if (dao.registrarProveedorEmpresa(empresa.getIdEmpresa())) {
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

