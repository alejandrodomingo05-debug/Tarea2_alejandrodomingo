package dao;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// clase para conectarnos a la bd, solo hay UNA conexion en todo el programa (singleton)
public class ConexionBD {

	// fichero con la url, el usuario y la contraseña de la BD
	private static final Path RUTA_PROPIEDADES = Paths.get("src/main/resources/db.properties");

	// la unica conexion del programa (static: es de la clase, no de cada objeto)
	private static Connection conexion = null;

	// constructor privado: nadie puede hacer new ConexionBD()
	private ConexionBD() {
	}

	// devuelve la conexion, si no existe o se cerro la crea. si falla devuelve null
	public static Connection getConexion() {
		try {
			if (conexion == null || conexion.isClosed()) {
				// 1. leemos los datos de conexion del fichero de propiedades
				Properties propiedades = new Properties();
				try (BufferedReader br = Files.newBufferedReader(RUTA_PROPIEDADES)) {
					propiedades.load(br);
				}
				String url = propiedades.getProperty("db.url");
				String usuario = propiedades.getProperty("db.usuario");
				String password = propiedades.getProperty("db.password", ""); // si no esta, vacia

				// 2. abrimos la conexion con MySQL
				conexion = DriverManager.getConnection(url, usuario, password);
			}
		} catch (IOException e) {
			System.err.println("No se pudo leer db.properties: " + e.getMessage());
			conexion = null;
		} catch (SQLException e) {
			System.err.println("No se pudo conectar con la base de datos: " + e.getMessage());
			conexion = null;
		}
		return conexion;
	}

	// cerramos la conexion al salir del programa
	public static void cerrarConexion() {
		try {
			if (conexion != null && !conexion.isClosed()) {
				conexion.close();
			}
		} catch (SQLException e) {
			System.err.println("Error al cerrar la conexion: " + e.getMessage());
		}
		conexion = null;
	}
}
