package co.edu.unbosque.pokedexapi.dto;

/**
 * Ataque que puede aprender una forma del Pokémon.
 */
public class MovimientoDTO {

	private int idMovimiento;
	private String nombre;
	private TipoDTO tipo;
	/** Físico, Especial o Estado. */
	private String clase;
	/** Null si el ataque no hace daño. */
	private Integer potencia;
	private Integer pp;
	/** Null si el ataque nunca falla. */
	private Integer precision;
	/** Por nivel, MT/MO, huevo, tutor... */
	private String metodo;
	/** Solo aplica si se aprende por nivel. */
	private Integer nivel;

	public MovimientoDTO() {
		super();
	}

	public int getIdMovimiento() {
		return idMovimiento;
	}

	public void setIdMovimiento(int idMovimiento) {
		this.idMovimiento = idMovimiento;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public TipoDTO getTipo() {
		return tipo;
	}

	public void setTipo(TipoDTO tipo) {
		this.tipo = tipo;
	}

	public String getClase() {
		return clase;
	}

	public void setClase(String clase) {
		this.clase = clase;
	}

	public Integer getPotencia() {
		return potencia;
	}

	public void setPotencia(Integer potencia) {
		this.potencia = potencia;
	}

	public Integer getPp() {
		return pp;
	}

	public void setPp(Integer pp) {
		this.pp = pp;
	}

	public Integer getPrecision() {
		return precision;
	}

	public void setPrecision(Integer precision) {
		this.precision = precision;
	}

	public String getMetodo() {
		return metodo;
	}

	public void setMetodo(String metodo) {
		this.metodo = metodo;
	}

	public Integer getNivel() {
		return nivel;
	}

	public void setNivel(Integer nivel) {
		this.nivel = nivel;
	}
}