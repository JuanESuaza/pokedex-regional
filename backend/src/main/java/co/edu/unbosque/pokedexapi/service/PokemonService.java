package co.edu.unbosque.pokedexapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import co.edu.unbosque.pokedexapi.dto.FormaDTO;
import co.edu.unbosque.pokedexapi.dto.MovimientoDTO;
import co.edu.unbosque.pokedexapi.dto.PaginaDTO;
import co.edu.unbosque.pokedexapi.dto.PokemonDetalleDTO;
import co.edu.unbosque.pokedexapi.dto.PokemonResumenDTO;
import co.edu.unbosque.pokedexapi.dto.TipoDTO;
import co.edu.unbosque.pokedexapi.entity.Especie;
import co.edu.unbosque.pokedexapi.entity.Pokemon;
import co.edu.unbosque.pokedexapi.entity.Tipo;
import co.edu.unbosque.pokedexapi.exceptions.RecursoNoEncontradoException;
import co.edu.unbosque.pokedexapi.repository.MovimientoRepository;
import co.edu.unbosque.pokedexapi.repository.PokemonRepository;

/**
 * Servicio con la lógica de negocio de la Pokédex: arma el listado paginado, el
 * detalle completo de una especie y la lista de ataques.
 */
@Service
public class PokemonService {

	/** Tamaño máximo de página permitido. */
	private static final int TAMANIO_MAXIMO = 100;

	private final PokemonRepository pokemonRepo;
	private final MovimientoRepository movimientoRepo;
	private final ModelMapper modelMap;

	public PokemonService(PokemonRepository pokemonRepo, MovimientoRepository movimientoRepo, ModelMapper modelMap) {
		super();
		this.pokemonRepo = pokemonRepo;
		this.movimientoRepo = movimientoRepo;
		this.modelMap = modelMap;
	}

	/**
	 * Lista una página de Pokémon con sus tipos, aplicando los filtros.
	 *
	 * @param busqueda     texto o número a buscar (opcional)
	 * @param idTipo       filtro por tipo (opcional)
	 * @param idsRegion    filtro por una o varias regiones (opcional)
	 * @param idGenero     filtro por género (opcional)
	 * @param idMovimiento filtro por ataque (opcional)
	 * @param pagina       número de página (empieza en 0)
	 * @param tamanio      cantidad por página
	 * @return página de resultados
	 */
	public PaginaDTO<PokemonResumenDTO> listar(String busqueda, Integer idTipo, List<Integer> idsRegion,
			Integer idGenero, Integer idMovimiento, int pagina, int tamanio) {
		int paginaValida = Math.max(pagina, 0);
		int tamanioValido = Math.min(Math.max(tamanio, 1), TAMANIO_MAXIMO);

		List<PokemonResumenDTO> contenido = pokemonRepo.findPagina(busqueda, idTipo, idsRegion, idGenero, idMovimiento,
				paginaValida, tamanioValido);
		int total = pokemonRepo.contar(busqueda, idTipo, idsRegion, idGenero, idMovimiento);

		// Se cargan los tipos de toda la página en una sola consulta
		List<Integer> ids = contenido.stream().map(PokemonResumenDTO::getIdPokemon).toList();
		Map<Integer, List<TipoDTO>> tiposPorPokemon = new HashMap<>();
		for (Object[] fila : pokemonRepo.findTiposDeVarios(ids)) {
			int idPokemon = (Integer) fila[0];
			TipoDTO tipo = modelMap.map((Tipo) fila[1], TipoDTO.class);
			tiposPorPokemon.computeIfAbsent(idPokemon, k -> new ArrayList<>()).add(tipo);
		}
		contenido.forEach(p -> p.setTipos(tiposPorPokemon.getOrDefault(p.getIdPokemon(), new ArrayList<>())));

		PaginaDTO<PokemonResumenDTO> respuesta = new PaginaDTO<>();
		respuesta.setContenido(contenido);
		respuesta.setPagina(paginaValida);
		respuesta.setTamanio(tamanioValido);
		respuesta.setTotalElementos(total);
		respuesta.setTotalPaginas((int) Math.ceil((double) total / tamanioValido));
		return respuesta;
	}

	/**
	 * Arma el detalle completo de una especie.
	 *
	 * @param idEspecie número nacional
	 * @return detalle de la especie
	 */
	public PokemonDetalleDTO obtenerDetalle(int idEspecie) {
		Especie especie = pokemonRepo.findEspecieById(idEspecie).orElseThrow(
				() -> new RecursoNoEncontradoException("No existe un Pokémon con el número: " + idEspecie));

		PokemonDetalleDTO detalle = new PokemonDetalleDTO();
		detalle.setIdEspecie(especie.getIdEspecie());
		detalle.setIdentificador(especie.getIdentificador());
		detalle.setGeneracion(pokemonRepo.findNombreGeneracion(especie.getIdGeneracion()));
		detalle.setGenero(pokemonRepo.findNombreGenero(especie.getIdGenero()));
		detalle.setEsLegendario(especie.isEsLegendario());
		detalle.setEsMitico(especie.isEsMitico());
		detalle.setNombres(pokemonRepo.findNombres(idEspecie));

		detalle.setEvolucionaDe(pokemonRepo.findPreevolucion(idEspecie).orElse(null));
		detalle.setEvolucionaA(pokemonRepo.findEvolucionesSiguientes(idEspecie));

		List<FormaDTO> formas = new ArrayList<>();
		for (Pokemon pokemon : pokemonRepo.findFormas(idEspecie)) {
			formas.add(convertirForma(pokemon));
		}
		detalle.setFormas(formas);
		detalle.setNumerosRegionales(pokemonRepo.findNumerosRegionales(idEspecie));
		return detalle;
	}

	/**
	 * Convierte la entidad Pokemon en FormaDTO: pasa la altura de decímetros a
	 * metros, el peso de hectogramos a kilogramos y agrega tipos, estadísticas,
	 * habilidades, imágenes y sonidos.
	 */
	private FormaDTO convertirForma(Pokemon pokemon) {
		int id = pokemon.getIdPokemon();
		FormaDTO forma = new FormaDTO();
		forma.setIdPokemon(id);
		forma.setIdentificador(pokemon.getIdentificador());
		forma.setEsFormaBase(pokemon.isEsFormaBase());
		forma.setAlturaMetros(pokemon.getAltura() / 10.0);
		forma.setPesoKilogramos(pokemon.getPeso() / 10.0);
		forma.setExperienciaBase(pokemon.getExperienciaBase());
		forma.setTipos(pokemonRepo.findTipos(id).stream().map(t -> modelMap.map(t, TipoDTO.class)).toList());
		forma.setEstadisticas(pokemonRepo.findEstadisticas(id));
		forma.setHabilidades(pokemonRepo.findHabilidades(id));
		forma.setImagenes(pokemonRepo.findImagenes(id));
		forma.setSonidos(pokemonRepo.findSonidos(id));
		return forma;
	}

	/**
	 * Lista los ataques que puede aprender una forma.
	 *
	 * @param idPokemon id de la forma
	 * @return lista de ataques
	 */
	public List<MovimientoDTO> listarMovimientos(int idPokemon) {
		if (!pokemonRepo.existePokemon(idPokemon)) {
			throw new RecursoNoEncontradoException("No existe una forma de Pokémon con el id: " + idPokemon);
		}
		return movimientoRepo.findByPokemon(idPokemon);
	}
}