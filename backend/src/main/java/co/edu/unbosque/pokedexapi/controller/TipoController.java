package co.edu.unbosque.pokedexapi.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unbosque.pokedexapi.dto.TipoDTO;
import co.edu.unbosque.pokedexapi.service.TipoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST para consultar los tipos de Pokémon.
 */
@RestController
@RequestMapping(path = { "/tipo" })
@Tag(name = "Tipos", description = "Consulta de los tipos de Pokémon")
public class TipoController {

	private final TipoService tipoServ;

	public TipoController(TipoService tipoServ) {
		super();
		this.tipoServ = tipoServ;
	}

	@Operation(summary = "Listar tipos", description = "Lista los tipos que tienen al menos un Pokémon.")
	@GetMapping(path = "/findAll")
	public ResponseEntity<List<TipoDTO>> findAll() {
		return ResponseEntity.ok(tipoServ.findAll());
	}

	@Operation(summary = "Buscar tipo por id")
	@GetMapping(path = "/{idTipo}")
	public ResponseEntity<TipoDTO> findById(@PathVariable int idTipo) {
		return ResponseEntity.ok(tipoServ.findById(idTipo));
	}
}