package servicio;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

// validaciones que usan varios servicios. devuelven null si esta bien o el mensaje del error
public class Validador {

	// uuuu en vez de yyyy porque en modo STRICT es lo que pide Java para el año
	public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
			.withResolverStyle(ResolverStyle.STRICT);// STRICT: el 31/02 da error en vez de pasar al 3 de marzo

	private static final String LETRAS_NIF = "TRWAGMYFPDXBNJZSQVHLCKE";

	public static String validarCredencial(String texto, String campo) {// usuario o contraseña
		if (texto == null || texto.isEmpty()) {
			return "El " + campo + " no puede estar vacio";
		}
		if (texto.contains(" ")) {
			return "El " + campo + " no puede tener espacios";
		}
		if (texto.length() > 50) {
			return "El " + campo + " no puede tener mas de 50 caracteres";
		}
		return null;
	}

	public static String validarTexto(String texto, String campo, int maximo) {// texto obligatorio con largo maximo
		if (texto == null || texto.trim().isEmpty()) {
			return "El campo " + campo + " no puede estar vacio";
		}
		if (texto.length() > maximo) {
			return "El campo " + campo + " no puede tener mas de " + maximo + " caracteres";
		}
		return null;
	}

	public static String validarTelefono(String telefono) {
		if (telefono == null || !telefono.matches("\\d{9}")) {
			return "El telefono debe tener exactamente 9 digitos";
		}
		return null;
	}

	public static String validarEmail(String email) {
		// algo@algo.algo, sin espacios
		if (email == null || !email.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
			return "El email no es valido (ejemplo: nombre@dominio.com)";
		}
		if (email.length() > 100) {
			return "El email no puede tener mas de 100 caracteres";
		}
		return null;
	}

	// dni: 8 numeros + letra, nie: X/Y/Z + 7 numeros + letra. tambien miramos que la letra sea la buena
	public static String validarNif(String nif) {
		if (nif == null || !nif.matches("\\d{8}[A-Z]|[XYZ]\\d{7}[A-Z]")) {
			return "El NIF/NIE debe ser 8 numeros y una letra, o X/Y/Z + 7 numeros y una letra";
		}
		// en el NIE la X vale 0, la Y vale 1 y la Z vale 2
		String numeros = nif.substring(0, 8).replace('X', '0').replace('Y', '1').replace('Z', '2');
		char letraCorrecta = LETRAS_NIF.charAt(Integer.parseInt(numeros) % 23);
		if (nif.charAt(8) != letraCorrecta) {
			return "La letra del NIF/NIE no es correcta";
		}
		return null;
	}

	// pasa el texto dd/mm/aaaa a fecha, si no vale devuelve null
	public static LocalDate parsearFecha(String texto) {
		try {
			return LocalDate.parse(texto, FORMATO_FECHA);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	public static String validarFechaNacimiento(LocalDate fecha) {
		if (fecha == null) {
			return "La fecha no es valida (formato dd/mm/aaaa)";
		}
		if (fecha.isAfter(LocalDate.now())) {
			return "La fecha de nacimiento no puede ser futura";
		}
		if (fecha.isBefore(LocalDate.of(1900, 1, 1))) {
			return "La fecha de nacimiento no puede ser anterior a 1900";
		}
		return null;
	}
}
