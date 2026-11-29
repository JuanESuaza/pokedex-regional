package co.edu.unbosque.pokedexapi.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import co.edu.unbosque.pokedexapi.dto.EspecieRefDTO;
import co.edu.unbosque.pokedexapi.dto.EstadisticaDTO;
import co.edu.unbosque.pokedexapi.dto.HabilidadDTO;
import co.edu.unbosque.pokedexapi.dto.MultimediaDTO;
import co.edu.unbosque.pokedexapi.dto.NombreIdiomaDTO;
import co.edu.unbosque.pokedexapi.dto.NumeroRegionalDTO;
import co.edu.unbosque.pokedexapi.dto.PokemonResumenDTO;
import co.edu.unbosque.pokedexapi.entity.Especie;
import co.edu.unbosque.pokedexapi.entity.Pokemon;
import co.edu.unbosque.pokedexapi.entity.Tipo;

/**
 * Repositorio encargado de consultar la información de los Pokémon usando
 * JdbcTemplate y sentencias SQL escritas a mano (sin ORM).
 *
 * Las consultas que leen una sola tabla devuelven entidades; las que unen
 * varias tablas (JOIN) devuelven directamente objetos DTO.
 */
@Repository
public class PokemonRepository {

	private final JdbcTemplate jdbc;

	/** Convierte una fila de la tabla especie en un objeto Especie. */
	private final RowMapper<Especie> especieMapper = (rs, numFila) -> new Especie(rs.getInt("id_especie"),
			rs.getString("identificador"), rs.getInt("id_generacion"), rs.getInt("id_genero"),
			rs.getBoolean("es_legendario"), rs.getBoolean("es_mitico"));

	/** Convierte una fila de la tabla pokemon en un objeto Pokemon. */
	private final RowMapper<Pokemon> pokemonMapper = (rs, numFila) -> new Pokemon(rs.getInt("id_pokemon"),
			rs.getInt("id_especie"), rs.getString("identificador"), rs.getInt("altura"), rs.getInt("peso"),
			rs.getObject("experiencia_base", Integer.class), rs.getBoolean("es_forma_base"));

	/** Convierte una fila en una referencia corta de especie. */
	private final RowMapper<EspecieRefDTO> especieRefMapper = (rs,
			numFila) -> new EspecieRefDTO(rs.getInt("id_especie"), rs.getString("nombre"), rs.getString("imagen"));

	public PokemonRepository(JdbcTemplate jdbc) {
		super();
		this.jdbc = jdbc;
	}

	// ------------------------------------------------------------------
	// LISTADO PAGINADO CON FILTROS
	// ------------------------------------------------------------------

