package co.edu.unbosque.pokedexapi.dto;

/**
 * Estadística base de una forma (PS, Ataque, Defensa...).
 */
public class EstadisticaDTO {

	private String nombre;
	private int valorBase;

	public EstadisticaDTO() {
		super();
	}

	public EstadisticaDTO(String nombre, int valorBase) {
		super();
		this.nombre = nombre;
		this.valorBase = valorBase;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getValorBase() {
		return valorBase;
	}

	public void setValorBase(int valorBase) {
		this.valorBase = valorBase;
	}
}