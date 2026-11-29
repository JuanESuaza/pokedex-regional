package co.edu.unbosque.pokedexapi.service;

import java.util.List;

import org.springframework.stereotype.Service;

import co.edu.unbosque.pokedexapi.dto.ItemCatalogoDTO;
import co.edu.unbosque.pokedexapi.repository.CatalogoRepository;

/**
 * Servicio de los catálogos que usa el front en filtros y formularios.
 */
@Service
public class CatalogoService {

	private final CatalogoRepository catalogoRepo;

	public CatalogoService(CatalogoRepository catalogoRepo) {
		super();
		this.catalogoRepo = catalogoRepo;
	}

	public List<ItemCatalogoDTO> listarGeneros() {
		return catalogoRepo.findGeneros();
	}

	public List<ItemCatalogoDTO> listarGeneraciones() {
		return catalogoRepo.findGeneraciones();
	}

	public List<ItemCatalogoDTO> listarMovimientos() {
		return catalogoRepo.findMovimientos();
	}
}