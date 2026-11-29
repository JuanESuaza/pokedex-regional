package co.edu.unbosque.pokedexapi.entity;

/**
 * Representa un registro de la tabla pokemon. Cada especie puede tener varias
 * formas (normal, Alola, Galar, Mega...).
 */
public class Pokemon {

	/** Identificador de la forma. */
	private int idPokemon;
	/** Especie a la que pertenece. */
	private int idEspecie;
	/** Identificador de la forma (raichu-alola). */
	private String identificador;
	/** Altura en decímetros. */
	private int altura;
	/** Peso en hectogramos. */
	private int peso;
	/** Experiencia base que otorga. */
	private Integer experienciaBase;
	/** Indica si es la forma principal de la especie. */
	private boolean esFormaBase;

	/**
	 * Constructor vacío.
	 */
	public Pokemon() {
		super();
	}

	/**
	 * Constructor con todos los atributos.
	 */
	public Pokemon(int idPokemon, int idEspecie, String identificador, int altura, int peso, Integer experienciaBase,
			boolean esFormaBase) {
		super();
		this.idPokemon = idPokemon;
		this.idEspecie = idEspecie;
		this.identificador = identificador;
		this.altura = altura;
		this.peso = peso;
		this.experienciaBase = experienciaBase;
		this.esFormaBase = esFormaBase;
	}

	public int getIdPokemon() {
		return idPokemon;
	}

	public void setIdPokemon(int idPokemon) {
		this.idPokemon = idPokemon;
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

	public int getAltura() {
		return altura;
	}

	public void setAltura(int altura) {
		this.altura = altura;
	}

	public int getPeso() {
		return peso;
	}

	public void setPeso(int peso) {
		this.peso = peso;
	}

	public Integer getExperienciaBase() {
		return experienciaBase;
	}

	public void setExperienciaBase(Integer experienciaBase) {
		this.experienciaBase = experienciaBase;
	}

	public boolean isEsFormaBase() {
		return esFormaBase;
	}

	public void setEsFormaBase(boolean esFormaBase) {
		this.esFormaBase = esFormaBase;
	}
}