package modelo;

public class Enfermero extends Empleado {

	// atributos
	private Categoria categoria; // A, B o C

	// constructores
	public Enfermero() {
	}

	public Enfermero(Long id, String nombre, String telefono, String email, String nifNie, String direccion,
			Categoria categoria) {
		super(id, nombre, telefono, email, nifNie, direccion);
		this.categoria = categoria;
	}

	// getters y setters
	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	// métodos
	@Override
	public String toString() {
		return "Enfermero [categoria=" + categoria + ", " + super.toString() + "]";
	}

	@Override
	public void mostrarEmpleado() {
		super.mostrarEmpleado();
		System.out.println("tipo: enfermería");
		System.out.println("categoría: " + categoria);
	}

}
