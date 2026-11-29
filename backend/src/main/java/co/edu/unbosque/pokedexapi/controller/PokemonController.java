package co.edu.unbosque.pokedexapi.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unbosque.pokedexapi.dto.MovimientoDTO;
import co.edu.unbosque.pokedexapi.dto.PaginaDTO;
import co.edu.unbosque.pokedexapi.dto.PokemonDetalleDTO;
import co.edu.unbosque.pokedexapi.dto.PokemonFormularioDTO;
import co.edu.unbosque.pokedexapi.dto.PokemonResumenDTO;
import co.edu.unbosque.pokedexapi.service.GestionPokemonService;
import co.edu.unbosque.pokedexapi.service.PokemonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Controlador REST para consultar, crear, editar y eliminar los Pokémon.
 */
@RestController
@RequestMapping(path = { "/pokemon" })
@Tag(name = "Pokémon", description = "Listado, detalle, ataques y gestión de los Pokémon")
public class PokemonController {

	private final PokemonService pokemonServ;
	private final GestionPokemonService gestionServ;

	public PokemonController(PokemonService pokemonServ, GestionPokemonService gestionServ) {
		super();
		this.pokemonServ = pokemonServ;
		this.gestionServ = gestionServ;
	}

	// ------------------------------------------------------------------
	// CONSULTAS
	// ------------------------------------------------------------------

	@Operation(summary = "Listar Pokémon", description = "Lista los Pokémon por número nacional, con paginación. Se puede buscar por nombre "
			+ "(en español, inglés o japonés) o por número, y filtrar por tipo, por una o varias "
			+ "regiones a la vez, por género y por ataque.")
	@GetMapping(path = "/findAll")
	public ResponseEntity<PaginaDTO<PokemonResumenDTO>> findAll(
			@Parameter(description = "Nombre (empieza por) o número a buscar", example = "pika") @RequestParam(required = false) String busqueda,
			@Parameter(description = "Id del tipo", example = "13") @RequestParam(required = false) Integer idTipo,
			@Parameter(description = "Ids de una o varias regiones", example = "1,2") @RequestParam(required = false) List<Integer> idsRegion,
			@Parameter(description = "Id del género (1 macho, 2 hembra, 3 ambos, 4 sin género)", example = "3") @RequestParam(required = false) Integer idGenero,
			@Parameter(description = "Id del ataque", example = "85") @RequestParam(required = false) Integer idMovimiento,
			@Parameter(description = "Número de página (empieza en 0)", example = "0") @RequestParam(defaultValue = "0") int pagina,
			@Parameter(description = "Cantidad de Pokémon por página", example = "24") @RequestParam(defaultValue = "24") int tamanio) {
		return ResponseEntity
				.ok(pokemonServ.listar(busqueda, idTipo, idsRegion, idGenero, idMovimiento, pagina, tamanio));
	}

	@Operation(summary = "Detalle de un Pokémon", description = "Devuelve toda la información de una especie: nombres en 3 idiomas, género, formas, "
			+ "tipos, estadísticas, habilidades, imágenes, sonidos, evoluciones y número en cada región.")
	@GetMapping(path = "/{idEspecie}")
	public ResponseEntity<PokemonDetalleDTO> findById(
			@Parameter(description = "Número nacional", example = "25") @PathVariable int idEspecie) {
		return ResponseEntity.ok(pokemonServ.obtenerDetalle(idEspecie));
	}

	@Operation(summary = "Ataques de una forma", description = "Lista todos los ataques que puede aprender una forma del Pokémon y cómo los aprende.")
	@GetMapping(path = "/forma/{idPokemon}/movimientos")
	public ResponseEntity<List<MovimientoDTO>> findMovimientos(
			@Parameter(description = "Id de la forma", example = "25") @PathVariable int idPokemon) {
		return ResponseEntity.ok(pokemonServ.listarMovimientos(idPokemon));
	}

	// ------------------------------------------------------------------
	// CREAR, EDITAR Y ELIMINAR
	// ------------------------------------------------------------------

	@Operation(summary = "Datos para editar", description = "Devuelve los datos actuales de un Pokémon con el formato del formulario.")
	@GetMapping(path = "/{idEspecie}/formulario")
	public ResponseEntity<PokemonFormularioDTO> obtenerFormulario(
			@Parameter(description = "Número nacional", example = "25") @PathVariable int idEspecie) {
		return ResponseEntity.ok(gestionServ.obtenerFormulario(idEspecie));
	}

	@Operation(summary = "Crear Pokémon", description = "Crea una especie nueva con su forma base, nombres, tipos, regiones y preevolución. "
			+ "Todo se guarda en una sola transacción.")
	@PostMapping
	public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody PokemonFormularioDTO formulario) {
		int idEspecie = gestionServ.crear(formulario);
		Map<String, Object> body = new HashMap<>();
		body.put("message", "Pokémon creado");
		body.put("idEspecie", idEspecie);
		body.put("status", HttpStatus.CREATED.value());
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Operation(summary = "Editar Pokémon", description = "Actualiza los datos de un Pokémon. El número nacional no se puede cambiar.")
	@PutMapping(path = "/{idEspecie}")
	public ResponseEntity<Map<String, Object>> actualizar(
			@Parameter(description = "Número nacional", example = "25") @PathVariable int idEspecie,
			@Valid @RequestBody PokemonFormularioDTO formulario) {
		gestionServ.actualizar(idEspecie, formulario);
		Map<String, Object> body = new HashMap<>();
		body.put("message", "Pokémon actualizado");
		body.put("idEspecie", idEspecie);
		body.put("status", HttpStatus.OK.value());
		return ResponseEntity.ok(body);
	}

	@Operation(summary = "Eliminar Pokémon", description = "Elimina un Pokémon con todas sus formas y datos usando el procedimiento "
			+ "sp_eliminar_pokemon. El borrado queda registrado en la tabla auditoria_borrado.")
	@DeleteMapping(path = "/{idEspecie}")
	public ResponseEntity<Map<String, Object>> eliminar(
			@Parameter(description = "Número nacional", example = "1026") @PathVariable int idEspecie) {
		gestionServ.eliminar(idEspecie);
		Map<String, Object> body = new HashMap<>();
		body.put("message", "Pokémon eliminado");
		body.put("idEspecie", idEspecie);
		body.put("status", HttpStatus.OK.value());
		return ResponseEntity.ok(body);
	}
}