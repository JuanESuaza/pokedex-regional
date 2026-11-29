package co.edu.unbosque.pokedexapi.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import co.edu.unbosque.pokedexapi.dto.PokemonFormularioDTO;

/**
 * Repositorio con las operaciones que MODIFICAN datos: crear, editar y eliminar
 * Pokémon. Usa JdbcTemplate con INSERT, UPDATE, DELETE y CALL escritos a mano
 * (sin ORM). La transacción la abre el service.
 */
@Repository
public class GestionPokemonRepository {

	/** Ids de la tabla idioma. */
	private static final int ESPANIOL = 7;
	private static final int INGLES = 9;
	private static final int JAPONES = 11;

	private final JdbcTemplate jdbc;

	public GestionPokemonRepository(JdbcTemplate jdbc) {
		super();
		this.jdbc = jdbc;
	}

	// ------------------------------------------------------------------
	// VALIDACIONES
	// ------------------------------------------------------------------

	/** Indica si ya existe una especie con ese número nacional. */
	public boolean existeEspecie(int idEspecie) {
		Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM especie WHERE id_especie = ?", Integer.class,
				idEspecie);
		return total != null && total > 0;
	}

	/** Indica si un identificador (pikachu, raichu-alola...) ya está ocupado. */
	public boolean existeIdentificador(String identificador) {
		Integer total = jdbc.queryForObject("""
				SELECT (SELECT COUNT(*) FROM especie WHERE identificador = ?)
				     + (SELECT COUNT(*) FROM pokemon WHERE identificador = ?)
				""", Integer.class, identificador, identificador);
		return total != null && total > 0;
	}

	// ------------------------------------------------------------------
	// ESPECIE
	// ------------------------------------------------------------------

	public void insertarEspecie(int idEspecie, String identificador, PokemonFormularioDTO f) {
		jdbc.update("""
				INSERT INTO especie (id_especie, identificador, id_generacion, id_genero, es_legendario, es_mitico)
				VALUES (?, ?, ?, ?, ?, ?)
				""", idEspecie, identificador, f.getIdGeneracion(), f.getIdGenero(), f.isEsLegendario(),
				f.isEsMitico());
	}

	public void actualizarEspecie(int idEspecie, PokemonFormularioDTO f) {
		jdbc.update("""
				UPDATE especie
				SET id_generacion = ?, id_genero = ?, es_legendario = ?, es_mitico = ?
				WHERE id_especie = ?
				""", f.getIdGeneracion(), f.getIdGenero(), f.isEsLegendario(), f.isEsMitico(), idEspecie);
	}

	/**
	 * Guarda el nombre en los 3 idiomas. La categoría y la descripción solo se
	 * editan en español; en inglés y japonés se conservan las que había. Si el
	 * nombre en inglés o japonés viene vacío, se borra ese idioma.
	 */
	public void guardarNombres(int idEspecie, PokemonFormularioDTO f) {
		guardarNombre(idEspecie, ESPANIOL, f.getNombre(), f.getCategoria(), f.getDescripcion(), true);
		guardarNombre(idEspecie, INGLES, f.getNombreIngles(), null, null, false);
		guardarNombre(idEspecie, JAPONES, f.getNombreJapones(), null, null, false);
	}

	private void guardarNombre(int idEspecie, int idIdioma, String nombre, String categoria, String descripcion,
			boolean conTextos) {
		if (nombre == null || nombre.isBlank()) {
			jdbc.update("DELETE FROM especie_idioma WHERE id_especie = ? AND id_idioma = ?", idEspecie, idIdioma);
			return;
		}
		Integer existe = jdbc.queryForObject(
				"SELECT COUNT(*) FROM especie_idioma WHERE id_especie = ? AND id_idioma = ?", Integer.class, idEspecie,
				idIdioma);

		if (existe != null && existe > 0) {
			if (conTextos) {
				jdbc.update("""
						UPDATE especie_idioma SET nombre = ?, categoria = ?, descripcion = ?
						WHERE id_especie = ? AND id_idioma = ?
						""", nombre.trim(), vacioANull(categoria), vacioANull(descripcion), idEspecie, idIdioma);
			} else {
				jdbc.update("UPDATE especie_idioma SET nombre = ? WHERE id_especie = ? AND id_idioma = ?",
						nombre.trim(), idEspecie, idIdioma);
			}
		} else {
			jdbc.update("""
					INSERT INTO especie_idioma (id_especie, id_idioma, nombre, categoria, descripcion)
					VALUES (?, ?, ?, ?, ?)
					""", idEspecie, idIdioma, nombre.trim(), vacioANull(categoria), vacioANull(descripcion));
		}
	}

	// ------------------------------------------------------------------
	// FORMA BASE (tabla pokemon)
	// ------------------------------------------------------------------

	/**
	 * Inserta la forma base y devuelve el id que generó el AUTO_INCREMENT.
	 */
	public int insertarFormaBase(int idEspecie, String identificador, int alturaDm, int pesoHg) {
		KeyHolder llave = new GeneratedKeyHolder();
		jdbc.update(conexion -> {
			PreparedStatement ps = conexion.prepareStatement("""
					INSERT INTO pokemon (id_especie, identificador, altura, peso, es_forma_base)
					VALUES (?, ?, ?, ?, TRUE)
					""", Statement.RETURN_GENERATED_KEYS);
			ps.setInt(1, idEspecie);
			ps.setString(2, identificador);
			ps.setInt(3, alturaDm);
			ps.setInt(4, pesoHg);
			return ps;
		}, llave);
		return Objects.requireNonNull(llave.getKey()).intValue();
	}

	/** Devuelve el id de la forma base de una especie. */
	public int buscarIdFormaBase(int idEspecie) {
		Integer id = jdbc.queryForObject("""
				SELECT id_pokemon FROM pokemon
				WHERE id_especie = ? AND es_forma_base = TRUE
				ORDER BY id_pokemon LIMIT 1
				""", Integer.class, idEspecie);
		return Objects.requireNonNull(id);
	}

	public void actualizarFormaBase(int idPokemon, int alturaDm, int pesoHg) {
		jdbc.update("UPDATE pokemon SET altura = ?, peso = ? WHERE id_pokemon = ?", alturaDm, pesoHg, idPokemon);
	}

	/** Reemplaza los tipos de la forma: slot 1 obligatorio, slot 2 opcional. */
	public void guardarTipos(int idPokemon, int idTipoPrincipal, Integer idTipoSecundario) {
		jdbc.update("DELETE FROM pokemon_tipo WHERE id_pokemon = ?", idPokemon);
		jdbc.update("INSERT INTO pokemon_tipo (id_pokemon, slot, id_tipo) VALUES (?, 1, ?)", idPokemon,
				idTipoPrincipal);
		if (idTipoSecundario != null) {
			jdbc.update("INSERT INTO pokemon_tipo (id_pokemon, slot, id_tipo) VALUES (?, 2, ?)", idPokemon,
					idTipoSecundario);
		}
	}

	/**
	 * Guarda la imagen normal solo si mandaron un link (si no, deja la que había).
	 */
	public void guardarImagen(int idPokemon, String url) {
		if (url == null || url.isBlank()) {
			return;
		}
		Integer existe = jdbc.queryForObject(
				"SELECT COUNT(*) FROM pokemon_imagen WHERE id_pokemon = ? AND id_variante = 1", Integer.class,
				idPokemon);
		if (existe != null && existe > 0) {
			jdbc.update("UPDATE pokemon_imagen SET ruta = ? WHERE id_pokemon = ? AND id_variante = 1", url.trim(),
					idPokemon);
		} else {
			jdbc.update("INSERT INTO pokemon_imagen (id_pokemon, id_variante, ruta) VALUES (?, 1, ?)", idPokemon,
					url.trim());
		}
	}

	// ------------------------------------------------------------------
	// REGIONES Y EVOLUCIÓN
	// ------------------------------------------------------------------

	/** Lista las regiones donde aparece la especie. */
	public List<Integer> buscarRegiones(int idEspecie) {
		return jdbc.queryForList("""
				SELECT DISTINCT s.id_region
				FROM especie_subregion es
				JOIN subregion s ON s.id_subregion = es.id_subregion
				WHERE es.id_especie = ?
				ORDER BY s.id_region
				""", Integer.class, idEspecie);
	}

	/**
	 * Deja la especie solo en las regiones elegidas. - Quita las regiones que ya no
	 * están en la lista. - En cada región nueva la agrega a su primera subregión,
	 * con el siguiente número libre de esa Pokédex regional.
	 */
	public void guardarRegiones(int idEspecie, List<Integer> idsRegion) {
		List<Integer> nuevas = idsRegion == null ? new ArrayList<>() : idsRegion;
		List<Integer> actuales = buscarRegiones(idEspecie);

		for (Integer idRegion : actuales) {
			if (!nuevas.contains(idRegion)) {
				jdbc.update("""
						DELETE es FROM especie_subregion es
						JOIN subregion s ON s.id_subregion = es.id_subregion
						WHERE es.id_especie = ? AND s.id_region = ?
						""", idEspecie, idRegion);
			}
		}

		for (Integer idRegion : nuevas) {
			if (actuales.contains(idRegion)) {
				continue;
			}
			List<Integer> subregiones = jdbc.queryForList(
					"SELECT id_subregion FROM subregion WHERE id_region = ? ORDER BY id_subregion LIMIT 1",
					Integer.class, idRegion);
			if (subregiones.isEmpty()) {
				continue; // región sin Pokédex regional
			}
			int idSubregion = subregiones.get(0);
			Integer siguiente = jdbc.queryForObject(
					"SELECT COALESCE(MAX(numero), 0) + 1 FROM especie_subregion WHERE id_subregion = ?", Integer.class,
					idSubregion);
			jdbc.update("INSERT INTO especie_subregion (id_especie, id_subregion, numero) VALUES (?, ?, ?)", idEspecie,
					idSubregion, siguiente);
		}
	}

	/** Reemplaza la preevolución de la especie (o la quita si viene null). */
	public void guardarPreevolucion(int idEspecie, Integer idPreevolucion) {
		jdbc.update("DELETE FROM evolucion WHERE id_evolucion = ?", idEspecie);
		if (idPreevolucion != null) {
			jdbc.update("INSERT INTO evolucion (id_preevolucion, id_evolucion) VALUES (?, ?)", idPreevolucion,
					idEspecie);
		}
	}

	// ------------------------------------------------------------------
	// ELIMINAR
	// ------------------------------------------------------------------

	/**
	 * Llama al procedimiento almacenado sp_eliminar_pokemon, que borra la especie
	 * dentro de una transacción (COMMIT / ROLLBACK). El trigger
	 * trg_auditar_borrado_especie deja el registro en auditoria_borrado.
	 */
	public void eliminar(int idEspecie, String usuario) {
		jdbc.update("CALL sp_eliminar_pokemon(?, ?)", idEspecie, usuario);
	}

	// ------------------------------------------------------------------
	// DATOS PARA EDITAR
	// ------------------------------------------------------------------

	/**
	 * Arma el formulario con los datos actuales de una especie, para que el front
	 * lo muestre lleno al editar.
	 */
	public PokemonFormularioDTO buscarFormulario(int idEspecie) {
		PokemonFormularioDTO f = jdbc.queryForObject("SELECT * FROM especie WHERE id_especie = ?", (rs, numFila) -> {
			PokemonFormularioDTO dto = new PokemonFormularioDTO();
			dto.setIdEspecie(rs.getInt("id_especie"));
			dto.setIdGeneracion(rs.getInt("id_generacion"));
			dto.setIdGenero(rs.getInt("id_genero"));
			dto.setEsLegendario(rs.getBoolean("es_legendario"));
			dto.setEsMitico(rs.getBoolean("es_mitico"));
			return dto;
		}, idEspecie);
		Objects.requireNonNull(f);

		jdbc.query("SELECT id_idioma, nombre, categoria, descripcion FROM especie_idioma WHERE id_especie = ?", rs -> {
			int idioma = rs.getInt("id_idioma");
			if (idioma == ESPANIOL) {
				f.setNombre(rs.getString("nombre"));
				f.setCategoria(rs.getString("categoria"));
				f.setDescripcion(rs.getString("descripcion"));
			} else if (idioma == INGLES) {
				f.setNombreIngles(rs.getString("nombre"));
			} else if (idioma == JAPONES) {
				f.setNombreJapones(rs.getString("nombre"));
			}
		}, idEspecie);

		int idPokemon = buscarIdFormaBase(idEspecie);
		jdbc.query("SELECT altura, peso FROM pokemon WHERE id_pokemon = ?", rs -> {
			f.setAlturaMetros(rs.getInt("altura") / 10.0);
			f.setPesoKilogramos(rs.getInt("peso") / 10.0);
		}, idPokemon);

		jdbc.query("SELECT slot, id_tipo FROM pokemon_tipo WHERE id_pokemon = ?", rs -> {
			if (rs.getInt("slot") == 1) {
				f.setIdTipoPrincipal(rs.getInt("id_tipo"));
			} else {
				f.setIdTipoSecundario(rs.getInt("id_tipo"));
			}
		}, idPokemon);

		f.setIdsRegion(buscarRegiones(idEspecie));

		List<Integer> previas = jdbc.queryForList(
				"SELECT id_preevolucion FROM evolucion WHERE id_evolucion = ? ORDER BY id_preevolucion LIMIT 1",
				Integer.class, idEspecie);
		f.setIdPreevolucion(previas.isEmpty() ? null : previas.get(0));

		// Solo se muestra el link si la imagen es de internet (no las descargadas)
		List<String> rutas = jdbc.queryForList(
				"SELECT ruta FROM pokemon_imagen WHERE id_pokemon = ? AND id_variante = 1", String.class, idPokemon);
		if (!rutas.isEmpty() && rutas.get(0).startsWith("http")) {
			f.setUrlImagen(rutas.get(0));
		}
		return f;
	}

	/** Convierte un texto vacío en null para guardarlo como NULL en la BD. */
	private String vacioANull(String texto) {
		return texto == null || texto.isBlank() ? null : texto.trim();
	}
}