package vista;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import modelo.Alergia;
import modelo.Historial;
import modelo.Medicamento;
import modelo.Paciente;
import servicio.AlergiaServicio;
import servicio.PacienteServicio;
import servicio.Validador;

// pantallas del CU4: nuevo, modificar y buscar pacientes
public class VistaPacientes {

	private static PacienteServicio pacienteServicio = new PacienteServicio();
	private static AlergiaServicio alergiaServicio = new AlergiaServicio();

	public static void menuPacientes() {// submenu de gestion de pacientes
		int opcion;
		do {
			System.out.println("\n----GESTION DE PACIENTES----");
			System.out.println("1. Nuevo paciente");
			System.out.println("2. Modificar paciente");
			System.out.println("3. Buscar pacientes");
			System.out.println("0. Volver");
			opcion = Teclado.leerOpcion();
			switch (opcion) {
			case 1:
				nuevoPaciente();
				break;
			case 2:
				modificarPaciente();
				break;
			case 3:
				buscarPacientes();
				break;
			case 0:
				break;
			default:
				System.out.println("Opcion incorrecta");
			}
		} while (opcion != 0);
	}

	// CU4A: alta de paciente + su historial + sus alergias
	public static void nuevoPaciente() {
		System.out.println("\n---NUEVO PACIENTE---");
		String nombre = Teclado.leerTexto("Nombre completo:");
		if (cancelarSi(Validador.validarTexto(nombre, "nombre", 100))) {
			return;
		}
		LocalDate fecha = Validador.parsearFecha(Teclado.leerTexto("Fecha de nacimiento (dd/mm/aaaa):"));
		if (cancelarSi(Validador.validarFechaNacimiento(fecha))) {
			return;
		}
		String telefono = Teclado.leerTexto("Teléfono (9 dígitos):");
		if (cancelarSi(Validador.validarTelefono(telefono))) {
			return;
		}
		String email = Teclado.leerTexto("Email:");
		if (cancelarSi(Validador.validarEmail(email))) {
			return;
		}
		String direccion = Teclado.leerTexto("Dirección:");
		if (cancelarSi(Validador.validarTexto(direccion, "direccion", 150))) {
			return;
		}
		String nifNie = Teclado.leerTexto("NIF/NIE:").toUpperCase();
		if (cancelarSi(Validador.validarNif(nifNie))) {
			return;
		}
		if (pacienteServicio.existeNif(nifNie, null)) {
			System.out.println("Ya hay un paciente con ese NIF/NIE. Operacion cancelada");
			return;
		}
		// el historial se crea siempre con el paciente
		String descripcion = Teclado.leerTexto("Descripción del historial (Enter para dejarla vacía):");
		if (descripcion.length() > 255) {
			System.out.println("La descripción no puede tener más de 255 caracteres. Operacion cancelada");
			return;
		}
		Historial historial = new Historial(null, descripcion);
		Set<Alergia> alergias = pedirAlergias(null);
		if (alergias == null) {
			return;// se equivoco al elegir: ya se ha mostrado el motivo
		}
		historial.setAlergias(alergias);
		Paciente paciente = new Paciente(null, nombre, fecha, telefono, email, direccion, nifNie, historial);

		System.out.println("\n---Resumen del nuevo paciente---");
		mostrarPaciente(paciente);
		if (!Teclado.confirmar("¿Guardar el paciente?")) {
			System.out.println("Operacion cancelada por el usuario");
			return;
		}
		String error = pacienteServicio.crear(paciente);
		if (error != null) {
			System.out.println("No se ha guardado: " + error);
		} else {
			System.out.println("Paciente guardado con id " + paciente.getId() + " y nº de historial "
					+ historial.getnHistorial());
		}
	}

