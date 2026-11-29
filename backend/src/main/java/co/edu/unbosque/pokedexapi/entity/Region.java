package co.edu.unbosque.pokedexapi.entity;

/**
 * Representa un registro de la tabla region (Kanto, Johto, Hoenn...).
 */
public class Region {

	/** Identificador de la región. */
	private int idRegion;
	/** Identificador en inglés. */
	private String identificador;
	/** Nombre de la región. */
	private String nombre;

	/**
	 * Constructor vacío.
	 */
	public Region() {
		super();
	}

	/**
	 * Constructor con todos los atributos.
	 */
	public Region(int idRegion, String identificador, String nombre) {
		super();
		this.idRegion = idRegion;
		this.identificador = identificador;
		this.nombre = nombre;
	}

	public int getIdRegion() {
		return idRegion;
	}

	public void setIdRegion(int idRegion) {
		this.idRegion = idRegion;
	}

	public String getIdentificador() {
		return identificador;
	}

	public void setIdentificador(String identificador) {
		this.identificador = identificador;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
}