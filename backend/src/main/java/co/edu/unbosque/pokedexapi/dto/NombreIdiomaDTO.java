package co.edu.unbosque.pokedexapi.dto;

/**
 * Nombre, categoría y descripción de una especie en un idioma.
 */
public class NombreIdiomaDTO {

	private String codigoIdioma;
	private String idioma;
	private String nombre;
	private String categoria;
	private String descripcion;

	public NombreIdiomaDTO() {
		super();
	}

	public NombreIdiomaDTO(String codigoIdioma, String idioma, String nombre, String categoria,
			String descripcion) {
		super();
		this.codigoIdioma = codigoIdioma;
		this.idioma = idioma;
		this.nombre = nombre;
		this.categoria = categoria;
		this.descripcion = descripcion;
	}

	public String getCodigoIdioma() {
		return codigoIdioma;
	}

	public void setCodigoIdioma(String codigoIdioma) {
		this.codigoIdioma = codigoIdioma;
	}

	public String getIdioma() {
		return idioma;
	}

	public void setIdioma(String idioma) {
		this.idioma = idioma;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
}