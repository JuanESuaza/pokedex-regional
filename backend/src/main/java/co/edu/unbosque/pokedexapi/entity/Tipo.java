package co.edu.unbosque.pokedexapi.entity;

import java.util.Objects;

/**
 * Representa un registro de la tabla tipo (Fuego, Agua, Planta...).
 */
public class Tipo {

	/** Identificador del tipo. */
	private int idTipo;
	/** Identificador en inglés (fire, water...). */
	private String identificador;
	/** Nombre en español. */
	private String nombre;

	public Tipo() {
		super();
	}

	public Tipo(int idTipo, String identificador, String nombre) {
		super();
		this.idTipo = idTipo;
		this.identificador = identificador;
		this.nombre = nombre;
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

	@Override
	public int hashCode() {
		return Objects.hash(idTipo, identificador, nombre);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		Tipo other = (Tipo) obj;
		return idTipo == other.idTipo && Objects.equals(identificador, other.identificador)
				&& Objects.equals(nombre, other.nombre);
	}
}