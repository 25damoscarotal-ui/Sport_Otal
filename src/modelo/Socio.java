package modelo;

public class Socio {
	private String nombre;
	private String apellidos;
	private String telefono;
	private int edad;
	private String cuota;

	public Socio(String nombre, String apellidos, String telefono, int edad, String cuota) {
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.telefono = telefono;
		this.edad = edad;
		this.cuota = cuota;
	}

	public String getNombre() { return nombre; }
	public String getApellidos() { return apellidos; }
	public String getTelefono() { return telefono; }
	public int getEdad() { return edad; }
	public String getCuota() { return cuota; }

	public String getNombreCompleto() {
		return nombre + " " + apellidos;
	}

	public void actualizar(Socio otro) {
		nombre = otro.nombre;
		apellidos = otro.apellidos;
		telefono = otro.telefono;
		edad = otro.edad;
		cuota = otro.cuota;
	}

	@Override
	public String toString() {
		return getNombreCompleto();
	}
}