	// CU4A: modificar. Enter deja el valor actual. Los ids nunca se cambian
	public static void modificarPaciente() {
		Long id;
		try {
			id = Long.parseLong(Teclado.leerTexto("Id del paciente a modificar (puede verlo en Buscar pacientes):"));
		} catch (NumberFormatException e) {
			System.out.println("El id tiene que ser un número. Operacion cancelada");
			return;
		}
		Paciente p = pacienteServicio.buscarPorId(id);
		if (p == null) {
			System.out.println("No existe ningún paciente con id " + id);
			return;
		}
		mostrarPaciente(p);
		System.out.println("\nPulse Enter sin escribir nada para dejar el valor actual");

		String nombre = pedirCampo("Nombre completo", p.getNombre());
		if (cancelarSi(Validador.validarTexto(nombre, "nombre", 100))) {
			return;
		}
		String textoFecha = pedirCampo("Fecha de nacimiento (dd/mm/aaaa)",
				p.getFechaNacimiento().format(Validador.formatoFecha));
		LocalDate fecha = Validador.parsearFecha(textoFecha);
		if (cancelarSi(Validador.validarFechaNacimiento(fecha))) {
			return;
		}
		String telefono = pedirCampo("Teléfono", p.getTelefono());
		if (cancelarSi(Validador.validarTelefono(telefono))) {
			return;
		}
		String email = pedirCampo("Email", p.getEmail());
		if (cancelarSi(Validador.validarEmail(email))) {
			return;
		}
		String direccion = pedirCampo("Dirección", p.getDireccion());
		if (cancelarSi(Validador.validarTexto(direccion, "direccion", 150))) {
			return;
		}
		String nifNie = pedirCampo("NIF/NIE", p.getNifNie()).toUpperCase();
		if (cancelarSi(Validador.validarNif(nifNie))) {
			return;
		}
		if (pacienteServicio.existeNif(nifNie, p.getId())) {
			System.out.println("Ya hay otro paciente con ese NIF/NIE. Operacion cancelada");
			return;
		}
		String descripcion = pedirCampo("Descripción del historial", p.getHistorial().getDescripcion());
		if (descripcion.length() > 255) {
			System.out.println("La descripción no puede tener más de 255 caracteres. Operacion cancelada");
			return;
		}
		Set<Alergia> alergias = pedirAlergias(p.getHistorial().getAlergias());
		if (alergias == null) {
			return;
		}

		// cambiamos los datos en el objeto (los ids se quedan como estaban)
		p.setNombre(nombre);
		p.setFechaNacimiento(fecha);
		p.setTelefono(telefono);
		p.setEmail(email);
		p.setDireccion(direccion);
		p.setNifNie(nifNie);
		p.getHistorial().setDescripcion(descripcion);
		p.getHistorial().setAlergias(alergias);

		System.out.println("\n---Nuevos datos---");
		mostrarPaciente(p);
		if (!Teclado.confirmar("¿Guardar los cambios?")) {
			System.out.println("Cambios descartados");
			return;
		}
		String error = pacienteServicio.modificar(p);
		if (error == null) {
			System.out.println("Paciente modificado correctamente");
		} else {
			System.out.println("No se ha modificado: " + error);
		}
	}

	// CU4B: se filtra por los campos que se rellenen (ninguno, uno o varios)
	public static void buscarPacientes() {
		System.out.println("\n---BUSCAR PACIENTES---");
		System.out.println("Rellene los campos por los que quiera filtrar (Enter para no usar ese filtro)");
		String nombre = Teclado.leerTexto("Nombre (o parte del nombre):");
		String telefono = Teclado.leerTexto("Teléfono:");
		String email = Teclado.leerTexto("Email (o parte del email):");
		String nifNie = Teclado.leerTexto("NIF/NIE:");
		List<Paciente> pacientes = pacienteServicio.buscar(nombre, telefono, email, nifNie);
		if (pacientes.isEmpty()) {
			System.out.println("No hay pacientes que coincidan con la búsqueda");
			return;
		}
		System.out.println("Se han encontrado " + pacientes.size() + " paciente/s:");
		for (Paciente p : pacientes) {
			System.out.println("----------------------------------------");
			mostrarPaciente(p);
		}
		System.out.println("----------------------------------------");
	}

