package co.edu.unbosque.pokedexapi.dto;

/**
 * Habilidad que puede tener una forma del Pokémon.
 */
public class HabilidadDTO {

	private String nombre;
	/** Indica si es la habilidad oculta. */
	private boolean esOculta;

	public HabilidadDTO() {
		super();
	}

	public HabilidadDTO(String nombre, boolean esOculta) {
		super();
		this.nombre = nombre;
		this.esOculta = esOculta;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public boolean isEsOculta() {
		return esOculta;
	}

	public void setEsOculta(boolean esOculta) {
		this.esOculta = esOculta;
	}
}