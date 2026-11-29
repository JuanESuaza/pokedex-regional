package co.edu.unbosque.pokedexapi.dto;

import java.util.List;

/**
 * Objeto de transferencia con la información resumida de un Pokémon,
 * usada en el listado principal de la Pokédex.
 */
public class PokemonResumenDTO {

	/** Número nacional. */
	private int idEspecie;
	/** Id de la forma base. */
	private int idPokemon;
	/** Nombre en español. */
	private String nombre;
	/** Ruta de la imagen normal. */
	private String imagen;
	/** Tipos de la forma base. */
	private List<TipoDTO> tipos;

	public PokemonResumenDTO() {
		super();
	}

	public int getIdEspecie() {
		return idEspecie;
	}

	public void setIdEspecie(int idEspecie) {
		this.idEspecie = idEspecie;
	}

	public int getIdPokemon() {
		return idPokemon;
	}

	public void setIdPokemon(int idPokemon) {
		this.idPokemon = idPokemon;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getImagen() {
		return imagen;
	}

	public void setImagen(String imagen) {
		this.imagen = imagen;
	}

	public List<TipoDTO> getTipos() {
		return tipos;
	}

	public void setTipos(List<TipoDTO> tipos) {
		this.tipos = tipos;
	}
}