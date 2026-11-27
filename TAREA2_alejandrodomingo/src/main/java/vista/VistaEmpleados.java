package vista;

import java.util.List;

import modelo.Categoria;
import modelo.Cirujano;
import modelo.Empleado;
import modelo.Enfermero;
import modelo.Especialidad;
import modelo.Secretario;
import modelo.Sesion;
import servicio.EmpleadoServicio;
import servicio.Validador;

// pantallas del CU2 (alta de empleado) y CU6 (mi ficha)
public class VistaEmpleados {

	private static EmpleadoServicio empleadoServicio = new EmpleadoServicio();

	public static void menuPersonal() {// submenu de gestion de personal
		int opcion;
		do {
			System.out.println("\n----GESTION DE PERSONAL----");
			System.out.println("1. Dar de alta a un empleado");
			System.out.println("0. Volver");
			opcion = Teclado.leerOpcion();
			switch (opcion) {
			case 1:
				altaEmpleado();
				break;
			case 0:
				break;
			default:
				System.out.println("Opcion incorrecta");
			}
		} while (opcion != 0);
	}

	// CU2: pedimos dato a dato y si uno esta mal se cancela (return)
	public static void altaEmpleado() {
		System.out.println("\n---ALTA DE UN EMPLEADO---");
		// Primero vamos a preguntar que tipo de empleado
		System.out.println("Tipo de empleado");
		System.out.println("1. Secretariado");
		System.out.println("2. Enfermería");
		System.out.println("3. Cirugía");
		int tipo = Teclado.leerOpcion();
		if (tipo < 1 || tipo > 3) {
			System.out.println("Tipo de empleado no valido. Alta cancelada");
			return;
		}
		// credenciales que va a usar
		String usuario = Teclado.leerTexto("Nombre de usuario:");
		if (cancelarSi(Validador.validarCredencial(usuario, "usuario"))) {
			return;
		}
		if (empleadoServicio.existeUsuario(usuario)) {// miramos si existe
			System.out.println("El usuario '" + usuario + "' ya existe. Alta cancelada");
			return;
		}
		String contraseña = Teclado.leerTexto("Contraseña:");
		if (cancelarSi(Validador.validarCredencial(contraseña, "contraseña"))) {
			return;
		}
		// datos personales
		String nombre = Teclado.leerTexto("Nombre y apellidos:");
		if (cancelarSi(Validador.validarTexto(nombre, "nombre", 100))) {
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
		String nifNie = Teclado.leerTexto("NIF/NIE:").toUpperCase();
		if (cancelarSi(Validador.validarNif(nifNie))) {
			return;
		}
		if (empleadoServicio.existeNif(nifNie)) {
			System.out.println("Ya hay un empleado con ese NIF/NIE. Alta cancelada");
			return;
		}
		String direccion = Teclado.leerTexto("Dirección:");
		if (cancelarSi(Validador.validarTexto(direccion, "direccion", 150))) {
			return;
		}

		// datos propios del puesto: creamos el objeto del tipo que toque
		Empleado empleado;
		String datoPuesto;// para el resumen
		switch (tipo) {
		case 1: // SECRETARIADO
			int anios;
			try {
				anios = Integer.parseInt(Teclado.leerTexto("Años de experiencia en la clínica:"));
			} catch (NumberFormatException e) {
				System.out.println("Los años deben ser un número entero. Alta cancelada");
				return;
			}
			if (anios < 0) {
				System.out.println("Los años no pueden ser negativos. Alta cancelada");
				return;
			}
			empleado = new Secretario(null, nombre, telefono, email, nifNie, direccion, anios);
			datoPuesto = "Secretariado, " + anios + " años de experiencia";
			break;

		case 2: // ENFERMERÍA
			Categoria categoria;
			try {
				categoria = Categoria.valueOf(Teclado.leerTexto("Categoría (A, B o C):").toUpperCase());
			} catch (IllegalArgumentException e) {
				System.out.println("La categoría solo puede ser A, B o C. Alta cancelada");
				return;
			}
			empleado = new Enfermero(null, nombre, telefono, email, nifNie, direccion, categoria);
			datoPuesto = "Enfermería, categoría " + categoria;
			break;

		default: // 3 = CIRUGÍA
			Cirujano cirujano = new Cirujano(null, nombre, telefono, email, nifNie, direccion);
			List<Especialidad> disponibles = empleadoServicio.listarEspecialidades();
			System.out.println("Especialidades disponibles:");
			for (Especialidad e : disponibles) {
				System.out.println(e.getId() + ". " + e.getNombre());
			}
			String[] elegidas = Teclado.leerTexto("Elija una o varias separadas por comas (ej: 1,4):").split(",");
			for (String texto : elegidas) {
				Especialidad elegida = null;
				try {
					long id = Long.parseLong(texto.trim());
					for (Especialidad e : disponibles) {
						if (e.getId() == id) {
							elegida = e;
						}
					}
				} catch (NumberFormatException ex) {
					System.out.println("'" + texto.trim() + "' no es un número válido. Alta cancelada");
					return;
				}
				if (elegida == null) {
					System.out.println("La especialidad " + texto.trim() + " no existe. Alta cancelada");
					return;
				}
				cirujano.addEspecialidad(elegida);// es un Set: si la repiten no se duplica
			}
			empleado = cirujano;
			datoPuesto = "Cirugía, " + cirujano.getEspecialidades().size() + " especialidad/es";
		}

		System.out.println("\n---Resumen del nuevo empleado---");
		System.out.println("Usuario: " + usuario);
		System.out.println("Nombre: " + nombre);
		System.out.println("Teléfono: " + telefono);
		System.out.println("Email: " + email);
		System.out.println("NIF/NIE: " + nifNie);
		System.out.println("Dirección: " + direccion);
		System.out.println("Puesto: " + datoPuesto);
		if (!Teclado.confirmar("¿Confirmar el alta?")) {
			System.out.println("Alta cancelada por el usuario");
			return;
		}
		String error = empleadoServicio.alta(empleado, usuario, contraseña);
		if (error != null) {
			System.out.println("No se ha dado de alta: " + error);
		} else {
			System.out.println("Empleado " + nombre + " dado de alta correctamente con id " + empleado.getId());
		}
	}

	// CU6: el cirujano ve sus datos personales y profesionales
	public static void verMiFicha(Sesion sesion) {
		Cirujano c = empleadoServicio.fichaCirujano(sesion.getIdEmpleado());
		if (c == null) {
			System.out.println("No se ha encontrado su ficha de cirujano");
			return;
		}
		System.out.println("\n---MI FICHA---");
		System.out.println("Id: " + c.getId());
		System.out.println("Nombre: " + c.getNombre());
		System.out.println("Teléfono: " + c.getTelefono());
		System.out.println("Email: " + c.getEmail());
		System.out.println("NIF/NIE: " + c.getNifNie());
		System.out.println("Dirección: " + c.getDireccion());
		System.out.println("Especialidades:");
		for (Especialidad e : c.getEspecialidades()) {
			System.out.println("   - " + e.getNombre());
		}
	}

	// si hay mensaje de error lo muestra y devuelve true (= hay que cancelar)
	private static boolean cancelarSi(String error) {
		if (error != null) {
			System.out.println(error + ". Alta cancelada");
			return true;
		}
		return false;
	}
}
