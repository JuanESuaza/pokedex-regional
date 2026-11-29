package co.edu.unbosque.pokedexapi.dto;

import java.util.List;

/**
 * Objeto de transferencia con toda la información de una especie para la vista
 * de detalle de la Pokédex.
 */
public class PokemonDetalleDTO {

	private int idEspecie;
	private String identificador;
	private String generacion;

	/** Género posible: Solo macho, Solo hembra, Macho y hembra o Sin género. */
	private String genero;
	private boolean esLegendario;
	private boolean esMitico;
	/** Nombres en español, inglés y japonés. */
	private List<NombreIdiomaDTO> nombres;
	/** Especie de la que evoluciona (puede ser null). */
	private EspecieRefDTO evolucionaDe;
	/** Especies a las que evoluciona. */
	private List<EspecieRefDTO> evolucionaA;
	/** Formas de la especie (normal, Alola, Mega...). */
	private List<FormaDTO> formas;
	/** Número en cada Pokédex regional. */
	private List<NumeroRegionalDTO> numerosRegionales;

	public PokemonDetalleDTO() {
		super();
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

	public String getGeneracion() {
		return generacion;
	}

	public void setGeneracion(String generacion) {
		this.generacion = generacion;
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

	public List<NombreIdiomaDTO> getNombres() {
		return nombres;
	}

	public void setNombres(List<NombreIdiomaDTO> nombres) {
		this.nombres = nombres;
	}

	public EspecieRefDTO getEvolucionaDe() {
		return evolucionaDe;
	}

	public void setEvolucionaDe(EspecieRefDTO evolucionaDe) {
		this.evolucionaDe = evolucionaDe;
	}

	public List<EspecieRefDTO> getEvolucionaA() {
		return evolucionaA;
	}

	public void setEvolucionaA(List<EspecieRefDTO> evolucionaA) {
		this.evolucionaA = evolucionaA;
	}

	public List<FormaDTO> getFormas() {
		return formas;
	}

	public void setFormas(List<FormaDTO> formas) {
		this.formas = formas;
	}

	public List<NumeroRegionalDTO> getNumerosRegionales() {
		return numerosRegionales;
	}

	public void setNumerosRegionales(List<NumeroRegionalDTO> numerosRegionales) {
		this.numerosRegionales = numerosRegionales;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}
}