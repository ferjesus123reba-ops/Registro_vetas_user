package vista;

import dao.UsuarioDAO;
import javax.swing.*;
import java.awt.*;
import util.CorreoService;

public class RecuperarContrasenaVentana {

    public RecuperarContrasenaVentana() {
        JFrame recu = new JFrame("Recuperar Contraseña");
        recu.setSize(420, 230);
        recu.setResizable(false);
        recu.setLocationRelativeTo(null);
        recu.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel etiquetaCorreo = new JLabel("Ingrese su correo electrónico:");
        etiquetaCorreo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(etiquetaCorreo, gbc);

        JTextField campoCorreo = new JTextField(20);
        campoCorreo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 1;
        panel.add(campoCorreo, gbc);

        JButton botonEnviar = new JButton("Enviar confirmación");
        botonEnviar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botonEnviar.setBackground(new Color(0, 153, 204));
        botonEnviar.setForeground(Color.WHITE);
        botonEnviar.setFocusPainted(false);
        gbc.gridy = 2;
        panel.add(botonEnviar, gbc);

        botonEnviar.addActionListener(e -> {
            String correo = campoCorreo.getText().trim();
            if (correo.isEmpty()) {
                JOptionPane.showMessageDialog(recu, "Por favor ingrese un correo.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (UsuarioDAO.correoExiste(correo)) {
                String codigo = UsuarioDAO.generarCodigo();
                CorreoService.enviarCodigo(correo, codigo);
                recu.dispose();
                mostrarVentanaCambio(correo, codigo);
            } else {
                JOptionPane.showMessageDialog(recu, "Correo no registrado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        recu.add(panel);
        recu.setVisible(true);
    }

    private void mostrarVentanaCambio(String correo, String codigoCorrecto) {
        JFrame cambio = new JFrame("Cambiar Contraseña");
        cambio.setSize(420, 300);
        cambio.setResizable(false);
        cambio.setLocationRelativeTo(null);
        cambio.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel labelCodigo = new JLabel("Código de verificación:");
        labelCodigo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(labelCodigo, gbc);

        JTextField campoCodigo = new JTextField(20);
        campoCodigo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 1;
        panel.add(campoCodigo, gbc);

        JLabel labelPass = new JLabel("Nueva contraseña:");
        labelPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 2;
        panel.add(labelPass, gbc);

        JPasswordField campoPass1 = new JPasswordField(20);
        campoPass1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 3;
        panel.add(campoPass1, gbc);

        JButton cambiar = new JButton("Cambiar contraseña");
        cambiar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cambiar.setBackground(new Color(0, 153, 76));
        cambiar.setForeground(Color.WHITE);
        cambiar.setFocusPainted(false);
        gbc.gridy = 4;
        panel.add(cambiar, gbc);

        cambiar.addActionListener(ev -> {
            String codIngresado = campoCodigo.getText().trim();
            String nuevaPass = new String(campoPass1.getPassword()).trim();

            if (codIngresado.isEmpty() || nuevaPass.isEmpty()) {
                JOptionPane.showMessageDialog(cambio, "Complete todos los campos.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (codIngresado.equals(codigoCorrecto)) {
                UsuarioDAO.actualizarContrasena(correo, nuevaPass);
                JOptionPane.showMessageDialog(cambio, "Contraseña actualizada correctamente.");
                cambio.dispose();
            } else {
                JOptionPane.showMessageDialog(cambio, "Código incorrecto.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cambio.add(panel);
        cambio.setVisible(true);
    }
}