	/**
	 * Construye la parte FROM + WHERE que comparten el listado y el conteo.
	 * Consulta la vista v_pokemon_resumen y solo agrega los filtros que vienen con
	 * valor. Todos los valores van con ? (consulta parametrizada).
	 *
	 * @param busqueda     nombre (en cualquier idioma) o número a buscar
	 * @param idTipo       filtro por tipo (puede ser null)
	 * @param idsRegion    filtro por una o varias regiones (puede ser vacía)
	 * @param idGenero     filtro por género (puede ser null)
	 * @param idMovimiento filtro por ataque (puede ser null)
	 * @param parametros   lista donde se agregan los valores de los ?
	 * @return fragmento SQL
	 */
	private String construirFiltro(String busqueda, Integer idTipo, List<Integer> idsRegion, Integer idGenero,
			Integer idMovimiento, List<Object> parametros) {
		StringBuilder sql = new StringBuilder(" FROM v_pokemon_resumen v WHERE 1 = 1");

		if (busqueda != null && !busqueda.isBlank()) {
			String texto = busqueda.trim();
			if (texto.matches("\\d+")) {
				// Si escriben un número se busca por número nacional
				sql.append(" AND v.id_especie = ?");
				parametros.add(Integer.parseInt(texto));
			} else {
				// Nombres que EMPIEZAN por el texto, en español, inglés o japonés
				// (así se aprovecha el índice idx_especie_idioma_nombre)
				sql.append("""
						 AND EXISTS (SELECT 1 FROM especie_idioma b
						             WHERE b.id_especie = v.id_especie AND b.nombre LIKE ?)
						""");
				parametros.add(texto + "%");
			}
		}
		if (idTipo != null) {
			sql.append("""
					 AND EXISTS (SELECT 1 FROM pokemon_tipo pt
					             WHERE pt.id_pokemon = v.id_pokemon AND pt.id_tipo = ?)
					""");
			parametros.add(idTipo);
		}
		if (idsRegion != null && !idsRegion.isEmpty()) {
			// Varias regiones a la vez con IN (?, ?, ...)
			String marcadores = String.join(", ", Collections.nCopies(idsRegion.size(), "?"));
			sql.append("""
					 AND EXISTS (SELECT 1 FROM especie_subregion es
					             JOIN subregion s ON s.id_subregion = es.id_subregion
					             WHERE es.id_especie = v.id_especie AND s.id_region IN (%s))
					""".formatted(marcadores));
			parametros.addAll(idsRegion);
		}
		if (idGenero != null) {
			sql.append(" AND v.id_genero = ?");
			parametros.add(idGenero);
		}
		if (idMovimiento != null) {
			// Cualquier forma de la especie que pueda aprender el ataque
			sql.append("""
					 AND EXISTS (SELECT 1 FROM pokemon_movimiento pm
					             JOIN pokemon f ON f.id_pokemon = pm.id_pokemon
					             WHERE f.id_especie = v.id_especie AND pm.id_movimiento = ?)
					""");
			parametros.add(idMovimiento);
		}
		return sql.toString();
	}

	/**
	 * Lista una página de Pokémon (forma base) aplicando los filtros.
	 *
	 * @return lista de resúmenes sin tipos (los tipos se cargan aparte)
	 */
	public List<PokemonResumenDTO> findPagina(String busqueda, Integer idTipo, List<Integer> idsRegion,
			Integer idGenero, Integer idMovimiento, int pagina, int tamanio) {
		List<Object> parametros = new ArrayList<>();
		String sql = "SELECT v.id_especie, v.id_pokemon, v.nombre, v.imagen"
				+ construirFiltro(busqueda, idTipo, idsRegion, idGenero, idMovimiento, parametros)
				+ " ORDER BY v.id_especie LIMIT ? OFFSET ?";
		parametros.add(tamanio);
		parametros.add(pagina * tamanio);

		return jdbc.query(sql, (rs, numFila) -> {
			PokemonResumenDTO dto = new PokemonResumenDTO();
			dto.setIdEspecie(rs.getInt("id_especie"));
			dto.setIdPokemon(rs.getInt("id_pokemon"));
			dto.setNombre(rs.getString("nombre"));
			dto.setImagen(rs.getString("imagen"));
			return dto;
		}, parametros.toArray());
	}

	/**
	 * Cuenta cuántos Pokémon cumplen los filtros (para la paginación).
	 */
	public int contar(String busqueda, Integer idTipo, List<Integer> idsRegion, Integer idGenero,
			Integer idMovimiento) {
		List<Object> parametros = new ArrayList<>();
		String sql = "SELECT COUNT(*)"
				+ construirFiltro(busqueda, idTipo, idsRegion, idGenero, idMovimiento, parametros);
		Integer total = jdbc.queryForObject(sql, Integer.class, parametros.toArray());
		return total == null ? 0 : total;
	}

	// ------------------------------------------------------------------
	// DETALLE DE UNA ESPECIE
	// ------------------------------------------------------------------

	/**
	 * Busca una especie por su número nacional.
	 */
	public Optional<Especie> findEspecieById(int idEspecie) {
		String sql = "SELECT * FROM especie WHERE id_especie = ?";
		return jdbc.query(sql, especieMapper, idEspecie).stream().findFirst();
	}

	/**
	 * Devuelve el nombre de una generación.
	 */
	public String findNombreGeneracion(int idGeneracion) {
		String sql = "SELECT nombre FROM generacion WHERE id_generacion = ?";
		return jdbc.queryForObject(sql, String.class, idGeneracion);
	}

