package servicio;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import dao.AlergiaDAO;
import dao.PacienteDAO;
import modelo.Alergia;
import modelo.Paciente;

// CU4: crear, modificar y buscar pacientes. junta la bd (pacientes) con los ficheros (alergias)
public class PacienteServicio {

	private PacienteDAO pacienteDAO = new PacienteDAO();
	private AlergiaDAO alergiaDAO = new AlergiaDAO();

	// true si otro paciente (distinto de idExcluir) ya tiene ese NIF
	public boolean existeNif(String nifNie, Long idExcluir) {
		return pacienteDAO.existeNif(nifNie, idExcluir);
	}

	// CU4A: alta. Devuelve null si ha ido bien o el error
	public String crear(Paciente paciente) {
		String error = validar(paciente);
		if (error != null) {
			return error;
		}
		if (existeNif(paciente.getNifNie(), null)) {
			return "Ya hay un paciente con el NIF/NIE " + paciente.getNifNie();
		}
		if (!pacienteDAO.insertar(paciente)) {
			return "No se ha podido guardar el paciente en la base de datos";
		}
		return null;
	}

	// CU4A: modificacion. Devuelve null si ha ido bien o el error
	public String modificar(Paciente paciente) {
		String error = validar(paciente);
		if (error != null) {
			return error;
		}
		if (existeNif(paciente.getNifNie(), paciente.getId())) {
			return "Ya hay otro paciente con el NIF/NIE " + paciente.getNifNie();
		}
		if (!pacienteDAO.actualizar(paciente)) {
			return "No se han podido guardar los cambios en la base de datos";
		}
		return null;
	}

	public Paciente buscarPorId(Long id) {
		Paciente p = pacienteDAO.buscarPorId(id);
		if (p != null) {
			completarAlergias(p);
		}
		return p;
	}

	// CU4B: busqueda con filtros (los que vengan vacios no se usan)
	public List<Paciente> buscar(String nombre, String telefono, String email, String nifNie) {
		List<Paciente> pacientes = pacienteDAO.buscar(nombre.trim(), telefono.trim(), email.trim(),
				nifNie.trim().toUpperCase());
		for (Paciente p : pacientes) {
			completarAlergias(p);
		}
		return pacientes;
	}

	// en la bd solo esta el id de la alergia, aqui cogemos la completa de su fichero
	private void completarAlergias(Paciente p) {
		Set<Alergia> completas = new LinkedHashSet<>();
		for (Alergia a : p.getHistorial().getAlergias()) {
			Alergia delFichero = alergiaDAO.buscar(a.getId());
			if (delFichero != null) {
				completas.add(delFichero);
			} else {// el fichero se borro: mostramos al menos el id
				completas.add(new Alergia(a.getId(), "(alergia no encontrada en los ficheros)", null));
			}
		}
		p.getHistorial().setAlergias(completas);
	}

	private String validar(Paciente p) {
		String error = Validador.validarTexto(p.getNombre(), "nombre", 100);
		if (error != null) {
			return error;
		}
		error = Validador.validarFechaNacimiento(p.getFechaNacimiento());
		if (error != null) {
			return error;
		}
		error = Validador.validarTelefono(p.getTelefono());
		if (error != null) {
			return error;
		}
		error = Validador.validarEmail(p.getEmail());
		if (error != null) {
			return error;
		}
		error = Validador.validarTexto(p.getDireccion(), "direccion", 150);
		if (error != null) {
			return error;
		}
		error = Validador.validarNif(p.getNifNie());
		if (error != null) {
			return error;
		}
		if (p.getHistorial() == null) {
			return "El paciente debe tener un historial";
		}
		if (p.getHistorial().getDescripcion() != null
				&& p.getHistorial().getDescripcion().length() > 255) {
			return "La descripcion del historial no puede tener mas de 255 caracteres";
		}
		for (Alergia a : p.getHistorial().getAlergias()) {// todas las alergias tienen que existir en los ficheros
			if (alergiaDAO.buscar(a.getId()) == null) {
				return "No existe ninguna alergia con id " + a.getId();
			}
		}
		return null;
	}
}
