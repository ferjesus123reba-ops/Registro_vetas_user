package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class VentaPrincipal extends JFrame {

    private JPanel panelLateral;
    private JPanel panelContenido;

    public VentaPrincipal() {
        setTitle("Sistema de Ventas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initComponentes();
        setVisible(true);
    }

    private void initComponentes() {
        // Panel lateral
        panelLateral = new JPanel();
        panelLateral.setPreferredSize(new Dimension(220, getHeight()));
        panelLateral.setBackground(new Color(33, 45, 62));
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));

        panelLateral.add(Box.createVerticalStrut(20));

        // Botones de menú
        panelLateral.add(crearBotonMenu("Productos"));
        panelLateral.add(crearBotonMenu("Categorías"));
        panelLateral.add(crearBotonMenu("Proveedores"));
        panelLateral.add(crearBotonMenu("Clientes"));
        panelLateral.add(crearBotonMenu("Ventas"));
        panelLateral.add(crearBotonMenu("Usuarios"));

        panelLateral.add(Box.createVerticalGlue());

        // Panel de contenido principal
        panelContenido = new JPanel();
        panelContenido.setLayout(new BorderLayout());
        panelContenido.setBackground(Color.WHITE);

        // Agregar al Frame
        add(panelLateral, BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);
    }

    private JButton crearBotonMenu(String texto) {
        JButton boton = new JButton(texto);
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setMaximumSize(new Dimension(180, 40));
        boton.setBackground(new Color(52, 73, 94));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        boton.setHorizontalAlignment(SwingConstants.LEFT);

        boton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                boton.setBackground(new Color(41, 128, 185));
            }

            public void mouseExited(MouseEvent evt) {
                boton.setBackground(new Color(52, 73, 94));
            }

            public void mouseClicked(MouseEvent evt) {
                cambiarPanelContenido(texto);
            }
        });

        return boton;
    }

    private void cambiarPanelContenido(String modulo) {
        panelContenido.removeAll();

        switch (modulo) {
            case "Productos":
                PanelProducto panelProducto = new PanelProducto();
                panelContenido.add(panelProducto, BorderLayout.CENTER);
                break;
                
            case "Categorías":
                PanelCategoria panelCategoria = new PanelCategoria();
                panelContenido.add(panelCategoria, BorderLayout.CENTER);
                break;
                
            case "Proveedores":
                // Pasamos la referencia de esta ventana al panel de selección
                PanelSeleccionProveedor panelProveedor = new PanelSeleccionProveedor(this);
                panelContenido.add(panelProveedor, BorderLayout.CENTER);
                break;
                
            case "Clientes":
                PanelSeleccionCliente panelCliente = new PanelSeleccionCliente(this);
                panelContenido.add(panelCliente,BorderLayout.CENTER);
                break;
            
            
            default:
                JLabel mensaje = new JLabel("Panel: " + modulo, SwingConstants.CENTER);
                mensaje.setFont(new Font("Segoe UI", Font.BOLD, 24));
                mensaje.setForeground(new Color(44, 62, 80));
                panelContenido.add(mensaje, BorderLayout.CENTER);
                break;
        }

        panelContenido.revalidate();
        panelContenido.repaint();
    }
    
    // Método público para cambiar panel desde otros componentes
    public void cambiarPanel(JPanel nuevoPanel) {
        panelContenido.removeAll();
        panelContenido.add(nuevoPanel, BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(VentaPrincipal::new);
    }
}