	/**
	 * Devuelve el nombre de un género (Solo macho, Sin género...).
	 */
	public String findNombreGenero(int idGenero) {
		String sql = "SELECT nombre FROM genero WHERE id_genero = ?";
		return jdbc.queryForObject(sql, String.class, idGenero);
	}

	/**
	 * Lista el nombre, categoría y descripción de la especie en cada idioma.
	 */
	public List<NombreIdiomaDTO> findNombres(int idEspecie) {
		String sql = """
				SELECT i.codigo, i.nombre AS idioma, ei.nombre, ei.categoria, ei.descripcion
				FROM especie_idioma ei
				JOIN idioma i ON i.id_idioma = ei.id_idioma
				WHERE ei.id_especie = ?
				ORDER BY i.id_idioma
				""";
		return jdbc
				.query(sql,
						(rs, numFila) -> new NombreIdiomaDTO(rs.getString("codigo"), rs.getString("idioma"),
								rs.getString("nombre"), rs.getString("categoria"), rs.getString("descripcion")),
						idEspecie);
	}

	/**
	 * Parte común de las consultas de referencias a especies (nombre en español e
	 * imagen normal).
	 */
	private static final String SQL_REFERENCIA = """
			SELECT e.id_especie, ei.nombre, img.ruta AS imagen
			FROM especie e
			JOIN especie_idioma ei ON ei.id_especie = e.id_especie AND ei.id_idioma = 7
			JOIN pokemon p ON p.id_especie = e.id_especie AND p.es_forma_base = TRUE
			LEFT JOIN pokemon_imagen img ON img.id_pokemon = p.id_pokemon AND img.id_variante = 1
			""";

	/**
	 * Busca la especie de la que evoluciona (tabla evolucion).
	 */
	public Optional<EspecieRefDTO> findPreevolucion(int idEspecie) {
		String sql = SQL_REFERENCIA + """
				 WHERE e.id_especie IN (SELECT id_preevolucion FROM evolucion WHERE id_evolucion = ?)
				 ORDER BY e.id_especie
				""";
		return jdbc.query(sql, especieRefMapper, idEspecie).stream().findFirst();
	}

	/**
	 * Lista las especies que evolucionan a partir de la especie dada (tabla
	 * evolucion).
	 */
	public List<EspecieRefDTO> findEvolucionesSiguientes(int idEspecie) {
		String sql = SQL_REFERENCIA + """
				 WHERE e.id_especie IN (SELECT id_evolucion FROM evolucion WHERE id_preevolucion = ?)
				 ORDER BY e.id_especie
				""";
		return jdbc.query(sql, especieRefMapper, idEspecie);
	}

	/**
	 * Lista las formas de una especie (la forma base primero).
	 */
	public List<Pokemon> findFormas(int idEspecie) {
		String sql = "SELECT * FROM pokemon WHERE id_especie = ? ORDER BY es_forma_base DESC, id_pokemon";
		return jdbc.query(sql, pokemonMapper, idEspecie);
	}

	/**
	 * Lista el número de la especie en cada Pokédex regional.
	 */
	public List<NumeroRegionalDTO> findNumerosRegionales(int idEspecie) {
		String sql = """
				SELECT r.nombre AS region, s.nombre AS subregion, es.numero
				FROM especie_subregion es
				JOIN subregion s ON s.id_subregion = es.id_subregion
				JOIN region r ON r.id_region = s.id_region
				WHERE es.id_especie = ?
				ORDER BY r.id_region, s.id_subregion
				""";
		return jdbc.query(sql, (rs, numFila) -> new NumeroRegionalDTO(rs.getString("region"), rs.getString("subregion"),
				rs.getInt("numero")), idEspecie);
	}

	// ------------------------------------------------------------------
	// DATOS DE UNA FORMA
	// ------------------------------------------------------------------

