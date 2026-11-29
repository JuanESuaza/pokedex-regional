package co.edu.unbosque.pokedexapi.dto;

/**
 * Objeto de transferencia con la información de un tipo que se envía al front.
 */
public class TipoDTO {

	private int idTipo;
	private String identificador;
	private String nombre;

	public TipoDTO() {
		super();
	}

	public int getIdTipo() {
		return idTipo;
	}

	public void setIdTipo(int idTipo) {
		this.idTipo = idTipo;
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