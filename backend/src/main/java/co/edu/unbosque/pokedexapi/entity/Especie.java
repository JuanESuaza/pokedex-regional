package co.edu.unbosque.pokedexapi.entity;

/**
 * Representa un registro de la tabla especie. Cada especie es una entrada de la
 * Pokédex (su id es el número nacional).
 */
public class Especie {

	/** Número nacional de la especie. */
	private int idEspecie;
	/** Identificador en inglés (pikachu). */
	private String identificador;
	/** Generación en la que apareció. */
	private int idGeneracion;
	/** Género posible (FK a la tabla genero). */
	private int idGenero;
	/** Indica si es legendario. */
	private boolean esLegendario;
	/** Indica si es mítico. */
	private boolean esMitico;

	/**
	 * Constructor vacío.
	 */
	public Especie() {
		super();
	}

	/**
	 * Constructor con todos los atributos.
	 */
	public Especie(int idEspecie, String identificador, int idGeneracion, int idGenero, boolean esLegendario,
			boolean esMitico) {
		super();
		this.idEspecie = idEspecie;
		this.identificador = identificador;
		this.idGeneracion = idGeneracion;
		this.idGenero = idGenero;
		this.esLegendario = esLegendario;
		this.esMitico = esMitico;
	}

	public int getIdEspecie() {
		return idEspecie;
	}

	public void setIdEspecie(int idEspecie) {
		this.idEspecie = idEspecie;
	}

	public String getIdentificador() {
		return identificador;
	}

	public void setIdentificador(String identificador) {
		this.identificador = identificador;
	}

	public int getIdGeneracion() {
		return idGeneracion;
	}

	public void setIdGeneracion(int idGeneracion) {
		this.idGeneracion = idGeneracion;
	}

	public int getIdGenero() {
		return idGenero;
	}

	public void setIdGenero(int idGenero) {
		this.idGenero = idGenero;
	}

	public boolean isEsLegendario() {
		return esLegendario;
	}

	public void setEsLegendario(boolean esLegendario) {
		this.esLegendario = esLegendario;
	}

	public boolean isEsMitico() {
		return esMitico;
	}

	public void setEsMitico(boolean esMitico) {
		this.esMitico = esMitico;
	}
}