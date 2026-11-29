package co.edu.unbosque.pokedexapi.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import co.edu.unbosque.pokedexapi.dto.ItemCatalogoDTO;

/**
 * Repositorio de los catálogos pequeños que usa el front en sus listas
 * desplegables: géneros, generaciones y ataques. JdbcTemplate + SQL.
 */
@Repository
public class CatalogoRepository {

	private final JdbcTemplate jdbc;

	/** Convierte una fila con columnas id y nombre en un ItemCatalogoDTO. */
	private final RowMapper<ItemCatalogoDTO> itemMapper = (rs, numFila) -> new ItemCatalogoDTO(rs.getInt("id"),
			rs.getString("nombre"));

	public CatalogoRepository(JdbcTemplate jdbc) {
		super();
		this.jdbc = jdbc;
	}

	/** Lista los 4 géneros: Solo macho, Solo hembra, Macho y hembra, Sin género. */
	public List<ItemCatalogoDTO> findGeneros() {
		String sql = "SELECT id_genero AS id, nombre FROM genero ORDER BY id_genero";
		return jdbc.query(sql, itemMapper);
	}

	/** Lista las generaciones (I a IX). */
	public List<ItemCatalogoDTO> findGeneraciones() {
		String sql = "SELECT id_generacion AS id, nombre FROM generacion ORDER BY id_generacion";
		return jdbc.query(sql, itemMapper);
	}

	/** Lista los ataques que aprende al menos un Pokémon, en orden alfabético. */
	public List<ItemCatalogoDTO> findMovimientos() {
		String sql = """
				SELECT m.id_movimiento AS id, m.nombre
				FROM movimiento m
				WHERE EXISTS (SELECT 1 FROM pokemon_movimiento pm
				              WHERE pm.id_movimiento = m.id_movimiento)
				ORDER BY m.nombre
				""";
		return jdbc.query(sql, itemMapper);
	}
}