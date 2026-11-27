package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Tratamiento {

	// atributos
	private Long id;
	private String nombre;
	private LocalDate fechaInicio;
	private boolean consentimiento;
	private String informe = ""; // informe global, se va completando con las anotaciones de las citas

	private Paciente paciente; // N:1

	private List<Cita> citas = new ArrayList<>(); // 1:N

	// constructores
	public Tratamiento() {
	}

	public Tratamiento(Long id, String nombre, LocalDate fechaInicio, boolean consentimiento, Paciente paciente) {
		super();
		this.id = id;
		this.nombre = nombre;
		this.fechaInicio = fechaInicio;
		this.consentimiento = consentimiento;
		this.paciente = paciente;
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

	public LocalDate getFechaInicio() {
		return fechaInicio;
	}

	public void setFechaInicio(LocalDate fechaInicio) {
		this.fechaInicio = fechaInicio;
	}

	public boolean isConsentimiento() {
		return consentimiento;
	}

	public void setConsentimiento(boolean consentimiento) {
		this.consentimiento = consentimiento;
	}

	public String getInforme() {
		return informe;
	}

	public void setInforme(String informe) {
		this.informe = informe;
	}

	public Paciente getPaciente() {
		return paciente;
	}

	public void setPaciente(Paciente paciente) {
		this.paciente = paciente;
	}

	public List<Cita> getCitas() {
		return citas;
	}

	public void setCitas(List<Cita> citas) {
		this.citas = citas;
	}

	// métodos
	public void addCita(Cita cita) {
		citas.add(cita);
		cita.setTratamiento(this);
	}

	// añade al informe global la anotación de una cita (lo hace enfermería)
	public void addAnotacionInforme(Cita cita) {
		informe += cita.getFechaHora() + " -> " + cita.getAnotaciones() + "\n";
	}

	@Override
	public String toString() {
		return "Tratamiento [id=" + id + ", nombre=" + nombre + ", fechaInicio=" + fechaInicio + ", consentimiento="
				+ consentimiento + "]";
	}

	public void mostrarTratamiento() {
		System.out.println("Tratamiento: ");
		System.out.println("id: " + id);
		System.out.println("nombre: " + nombre);
		System.out.println("fecha de inicio: " + fechaInicio);
		System.out.println("consentimiento: " + consentimiento);
		System.out.println("informe: " + informe);
		for (Cita c : citas) {
			c.mostrarCita();
		}
	}

}
