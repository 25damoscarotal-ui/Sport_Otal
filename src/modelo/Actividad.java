package modelo;

public class Actividad {
	private final String nombre;
	private final int aforo;

	public Actividad(String nombre, int aforo) {
		this.nombre = nombre;
		this.aforo = aforo;
	}

	public String getNombre() { return nombre; }
	public int getAforo() { return aforo; }

	@Override
	public String toString() {
		return nombre;
	}
}