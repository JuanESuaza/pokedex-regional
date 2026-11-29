package co.edu.unbosque.pokedexapi.dto;

/**
 * Objeto de transferencia con la información de una región.
 */
public class RegionDTO {

	private int idRegion;
	private String nombre;

	public RegionDTO() {
		super();
	}

	public int getIdRegion() {
		return idRegion;
	}

	public void setIdRegion(int idRegion) {
		this.idRegion = idRegion;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
}