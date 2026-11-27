package modelo;

public class Secretario extends Empleado{
	private int aniosExperiencia;
	//constructores
	public Secretario() {
	}

	public Secretario(Long id, String nombre, String telefono, String email, String nifNie, String direccion,
			int aniosExperiencia) {
		super(id, nombre, telefono, email, nifNie, direccion);
		this.aniosExperiencia = aniosExperiencia;
	}
	//getters y setters
	public int getAniosExperiencia() {
		return aniosExperiencia;
	}
	public void setAniosExperiencia(int aniosExperiencia) {
		this.aniosExperiencia = aniosExperiencia;
	}
	//metodos
	@Override
	public String toString() {
		return "Secretario [aniosExperiencia=" + aniosExperiencia + ", " + super.toString() + "]";
	}

	@Override
	public void mostrarEmpleado() {
		super.mostrarEmpleado();
		System.out.println("tipo: secretariado");
		System.out.println("años de experiencia: " + aniosExperiencia);
	}
}
