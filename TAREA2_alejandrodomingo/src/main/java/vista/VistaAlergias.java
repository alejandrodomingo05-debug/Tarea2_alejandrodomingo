package vista;

import java.util.List;

import modelo.Alergia;
import modelo.Medicamento;
import servicio.AlergiaServicio;

// pantallas del CU3 (como en la tarea 1)
public class VistaAlergias {

	private static AlergiaServicio alergiaServicio = new AlergiaServicio();

	public static void menuAlergias() {// submenu de alergias
		int opcion;
		do {
			System.out.println("\n----GESTION DE ALERGIAS Y MEDICAMENTOS----");
			System.out.println("1. Ver alergias");
			System.out.println("2. Nueva alergia");
			System.out.println("3. Editar alergia");
			System.out.println("0. Volver");
			opcion = Teclado.leerOpcion();
			switch (opcion) {
			case 1:
				verAlergias();
				break;
			case 2:
				nuevaAlergia();
				break;
			case 3:
				editarAlergia();
				break;
			case 0:
				break;
			default:
				System.out.println("Opción incorrecta");
			}
		} while (opcion != 0);
	}

	public static void verAlergias() {// CU3A
		List<Alergia> alergias = alergiaServicio.listar();
		if (alergias.isEmpty()) {
			System.out.println("No hay alergias registradas");
			return;
		}
		System.out.println("---LISTADO DE ALERGIAS (" + alergias.size() + ")---");
		for (Alergia a : alergias) {
			Medicamento m = a.getMedicamento();
			System.out.println("[" + a.getId() + "] " + a.getNombre());
			System.out.println("     Medicamento: " + m.getNombre());
			System.out.println("     Principio activo: " + m.getPrincipioActivo());
			System.out.println("     Dosis maxima diaria: " + m.getDosisMaxDiariaMg() + " mg");
		}
	}

	public static void nuevaAlergia() {// CU3B
		System.out.println("---NUEVA ALERGIA---");
		String nombreAlergia = Teclado.leerTexto("Nombre de la alergia:");
		if (nombreAlergia.isEmpty()) {
			System.out.println("El nombre de la alergia no puede estar vacio. Operacion cancelada");
			return;
		}
		String nombreMedicamento = Teclado.leerTexto("Nombre del medicamento:");
		if (nombreMedicamento.isEmpty()) {
			System.out.println("El nombre del medicamento no puede estar vacio. Operacion cancelada");
			return;
		}
		String principio = Teclado.leerTexto("Principio activo:");
		if (principio.isEmpty()) {
			System.out.println("El principio activo no puede estar vacio. Operacion cancelada");
			return;
		}
		Integer dosis = AlergiaServicio.leerDosis(Teclado.leerTexto("Dosis maxima diaria (mg):"));
		if (dosis == null) {
			System.out.println("La dosis tiene que ser un numero entero mayor que 0. Operacion cancelada");
			return;
		}
		Long id = alergiaServicio.siguienteId(); // el idAlergia coincide con el idMedicamento
		Alergia alergia = new Alergia(id, nombreAlergia, new Medicamento(id, nombreMedicamento, principio, dosis));

		System.out.println("---Resumen---");
		System.out.println("Id: " + id);
		System.out.println("Alergia: " + nombreAlergia);
		System.out.println("Medicamento: " + nombreMedicamento + " (" + principio + "), max " + dosis + " mg/dia");
		if (!Teclado.confirmar("¿Guardar la alergia?")) {
			System.out.println("Operacion cancelada por el usuario");
			return;
		}
		String error = alergiaServicio.guardar(alergia);
		if (error == null) {
			System.out.println("Alergia guardada con id " + id);
		} else {
			System.out.println("No se ha guardado: " + error);
		}
	}

	public static void editarAlergia() {// CU3C, nunca se cambian los ids
		if (alergiaServicio.listar().isEmpty()) {
			System.out.println("No hay alergias para editar");
			return;
		}
		verAlergias();
		Long id;
		try {
			id = Long.parseLong(Teclado.leerTexto("Id de la alergia a editar:"));
		} catch (NumberFormatException e) {
			System.out.println("El id tiene que ser un numero. Operacion cancelada");
			return;
		}
		Alergia alergia = alergiaServicio.buscar(id);
		if (alergia == null) {
			System.out.println("No existe ninguna alergia con id " + id);
			return;
		}
		Medicamento m = alergia.getMedicamento();
		System.out.println("Pulsa Enter sin escribir nada para dejar el valor actual");
		String nombreAlergia = Teclado.leerTexto("Nombre de la alergia [" + alergia.getNombre() + "]:");
		if (nombreAlergia.isEmpty()) {
			nombreAlergia = alergia.getNombre();
		}
		String nombreMedicamento = Teclado.leerTexto("Nombre del medicamento [" + m.getNombre() + "]:");
		if (nombreMedicamento.isEmpty()) {
			nombreMedicamento = m.getNombre();
		}
		String principio = Teclado.leerTexto("Principio activo [" + m.getPrincipioActivo() + "]:");
		if (principio.isEmpty()) {
			principio = m.getPrincipioActivo();
		}
		String textoDosis = Teclado.leerTexto("Dosis maxima diaria en mg [" + m.getDosisMaxDiariaMg() + "]:");
		int dosis = m.getDosisMaxDiariaMg();
		if (!textoDosis.isEmpty()) {
			Integer nueva = AlergiaServicio.leerDosis(textoDosis);
			if (nueva == null) {
				System.out.println("La dosis tiene que ser un numero entero mayor que 0. Operacion cancelada");
				return;
			}
			dosis = nueva;
		}
		System.out.println("---Nuevos datos---");
		System.out.println("[" + id + "] " + nombreAlergia + " - " + nombreMedicamento + " (" + principio + "), max "
				+ dosis + " mg/dia");
		if (!Teclado.confirmar("¿Guardar los cambios?")) {
			System.out.println("Cambios descartados");
			return;
		}
		// cambiamos los datos pero nunca los ids
		alergia.setNombre(nombreAlergia);
		m.setNombre(nombreMedicamento);
		m.setPrincipioActivo(principio);
		m.setDosisMaxDiariaMg(dosis);
		String error = alergiaServicio.guardar(alergia);// sobrescribe su fichero alergia_<id>.dat
		if (error == null) {
			System.out.println("Alergia actualizada");
		} else {
			System.out.println("No se han guardado los cambios: " + error);
		}
	}
}
