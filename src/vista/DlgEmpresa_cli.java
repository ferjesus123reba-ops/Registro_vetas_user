package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import modelo.Empresa;

public class DlgEmpresa_cli extends JDialog {

    private JButton btnRegistrar; // Hacemos botón accesible
    private JButton btnCancelar;

    public DlgEmpresa_cli(Frame parent, Empresa empresa) {
        super(parent, "Registrar como Cliente", true);
        setLayout(new BorderLayout());

        // Panel de contenido
        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("¿Desea registrar esta empresa como cliente?"));
        panel.add(new JLabel("Empresa: " + empresa.getRazonSocial()));
        panel.add(new JLabel("RUC: " + empresa.getRuc()));
        add(panel, BorderLayout.CENTER);

        // Botones
        JPanel botones = new JPanel();
        btnRegistrar = new JButton("Registrar");
        btnCancelar = new JButton("Cancelar");

        // Cancelar simplemente cierra el diálogo
        btnCancelar.addActionListener(e -> dispose());

        botones.add(btnRegistrar);
        botones.add(btnCancelar);
        add(botones, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

    // ✅ Método para asignar acción personalizada al botón Registrar
    public void setAccionRegistrar(ActionListener listener) {
        btnRegistrar.addActionListener(listener);
    }
}
