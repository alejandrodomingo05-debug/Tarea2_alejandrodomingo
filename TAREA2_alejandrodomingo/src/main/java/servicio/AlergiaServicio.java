package servicio;

import java.util.List;

import dao.AlergiaDAO;
import modelo.Alergia;
import modelo.Medicamento;

// CU3: ver, crear y editar alergias (en ficheros)
public class AlergiaServicio {

	private AlergiaDAO alergiaDAO = new AlergiaDAO();

	public List<Alergia> listar() {
		return alergiaDAO.leerTodas();
	}

	public Alergia buscar(Long id) {
		return alergiaDAO.buscar(id);
	}

	public Long siguienteId() {// el id nuevo es el mayor que haya + 1
		Long max = 0L;
		for (Alergia a : alergiaDAO.leerTodas()) {
			if (a.getId() > max) {
				max = a.getId();
			}
		}
		return max + 1;
	}

	// pasa la dosis a numero, null si no es un entero mayor que 0
	public static Integer leerDosis(String texto) {
		try {
			int dosis = Integer.parseInt(texto.trim());
			if (dosis > 0) {
				return dosis;
			}
			return null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	// guarda una alergia nueva o editada, null si va bien o el error
	public String guardar(Alergia alergia) {
		Medicamento m = alergia.getMedicamento();
		String error = Validador.validarTexto(alergia.getNombre(), "nombre de la alergia", 100);
		if (error != null) {
			return error;
		}
		error = Validador.validarTexto(m.getNombre(), "nombre del medicamento", 100);
		if (error != null) {
			return error;
		}
		error = Validador.validarTexto(m.getPrincipioActivo(), "principio activo", 100);
		if (error != null) {
			return error;
		}
		if (m.getDosisMaxDiariaMg() <= 0) {
			return "La dosis tiene que ser mayor que 0";
		}
		if (!alergia.getId().equals(m.getId())) {
			return "El id de la alergia y el del medicamento deben coincidir";
		}
		if (!alergiaDAO.guardar(alergia)) {
			return "No se ha podido guardar la alergia";
		}
		return null;
	}
}
