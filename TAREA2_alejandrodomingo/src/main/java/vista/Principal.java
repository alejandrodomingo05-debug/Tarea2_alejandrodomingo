package vista;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;

import modelo.Alergia;
import modelo.Categoria;
import modelo.Medicamento;
import modelo.Perfil;
import modelo.Sesion;

public class Principal {
	
	private static final Path rutaPropiedades = Paths.get("src/main/resources/application.properties");
	private static final Path rutaCredenciales = Paths.get("src/main/resources/ficheros/credenciales.txt");
	private static final Path rutaAlergias = Paths.get("src/main/resources/ficheros/alergias");
	private static Scanner sc = new Scanner(System.in);
	private static Sesion sesionActual = new Sesion("invitado", "Invitado", Perfil.INVITADO);
	private static final String[] ESPECIALIDADES = { "Odontología", "Fisioterapia", "Ginecología","Cirugía plástica", "Digestivo", "Cirugía pediátrica", "Radiología", "Geriatría" };
	
	public static void main(String[] args) {
		int opcion;
		do {
			System.out.println("-----CLINICA DENTAL-----");
			System.out.println("Sesión: " + sesionActual.getNombre());
			if (sesionActual.getPerfil() == Perfil.INVITADO) {// cuando este chico este de invitado
				System.out.println("1. Iniciar sesión");
				System.out.println("0. Salir del programa");
				opcion = leerOpcion();
				switch (opcion) {
				case 1:
					iniciarSesion();
					break;
				case 0:
					System.out.println("Programa finalizado");
					break;
				default:
					System.out.println("Opcion incorrecta");
				}
			} else {
				// Esto sera cuando este iniciada sesion
				switch (sesionActual.getPerfil()) {
				case SECRETARIADO:
					menuSecretariado();
					break;
				case ENFERMERIA:
					menuEnfermeria();
					break;
				case ADMIN:
					menuAdmin();
					break;
				case CIRUGIA:// de momento cirugia no tiene funciones en esta tarea
					System.out.println("El perfil de cirugía aún no tiene funciones disponibles");
					cerrarSesion();
					break;
				default:
					cerrarSesion();// por si acaso, para no quedarnos en bucle
					break;
				}
				opcion = -1;//al volver del menu el main sigue con el menú de Invitado
			}

		} while (opcion != 0);
		sc.close();
	}

	public static void iniciarSesion() {
		boolean apto;
		String usuario;
		String contraseña;
		do {
			apto = false;
			System.out.println("Introduzca el usuario");
			usuario = sc.nextLine();
			System.out.println("Introduzca la contraseña");
			contraseña = sc.nextLine();
			if (usuario.isEmpty() || contraseña.isEmpty() || usuario.contains(" ") || contraseña.contains(" ")) {
				System.out.println("El usuario y la contraseña no pueden estar vacios ni tener espacios");
				apto = true;
			}
		} while (apto);
		sesionActual = login(usuario, contraseña);// guardamos lo que escribio en sesionActual y lo pasamos por el login
		if (sesionActual.getPerfil() == Perfil.INVITADO) {
			System.out.println("Usuario o contraseña incorrectos. Continúa como Invitado.");
		} else {
			System.out.println("Bienvenido " + sesionActual.getNombre());
		}
	}

	public static Properties cargarPropiedades() {
		Properties propiedades = new Properties(); // Creamos un objeto vacio
		try (BufferedReader br = Files.newBufferedReader(rutaPropiedades)) {
			propiedades.load(br); // El objeto vacio lo cargamos con el properties.load con lo que hay en
									// application.properties dentro de resources
		} catch (IOException e) {
			System.err.println("Error al leer application.properties: " + e.getMessage());
		}
		return propiedades;
	}

