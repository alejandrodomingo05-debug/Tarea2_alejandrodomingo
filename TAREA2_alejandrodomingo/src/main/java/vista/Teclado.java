package vista;

import java.util.InputMismatchException;
import java.util.Scanner;

// lectura por teclado para todas las pantallas, un solo scanner
public class Teclado {

	public static Scanner sc = new Scanner(System.in);

	public static int leerOpcion() {
		System.out.println("Introduce la opción deseada ");
		try {
			int opcion = sc.nextInt();
			sc.nextLine();// se come el Enter que deja nextInt
			return opcion;
		} catch (InputMismatchException e) {
			sc.nextLine();// se come lo que escribio mal para que no se quede atascado
			return 100;
		}
	}

	public static String leerTexto(String mensaje) {// muestra el mensaje y devuelve lo escrito sin espacios a los lados
		System.out.println(mensaje);
		return sc.nextLine().trim();
	}

	public static boolean confirmar(String mensaje) {// true solo si responde S o s
		System.out.println(mensaje + " (S/N)");
		return sc.nextLine().trim().equalsIgnoreCase("S");
	}
}
