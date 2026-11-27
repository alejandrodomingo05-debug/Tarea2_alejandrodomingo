package servicio;

import java.util.List;

import dao.CredencialDAO;
import dao.EmpleadoDAO;
import dao.EspecialidadDAO;
import modelo.Cirujano;
import modelo.Empleado;
import modelo.Enfermero;
import modelo.Especialidad;
import modelo.Secretario;

// CU2 alta de empleado y CU6 ficha del cirujano
public class EmpleadoServicio {

	private EmpleadoDAO empleadoDAO = new EmpleadoDAO();
	private CredencialDAO credencialDAO = new CredencialDAO();
	private EspecialidadDAO especialidadDAO = new EspecialidadDAO();

	// el usuario esta ocupado si es el del admin o ya esta en la BD
	public boolean existeUsuario(String usuario) {
		return usuario.equals(SesionServicio.usuarioAdmin()) || credencialDAO.existeUsuario(usuario);
	}

	public boolean existeNif(String nifNie) {
		return empleadoDAO.existeNif(nifNie);
	}

	public List<Especialidad> listarEspecialidades() {
		return especialidadDAO.listar();
	}

	// alta del empleado, null si va bien o el error. volvemos a validar todo por si acaso antes de guardar
	public String alta(Empleado empleado, String usuario, String password) {
		String error = Validador.validarCredencial(usuario, "usuario");
		if (error != null) {
			return error;
		}
		error = Validador.validarCredencial(password, "contraseña");
		if (error != null) {
			return error;
		}
		if (existeUsuario(usuario)) {
			return "El usuario '" + usuario + "' ya existe";
		}
		error = validarDatosPersonales(empleado);
		if (error != null) {
			return error;
		}
		if (existeNif(empleado.getNifNie())) {
			return "Ya hay un empleado con el NIF/NIE " + empleado.getNifNie();
		}
		error = validarDatosPuesto(empleado);
		if (error != null) {
			return error;
		}
		if (!empleadoDAO.insertar(empleado, usuario, password)) {
			return "No se ha podido guardar el empleado en la base de datos";
		}
		return null;
	}

	// CU6: datos del cirujano con sus especialidades (null si no existe)
	public Cirujano fichaCirujano(Long idEmpleado) {
		if (idEmpleado == null) {
			return null;
		}
		return empleadoDAO.buscarCirujano(idEmpleado);
	}

	private String validarDatosPersonales(Empleado e) {
		String error = Validador.validarTexto(e.getNombre(), "nombre", 100);
		if (error != null) {
			return error;
		}
		error = Validador.validarTelefono(e.getTelefono());
		if (error != null) {
			return error;
		}
		error = Validador.validarEmail(e.getEmail());
		if (error != null) {
			return error;
		}
		error = Validador.validarNif(e.getNifNie());
		if (error != null) {
			return error;
		}
		error = Validador.validarTexto(e.getDireccion(), "direccion", 150);
		return error;
	}

	private String validarDatosPuesto(Empleado e) {
		if (e instanceof Secretario && ((Secretario) e).getAniosExperiencia() < 0) {
			return "Los años de experiencia no pueden ser negativos";
		}
		if (e instanceof Enfermero && ((Enfermero) e).getCategoria() == null) {
			return "La categoria debe ser A, B o C";
		}
		if (e instanceof Cirujano && ((Cirujano) e).getEspecialidades().isEmpty()) {
			return "Un cirujano debe tener al menos una especialidad";
		}
		return null;
	}
}
