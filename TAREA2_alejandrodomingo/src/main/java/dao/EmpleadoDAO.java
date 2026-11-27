package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import modelo.Cirujano;
import modelo.Empleado;
import modelo.Enfermero;
import modelo.Especialidad;
import modelo.Secretario;

// dao de los empleados: empleado + su tabla hija + especialidades + credencial
public class EmpleadoDAO {

	// true si ya hay un empleado con ese NIF/NIE
	public boolean existeNif(String nifNie) {
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return false;
		}
		String sql = "SELECT COUNT(*) FROM empleado WHERE nif_nie = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, nifNie);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Error al buscar el NIF: " + e.getMessage());
		}
		return false;
	}

	// guarda el empleado con sus credenciales. son varios insert y van en una transaccion (o todos o ninguno)
	public boolean insertar(Empleado empleado, String usuario, String password) {
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return false;
		}
		try {
			con.setAutoCommit(false);// a partir de aqui nada se guarda hasta el commit

			// 1. datos comunes en la tabla empleado
			String sqlEmpleado = "INSERT INTO empleado (nombre, telefono, email, nif_nie, direccion, tipo) "
					+ "VALUES (?, ?, ?, ?, ?, ?)";
			long id;
			try (PreparedStatement ps = con.prepareStatement(sqlEmpleado, Statement.RETURN_GENERATED_KEYS)) {
				ps.setString(1, empleado.getNombre());
				ps.setString(2, empleado.getTelefono());
				ps.setString(3, empleado.getEmail());
				ps.setString(4, empleado.getNifNie());
				ps.setString(5, empleado.getDireccion());
				ps.setString(6, tipoDe(empleado));
				ps.executeUpdate();
				try (ResultSet claves = ps.getGeneratedKeys()) {// el id lo calcula la BD (AUTO_INCREMENT)
					claves.next();
					id = claves.getLong(1);
				}
			}

			// 2. datos propios en la tabla hija que le toque
			if (empleado instanceof Secretario) {
				try (PreparedStatement ps = con.prepareStatement(
						"INSERT INTO secretario (id_empleado, anios_experiencia) VALUES (?, ?)")) {
					ps.setLong(1, id);
					ps.setInt(2, ((Secretario) empleado).getAniosExperiencia());
					ps.executeUpdate();
				}
			} else if (empleado instanceof Enfermero) {
				try (PreparedStatement ps = con.prepareStatement(
						"INSERT INTO enfermero (id_empleado, categoria) VALUES (?, ?)")) {
					ps.setLong(1, id);
					ps.setString(2, ((Enfermero) empleado).getCategoria().name());
					ps.executeUpdate();
				}
			} else if (empleado instanceof Cirujano) {
				try (PreparedStatement ps = con.prepareStatement("INSERT INTO cirujano (id_empleado) VALUES (?)")) {
					ps.setLong(1, id);
					ps.executeUpdate();
				}
				try (PreparedStatement ps = con.prepareStatement(
						"INSERT INTO cirujano_especialidad (id_cirujano, id_especialidad) VALUES (?, ?)")) {
					for (Especialidad esp : ((Cirujano) empleado).getEspecialidades()) {
						ps.setLong(1, id);
						ps.setLong(2, esp.getId());
						ps.executeUpdate();
					}
				}
			}

			// 3. credenciales de acceso
			try (PreparedStatement ps = con.prepareStatement(
					"INSERT INTO credencial (usuario, password, id_empleado) VALUES (?, ?, ?)")) {
				ps.setString(1, usuario);
				ps.setString(2, password);
				ps.setLong(3, id);
				ps.executeUpdate();
			}

			con.commit();// todo ha ido bien: se guarda todo de golpe
			empleado.setId(id);
			return true;
		} catch (SQLException e) {
			System.err.println("Error al guardar el empleado: " + e.getMessage());
			deshacer(con);// algo ha fallado: se deshace todo lo que se hubiera insertado
			return false;
		} finally {
			volverAutoCommit(con);
		}
	}

	// busca un cirujano con sus especialidades, null si no existe
	public Cirujano buscarCirujano(Long id) {
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return null;
		}
		String sql = "SELECT e.id, e.nombre, e.telefono, e.email, e.nif_nie, e.direccion FROM empleado e "
				+ "JOIN cirujano c ON c.id_empleado = e.id WHERE e.id = ?";
		String sqlEsp = "SELECT es.id, es.nombre FROM cirujano_especialidad ce "
				+ "JOIN especialidad es ON es.id = ce.id_especialidad WHERE ce.id_cirujano = ? ORDER BY es.id";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setLong(1, id);
			Cirujano cirujano;
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					return null;// no es un cirujano
				}
				cirujano = new Cirujano(rs.getLong("id"), rs.getString("nombre"), rs.getString("telefono"),
						rs.getString("email"), rs.getString("nif_nie"), rs.getString("direccion"));
			}
			try (PreparedStatement psEsp = con.prepareStatement(sqlEsp)) {
				psEsp.setLong(1, id);
				try (ResultSet rs = psEsp.executeQuery()) {
					while (rs.next()) {
						cirujano.addEspecialidad(new Especialidad(rs.getLong("id"), rs.getString("nombre")));
					}
				}
			}
			return cirujano;
		} catch (SQLException e) {
			System.err.println("Error al buscar el cirujano: " + e.getMessage());
		}
		return null;
	}

	// valor de la columna empleado.tipo segun la clase del objeto
	private String tipoDe(Empleado empleado) {
		if (empleado instanceof Secretario) {
			return "SECRETARIADO";
		} else if (empleado instanceof Enfermero) {
			return "ENFERMERIA";
		}
		return "CIRUGIA";
	}

	// rollback: deshace los cambios de la transaccion
	static void deshacer(Connection con) {
		try {
			con.rollback();
		} catch (SQLException e) {
			System.err.println("Error al deshacer los cambios: " + e.getMessage());
		}
	}

	// deja la conexion como estaba (cada sentencia se guarda sola)
	static void volverAutoCommit(Connection con) {
		try {
			con.setAutoCommit(true);
		} catch (SQLException e) {
			System.err.println("Error al restaurar la conexion: " + e.getMessage());
		}
	}
}
