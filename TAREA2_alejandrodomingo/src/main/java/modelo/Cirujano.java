package modelo;

import java.util.LinkedHashSet;
import java.util.Set;

public class Cirujano extends Empleado {

	// atributos
	private Set<Especialidad> especialidades = new LinkedHashSet<>(); // N:M, una o varias

	// constructores
	public Cirujano() {
	}

	public Cirujano(Long id, String nombre, String telefono, String email, String nifNie, String direccion) {
		super(id, nombre, telefono, email, nifNie, direccion);
	}

	// getters y setters
	public Set<Especialidad> getEspecialidades() {
		return especialidades;
	}

	public void setEspecialidades(Set<Especialidad> especialidades) {
		this.especialidades = especialidades;
	}

	// métodos
	public void addEspecialidad(Especialidad especialidad) {
		especialidades.add(especialidad);
	}

	@Override
	public String toString() {
		return "Cirujano [" + super.toString() + "]";
	}

	@Override
	public void mostrarEmpleado() {
		super.mostrarEmpleado();
		System.out.println("tipo: cirugía");
		for (Especialidad e : especialidades) {
			e.mostrarEspecialidad();
		}
	}

}