	public static Sesion login(String usuario, String contraseña) {
		// 1. COMPROBAR SI ES EL ADMIN cojiendo las credenciales del
		// application.propreties
		Properties propiedades = cargarPropiedades();// llamo al metodo propiedades para cojer las credenciales del
														// admin
		String adminUsuario = propiedades.getProperty("admin.usuario");// cojo el valor del usuario
		String adminContraseña = propiedades.getProperty("admin.contrasena");// cojo el valor de la contraseña
		if (usuario.equals(adminUsuario) && contraseña.equals(adminContraseña)) {// y aqui igualo todo para comprobar si
																					// son correctas las credenciales
			return new Sesion(usuario, "administrador", Perfil.ADMIN);
		}
		// COMPROBAMOS SI ES OTRO TIPO DE USUARIO
		try (BufferedReader br = Files.newBufferedReader(rutaCredenciales)) {
			String linea;
			while ((linea = br.readLine()) != null) {
				if (linea.trim().isEmpty()) {
					continue; // salta las líneas vacías en caso de que haya aunque sepa que luis no las pone
								// por si acaso
				}

				String[] datos = linea.split("\\|");
				if (datos.length != 4) {
					continue; // línea mal formada ya que tiene mas o menos datos
				}

				if (datos[0].equals(usuario) && datos[1].equals(contraseña)) {
					Perfil perfil = Perfil.valueOf(datos[3].trim().toUpperCase());
					return new Sesion(datos[0], datos[2], perfil);
				}
			}
		} catch (IOException e) {
			System.err.println("Error al leer el fichero: " + e.getMessage());
		} catch (IllegalArgumentException e) {
			System.err.println("Perfil desconocido en el fichero");
		}
		// Si llega aquí, no coincide con nadie
		return new Sesion("invitado", "Invitado", Perfil.INVITADO);
	}

	public static int leerOpcion() {
		System.out.println("Introduce la opción deseada ");
		try {
			int opcion = sc.nextInt();
			sc.nextLine();
			return opcion;
		} catch (InputMismatchException e) {
			sc.nextLine();
			return 100;
		}
	}

	public static void cerrarSesion() {
		System.out.println("Hasta pronto, " + sesionActual.getNombre());
		sesionActual = new Sesion("invitado", "Invitado", Perfil.INVITADO);
	}

	public static void menuSecretariado() {
		int opcion;
		do {
			System.out.println("----MENU SECRETARIADO (" + sesionActual.getNombre() + ")----");
			System.out.println("1. Dar de alta a un empleado");
			System.out.println("0. CerrarSesion");
			opcion = leerOpcion();
			switch (opcion) {
			case 1:
				altaEmpleado();
				break;
			case 0:
				cerrarSesion();
				break;
			default:
				System.out.println("Opcion incorrecta");
			}
		} while (opcion != 0);
	}

