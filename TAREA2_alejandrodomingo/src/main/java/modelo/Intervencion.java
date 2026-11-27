package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Intervencion extends Cita {

	// atributos
	private Long idI;
	private int duracionMinutos;
	private Enfermero enfermero; // N:1, siempre 1
	private List<Cirujano> cirujanos = new ArrayList<>(); // N:M, mínimo 1 y máximo 2

	// constructores
	public Intervencion() {
	}

	public Intervencion(Long id, LocalDateTime fechaHora, String anotaciones, Tratamiento tratamiento, Long idI,
			int duracionMinutos, Enfermero enfermero, Cirujano cirujano) {
		super(id, fechaHora, anotaciones, tratamiento);
		this.idI = idI;
		this.duracionMinutos = duracionMinutos;
		this.enfermero = enfermero;
		addCirujano(cirujano); // toda intervención empieza con al menos 1 cirujano
	}

	// getters y setters
	public Long getIdI() {
		return idI;
	}

	public void setIdI(Long idI) {
		this.idI = idI;
	}

	public int getDuracionMinutos() {
		return duracionMinutos;
	}

	public void setDuracionMinutos(int duracionMinutos) {
		this.duracionMinutos = duracionMinutos;
	}

	public Enfermero getEnfermero() {
		return enfermero;
	}

	public void setEnfermero(Enfermero enfermero) {
		this.enfermero = enfermero;
	}

	public List<Cirujano> getCirujanos() {
		return cirujanos;
	}

	public void setCirujanos(List<Cirujano> cirujanos) {
		if (cirujanos == null || cirujanos.isEmpty() || cirujanos.size() > 2) {
			throw new IllegalArgumentException("Una intervención debe tener 1 o 2 cirujanos");
		}
		this.cirujanos = cirujanos;
	}

	// métodos
	public void addCirujano(Cirujano cirujano) {
		if (cirujano == null) {
			throw new IllegalArgumentException("El cirujano no puede ser nulo");
		}
		if (cirujanos.size() >= 2) {
			throw new IllegalArgumentException("Una intervención tiene como máximo 2 cirujanos");
		}
		cirujanos.add(cirujano);
	}

	@Override
	public String toString() {
		return "Intervencion [idI=" + idI + ", duracionMinutos=" + duracionMinutos + ", " + super.toString() + "]";
	}

	@Override
	public void mostrarCita() {
		super.mostrarCita();
		System.out.println("tipo: intervención");
		System.out.println("idI: " + idI);
		System.out.println("duración: " + duracionMinutos + " min");
		if (enfermero != null) {
			System.out.println("enfermero/a: " + enfermero.getNombre());
		}
		for (Cirujano c : cirujanos) {
			System.out.println("cirujano/a: " + c.getNombre());
		}
	}

}
