package co.edu.unbosque.pokedexapi.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.edu.unbosque.pokedexapi.entity.Region;

/**
 * Repositorio encargado de consultar la tabla region usando JdbcTemplate
 * y SQL escrito a mano (sin ORM).
 */
@Repository
public class RegionRepository {

	private final JdbcTemplate jdbc;

	public RegionRepository(JdbcTemplate jdbc) {
		super();
		this.jdbc = jdbc;
	}

	/**
	 * Lista todas las regiones ordenadas por id.
	 *
	 * @return lista de regiones
	 */
	public List<Region> findAll() {
		String sql = "SELECT id_region, identificador, nombre FROM region ORDER BY id_region";
		return jdbc.query(sql, (rs, numFila) -> new Region(
				rs.getInt("id_region"),
				rs.getString("identificador"),
				rs.getString("nombre")));
	}
}