package co.edu.unbosque.pokedexapi.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import co.edu.unbosque.pokedexapi.dto.TipoDTO;
import co.edu.unbosque.pokedexapi.exceptions.RecursoNoEncontradoException;
import co.edu.unbosque.pokedexapi.repository.TipoRepository;

/**
 * Servicio con la lógica de negocio de los tipos.
 */
@Service
public class TipoService {

	private final TipoRepository tipoRepo;
	private final ModelMapper modelMap;

	public TipoService(TipoRepository tipoRepo, ModelMapper modelMap) {
		super();
		this.tipoRepo = tipoRepo;
		this.modelMap = modelMap;
	}

	public List<TipoDTO> findAll() {
		return tipoRepo.findAll().stream().map(t -> modelMap.map(t, TipoDTO.class)).toList();
	}

	public TipoDTO findById(int idTipo) {
		return tipoRepo.findById(idTipo).map(t -> modelMap.map(t, TipoDTO.class))
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe un tipo con el id: " + idTipo));
	}
}