	/**
	 * Indica si existe una forma con ese id.
	 */
	public boolean existePokemon(int idPokemon) {
		Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM pokemon WHERE id_pokemon = ?", Integer.class,
				idPokemon);
		return total != null && total > 0;
	}

	/**
	 * Lista los tipos de una forma en orden (primario, secundario).
	 */
	public List<Tipo> findTipos(int idPokemon) {
		String sql = """
				SELECT t.id_tipo, t.identificador, t.nombre
				FROM pokemon_tipo pt
				JOIN tipo t ON t.id_tipo = pt.id_tipo
				WHERE pt.id_pokemon = ?
				ORDER BY pt.slot
				""";
		return jdbc.query(sql,
				(rs, numFila) -> new Tipo(rs.getInt("id_tipo"), rs.getString("identificador"), rs.getString("nombre")),
				idPokemon);
	}

	/**
	 * Lista los tipos de varias formas a la vez (para el listado). Devuelve pares
	 * [idPokemon, Tipo].
	 */
	public List<Object[]> findTiposDeVarios(List<Integer> idsPokemon) {
		if (idsPokemon.isEmpty()) {
			return Collections.emptyList();
		}
		String marcadores = String.join(", ", Collections.nCopies(idsPokemon.size(), "?"));
		String sql = """
				SELECT pt.id_pokemon, t.id_tipo, t.identificador, t.nombre
				FROM pokemon_tipo pt
				JOIN tipo t ON t.id_tipo = pt.id_tipo
				WHERE pt.id_pokemon IN (%s)
				ORDER BY pt.id_pokemon, pt.slot
				""".formatted(marcadores);
		return jdbc.query(sql,
				(rs, numFila) -> new Object[] { rs.getInt("id_pokemon"),
						new Tipo(rs.getInt("id_tipo"), rs.getString("identificador"), rs.getString("nombre")) },
				idsPokemon.toArray());
	}

	/**
	 * Lista las estadísticas base de una forma.
	 */
	public List<EstadisticaDTO> findEstadisticas(int idPokemon) {
		String sql = """
				SELECT e.nombre, pe.valor_base
				FROM pokemon_estadistica pe
				JOIN estadistica e ON e.id_estadistica = pe.id_estadistica
				WHERE pe.id_pokemon = ?
				ORDER BY e.id_estadistica
				""";
		return jdbc.query(sql, (rs, numFila) -> new EstadisticaDTO(rs.getString("nombre"), rs.getInt("valor_base")),
				idPokemon);
	}

	/**
	 * Lista las habilidades de una forma (la oculta al final).
	 */
	public List<HabilidadDTO> findHabilidades(int idPokemon) {
		String sql = """
				SELECT h.nombre, ph.es_oculta
				FROM pokemon_habilidad ph
				JOIN habilidad h ON h.id_habilidad = ph.id_habilidad
				WHERE ph.id_pokemon = ?
				ORDER BY ph.es_oculta, h.nombre
				""";
		return jdbc.query(sql, (rs, numFila) -> new HabilidadDTO(rs.getString("nombre"), rs.getBoolean("es_oculta")),
				idPokemon);
	}

	/**
	 * Lista las imágenes (normal y shiny) de una forma.
	 */
	public List<MultimediaDTO> findImagenes(int idPokemon) {
		String sql = """
				SELECT v.nombre AS tipo, pi.ruta
				FROM pokemon_imagen pi
				JOIN variante v ON v.id_variante = pi.id_variante
				WHERE pi.id_pokemon = ?
				ORDER BY v.id_variante
				""";
		return jdbc.query(sql, (rs, numFila) -> new MultimediaDTO(rs.getString("tipo"), rs.getString("ruta")),
				idPokemon);
	}

	/**
	 * Lista los sonidos (gritos) de una forma.
	 */
	public List<MultimediaDTO> findSonidos(int idPokemon) {
		String sql = """
				SELECT ts.nombre AS tipo, ps.ruta
				FROM pokemon_sonido ps
				JOIN tipo_sonido ts ON ts.id_tipo_sonido = ps.id_tipo_sonido
				WHERE ps.id_pokemon = ?
				ORDER BY ts.id_tipo_sonido
				""";
		return jdbc.query(sql, (rs, numFila) -> new MultimediaDTO(rs.getString("tipo"), rs.getString("ruta")),
				idPokemon);
	}
}