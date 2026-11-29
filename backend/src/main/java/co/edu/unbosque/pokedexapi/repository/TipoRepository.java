package co.edu.unbosque.pokedexapi.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import co.edu.unbosque.pokedexapi.entity.Tipo;

/**
 * Repositorio encargado de consultar la tabla tipo usando JdbcTemplate y
 * sentencias SQL escritas a mano (sin ORM).
 */
@Repository
public class TipoRepository {

	private final JdbcTemplate jdbc;

	/** Convierte cada fila del ResultSet en un objeto Tipo. */
	private final RowMapper<Tipo> tipoMapper = (rs, numFila) -> new Tipo(rs.getInt("id_tipo"),
			rs.getString("identificador"), rs.getString("nombre"));

	public TipoRepository(JdbcTemplate jdbc) {
		super();
		this.jdbc = jdbc;
	}

	/**
	 * Lista los tipos que tienen al menos un Pokémon.
	 *
	 * @return lista de tipos ordenada por id
	 */
	public List<Tipo> findAll() {
		String sql = """
				SELECT DISTINCT t.id_tipo, t.identificador, t.nombre
				FROM tipo t
				JOIN pokemon_tipo pt ON pt.id_tipo = t.id_tipo
				ORDER BY t.id_tipo
				""";
		return jdbc.query(sql, tipoMapper);
	}

	/**
	 * Busca un tipo por su id.
	 *
	 * @param idTipo id del tipo
	 * @return Optional con el tipo si existe
	 */
	public Optional<Tipo> findById(int idTipo) {
		String sql = "SELECT id_tipo, identificador, nombre FROM tipo WHERE id_tipo = ?";
		return jdbc.query(sql, tipoMapper, idTipo).stream().findFirst();
	}
}