package co.edu.unbosque.pokedexapi.exceptions;

/**
 * Excepción lanzada cuando se intenta crear un registro que ya existe, por
 * ejemplo un Pokémon con un número nacional que ya está ocupado.
 */
public class RecursoDuplicadoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public RecursoDuplicadoException(String msg) {
		super(msg);
	}
}