package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import modelo.Especialidad;

// dao de las especialidades (las 8 fijas del enunciado)
public class EspecialidadDAO {

	// Devuelve todas las especialidades ordenadas por id
	public List<Especialidad> listar() {
		List<Especialidad> especialidades = new ArrayList<>();
		Connection con = ConexionBD.getConexion();
		if (con == null) {
			return especialidades;
		}
		String sql = "SELECT id, nombre FROM especialidad ORDER BY id";
		try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				especialidades.add(new Especialidad(rs.getLong("id"), rs.getString("nombre")));
			}
		} catch (SQLException e) {
			System.err.println("Error al leer las especialidades: " + e.getMessage());
		}
		return especialidades;
	}
}
