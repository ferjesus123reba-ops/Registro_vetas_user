package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PanelSeleccionProveedor extends JPanel {
    private final VentaPrincipal ventanaPrincipal;
    
    public PanelSeleccionProveedor(VentaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Título
        JLabel titulo = new JLabel("Selecciona el tipo de proveedor", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(new Color(33, 37, 41));
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(titulo, BorderLayout.NORTH);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 20, 10));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));
        panelBotones.setBackground(Color.WHITE);
        
        // Botón Persona
        JButton btnPersona = crearBotonEstilizado("Registrar como Persona", new Color(41, 128, 185));
        btnPersona.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    PanelPersona panelPersona = new PanelPersona(ventanaPrincipal);
                    ventanaPrincipal.cambiarPanel(panelPersona);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                        PanelSeleccionProveedor.this,
                        "Error al abrir el panel de personas: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    ex.printStackTrace();
                }
            }
        });
        
        // Botón Empresa
        JButton btnEmpresa = crearBotonEstilizado("Registrar como Empresa", new Color(39, 174, 96));
        btnEmpresa.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    PanelEmpresa panelEmpresa = new PanelEmpresa(ventanaPrincipal);
                    ventanaPrincipal.cambiarPanel(panelEmpresa);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                        PanelSeleccionProveedor.this,
                        "Error al abrir el panel de empresas: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    ex.printStackTrace();
                }
            }
        });
        
        panelBotones.add(btnPersona);
        panelBotones.add(btnEmpresa);
        add(panelBotones, BorderLayout.CENTER);
    }
    
    private JButton crearBotonEstilizado(String texto, Color colorFondo) {
        JButton boton = new JButton(texto);
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(200, 60));
        
        // Efectos hover
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            Color colorOriginal = boton.getBackground();
            
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                boton.setBackground(colorOriginal.brighter());
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                boton.setBackground(colorOriginal);
            }
        });
        
        return boton;
    }
}
