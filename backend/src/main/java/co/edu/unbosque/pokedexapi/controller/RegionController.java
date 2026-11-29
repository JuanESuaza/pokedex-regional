package co.edu.unbosque.pokedexapi.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unbosque.pokedexapi.dto.RegionDTO;
import co.edu.unbosque.pokedexapi.service.RegionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST para consultar las regiones.
 */
@RestController
@RequestMapping(path = { "/region" })
@Tag(name = "Regiones", description = "Consulta de las regiones del mundo Pokémon")
public class RegionController {

	private final RegionService regionServ;

	public RegionController(RegionService regionServ) {
		super();
		this.regionServ = regionServ;
	}

	@Operation(summary = "Listar regiones")
	@GetMapping(path = "/findAll")
	public ResponseEntity<List<RegionDTO>> findAll() {
		return ResponseEntity.ok(regionServ.findAll());
	}
}