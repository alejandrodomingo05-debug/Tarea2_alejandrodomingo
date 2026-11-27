package modelo;

import java.io.Serializable;

public class Medicamento implements Serializable {

	private static final long serialVersionUID = 1L;

	// atributos
	private Long id;
	private String nombre;
	private String principioActivo;
	private int dosisMaxDiariaMg;

	// constructores
	public Medicamento() {
	}

	public Medicamento(Long id, String nombre, String principioActivo, int dosisMaxDiariaMg) {
		super();
		this.id = id;
		this.nombre = nombre;
		this.principioActivo = principioActivo;
		this.dosisMaxDiariaMg = dosisMaxDiariaMg;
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

	public String getPrincipioActivo() {
		return principioActivo;
	}

	public void setPrincipioActivo(String principioActivo) {
		this.principioActivo = principioActivo;
	}

	public int getDosisMaxDiariaMg() {
		return dosisMaxDiariaMg;
	}

	public void setDosisMaxDiariaMg(int dosisMaxDiariaMg) {
		this.dosisMaxDiariaMg = dosisMaxDiariaMg;
	}

	// métodos
	@Override
	public String toString() {
		return "Medicamento [id=" + id + ", nombre=" + nombre + ", principioActivo=" + principioActivo
				+ ", dosisMaxDiariaMg=" + dosisMaxDiariaMg + "]";
	}

	public void mostrarMedicamento() {
		System.out.println("Medicamento: ");
		System.out.println("id: " + id);
		System.out.println("nombre: " + nombre);
		System.out.println("principio activo: " + principioActivo);
		System.out.println("dosis máxima diaria: " + dosisMaxDiariaMg + " mg");
	}

}
