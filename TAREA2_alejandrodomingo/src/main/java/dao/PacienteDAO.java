package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import modelo.Alergia;
import modelo.Historial;
import modelo.Paciente;

// dao de pacientes: paciente, historial y los ids de sus alergias (las alergias estan en ficheros)
public class PacienteDAO {

	// true si ya hay OTRO paciente con ese NIF/NIE (idExcluir = el propio paciente al modificar)
	public boolean existeNif(String nifNie, Long idExcluir) {
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return false;
		}
		String sql = "SELECT COUNT(*) FROM paciente WHERE nif_nie = ? AND id <> ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, nifNie);
			if (idExcluir == null) {
				ps.setLong(2, -1);// -1 no es el id de nadie
			} else {
				ps.setLong(2, idExcluir);
			}
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Error al buscar el NIF: " + e.getMessage());
		}
		return false;
	}

	// guarda paciente + historial + alergias en una transaccion
	public boolean insertar(Paciente paciente) {
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return false;
		}
		try {
			con.setAutoCommit(false);
			// 1. el paciente
			String sql = "INSERT INTO paciente (nombre, fecha_nacimiento, telefono, email, direccion, nif_nie) "
					+ "VALUES (?, ?, ?, ?, ?, ?)";
			long idPaciente;
			try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
				rellenarDatosPaciente(ps, paciente);
				ps.executeUpdate();
				try (ResultSet claves = ps.getGeneratedKeys()) {
					claves.next();
					idPaciente = claves.getLong(1);
				}
			}
			// 2. su historial (se crea siempre junto al paciente)
			Historial historial = paciente.getHistorial();
			long nHistorial;
			try (PreparedStatement ps = con.prepareStatement(
					"INSERT INTO historial (descripcion, id_paciente) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
				ps.setString(1, historial.getDescripcion());
				ps.setLong(2, idPaciente);
				ps.executeUpdate();
				try (ResultSet claves = ps.getGeneratedKeys()) {
					claves.next();
					nHistorial = claves.getLong(1);
				}
			}
			// 3. las alergias del historial (solo sus ids)
			insertarAlergias(con, nHistorial, historial);

			con.commit();
			paciente.setId(idPaciente);
			historial.setnHistorial(nHistorial);
			return true;
		} catch (SQLException e) {
			System.err.println("Error al guardar el paciente: " + e.getMessage());
			EmpleadoDAO.deshacer(con);
			return false;
		} finally {
			EmpleadoDAO.volverAutoCommit(con);
		}
	}

	// modifica paciente, historial y alergias en una transaccion
	public boolean actualizar(Paciente paciente) {
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return false;
		}
		try {
			con.setAutoCommit(false);
			String sql = "UPDATE paciente SET nombre = ?, fecha_nacimiento = ?, telefono = ?, email = ?, "
					+ "direccion = ?, nif_nie = ? WHERE id = ?";
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				rellenarDatosPaciente(ps, paciente);
				ps.setLong(7, paciente.getId());
				ps.executeUpdate();
			}
			Historial historial = paciente.getHistorial();
			try (PreparedStatement ps = con.prepareStatement(
					"UPDATE historial SET descripcion = ? WHERE n_historial = ?")) {
				ps.setString(1, historial.getDescripcion());
				ps.setLong(2, historial.getnHistorial());
				ps.executeUpdate();
			}
			// las alergias: borramos las que tenia y metemos las nuevas (mas sencillo que comparar)
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM historial_alergia WHERE n_historial = ?")) {
				ps.setLong(1, historial.getnHistorial());
				ps.executeUpdate();
			}
			insertarAlergias(con, historial.getnHistorial(), historial);
			con.commit();
			return true;
		} catch (SQLException e) {
			System.err.println("Error al modificar el paciente: " + e.getMessage());
			EmpleadoDAO.deshacer(con);
			return false;
		} finally {
			EmpleadoDAO.volverAutoCommit(con);
		}
	}

	// busca un paciente por id, null si no esta
	public Paciente buscarPorId(Long id) {
		List<String> parametros = new ArrayList<>();
		parametros.add(String.valueOf(id));
		List<Paciente> resultado = consultar(" AND p.id = ?", parametros);
		if (resultado.isEmpty()) {
			return null;
		}
		return resultado.get(0);
	}

	// busca filtrando por los campos que no esten vacios. nombre y email que lo contengan, telefono y nif exactos
	public List<Paciente> buscar(String nombre, String telefono, String email, String nifNie) {
		String filtros = "";// cada campo relleno añade su filtro
		List<String> parametros = new ArrayList<>();
		if (!nombre.isEmpty()) {
			filtros += " AND p.nombre LIKE ?";
			parametros.add("%" + nombre + "%");
		}
		if (!telefono.isEmpty()) {
			filtros += " AND p.telefono = ?";
			parametros.add(telefono);
		}
		if (!email.isEmpty()) {
			filtros += " AND p.email LIKE ?";
			parametros.add("%" + email + "%");
		}
		if (!nifNie.isEmpty()) {
			filtros += " AND p.nif_nie = ?";
			parametros.add(nifNie);
		}
		return consultar(filtros, parametros);
	}

	// ----------------------------- metodos privados -----------------------------

	// select de pacientes + historial con los filtros que le pasen
	private List<Paciente> consultar(String filtros, List<String> parametros) {
		List<Paciente> pacientes = new ArrayList<>();
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return pacientes;
		}
		// WHERE 1=1 siempre es verdad: asi todos los filtros pueden empezar por AND
		String sql = "SELECT p.id, p.nombre, p.fecha_nacimiento, p.telefono, p.email, p.direccion, p.nif_nie, "
				+ "h.n_historial, h.descripcion FROM paciente p JOIN historial h ON h.id_paciente = p.id "
				+ "WHERE 1=1" + filtros + " ORDER BY p.nombre, p.id";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			for (int i = 0; i < parametros.size(); i++) {
				ps.setString(i + 1, parametros.get(i));
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Historial historial = new Historial(rs.getLong("n_historial"), rs.getString("descripcion"));
					Paciente p = new Paciente(rs.getLong("id"), rs.getString("nombre"),
							rs.getDate("fecha_nacimiento").toLocalDate(), rs.getString("telefono"),
							rs.getString("email"), rs.getString("direccion"), rs.getString("nif_nie"), historial);
					pacientes.add(p);
				}
			}
			// para cada paciente cargamos los ids de sus alergias
			try (PreparedStatement psAl = con.prepareStatement(
					"SELECT id_alergia FROM historial_alergia WHERE n_historial = ? ORDER BY id_alergia")) {
				for (Paciente p : pacientes) {
					psAl.setLong(1, p.getHistorial().getnHistorial());
					try (ResultSet rs = psAl.executeQuery()) {
						while (rs.next()) {
							p.getHistorial().addAlergia(new Alergia(rs.getLong("id_alergia"), null, null));
						}
					}
				}
			}
		} catch (SQLException e) {
			System.err.println("Error al buscar pacientes: " + e.getMessage());
		}
		return pacientes;
	}

	// los 6 primeros ? de INSERT y UPDATE son los mismos datos del paciente
	private void rellenarDatosPaciente(PreparedStatement ps, Paciente p) throws SQLException {
		ps.setString(1, p.getNombre());
		ps.setDate(2, Date.valueOf(p.getFechaNacimiento()));// LocalDate -> java.sql.Date
		ps.setString(3, p.getTelefono());
		ps.setString(4, p.getEmail());
		ps.setString(5, p.getDireccion());
		ps.setString(6, p.getNifNie());
	}

	private void insertarAlergias(Connection con, long nHistorial, Historial historial) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement(
				"INSERT INTO historial_alergia (n_historial, id_alergia) VALUES (?, ?)")) {
			for (Alergia a : historial.getAlergias()) {
				ps.setLong(1, nHistorial);
				ps.setLong(2, a.getId());
				ps.executeUpdate();
			}
		}
	}
}
