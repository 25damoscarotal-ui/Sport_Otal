package modelo;

public class Reserva {
	private final Socio socio;
	private final Actividad actividad;
	private final String dia;
	private final int plazas;

	public Reserva(Socio socio, Actividad actividad, String dia, int plazas) {
		this.socio = socio;
		this.actividad = actividad;
		this.dia = dia;
		this.plazas = plazas;
	}

	public Socio getSocio() { return socio; }
	public Actividad getActividad() { return actividad; }
	public String getDia() { return dia; }
	public int getPlazas() { return plazas; }
}