	public static void menuEnfermeria() {
		int opcion;
		do {
			System.out.println("----MENU ENFERMERIA (" + sesionActual.getNombre() + ")----");
			System.out.println("1. Ver alergias");
			System.out.println("2. Nueva alergia");
			System.out.println("3. Editar alergia");
			System.out.println("0. CerrarSesion");
			opcion = leerOpcion();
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
				cerrarSesion();
				break;
			default:
				System.out.println("Opción incorrecta");
			}
		} while (opcion != 0);
	}

	public static void menuAdmin() {
		int opcion;
		do {
			System.out.println("---MENU ADMINISTRADOR---");
			System.out.println("1. Dar de alta un empleado");
			System.out.println("2. Ver alergias");
			System.out.println("3. Nueva alergia");
			System.out.println("4. Editar alergia");
			System.out.println("0. Cerrar sesión");
			opcion = leerOpcion();
			switch (opcion) {
			case 1:
				altaEmpleado();
				break;
			case 2:
				verAlergias();
				break;
			case 3:
				nuevaAlergia();
				break;
			case 4:
				editarAlergia();
				break;
			case 0:
				cerrarSesion();
				break;
			default:
				System.out.println("Opción incorrecta");
			}
		} while (opcion != 0);
	}
	public static boolean credencialValida(String texto) {//para poder confirmar en el alta empleado que estan bien introducidas las credenciales
		return !texto.isEmpty() && !texto.contains(" ");
	}
	public static void altaEmpleado() {
		System.out.println("Alta de un empleado");
		//Primero vamos a preguntar que tipo de empleado
		System.out.println("Tipo de empleado");
		System.out.println("1. Secretariado");
		System.out.println("2. Enfermería");
		System.out.println("3. Cirugia");
		int opcion = leerOpcion();
		if(opcion < 1 || opcion >3 ) {
			System.out.println("Tipo de empleado no valida");
			return;
		}
		//credenciales que va a usar
		System.out.println("Nombre de usuario");
		String usuario = sc.nextLine().trim();
		if(!credencialValida(usuario)) {//en caso de estar mal introducidas entrara en el if
			System.out.println("El usuario no puede estar vacio ni tener espacios");
			return;
		}
		if (existeUsuario(usuario)) {//miramos si existe
			System.out.println("El usuario '" + usuario + "' ya existe");
			return;
		}
		System.out.println("Contraseña:");
		String contraseña = sc.nextLine();
		if (!credencialValida(contraseña)) {
			System.out.println("La contraseña no puede estar vacía ni tener espacios");
			return;
		}
		//datos que estan fuera de las credenciales de acceso
		System.out.println("Nombre y apellidos:");
		String nombre = sc.nextLine().trim();
		if (nombre.isEmpty() || nombre.contains("|")) {// el | rompe el fichero porque es el separador
			System.out.println("El nombre no puede estar vacio ni contener '|'");
			return;
		}

		System.out.println("Teléfono (9 dígitos):");
		String telefono = sc.nextLine().trim();
		if (!telefono.matches("\\d{9}")) {
			System.out.println("El teléfono debe tener 9 dígitos");
			return;
		}

		System.out.println("Email:");
		String email = sc.nextLine().trim();
		if (!email.contains("@") || !email.contains(".")) {
			System.out.println("El email no es válido");
			return;
		}

		System.out.println("NIF/NIE:");
		String nifNie = sc.nextLine().trim().toUpperCase();
		if (nifNie.length() != 9) {
			System.out.println("El NIF/NIE debe tener 9 caracteres");
			return;
		}

		System.out.println("Dirección:");
		String direccion = sc.nextLine().trim();
		if (direccion.isEmpty()) {
			System.out.println("La dirección no puede estar vacía. Alta cancelada.");
			return;
		}
		//menu para evaluar el tipo de empleado que se crea
		String perfil; // lo que se guardará en el fichero
		switch (opcion) {
		case 1: // SECRETARIADO
			System.out.println("Años de experiencia en la clínica:");
			int anios;
			try {
				anios = Integer.parseInt(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Los años deben ser un número entero. Alta cancelada.");
				return;
			}
			if (anios < 0) {
				System.out.println("Los años no pueden ser negativos. Alta cancelada.");
				return;
			}
			perfil = "secretariado";
			break;

		case 2: // ENFERMERÍA
			System.out.println("Categoría (A, B o C):");
			try {
				Categoria categoria = Categoria.valueOf(sc.nextLine().trim().toUpperCase());
			} catch (IllegalArgumentException e) {
				System.out.println("La categoría solo puede ser A, B o C. Alta cancelada.");
				return;
			}
			perfil = "enfermeria";
			break;

		default: // CIRUGÍA
			System.out.println("Especialidades disponibles:");
			for (int i = 0; i < ESPECIALIDADES.length; i++) {
				System.out.println((i + 1) + ". " + ESPECIALIDADES[i]);
			}
			System.out.println("Elija una o varias separadas por comas (ej: 1,4):");
			String[] elegidas = sc.nextLine().split(",");
			for (String e : elegidas) {
				try {
					int num = Integer.parseInt(e.trim());
					if (num < 1 || num > ESPECIALIDADES.length) {
						System.out.println("La especialidad " + num + " no existe. Alta cancelada.");
						return;
					}
				} catch (NumberFormatException ex) {
					System.out.println("'" + e.trim() + "' no es un número válido. Alta cancelada.");
					return;
				}
			}
			perfil = "cirugia";
		}
		System.out.println("---Resumen del nuevo empleado---");
		System.out.println("Usuario: " + usuario);
		System.out.println("Nombre: " + nombre);
		System.out.println("Teléfono: " + telefono);
		System.out.println("Email: " + email);
		System.out.println("NIF/NIE: " + nifNie);
		System.out.println("Dirección: " + direccion);
		System.out.println("Perfil: " + perfil);
		System.out.println("¿Confirmar el alta? (S/N)");
		String respuesta = sc.nextLine().trim();

		if (!respuesta.equalsIgnoreCase("S")) {
			System.out.println("Alta cancelada por el usuario.");
			return;
		}
		if (guardarCredencial(usuario, contraseña, nombre, perfil)) {
			System.out.println("Empleado " + nombre + " dado de alta correctamente.");
		} else {
			System.out.println("No se ha podido guardar el empleado.");
		}

	}
	public static boolean existeUsuario(String usuario) {//si ya existe da tru y sino false
		Properties propiedades = cargarPropiedades();
		if (usuario.equals(propiedades.getProperty("admin.usuario"))) {// el admin cuenta como usuario
			return true;
		}

		// Buscamos el usuario en credenciales.txt
		try (BufferedReader br = Files.newBufferedReader(rutaCredenciales)) {
			String linea;
			while ((linea = br.readLine()) != null) {// salta las líneas vacías
				if (linea.trim().isEmpty()) {
					continue; 
				}
				String[] datos = linea.split("\\|");
				if (datos[0].equals(usuario)) {
					return true; //encontrado
				}
			}
		} catch (IOException e) {
			System.err.println(e.getMessage());
		}
		return false;//no hay usuario 
		}
	public static boolean guardarCredencial(String usuario, String contraseña, String nombre, String perfil) {//sera crear el perfil y colocarlo en las credenciales.txt
		String linea = usuario + "|" + contraseña + "|" + nombre + "|" + perfil;
		try (BufferedWriter bw = Files.newBufferedWriter(rutaCredenciales, StandardCharsets.UTF_8,
				StandardOpenOption.APPEND)) {
			bw.newLine();   // salto de línea para no pegarse a la última línea del fichero
			bw.write(linea);
			return true;
		} catch (IOException e) {
			System.err.println("Error al guardar en el fichero: " + e.getMessage());
			return false;
		}
	}

	// ============================ CU3: ALERGIAS ============================

	public static boolean guardarAlergia(Alergia alergia) {// guarda una alergia en su fichero binario alergias/alergia_<id>.dat
		try {
			Files.createDirectories(rutaAlergias); // crea la carpeta si no existe
		} catch (IOException e) {
			System.err.println("No se pudo crear la carpeta de alergias: " + e.getMessage());
			return false;
		}

		Path fichero = rutaAlergias.resolve("alergia_" + alergia.getId() + ".dat");

		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero.toFile()))) {
			oos.writeObject(alergia); // guarda la alergia y, dentro, su medicamento
			return true;
		} catch (IOException e) {
			System.err.println("Error al guardar la alergia: " + e.getMessage());
			return false;
		}
	}

	public static List<Alergia> leerAlergias() {// lee todos los .dat de la carpeta y los convierte en objetos Alergia
		List<Alergia> alergias = new ArrayList<>();
		if (!Files.exists(rutaAlergias)) {
			return alergias; // si todavia no hay carpeta, no hay alergias
		}
		File[] ficheros = rutaAlergias.toFile().listFiles();
		if (ficheros == null) {
			return alergias;
		}
		for (File f : ficheros) {
			if (!f.getName().endsWith(".dat")) {
				continue; // solo nos interesan los ficheros binarios de alergias
			}
			try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
				Alergia alergia = (Alergia) ois.readObject(); // leemos el objeto y lo convertimos a Alergia
				alergias.add(alergia);
			} catch (IOException | ClassNotFoundException | ClassCastException e) {
				System.err.println("No se pudo leer " + f.getName() + ": " + e.getMessage());// si uno falla seguimos con los demas
			}
		}
		alergias.sort(Comparator.comparing(Alergia::getId)); // orden ascendente por id
		return alergias;
	}

	public static Alergia buscarAlergia(Long id) {// busca una alergia por su id, si no esta devuelve null
		for (Alergia a : leerAlergias()) {
			if (a.getId().equals(id)) {
				return a;
			}
		}
		return null;
	}

	public static Long siguienteIdAlergia() {// el id nuevo es el mayor que haya + 1
		Long max = 0L;
		for (Alergia a : leerAlergias()) {
			if (a.getId() > max) {
				max = a.getId();
			}
		}
		return max + 1;
	}

	public static void verAlergias() {// CU3A
		List<Alergia> alergias = leerAlergias();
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

	public static Integer leerDosis(String texto) {// convierte la dosis a numero, si no es valida devuelve null
		try {
			int dosis = Integer.parseInt(texto.trim());
			if (dosis <= 0) {
				System.out.println("La dosis tiene que ser mayor que 0");
				return null;
			}
			return dosis;
		} catch (NumberFormatException e) {
			System.out.println("La dosis tiene que ser un numero entero (en mg)");
			return null;
		}
	}

	public static void nuevaAlergia() {// CU3B
		System.out.println("---NUEVA ALERGIA---");
		System.out.println("Nombre de la alergia:");
		String nombreAlergia = sc.nextLine().trim();
		if (nombreAlergia.isEmpty()) {
			System.out.println("El nombre de la alergia no puede estar vacio. Operacion cancelada");
			return;
		}
		System.out.println("Nombre del medicamento:");
		String nombreMedicamento = sc.nextLine().trim();
		if (nombreMedicamento.isEmpty()) {
			System.out.println("El nombre del medicamento no puede estar vacio. Operacion cancelada");
			return;
		}
		System.out.println("Principio activo:");
		String principio = sc.nextLine().trim();
		if (principio.isEmpty()) {
			System.out.println("El principio activo no puede estar vacio. Operacion cancelada");
			return;
		}
		System.out.println("Dosis maxima diaria (mg):");
		Integer dosis = leerDosis(sc.nextLine());
		if (dosis == null) {
			System.out.println("Operacion cancelada");
			return;
		}

		Long id = siguienteIdAlergia(); // el idAlergia coincide con el idMedicamento
		Medicamento medicamento = new Medicamento(id, nombreMedicamento, principio, dosis);
		Alergia alergia = new Alergia(id, nombreAlergia, medicamento);

		System.out.println("---Resumen---");
		System.out.println("Id: " + id);
		System.out.println("Alergia: " + nombreAlergia);
		System.out.println("Medicamento: " + nombreMedicamento + " (" + principio + "), max " + dosis + " mg/dia");
		System.out.println("¿Guardar la alergia? (S/N)");
		if (!sc.nextLine().trim().equalsIgnoreCase("S")) {
			System.out.println("Operacion cancelada por el usuario");
			return;
		}
		if (guardarAlergia(alergia)) {
			System.out.println("Alergia guardada con id " + id);
		} else {
			System.out.println("No se ha podido guardar la alergia");
		}
	}

	public static void editarAlergia() {// CU3C, nunca se cambian los ids
		List<Alergia> alergias = leerAlergias();
		if (alergias.isEmpty()) {
			System.out.println("No hay alergias para editar");
			return;
		}
		verAlergias();
		System.out.println("Id de la alergia a editar:");
		Long id;
		try {
			id = Long.parseLong(sc.nextLine().trim());
		} catch (NumberFormatException e) {
			System.out.println("El id tiene que ser un numero. Operacion cancelada");
			return;
		}
		Alergia alergia = buscarAlergia(id);
		if (alergia == null) {
			System.out.println("No existe ninguna alergia con id " + id);
			return;
		}
		Medicamento m = alergia.getMedicamento();
		System.out.println("Pulsa Enter sin escribir nada para dejar el valor actual");

		System.out.println("Nombre de la alergia [" + alergia.getNombre() + "]:");
		String nombreAlergia = sc.nextLine().trim();
		if (nombreAlergia.isEmpty()) {
			nombreAlergia = alergia.getNombre();
		}
		System.out.println("Nombre del medicamento [" + m.getNombre() + "]:");
		String nombreMedicamento = sc.nextLine().trim();
		if (nombreMedicamento.isEmpty()) {
			nombreMedicamento = m.getNombre();
		}
		System.out.println("Principio activo [" + m.getPrincipioActivo() + "]:");
		String principio = sc.nextLine().trim();
		if (principio.isEmpty()) {
			principio = m.getPrincipioActivo();
		}
		System.out.println("Dosis maxima diaria en mg [" + m.getDosisMaxDiariaMg() + "]:");
		String textoDosis = sc.nextLine().trim();
		int dosis = m.getDosisMaxDiariaMg();
		if (!textoDosis.isEmpty()) {
			Integer nueva = leerDosis(textoDosis);
			if (nueva == null) {
				System.out.println("Operacion cancelada");
				return;
			}
			dosis = nueva;
		}

		System.out.println("---Nuevos datos---");
		System.out.println("[" + id + "] " + nombreAlergia + " - " + nombreMedicamento + " (" + principio + "), max " + dosis + " mg/dia");
		System.out.println("¿Guardar los cambios? (S/N)");
		if (!sc.nextLine().trim().equalsIgnoreCase("S")) {
			System.out.println("Cambios descartados");
			return;
		}
		// cambiamos los datos pero nunca los ids
		alergia.setNombre(nombreAlergia);
		m.setNombre(nombreMedicamento);
		m.setPrincipioActivo(principio);
		m.setDosisMaxDiariaMg(dosis);
		if (guardarAlergia(alergia)) {// sobrescribe su fichero alergia_<id>.dat
			System.out.println("Alergia actualizada");
		} else {
			System.out.println("No se han podido guardar los cambios");
		}
	}
}
