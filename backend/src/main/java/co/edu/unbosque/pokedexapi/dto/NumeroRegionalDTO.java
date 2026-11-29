package co.edu.unbosque.pokedexapi.dto;

/**
 * Número que tiene una especie en la Pokédex de una subregión.
 */
public class NumeroRegionalDTO {

	private String region;
	private String subregion;
	private int numero;

	public NumeroRegionalDTO() {
		super();
	}

	public NumeroRegionalDTO(String region, String subregion, int numero) {
		super();
		this.region = region;
		this.subregion = subregion;
		this.numero = numero;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getSubregion() {
		return subregion;
	}

	public void setSubregion(String subregion) {
		this.subregion = subregion;
	}

	public int getNumero() {
		return numero;
	}

	public void setNumero(int numero) {
		this.numero = numero;
	}
}