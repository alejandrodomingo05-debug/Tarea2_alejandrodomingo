package modelo;

import java.time.LocalDateTime;

public class Revision extends Cita {

	// atributos
	private Long idR;
	private Enfermero enfermero; // N:1, el que hace la anotación

	// constructores
	public Revision() {
	}

	public Revision(Long id, LocalDateTime fechaHora, String anotaciones, Tratamiento tratamiento, Long idR,
			Enfermero enfermero) {
		super(id, fechaHora, anotaciones, tratamiento);
		this.idR = idR;
		this.enfermero = enfermero;
	}

	// getters y setters
	public Long getIdR() {
		return idR;
	}

	public void setIdR(Long idR) {
		this.idR = idR;
	}

	public Enfermero getEnfermero() {
		return enfermero;
	}

	public void setEnfermero(Enfermero enfermero) {
		this.enfermero = enfermero;
	}

	// métodos
	@Override
	public String toString() {
		return "Revision [idR=" + idR + ", " + super.toString() + "]";
	}

	@Override
	public void mostrarCita() {
		super.mostrarCita();
		System.out.println("tipo: revisión");
		System.out.println("idR: " + idR);
		if (enfermero != null) {
			System.out.println("enfermero/a: " + enfermero.getNombre());
		}
	}

}
