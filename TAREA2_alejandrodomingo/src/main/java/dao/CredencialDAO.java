package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import modelo.Perfil;
import modelo.Sesion;

// dao de credencial: comprobar el login y si un usuario ya existe
public class CredencialDAO {

	// busca el usuario con esa contraseña, si esta devuelve su sesion y si no null
	public Sesion login(String usuario, String password) {
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return null;
		}
		String sql = "SELECT c.usuario, e.id, e.nombre, e.tipo FROM credencial c "
				+ "JOIN empleado e ON e.id = c.id_empleado WHERE c.usuario = ? AND c.password = ?";
		// con ? los datos van aparte y no hay inyeccion sql
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, usuario);
			ps.setString(2, password);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {// si hay una fila, las credenciales son correctas
					Perfil perfil = Perfil.valueOf(rs.getString("tipo"));
					return new Sesion(rs.getString("usuario"), rs.getString("nombre"), perfil, rs.getLong("id"));
				}
			}
		} catch (SQLException e) {
			System.err.println("Error al comprobar las credenciales: " + e.getMessage());
		}
		return null;// no coincide con nadie
	}

	// true si el usuario ya esta en la bd
	public boolean existeUsuario(String usuario) {
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return false;
		}
		String sql = "SELECT COUNT(*) FROM credencial WHERE usuario = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, usuario);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Error al buscar el usuario: " + e.getMessage());
		}
		return false;
	}
}
