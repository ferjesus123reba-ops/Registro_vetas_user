
package vista;

import modelo.Persona;
import modelo.Empresa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DlgPersona_cli extends JDialog {

    private JButton btnRegistrar, btnCancelar;

    public DlgPersona_cli(Frame owner, Persona persona) {
        super(owner, "Registrar como Cliente", true);
        initUI();
        mostrarDatosPersona(persona);
    }

    public DlgPersona_cli(Frame owner, Empresa empresa) {
        super(owner, "Registrar como Cliente", true);
        initUI();
        mostrarDatosEmpresa(empresa);
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setSize(400, 300);
        setLocationRelativeTo(getOwner());

        JPanel panelContenido = new JPanel(new GridLayout(6, 1));
        panelContenido.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panelContenido.setBackground(Color.WHITE);

        // Añadimos labels de ejemplo (los datos reales se setean después)
        for (int i = 0; i < 5; i++) {
            panelContenido.add(new JLabel("Dato " + (i + 1)));
        }

        add(panelContenido, BorderLayout.CENTER);

        // Botones
        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(Color.WHITE);

        btnRegistrar = new JButton("Registrar");
        btnCancelar = new JButton("Cancelar");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnCancelar);

        add(panelBotones, BorderLayout.SOUTH);

        // Evento cancelar
        btnCancelar.addActionListener(e -> dispose());
    }

    public void setAccionRegistrar(ActionListener listener) {
        btnRegistrar.addActionListener(listener);
    }

    private void mostrarDatosPersona(Persona persona) {
        JPanel panelDatos = new JPanel(new GridLayout(6, 1));
        panelDatos.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panelDatos.setBackground(Color.WHITE);

        panelDatos.add(new JLabel("Nombre: " + persona.getNombres()));
        panelDatos.add(new JLabel("Apellido: " + persona.getApellidos()));
        panelDatos.add(new JLabel("Documento: " + persona.getTipoDocumento() + " - " + persona.getNumeroDocumento()));
        panelDatos.add(new JLabel("Correo: " + persona.getCorreo()));
        panelDatos.add(new JLabel("Teléfono: " + persona.getTelefono()));

        getContentPane().remove(1);
        getContentPane().add(panelDatos, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void mostrarDatosEmpresa(Empresa empresa) {
        JPanel panelDatos = new JPanel(new GridLayout(6, 1));
        panelDatos.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panelDatos.setBackground(Color.WHITE);

        panelDatos.add(new JLabel("Razón Social: " + empresa.getRazonSocial()));
        panelDatos.add(new JLabel("RUC: " + empresa.getRuc()));
        panelDatos.add(new JLabel("Representante: " + empresa.getRepresentante()));
        panelDatos.add(new JLabel("Correo: " + empresa.getCorreo()));
        panelDatos.add(new JLabel("Teléfono: " + empresa.getTelefono()));

        getContentPane().remove(1);
        getContentPane().add(panelDatos, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
