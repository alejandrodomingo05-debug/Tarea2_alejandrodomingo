package servicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import dao.CredencialDAO;
import modelo.Perfil;
import modelo.Sesion;

// CU1: login, logout y la sesion actual
public class SesionServicio {

	private static final Path rutaPropiedades = Paths.get("src/main/resources/application.properties");

	private CredencialDAO credencialDAO = new CredencialDAO();
	private Sesion sesionActual = invitado();// al arrancar nadie se ha autenticado

	public Sesion getSesionActual() {
		return sesionActual;
	}

	public boolean hayUsuarioAutenticado() {
		return sesionActual.getPerfil() != Perfil.INVITADO;
	}

	// login, devuelve null si va bien o el mensaje del error
	public String login(String usuario, String password) {
		if (hayUsuarioAutenticado()) {// no se puede hacer login dos veces
			return "Ya hay una sesion iniciada. Cierre sesion antes de volver a entrar";
		}
		String error = Validador.validarCredencial(usuario, "usuario");
		if (error != null) {
			return error;
		}
		error = Validador.validarCredencial(password, "contraseña");
		if (error != null) {
			return error;
		}
		// 1. el admin: sus credenciales estan en application.properties, no en la BD
		Properties propiedades = cargarPropiedades();
		if (usuario.equals(propiedades.getProperty("admin.usuario"))
				&& password.equals(propiedades.getProperty("admin.contrasena"))) {
			sesionActual = new Sesion(usuario, "Administrador General", Perfil.ADMIN);
			return null;
		}
		// 2. el resto de usuarios: los busca el DAO en la BD
		Sesion sesion = credencialDAO.login(usuario, password);
		if (sesion == null) {
			return "Usuario o contraseña incorrectos. Continua como Invitado";
		}
		sesionActual = sesion;
		return null;
	}

	public void logout() {// vuelve a ser invitado
		sesionActual = invitado();
	}

	// nombre de usuario del admin (lo usa el alta de empleados: nadie puede llamarse igual)
	public static String usuarioAdmin() {
		return cargarPropiedades().getProperty("admin.usuario");
	}

	private static Sesion invitado() {
		return new Sesion("invitado", "Invitado", Perfil.INVITADO);
	}

	private static Properties cargarPropiedades() {
		Properties propiedades = new Properties(); // Creamos un objeto vacio
		try (BufferedReader br = Files.newBufferedReader(rutaPropiedades)) {
			propiedades.load(br);
		} catch (IOException e) {
			System.err.println("Error al leer application.properties: " + e.getMessage());
		}
		return propiedades;
	}
}
