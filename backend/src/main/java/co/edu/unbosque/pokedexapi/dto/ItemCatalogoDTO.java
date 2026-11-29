package co.edu.unbosque.pokedexapi.dto;

/**
 * Elemento genérico de un catálogo (id + nombre). Se usa para llenar las listas
 * desplegables del front: géneros, generaciones y ataques.
 */
public class ItemCatalogoDTO {

	private int id;
	private String nombre;

	public ItemCatalogoDTO() {
		super();
	}

	public ItemCatalogoDTO(int id, String nombre) {
		super();
		this.id = id;
		this.nombre = nombre;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
}