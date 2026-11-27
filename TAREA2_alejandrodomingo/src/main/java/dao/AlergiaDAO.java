package dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import modelo.Alergia;

// dao de alergias, igual que en la tarea 1: un fichero .dat por alergia, nada de bd
public class AlergiaDAO {

	private static final Path rutaAlergias = Paths.get("src/main/resources/ficheros/alergias");

	public boolean guardar(Alergia alergia) {// guarda una alergia en su fichero binario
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

	public List<Alergia> leerTodas() {// lee todos los .dat y los devuelve ordenados por id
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
				alergias.add((Alergia) ois.readObject());
			} catch (IOException | ClassNotFoundException | ClassCastException e) {
				System.err.println("No se pudo leer " + f.getName() + ": " + e.getMessage());// seguimos con los demas
			}
		}
		alergias.sort(Comparator.comparing(Alergia::getId)); // orden ascendente por id
		return alergias;
	}

	public Alergia buscar(Long id) {// busca una alergia por su id, si no esta devuelve null
		for (Alergia a : leerTodas()) {
			if (a.getId().equals(id)) {
				return a;
			}
		}
		return null;
	}
}
