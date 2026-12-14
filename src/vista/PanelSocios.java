package vista;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import modelo.Gimnasio;
import modelo.Socio;

public class PanelSocios extends JPanel {
	private final Gimnasio gimnasio;

	private final JTextField txtNombre = new JTextField();
	private final JTextField txtApellidos = new JTextField();
	private final JTextField txtTelefono = new JTextField();
	private final JTextField txtEdad = new JTextField();
	private final JComboBox<String> cmbCuota =
			new JComboBox<>(new String[] { "Básica", "Completa", "Estudiante" });

	private final DefaultTableModel modeloTabla = new DefaultTableModel(
			new String[] { "Nombre", "Apellidos", "Teléfono", "Edad", "Cuota" }, 0) {
		@Override
		public boolean isCellEditable(int fila, int columna) {
			return false; // solo se edita desde el formulario
		}
	};
	private final JTable tabla = new JTable(modeloTabla);

	public PanelSocios(Gimnasio gimnasio) {
		this.gimnasio = gimnasio;
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		add(crearFormulario(), BorderLayout.NORTH);
		add(new JScrollPane(tabla), BorderLayout.CENTER);
		add(crearBotones(), BorderLayout.SOUTH);

		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		
		tabla.getSelectionModel().addListSelectionListener(e -> cargarSeleccionado());
	}

	private JPanel crearFormulario() {
		JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
		panel.add(new JLabel("Nombre:"));
		panel.add(txtNombre);
		panel.add(new JLabel("Apellidos:"));
		panel.add(txtApellidos);
		panel.add(new JLabel("Teléfono:"));
		panel.add(txtTelefono);
		panel.add(new JLabel("Edad:"));
		panel.add(txtEdad);
		panel.add(new JLabel("Tipo de cuota:"));
		panel.add(cmbCuota);
		return panel;
	}

	private JPanel crearBotones() {
		JButton btnAlta = new JButton("Dar de alta");
		JButton btnModificar = new JButton("Modificar");
		JButton btnEliminar = new JButton("Eliminar");
		JButton btnLimpiar = new JButton("Limpiar");

		btnAlta.addActionListener(e -> alta());
		btnModificar.addActionListener(e -> modificar());
		btnEliminar.addActionListener(e -> eliminar());
		btnLimpiar.addActionListener(e -> limpiar());

		JPanel panel = new JPanel();
		panel.add(btnAlta);
		panel.add(btnModificar);
		panel.add(btnEliminar);
		panel.add(btnLimpiar);
		return panel;
	}

	// Devuelve un socio con los datos del formulario, si hay errores devuelve null
	private Socio leerFormulario() {
		String nombre = txtNombre.getText().trim();
		String apellidos = txtApellidos.getText().trim();
		String telefono = txtTelefono.getText().trim();
		String textoEdad = txtEdad.getText().trim();

		if (nombre.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() || textoEdad.isEmpty()) {
			avisar("Todos los campos son obligatorios.");
			return null;
		}
		if (!telefono.matches("\\d{9}")) { // tiene que tener 9 digitos
			avisar("El teléfono debe tener 9 dígitos.");
			return null;
		}
		if (!textoEdad.matches("\\d{1,3}") || Integer.parseInt(textoEdad) == 0) {
			avisar("La edad debe ser un número mayor que 0.");
			return null;
		}
		return new Socio(nombre, apellidos, telefono, Integer.parseInt(textoEdad),
				(String) cmbCuota.getSelectedItem());
	}

	private void alta() {
		Socio nuevo = leerFormulario();
		if (nuevo == null) {
			return;
		}
		if (gimnasio.existeDuplicado(nuevo, null)) {
			avisar("Ya existe un socio con ese teléfono o nombre.");
			return;
		}
		gimnasio.altaSocio(nuevo);
		refrescarTabla();
		limpiar();
	}

	private void modificar() {
		Socio actual = socioSeleccionado();
		if (actual == null) {
			avisar("Selecciona un socio de la tabla.");
			return;
		}
		Socio cambios = leerFormulario();
		if (cambios == null) {
			return;
		}
		if (gimnasio.existeDuplicado(cambios, actual)) {
			avisar("Ya existe otro socio con ese teléfono o nombre.");
			return;
		}
		actual.actualizar(cambios);
		gimnasio.avisarCambios(); // para que la pestaña de reservas vea el cambio
		refrescarTabla();
		limpiar();
	}

	private void eliminar() {
		Socio actual = socioSeleccionado();
		if (actual == null) {
			avisar("Selecciona un socio de la tabla.");
			return;
		}
		int respuesta = JOptionPane.showConfirmDialog(this,
				"¿Eliminar a " + actual + "? También se borrarán sus reservas.",
				"Confirmar", JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			gimnasio.eliminarSocio(actual);
			refrescarTabla();
			limpiar();
		}
	}

	// La fila de la tabla coincide con la posición en la lista
	private Socio socioSeleccionado() {
		int fila = tabla.getSelectedRow();
		return fila == -1 ? null : gimnasio.getSocios().get(fila);
	}

	private void cargarSeleccionado() {
		Socio s = socioSeleccionado();
		if (s == null) {
			return;
		}
		txtNombre.setText(s.getNombre());
		txtApellidos.setText(s.getApellidos());
		txtTelefono.setText(s.getTelefono());
		txtEdad.setText(String.valueOf(s.getEdad()));
		cmbCuota.setSelectedItem(s.getCuota());
	}

	private void refrescarTabla() {
		modeloTabla.setRowCount(0); // vacía la tabla y la rellena de nuevo
		for (Socio s : gimnasio.getSocios()) {
			modeloTabla.addRow(new Object[] { s.getNombre(), s.getApellidos(),
					s.getTelefono(), s.getEdad(), s.getCuota() });
		}
	}

	private void limpiar() {
		tabla.clearSelection();
		txtNombre.setText("");
		txtApellidos.setText("");
		txtTelefono.setText("");
		txtEdad.setText("");
		cmbCuota.setSelectedIndex(0);
	}

	private void avisar(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
	}
}