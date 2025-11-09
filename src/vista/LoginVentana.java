package vista;

import dao.UsuarioDAO;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import util.Componentes;

public class LoginVentana extends Componentes implements ActionListener {

    public LoginVentana() {
        venta = new JFrame("LOGIN");
        venta.setSize(600, 400);
        venta.setLocationRelativeTo(null);
        venta.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        pane = new JPanel(new BorderLayout());
        pane.setBackground(new Color(245, 245, 245)); // color más suave

        JPanel panelCampos = new JPanel(new GridBagLayout());
        panelCampos.setBackground(new Color(245, 245, 245)); // igual al fondo principal
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        s1 = new JLabel("Usuario:");
        s1.setFont(labelFont);
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        panelCampos.add(s1, gbc);

        tex1 = new JTextField(15);
        tex1.setFont(fieldFont);
        gbc.gridx = 1; gbc.gridy = 0;
        panelCampos.add(tex1, gbc);

        s2 = new JLabel("Contraseña:");
        s2.setFont(labelFont);
        gbc.gridx = 0; gbc.gridy = 1;
        panelCampos.add(s2, gbc);

        cnt = new JPasswordField(15);
        cnt.setFont(fieldFont);
        gbc.gridx = 1; gbc.gridy = 1;
        panelCampos.add(cnt, gbc);

        //Cargar imagen con para le lcono de ojo
        
        ImageIcon ico = new ImageIcon (getClass().getResource("/imagenes/ojo.png"));
        
        mstr = new JButton (ico);
        mstr.setPreferredSize(new Dimension(45, 28));
        mstr.setFocusPainted(false);
        mstr.setBorderPainted(false);
        mstr.setContentAreaFilled(false);
        
        gbc.gridx = 2; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        panelCampos.add(mstr, gbc);

        // Botón Ingresar
        ingre = new JButton("Ingresar");
        ingre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ingre.setBackground(new Color(0, 153, 76));
        ingre.setForeground(Color.WHITE);
        ingre.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelCampos.add(ingre, gbc);

        // Botón Borrar
        borra = new JButton("Borrar");
        borra.setFont(new Font("Segoe UI", Font.BOLD, 13));
        borra.setBackground(new Color(204, 0, 0));
        borra.setForeground(Color.WHITE);
        borra.setFocusPainted(false);
        gbc.gridy = 3;
        panelCampos.add(borra, gbc);

        // Panel para "Olvidé mi contraseña"
        JPanel panelOlvido = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelOlvido.setBackground(new Color(245, 245, 245));
        oldo = new JButton("¿Olvidaste tu contraseña?");
        oldo.setBorderPainted(false);
        oldo.setFocusPainted(false);
        oldo.setContentAreaFilled(false);
        oldo.setForeground(Color.BLUE);
        oldo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panelOlvido.add(oldo);

        // Eventos
        ingre.addActionListener(this);

        borra.addActionListener(e -> {
            tex1.setText("");
            cnt.setText("");
        });

        mstr.addActionListener(e -> {
        String pass = String.valueOf(cnt.getPassword()).trim();

        if (pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                null,
                "No hay contraseña que mostrar.",
                "Aviso",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                null,
                "Tu contraseña es: " + pass,
                "Mostrar Contraseña",
                JOptionPane.INFORMATION_MESSAGE
                );
            }
        });


        oldo.addActionListener(e -> new RecuperarContrasenaVentana());

        tex1.addActionListener(e -> cnt.requestFocus());
        cnt.addActionListener(e -> ingre.doClick());

        pane.add(panelCampos, BorderLayout.CENTER);
        pane.add(panelOlvido, BorderLayout.SOUTH);
        venta.add(pane);
        venta.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String usuario = tex1.getText();
        String contraseña = String.valueOf(cnt.getPassword());

        if (UsuarioDAO.validarLogin(usuario, contraseña)) {
            JOptionPane.showMessageDialog(venta, "Bienvenido, " + usuario + "!");
            venta.dispose();
            new VentaPrincipal();
        } else {
            JOptionPane.showMessageDialog(venta, "Usuario o contraseña incorrectos", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new LoginVentana();
    }
}
