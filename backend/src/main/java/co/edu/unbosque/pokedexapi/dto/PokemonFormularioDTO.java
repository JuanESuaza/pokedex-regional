package co.edu.unbosque.pokedexapi.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario para crear o editar un Pokémon desde la app. Las
 * anotaciones validan los datos antes de llegar a la base de datos.
 */
public class PokemonFormularioDTO {

	/** Número nacional. Al editar no se puede cambiar. */
	@NotNull(message = "El número es obligatorio")
	@Min(value = 1, message = "El número debe ser mayor a 0")
	@Max(value = 99999, message = "El número no puede pasar de 99999")
	private Integer idEspecie;

	@NotBlank(message = "El nombre en español es obligatorio")
	@Size(max = 60, message = "El nombre no puede pasar de 60 caracteres")
	private String nombre;

	@Size(max = 60, message = "El nombre en inglés no puede pasar de 60 caracteres")
	private String nombreIngles;

	@Size(max = 60, message = "El nombre en japonés no puede pasar de 60 caracteres")
	private String nombreJapones;

	@Size(max = 60, message = "La categoría no puede pasar de 60 caracteres")
	private String categoria;

	@Size(max = 500, message = "La descripción no puede pasar de 500 caracteres")
	private String descripcion;

	@NotNull(message = "La generación es obligatoria")
	private Integer idGeneracion;

	@NotNull(message = "El género es obligatorio")
	private Integer idGenero;

	@NotNull(message = "El tipo principal es obligatorio")
	private Integer idTipoPrincipal;

	/** Opcional: null si el Pokémon tiene un solo tipo. */
	private Integer idTipoSecundario;

	@NotNull(message = "La altura es obligatoria")
	@DecimalMin(value = "0.0", message = "La altura no puede ser negativa")
	@DecimalMax(value = "1000.0", message = "La altura no puede pasar de 1000 m")
	private Double alturaMetros;

	@NotNull(message = "El peso es obligatorio")
	@DecimalMin(value = "0.0", message = "El peso no puede ser negativo")
	@DecimalMax(value = "10000.0", message = "El peso no puede pasar de 10000 kg")
	private Double pesoKilogramos;

	private boolean esLegendario;
	private boolean esMitico;

	/** Regiones donde aparece (puede ser varias). */
	private List<Integer> idsRegion = new ArrayList<>();

	/** Opcional: número de la especie de la que evoluciona. */
	private Integer idPreevolucion;

	/** Opcional: link de una imagen en internet. */
	@Size(max = 200, message = "El link de la imagen no puede pasar de 200 caracteres")
	private String urlImagen;

	public PokemonFormularioDTO() {
		super();
	}

	public Integer getIdEspecie() {
		return idEspecie;
	}

	public void setIdEspecie(Integer idEspecie) {
		this.idEspecie = idEspecie;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getNombreIngles() {
		return nombreIngles;
	}

	public void setNombreIngles(String nombreIngles) {
		this.nombreIngles = nombreIngles;
	}

	public String getNombreJapones() {
		return nombreJapones;
	}

	public void setNombreJapones(String nombreJapones) {
		this.nombreJapones = nombreJapones;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Integer getIdGeneracion() {
		return idGeneracion;
	}

	public void setIdGeneracion(Integer idGeneracion) {
		this.idGeneracion = idGeneracion;
	}

	public Integer getIdGenero() {
		return idGenero;
	}

	public void setIdGenero(Integer idGenero) {
		this.idGenero = idGenero;
	}

	public Integer getIdTipoPrincipal() {
		return idTipoPrincipal;
	}

	public void setIdTipoPrincipal(Integer idTipoPrincipal) {
		this.idTipoPrincipal = idTipoPrincipal;
	}

	public Integer getIdTipoSecundario() {
		return idTipoSecundario;
	}

	public void setIdTipoSecundario(Integer idTipoSecundario) {
		this.idTipoSecundario = idTipoSecundario;
	}

	public Double getAlturaMetros() {
		return alturaMetros;
	}

	public void setAlturaMetros(Double alturaMetros) {
		this.alturaMetros = alturaMetros;
	}

	public Double getPesoKilogramos() {
		return pesoKilogramos;
	}

	public void setPesoKilogramos(Double pesoKilogramos) {
		this.pesoKilogramos = pesoKilogramos;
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

	public List<Integer> getIdsRegion() {
		return idsRegion;
	}

	public void setIdsRegion(List<Integer> idsRegion) {
		this.idsRegion = idsRegion;
	}

	public Integer getIdPreevolucion() {
		return idPreevolucion;
	}

	public void setIdPreevolucion(Integer idPreevolucion) {
		this.idPreevolucion = idPreevolucion;
	}

	public String getUrlImagen() {
		return urlImagen;
	}

	public void setUrlImagen(String urlImagen) {
		this.urlImagen = urlImagen;
	}
}