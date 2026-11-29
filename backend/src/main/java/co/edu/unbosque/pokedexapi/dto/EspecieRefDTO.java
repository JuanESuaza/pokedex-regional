package co.edu.unbosque.pokedexapi.dto;

/**
 * Referencia corta a una especie, usada para mostrar evoluciones.
 */
public class EspecieRefDTO {

	private int idEspecie;
	private String nombre;
	private String imagen;

	public EspecieRefDTO() {
		super();
	}

	public EspecieRefDTO(int idEspecie, String nombre, String imagen) {
		super();
		this.idEspecie = idEspecie;
		this.nombre = nombre;
		this.imagen = imagen;
	}

	public int getIdEspecie() {
		return idEspecie;
	}

	public void setIdEspecie(int idEspecie) {
		this.idEspecie = idEspecie;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getImagen() {
		return imagen;
	}

	public void setImagen(String imagen) {
		this.imagen = imagen;
	}
}