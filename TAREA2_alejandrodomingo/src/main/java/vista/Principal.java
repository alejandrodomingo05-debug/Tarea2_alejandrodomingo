package vista;

import dao.ConexionBD;
import modelo.Perfil;
import modelo.Sesion;
import servicio.SesionServicio;

// main con el menu de invitado y los menus de cada perfil
public class Principal {

	// servicio de sesion compartido por todas las pantallas
	static SesionServicio sesionServicio = new SesionServicio();

	public static void main(String[] args) {
		// Antes de nada comprobamos que hay conexion con la BD.
		// Sin BD el programa no puede funcionar, asi que avisamos y terminamos de forma controlada.
		if (ConexionBD.getConexion() == null) {
			System.out.println("No se ha podido conectar con la base de datos.");
			System.out.println("Comprueba que MySQL esta arrancado y los datos de db.properties.");
			return;
		}
		int opcion;
		do {
			Sesion sesion = sesionServicio.getSesionActual();
			if (sesion.getPerfil() == Perfil.INVITADO) {// cuando este de invitado
				System.out.println("\n-----CLINICA DENTAL-----");
				System.out.println("Sesión: " + sesion.getNombre());
				System.out.println("1. Iniciar sesión");
				System.out.println("0. Salir del programa");
				opcion = Teclado.leerOpcion();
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
				// sesion iniciada: abrimos el menu de su perfil
				switch (sesion.getPerfil()) {
				case SECRETARIADO:
					menuSecretariado();
					break;
				case ENFERMERIA:
					menuEnfermeria();
					break;
				case CIRUGIA:
					menuCirugia();
					break;
				case ADMIN:
					menuAdmin();
					break;
				default:
					cerrarSesion();// por si acaso, para no quedarnos en bucle
				}
				opcion = -1;// al volver del menu el main sigue con el menú de Invitado
			}
		} while (opcion != 0);
		Teclado.sc.close();
		ConexionBD.cerrarConexion(); // al salir del programa cerramos la unica conexion
	}

	public static void iniciarSesion() {// CU1: login
		String usuario = Teclado.leerTexto("Introduzca el usuario");
		String contraseña = Teclado.leerTexto("Introduzca la contraseña");
		String error = sesionServicio.login(usuario, contraseña);
		if (error != null) {
			System.out.println(error);
		} else {
			System.out.println("Bienvenido " + sesionServicio.getSesionActual().getNombre() + " ("
					+ sesionServicio.getSesionActual().getPerfil() + ")");
		}
	}

	public static void cerrarSesion() {// CU1: logout
		System.out.println("Hasta pronto, " + sesionServicio.getSesionActual().getNombre());
		sesionServicio.logout();
	}

	public static void menuSecretariado() {
		int opcion;
		do {
			System.out.println("\n----MENU SECRETARIADO (" + sesionServicio.getSesionActual().getNombre() + ")----");
			System.out.println("1. Gestión de personal");
			System.out.println("2. Gestión de pacientes");
			System.out.println("0. Cerrar sesión");
			opcion = Teclado.leerOpcion();
			switch (opcion) {
			case 1:
				VistaEmpleados.menuPersonal();
				break;
			case 2:
				VistaPacientes.menuPacientes();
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
			System.out.println("\n----MENU ENFERMERIA (" + sesionServicio.getSesionActual().getNombre() + ")----");
			System.out.println("1. Gestión de alergias y medicamentos");
			System.out.println("0. Cerrar sesión");
			opcion = Teclado.leerOpcion();
			switch (opcion) {
			case 1:
				VistaAlergias.menuAlergias();
				break;
			case 0:
				cerrarSesion();
				break;
			default:
				System.out.println("Opcion incorrecta");
			}
		} while (opcion != 0);
	}

	public static void menuCirugia() {
		int opcion;
		do {
			System.out.println("\n----MENU CIRUGIA (" + sesionServicio.getSesionActual().getNombre() + ")----");
			System.out.println("1. Ver mi ficha");
			System.out.println("0. Cerrar sesión");
			opcion = Teclado.leerOpcion();
			switch (opcion) {
			case 1:
				VistaEmpleados.verMiFicha(sesionServicio.getSesionActual());
				break;
			case 0:
				cerrarSesion();
				break;
			default:
				System.out.println("Opcion incorrecta");
			}
		} while (opcion != 0);
	}

	public static void menuAdmin() {// el admin puede hacer lo de secretariado y lo de enfermeria
		int opcion;
		do {
			System.out.println("\n---MENU ADMINISTRADOR---");
			System.out.println("1. Gestión de personal");
			System.out.println("2. Gestión de pacientes");
			System.out.println("3. Gestión de alergias y medicamentos");
			System.out.println("0. Cerrar sesión");
			opcion = Teclado.leerOpcion();
			switch (opcion) {
			case 1:
				VistaEmpleados.menuPersonal();
				break;
			case 2:
				VistaPacientes.menuPacientes();
				break;
			case 3:
				VistaAlergias.menuAlergias();
				break;
			case 0:
				cerrarSesion();
				break;
			default:
				System.out.println("Opción incorrecta");
			}
		} while (opcion != 0);
	}
}
