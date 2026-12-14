package modelo;

import java.util.ArrayList;
import java.util.List;

public class Gimnasio {
	public static final String[] DIAS = { "Lunes", "Martes", "Miércoles", "Jueves",
			"Viernes", "Sábado", "Domingo" };

	private final List<Socio> socios = new ArrayList<>();
	private final List<Actividad> actividades = new ArrayList<>();
	private final List<Reserva> reservas = new ArrayList<>();
	private final List<Runnable> oyentes = new ArrayList<>();

	public Gimnasio() {
		actividades.add(new Actividad("Yoga", 15));
		actividades.add(new Actividad("Spinning", 20));
		actividades.add(new Actividad("Pilates", 12));
		actividades.add(new Actividad("CrossFit", 10));
		actividades.add(new Actividad("Zumba", 25));
		actividades.add(new Actividad("Boxeo", 8));
	}

	public List<Socio> getSocios() { return socios; }
	public List<Actividad> getActividades() { return actividades; }
	public List<Reserva> getReservas() { return reservas; }

	// Oyentes

	// Registra un código que se ejecutará cada vez que cambien los datos
	public void addOyente(Runnable oyente) {
		oyentes.add(oyente);
	}

	public void avisarCambios() {
		for (Runnable oyente : oyentes) {
			oyente.run();
		}
	}

	// Socios

	public void altaSocio(Socio socio) {
		socios.add(socio);
		avisarCambios();
	}

	// Al eliminar un socio también se eliminan sus reservas
	public void eliminarSocio(Socio socio) {
		socios.remove(socio);
		reservas.removeIf(r -> r.getSocio() == socio);
		avisarCambios();
	}

	// Duplicado = otro socio con el mismo teléfono o el mismo nombre completo.
	// "ignorar" es el socio que se está modificando (null en un alta).
	public boolean existeDuplicado(Socio nuevo, Socio ignorar) {
		for (Socio s : socios) {
			if (s == ignorar) {
				continue;
			}
			if (s.getTelefono().equals(nuevo.getTelefono())
					|| s.getNombreCompleto().equalsIgnoreCase(nuevo.getNombreCompleto())) {
				return true;
			}
		}
		return false;
	}

	// Reservas

	public void altaReserva(Reserva reserva) {
		reservas.add(reserva);
		avisarCambios();
	}

	public void eliminarReserva(Reserva reserva) {
		reservas.remove(reserva);
		avisarCambios();
	}

	// Suma las plazas reservadas de una actividad (entre todos los días)
	public int plazasReservadas(Actividad actividad) {
		int total = 0;
		for (Reserva r : reservas) {
			if (r.getActividad() == actividad) {
				total += r.getPlazas();
			}
		}
		return total;
	}

	public int plazasLibres(Actividad actividad) {
		return actividad.getAforo() - plazasReservadas(actividad);
	}
}