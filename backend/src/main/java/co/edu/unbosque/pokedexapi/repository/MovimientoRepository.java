package co.edu.unbosque.pokedexapi.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.edu.unbosque.pokedexapi.dto.MovimientoDTO;
import co.edu.unbosque.pokedexapi.dto.TipoDTO;

/**
 * Repositorio encargado de consultar los ataques que puede aprender
 * cada forma del Pokémon, usando JdbcTemplate y SQL (sin ORM).
 */
@Repository
public class MovimientoRepository {

	private final JdbcTemplate jdbc;

	public MovimientoRepository(JdbcTemplate jdbc) {
		super();
		this.jdbc = jdbc;
	}

	/**
	 * Lista todos los ataques que puede aprender una forma, ordenados por
	 * método de aprendizaje y nivel.
	 *
	 * @param idPokemon id de la forma
	 * @return lista de ataques
	 */
	public List<MovimientoDTO> findByPokemon(int idPokemon) {
		String sql = """
				SELECT m.id_movimiento, m.nombre, m.potencia, m.pp, m.precision_ataque,
				       t.id_tipo, t.identificador AS tipo_identificador, t.nombre AS tipo_nombre,
				       c.nombre AS clase, ma.nombre AS metodo, pm.nivel
				FROM pokemon_movimiento pm
				JOIN movimiento m ON m.id_movimiento = pm.id_movimiento
				JOIN tipo t ON t.id_tipo = m.id_tipo
				LEFT JOIN clase_danio c ON c.id_clase = m.id_clase
				JOIN metodo_aprendizaje ma ON ma.id_metodo = pm.id_metodo
				WHERE pm.id_pokemon = ?
				ORDER BY pm.id_metodo, pm.nivel, m.nombre
				""";
		return jdbc.query(sql, (rs, numFila) -> {
			TipoDTO tipo = new TipoDTO();
			tipo.setIdTipo(rs.getInt("id_tipo"));
			tipo.setIdentificador(rs.getString("tipo_identificador"));
			tipo.setNombre(rs.getString("tipo_nombre"));

			MovimientoDTO dto = new MovimientoDTO();
			dto.setIdMovimiento(rs.getInt("id_movimiento"));
			dto.setNombre(rs.getString("nombre"));
			dto.setTipo(tipo);
			dto.setClase(rs.getString("clase"));
			dto.setPotencia(rs.getObject("potencia", Integer.class));
			dto.setPp(rs.getObject("pp", Integer.class));
			dto.setPrecision(rs.getObject("precision_ataque", Integer.class));
			dto.setMetodo(rs.getString("metodo"));
			dto.setNivel(rs.getObject("nivel", Integer.class));
			return dto;
		}, idPokemon);
	}
}