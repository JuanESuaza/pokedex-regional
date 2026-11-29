package co.edu.unbosque.pokedexapi.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unbosque.pokedexapi.dto.ItemCatalogoDTO;
import co.edu.unbosque.pokedexapi.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST con los catálogos para los filtros y el formulario.
 */
@RestController
@RequestMapping(path = { "/catalogo" })
@Tag(name = "Catálogos", description = "Géneros, generaciones y ataques para filtros y formularios")
public class CatalogoController {

	private final CatalogoService catalogoServ;

	public CatalogoController(CatalogoService catalogoServ) {
		super();
		this.catalogoServ = catalogoServ;
	}

	@Operation(summary = "Listar géneros", description = "Solo macho, Solo hembra, Macho y hembra, Sin género.")
	@GetMapping(path = "/generos")
	public ResponseEntity<List<ItemCatalogoDTO>> listarGeneros() {
		return ResponseEntity.ok(catalogoServ.listarGeneros());
	}

	@Operation(summary = "Listar generaciones")
	@GetMapping(path = "/generaciones")
	public ResponseEntity<List<ItemCatalogoDTO>> listarGeneraciones() {
		return ResponseEntity.ok(catalogoServ.listarGeneraciones());
	}

	@Operation(summary = "Listar ataques", description = "Ataques que aprende al menos un Pokémon, en orden alfabético.")
	@GetMapping(path = "/movimientos")
	public ResponseEntity<List<ItemCatalogoDTO>> listarMovimientos() {
		return ResponseEntity.ok(catalogoServ.listarMovimientos());
	}
}