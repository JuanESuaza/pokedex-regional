package co.edu.unbosque.pokedexapi.dto;

/**
 * Archivo multimedia de una forma: imagen (normal/shiny) o sonido (grito).
 */
public class MultimediaDTO {

	/** Variante (Normal, Shiny) o tipo de sonido (Grito actual, Grito clásico). */
	private String tipo;
	/** Ruta del archivo. */
	private String ruta;

	public MultimediaDTO() {
		super();
	}

	public MultimediaDTO(String tipo, String ruta) {
		super();
		this.tipo = tipo;
		this.ruta = ruta;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getRuta() {
		return ruta;
	}

	public void setRuta(String ruta) {
		this.ruta = ruta;
	}
}