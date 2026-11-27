package modelo;

public abstract class Empleado {
	protected Long id;
	protected String nombre;
	protected String telefono;
	protected String email;
	protected String nifNie;
	protected String direccion;
	//constructores
	public Empleado() {
	}

	public Empleado(Long id, String nombre, String telefono, String email, String nifNie, String direccion) {
		super();
		this.id = id;
		this.nombre = nombre;
		this.telefono = telefono;
		this.email = email;
		this.nifNie = nifNie;
		this.direccion = direccion;
	}
	//getters and setters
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
	public String getTelefono() {
		return telefono;
	}
	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getNifNie() {
		return nifNie;
	}
	public void setNifNie(String nifNie) {
		this.nifNie = nifNie;
	}
	public String getDireccion() {
		return direccion;
	}
	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}
	//metodos
	@Override
	public String toString() {
		return "Empleado [id=" + id + ", nombre=" + nombre + ", telefono=" + telefono + ", email=" + email
				+ ", nifNie=" + nifNie + ", direccion=" + direccion + "]";
	}

	public void mostrarEmpleado() {
		System.out.println("Empleado: ");
		System.out.println("id: " + id);
		System.out.println("nombre: " + nombre);
		System.out.println("teléfono: " + telefono);
		System.out.println("email: " + email);
		System.out.println("NIF/NIE: " + nifNie);
		System.out.println("dirección: " + direccion);
	}
}
