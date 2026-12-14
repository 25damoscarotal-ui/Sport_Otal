package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import modelo.Actividad;
import modelo.Gimnasio;

public class PanelOcupacion extends JPanel {
	private final Gimnasio gimnasio;
	private final JComboBox<Actividad> cmbActividad = new JComboBox<>();
	private final BarraVertical barra = new BarraVertical();
	private final JLabel lblInfo = new JLabel(" ", SwingConstants.CENTER);

	public PanelOcupacion(Gimnasio gimnasio) {
		this.gimnasio = gimnasio;
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		for (Actividad a : gimnasio.getActividades()) {
			cmbActividad.addItem(a);
		}

		JPanel arriba = new JPanel();
		arriba.add(new JLabel("Actividad:"));
		arriba.add(cmbActividad);

		add(arriba, BorderLayout.NORTH);
		add(barra, BorderLayout.CENTER);
		add(lblInfo, BorderLayout.SOUTH);

		cmbActividad.addActionListener(e -> actualizar()); // al elegir otra actividad
		gimnasio.addOyente(this::actualizar); // al cambiar las reservas
		actualizar();
	}

	// Calcula el porcentaje de la actividad elegida y se lo pasa a la barra
	private void actualizar() {
		Actividad a = (Actividad) cmbActividad.getSelectedItem();
		if (a == null) {
			return;
		}
		int ocupadas = gimnasio.plazasReservadas(a);
		double porcentaje = ocupadas * 100.0 / a.getAforo();
		barra.setObjetivo(porcentaje);
		lblInfo.setText(ocupadas + " de " + a.getAforo() + " plazas ocupadas");
	}

	// Barra que va creciendo (o bajando) poco a poco gracias a un Timer
	private static class BarraVertical extends JPanel {
		private double actual = 0; // porcentaje que se está dibujando ahora
		private double objetivo = 0; // porcentaje al que queremos llegar
		private final Timer timer;

		BarraVertical() {
			setBackground(Color.WHITE);
			// Cada 15 ms se mueve la barra un 2 % hacia el objetivo
			timer = new Timer(15, e -> animar());
		}

		void setObjetivo(double porcentaje) {
			objetivo = Math.min(porcentaje, 100);
			if (!timer.isRunning()) {
				timer.start();
			}
		}

		private void animar() {
			if (Math.abs(objetivo - actual) <= 2) {
				actual = objetivo;
				timer.stop();
			} else if (actual < objetivo) {
				actual += 2;
			} else {
				actual -= 2;
			}
			repaint();
		}

		// Verde: ocupación baja, naranja: media, rojo: alta o completa
		private Color colorSegunOcupacion() {
			if (actual < 50) {
				return new Color(46, 160, 67);
			} else if (actual < 80) {
				return new Color(240, 150, 30);
			}
			return new Color(210, 50, 50);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

			int ancho = 100;
			int alto = getHeight() - 70;
			int x = (getWidth() - ancho) / 2;
			int y = 20;

			// Relleno: crece desde abajo según el porcentaje
			int altoRelleno = (int) (alto * actual / 100);
			g2.setColor(colorSegunOcupacion());
			g2.fillRect(x, y + alto - altoRelleno, ancho, altoRelleno);

			// Marco de la barra
			g2.setColor(Color.DARK_GRAY);
			g2.drawRect(x, y, ancho, alto);

			// Porcentaje debajo
			g2.setFont(new Font("SansSerif", Font.BOLD, 20));
			FontMetrics fm = g2.getFontMetrics();
			String texto = Math.round(actual) + " %";
			g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2, y + alto + 30);

			g2.dispose();
		}
	}
}