	// muestra todos los datos del paciente, su historial y sus alergias
	public static void mostrarPaciente(Paciente p) {
		if (p.getId() != null) {
			System.out.println("Paciente [id " + p.getId() + "]: " + p.getNombre());
		} else {// todavia no esta guardado
			System.out.println("Paciente: " + p.getNombre());
		}
		System.out.println("   Fecha de nacimiento: " + p.getFechaNacimiento().format(Validador.formatoFecha));
		System.out.println("   Teléfono: " + p.getTelefono() + "   Email: " + p.getEmail());
		System.out.println("   NIF/NIE: " + p.getNifNie() + "   Dirección: " + p.getDireccion());
		Historial h = p.getHistorial();
		String descripcion = h.getDescripcion();
		if (descripcion == null || descripcion.isEmpty()) {
			descripcion = "(sin descripción)";
		}
		if (h.getnHistorial() != null) {
			System.out.println("   Historial nº " + h.getnHistorial() + ": " + descripcion);
		} else {
			System.out.println("   Historial: " + descripcion);
		}
		if (h.getAlergias().isEmpty()) {
			System.out.println("   Alergias: ninguna");
		} else {
			System.out.println("   Alergias:");
			for (Alergia a : h.getAlergias()) {
				Medicamento m = a.getMedicamento();
				String texto = "      [" + a.getId() + "] " + a.getNombre();
				if (m != null) {
					texto += " -> " + m.getNombre() + " (" + m.getPrincipioActivo() + "), máx " + m.getDosisMaxDiariaMg()
							+ " mg/día";
				}
				System.out.println(texto);
			}
		}
	}

	// pide las alergias por id. actuales = las que ya tiene (null si es nuevo). si una esta mal devuelve null
	private static Set<Alergia> pedirAlergias(Set<Alergia> actuales) {
		List<Alergia> disponibles = alergiaServicio.listar();
		Set<Alergia> elegidas = new LinkedHashSet<>();
		if (disponibles.isEmpty()) {
			System.out.println("No hay alergias registradas en el sistema (se pueden crear en Gestión de alergias)");
			if (actuales != null) {
				return actuales;
			}
			return elegidas;
		}
		System.out.println("Alergias registradas:");
		for (Alergia a : disponibles) {
			System.out.println("   " + a.getId() + ". " + a.getNombre());
		}
		String texto;
		if (actuales == null) {
			texto = Teclado.leerTexto("Ids de sus alergias separados por comas (Enter si no tiene ninguna):");
			if (texto.isEmpty()) {
				return elegidas;
			}
		} else {
			texto = Teclado.leerTexto("Nuevos ids separados por comas (Enter = dejar las que tiene, "
					+ "'ninguna' = quitarlas todas):");
			if (texto.isEmpty()) {
				return actuales;
			}
			if (texto.equalsIgnoreCase("ninguna")) {
				return elegidas;
			}
		}
		for (String trozo : texto.split(",")) {
			Long id;
			try {
				id = Long.parseLong(trozo.trim());
			} catch (NumberFormatException e) {
				System.out.println("'" + trozo.trim() + "' no es un número válido. Operacion cancelada");
				return null;
			}
			Alergia alergia = null;
			for (Alergia a : disponibles) {
				if (a.getId().equals(id)) {
					alergia = a;
				}
			}
			if (alergia == null) {
				System.out.println("No existe ninguna alergia con id " + id + ". Operacion cancelada");
				return null;
			}
			boolean repetida = false;// si la escriben dos veces solo se añade una
			for (Alergia a : elegidas) {
				if (a.getId().equals(id)) {
					repetida = true;
				}
			}
			if (!repetida) {
				elegidas.add(alergia);
			}
		}
		return elegidas;
	}

	// pide un dato mostrando el actual entre corchetes; Enter = dejar el actual
	private static String pedirCampo(String campo, String actual) {
		if (actual == null) {
			actual = "";
		}
		String texto = Teclado.leerTexto(campo + " [" + actual + "]:");
		if (texto.isEmpty()) {// enter = se queda como estaba
			return actual;
		}
		return texto;
	}

	private static boolean cancelarSi(String error) {
		if (error != null) {
			System.out.println(error + ". Operacion cancelada");
			return true;
		}
		return false;
	}
}
