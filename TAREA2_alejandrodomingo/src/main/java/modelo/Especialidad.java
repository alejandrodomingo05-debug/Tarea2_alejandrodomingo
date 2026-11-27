package modelo;

public class Especialidad {

	// atributos
	private Long id;
	private String nombre; // único

	// constructores
	public Especialidad() {
	}

	public Especialidad(Long id, String nombre) {
		super();
		this.id = id;
		this.nombre = nombre;
	}

	// getters y setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	// métodos
	@Override
	public String toString() {
		return "Especialidad [id=" + id + ", nombre=" + nombre + "]";
	}

	public void mostrarEspecialidad() {
		System.out.println("Especialidad: ");
		System.out.println("id: " + id);
		System.out.println("nombre: " + nombre);
	}

}
