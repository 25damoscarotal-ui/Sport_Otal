ppackage vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import modelo.Actividad;
import modelo.Gimnasio;
import modelo.Reserva;
import modelo.Socio;

public class PanelReservas extends JPanel {
	private final Gimnasio gimnasio;

	private final JComboBox<Socio> cmbSocio = new JComboBox<>();
	private final JComboBox<Actividad> cmbActividad = new JComboBox<>();
	private final JComboBox<String> cmbDia = new JComboBox<>(Gimnasio.DIAS);
	private final JSpinner spnPlazas = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));

	private final DefaultTableModel modeloCatalogo = crearModelo("Actividad", "Aforo", "Ocupadas", "Libres");
	private final JTable tablaCatalogo = new JTable(modeloCatalogo);

	private final DefaultTableModel modeloReservas = crearModelo("Socio", "Actividad", "Día", "Plazas");
	private final JTable tablaReservas = new JTable(modeloReservas);

	public PanelReservas(Gimnasio gimnasio) {
		this.gimnasio = gimnasio;
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Las actividades no cambian, se cargan una sola vez
		for (Actividad a : gimnasio.getActividades()) {
			cmbActividad.addItem(a);
		}

		// Arriba: catálogo
		JScrollPane scrollCatalogo = new JScrollPane(tablaCatalogo);
		scrollCatalogo.setBorder(BorderFactory.createTitledBorder("Catálogo de actividades"));
		scrollCatalogo.setPreferredSize(new Dimension(100, 160));
		add(scrollCatalogo, BorderLayout.NORTH);

		// Centro: formulario arriba y tabla de reservas debajo
		JPanel centro = new JPanel(new BorderLayout(10, 10));
		centro.add(crearFormulario(), BorderLayout.NORTH);
		JScrollPane scrollReservas = new JScrollPane(tablaReservas);
		scrollReservas.setBorder(BorderFactory.createTitledBorder("Reservas realizadas"));
		centro.add(scrollReservas, BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);

		tablaReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		// Cuando cambien los datos (socios o reservas), este panel se actualiza
		gimnasio.addOyente(this::refrescar);
		refrescar();
	}

	// Modelo de tabla no editable con las columnas indicadas
	private static DefaultTableModel crearModelo(String... columnas) {
		return new DefaultTableModel(columnas, 0) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
	}

	private JPanel crearFormulario() {
		JPanel campos = new JPanel(new GridLayout(4, 2, 5, 5));
		campos.add(new JLabel("Socio:"));
		campos.add(cmbSocio);
		campos.add(new JLabel("Actividad:"));
		campos.add(cmbActividad);
		campos.add(new JLabel("Día de la semana:"));
		campos.add(cmbDia);
		campos.add(new JLabel("Número de plazas:"));
		campos.add(spnPlazas);

		JButton btnReservar = new JButton("Reservar");
		JButton btnEliminar = new JButton("Eliminar reserva seleccionada");
		btnReservar.addActionListener(e -> reservar());
		btnEliminar.addActionListener(e -> eliminarReserva());
		JPanel botones = new JPanel();
		botones.add(btnReservar);
		botones.add(btnEliminar);

		JPanel panel = new JPanel(new BorderLayout(5, 5));
		panel.setBorder(BorderFactory.createTitledBorder("Nueva reserva"));
		panel.add(campos, BorderLayout.CENTER);
		panel.add(botones, BorderLayout.SOUTH);
		return panel;
	}

	private void reservar() {
		Socio socio = (Socio) cmbSocio.getSelectedItem();
		if (socio == null) {
			JOptionPane.showMessageDialog(this, "Primero tienes que dar de alta algún socio.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		Actividad actividad = (Actividad) cmbActividad.getSelectedItem();
		String dia = (String) cmbDia.getSelectedItem();
		int plazas = (int) spnPlazas.getValue();

		// Control de aforo
		int libres = gimnasio.plazasLibres(actividad);
		if (plazas > libres) {
			JOptionPane.showMessageDialog(this,
					"No hay plazas suficientes en " + actividad + ".\nPlazas disponibles: " + libres,
					"Aforo superado", JOptionPane.ERROR_MESSAGE);
			return;
		}
		gimnasio.altaReserva(new Reserva(socio, actividad, dia, plazas));
	}

	private void eliminarReserva() {
		int fila = tablaReservas.getSelectedRow();
		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona una reserva de la tabla.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		gimnasio.eliminarReserva(gimnasio.getReservas().get(fila));
	}

	// Vuelve a rellenar el desplegable de socios y las dos tablas
	private void refrescar() {
		// Desplegable de socios (mantiene el seleccionado si sigue existiendo)
		Socio seleccionado = (Socio) cmbSocio.getSelectedItem();
		cmbSocio.removeAllItems();
		for (Socio s : gimnasio.getSocios()) {
			cmbSocio.addItem(s);
		}
		if (seleccionado != null && gimnasio.getSocios().contains(seleccionado)) {
			cmbSocio.setSelectedItem(seleccionado);
		}

		// Catálogo
		modeloCatalogo.setRowCount(0);
		for (Actividad a : gimnasio.getActividades()) {
			modeloCatalogo.addRow(new Object[] { a.getNombre(), a.getAforo(),
					gimnasio.plazasReservadas(a), gimnasio.plazasLibres(a) });
		}

		// Reservas
		modeloReservas.setRowCount(0);
		for (Reserva r : gimnasio.getReservas()) {
			modeloReservas.addRow(new Object[] { r.getSocio(), r.getActividad(),
					r.getDia(), r.getPlazas() });
		}
	}
}