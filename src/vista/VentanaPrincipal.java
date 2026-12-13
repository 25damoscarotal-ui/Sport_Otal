package vista;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        // Configuración de la ventana
        setTitle("SportOtal");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Panel de pestañas
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Socios", new JPanel());
        pestanas.addTab("Reservas", new JPanel());
        pestanas.addTab("Gráficas", new JPanel());
        pestanas.addTab("Ocupación", new JPanel());

        add(pestanas);
    }
}
