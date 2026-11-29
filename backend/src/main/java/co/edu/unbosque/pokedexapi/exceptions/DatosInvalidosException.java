package co.edu.unbosque.pokedexapi.exceptions;

/**
 * Excepción lanzada cuando los datos enviados no cumplen una regla del negocio,
 * por ejemplo dos tipos iguales o una evolución de sí mismo.
 */
public class DatosInvalidosException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public DatosInvalidosException(String msg) {
		super(msg);
	}
}