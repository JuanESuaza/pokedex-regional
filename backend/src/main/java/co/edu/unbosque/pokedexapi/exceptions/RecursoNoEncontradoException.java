package co.edu.unbosque.pokedexapi.exceptions;

/**
 * Excepción lanzada cuando se busca un Pokémon, tipo o región
 * que no existe en la base de datos.
 */
public class RecursoNoEncontradoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public RecursoNoEncontradoException(String msg) {
		super(msg);
	}
}