package vista;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import modelo.Gimnasio;

public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        // Configuración de la ventana
        setTitle("SportOtal");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        Gimnasio gym = new Gimnasio();
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Socios", new PanelSocios(gym));
        pestanas.addTab("Reservas", new PanelReservas(gym));
        pestanas.addTab("Gráficas", new PanelGraficas(gym));
        pestanas.addTab("Ocupación", new PanelOcupacion(gym));

        add(pestanas);
    }
}
