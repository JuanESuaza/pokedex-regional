package co.edu.unbosque.pokedexapi.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import co.edu.unbosque.pokedexapi.dto.RegionDTO;
import co.edu.unbosque.pokedexapi.repository.RegionRepository;

/**
 * Servicio con la lógica de negocio de las regiones.
 */
@Service
public class RegionService {

	private final RegionRepository regionRepo;
	private final ModelMapper modelMap;

	public RegionService(RegionRepository regionRepo, ModelMapper modelMap) {
		super();
		this.regionRepo = regionRepo;
		this.modelMap = modelMap;
	}

	public List<RegionDTO> findAll() {
		return regionRepo.findAll().stream().map(r -> modelMap.map(r, RegionDTO.class)).toList();
	}
}