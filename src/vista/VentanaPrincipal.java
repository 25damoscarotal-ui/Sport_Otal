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
        
        Gimnasio gimnasio = new Gimnasio();
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Socios", new PanelSocios(gimnasio));
        pestanas.addTab("Reservas", new PanelReservas(gimnasio));
        pestanas.addTab("Gráficas", new PanelGraficas(gimnasio));
        pestanas.addTab("Ocupación", new PanelOcupacion(gimnasio));

        add(pestanas);
    }
}
