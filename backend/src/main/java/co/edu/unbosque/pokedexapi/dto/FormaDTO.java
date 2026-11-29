package co.edu.unbosque.pokedexapi.dto;

import java.util.List;

/**
 * Objeto de transferencia con los datos de una forma del Pokémon.
 */
public class FormaDTO {

	private int idPokemon;
	private String identificador;
	private boolean esFormaBase;
	/** Altura en metros (en la BD está en decímetros). */
	private double alturaMetros;
	/** Peso en kilogramos (en la BD está en hectogramos). */
	private double pesoKilogramos;
	private Integer experienciaBase;
	private List<TipoDTO> tipos;
	private List<EstadisticaDTO> estadisticas;
	private List<MultimediaDTO> imagenes;
	private List<MultimediaDTO> sonidos;

	/** Habilidades de la forma. */
	private List<HabilidadDTO> habilidades;

	public FormaDTO() {
		super();
	}

	public int getIdPokemon() {
		return idPokemon;
	}

	public void setIdPokemon(int idPokemon) {
		this.idPokemon = idPokemon;
	}

	public String getIdentificador() {
		return identificador;
	}

	public void setIdentificador(String identificador) {
		this.identificador = identificador;
	}

	public boolean isEsFormaBase() {
		return esFormaBase;
	}

	public void setEsFormaBase(boolean esFormaBase) {
		this.esFormaBase = esFormaBase;
	}

	public double getAlturaMetros() {
		return alturaMetros;
	}

	public void setAlturaMetros(double alturaMetros) {
		this.alturaMetros = alturaMetros;
	}

	public double getPesoKilogramos() {
		return pesoKilogramos;
	}

	public void setPesoKilogramos(double pesoKilogramos) {
		this.pesoKilogramos = pesoKilogramos;
	}

	public Integer getExperienciaBase() {
		return experienciaBase;
	}

	public void setExperienciaBase(Integer experienciaBase) {
		this.experienciaBase = experienciaBase;
	}

	public List<TipoDTO> getTipos() {
		return tipos;
	}

	public void setTipos(List<TipoDTO> tipos) {
		this.tipos = tipos;
	}

	public List<EstadisticaDTO> getEstadisticas() {
		return estadisticas;
	}

	public void setEstadisticas(List<EstadisticaDTO> estadisticas) {
		this.estadisticas = estadisticas;
	}

	public List<MultimediaDTO> getImagenes() {
		return imagenes;
	}

	public void setImagenes(List<MultimediaDTO> imagenes) {
		this.imagenes = imagenes;
	}

	public List<MultimediaDTO> getSonidos() {
		return sonidos;
	}

	public void setSonidos(List<MultimediaDTO> sonidos) {
		this.sonidos = sonidos;
	}

	public List<HabilidadDTO> getHabilidades() {
		return habilidades;
	}

	public void setHabilidades(List<HabilidadDTO> habilidades) {
		this.habilidades = habilidades;
	}
}