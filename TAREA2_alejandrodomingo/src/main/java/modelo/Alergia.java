package modelo;

import java.io.Serializable;

public class Alergia implements Serializable {

	private static final long serialVersionUID = 1L;

	// atributos
	private Long id;
	private String nombre;
	private Medicamento medicamento; // 1:1

	// constructores
	public Alergia() {
	}

	public Alergia(Long id, String nombre, Medicamento medicamento) {
		super();
		this.id = id;
		this.nombre = nombre;
		this.medicamento = medicamento;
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

	public Medicamento getMedicamento() {
		return medicamento;
	}

	public void setMedicamento(Medicamento medicamento) {
		this.medicamento = medicamento;
	}

	// métodos
	@Override
	public String toString() {
		return "Alergia [id=" + id + ", nombre=" + nombre + "]";
	}

	public void mostrarAlergia() {
		System.out.println("Alergia: ");
		System.out.println("id: " + id);
		System.out.println("nombre: " + nombre);
		medicamento.mostrarMedicamento();
	}

}
