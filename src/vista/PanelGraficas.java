package vista;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import modelo.Actividad;
import modelo.Gimnasio;

public class PanelGraficas extends JPanel {
	private final Gimnasio gimnasio;

	public PanelGraficas(Gimnasio gimnasio) {
		this.gimnasio = gimnasio;
		setBackground(Color.WHITE);
		// Cada vez que cambian los datos, se vuelve a dibujar el gráfico
		gimnasio.addOyente(this::repaint);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		// Título
		g2.setColor(new Color(40, 40, 40));
		g2.setFont(new Font("SansSerif", Font.BOLD, 18));
		g2.drawString("Ranking de reservas por actividad (plazas)", 20, 35);

		// Actividades ordenadas de más a menos reservas
		List<Actividad> ranking = new ArrayList<>(gimnasio.getActividades());
		ranking.sort((a, b) -> gimnasio.plazasReservadas(b) - gimnasio.plazasReservadas(a));

		// El total más alto ocupa todo el ancho disponible
		int maximo = 1;
		for (Actividad a : ranking) {
			maximo = Math.max(maximo, gimnasio.plazasReservadas(a));
		}

		int margenIzq = 120;
		int margenDer = 70;
		int arriba = 65;
		int altoBarra = 32;
		int separacion = 16;
		int anchoMaximo = getWidth() - margenIzq - margenDer;

		g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
		FontMetrics fm = g2.getFontMetrics();

		for (int i = 0; i < ranking.size(); i++) {
			Actividad a = ranking.get(i);
			int total = gimnasio.plazasReservadas(a);
			int y = arriba + i * (altoBarra + separacion);
			int ancho = total * anchoMaximo / maximo;
			int yTexto = y + (altoBarra + fm.getAscent()) / 2 - 2; // texto centrado en la barra

			// Nombre de la actividad a la izquierda
			g2.setColor(new Color(40, 40, 40));
			g2.drawString(a.getNombre(), 20, yTexto);

			// Barra
			g2.setColor(new Color(52, 120, 200));
			g2.fillRect(margenIzq, y, ancho, altoBarra);

			// Total a la derecha de la barra
			g2.setColor(new Color(40, 40, 40));
			g2.drawString(String.valueOf(total), margenIzq + ancho + 8, yTexto);
		}

		// Línea vertical del eje
		g2.setColor(Color.GRAY);
		g2.drawLine(margenIzq, arriba - 8, margenIzq, arriba + ranking.size() * (altoBarra + separacion));

		g2.dispose();
	}
}
