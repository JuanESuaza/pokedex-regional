package co.edu.unbosque.pokedexapi.dto;

import java.util.List;

/**
 * Objeto de transferencia genérico para respuestas paginadas.
 *
 * @param <T> tipo de los elementos de la página
 */
public class PaginaDTO<T> {

	/** Elementos de la página actual. */
	private List<T> contenido;
	/** Número de página (empieza en 0). */
	private int pagina;
	/** Cantidad de elementos por página. */
	private int tamanio;
	/** Total de elementos que cumplen el filtro. */
	private int totalElementos;
	/** Total de páginas. */
	private int totalPaginas;

	public PaginaDTO() {
		super();
	}

	public List<T> getContenido() {
		return contenido;
	}

	public void setContenido(List<T> contenido) {
		this.contenido = contenido;
	}

	public int getPagina() {
		return pagina;
	}

	public void setPagina(int pagina) {
		this.pagina = pagina;
	}

	public int getTamanio() {
		return tamanio;
	}

	public void setTamanio(int tamanio) {
		this.tamanio = tamanio;
	}

	public int getTotalElementos() {
		return totalElementos;
	}

	public void setTotalElementos(int totalElementos) {
		this.totalElementos = totalElementos;
	}

	public int getTotalPaginas() {
		return totalPaginas;
	}

	public void setTotalPaginas(int totalPaginas) {
		this.totalPaginas = totalPaginas;
	}
}