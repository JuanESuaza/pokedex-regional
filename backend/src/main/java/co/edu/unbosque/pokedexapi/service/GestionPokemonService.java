package co.edu.unbosque.pokedexapi.service;

import java.text.Normalizer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unbosque.pokedexapi.dto.PokemonFormularioDTO;
import co.edu.unbosque.pokedexapi.exceptions.DatosInvalidosException;
import co.edu.unbosque.pokedexapi.exceptions.RecursoDuplicadoException;
import co.edu.unbosque.pokedexapi.exceptions.RecursoNoEncontradoException;
import co.edu.unbosque.pokedexapi.repository.GestionPokemonRepository;

/**
 * Servicio con la lógica para crear, editar y eliminar Pokémon.
 *
 * Crear y editar usan @Transactional: todos los INSERT/UPDATE se hacen en una
 * sola transacción; si uno falla, Spring hace ROLLBACK de todos. Eliminar usa
 * el procedimiento sp_eliminar_pokemon, que maneja su propia transacción dentro
 * de MySQL.
 */
@Service
public class GestionPokemonService {

	/**
	 * Usuario que queda registrado en la auditoría cuando se borra desde la app.
	 */
	private static final String USUARIO_APP = "app-pokedex";

	private final GestionPokemonRepository gestionRepo;

	public GestionPokemonService(GestionPokemonRepository gestionRepo) {
		super();
		this.gestionRepo = gestionRepo;
	}

	/**
	 * Devuelve los datos actuales de un Pokémon para llenar el formulario de
	 * edición.
	 */
	public PokemonFormularioDTO obtenerFormulario(int idEspecie) {
		validarQueExista(idEspecie);
		return gestionRepo.buscarFormulario(idEspecie);
	}

	/**
	 * Crea una especie nueva con su forma base, nombres, tipos, regiones,
	 * preevolución e imagen.
	 *
	 * @return número nacional del Pokémon creado
	 */
	@Transactional
	public int crear(PokemonFormularioDTO f) {
		int idEspecie = f.getIdEspecie();
		if (gestionRepo.existeEspecie(idEspecie)) {
			throw new RecursoDuplicadoException("Ya existe un Pokémon con el número " + idEspecie);
		}
		validarReglas(idEspecie, f);

		String identificador = generarIdentificador(idEspecie, f);
		gestionRepo.insertarEspecie(idEspecie, identificador, f);
		gestionRepo.guardarNombres(idEspecie, f);

		int idPokemon = gestionRepo.insertarFormaBase(idEspecie, identificador, aDecimetros(f.getAlturaMetros()),
				aHectogramos(f.getPesoKilogramos()));
		gestionRepo.guardarTipos(idPokemon, f.getIdTipoPrincipal(), f.getIdTipoSecundario());
		gestionRepo.guardarImagen(idPokemon, f.getUrlImagen());
		gestionRepo.guardarRegiones(idEspecie, f.getIdsRegion());
		gestionRepo.guardarPreevolucion(idEspecie, f.getIdPreevolucion());
		return idEspecie;
	}

	/**
	 * Edita un Pokémon existente. El número nacional no se puede cambiar.
	 */
	@Transactional
	public void actualizar(int idEspecie, PokemonFormularioDTO f) {
		validarQueExista(idEspecie);
		f.setIdEspecie(idEspecie);
		validarReglas(idEspecie, f);

		gestionRepo.actualizarEspecie(idEspecie, f);
		gestionRepo.guardarNombres(idEspecie, f);

		int idPokemon = gestionRepo.buscarIdFormaBase(idEspecie);
		gestionRepo.actualizarFormaBase(idPokemon, aDecimetros(f.getAlturaMetros()),
				aHectogramos(f.getPesoKilogramos()));
		gestionRepo.guardarTipos(idPokemon, f.getIdTipoPrincipal(), f.getIdTipoSecundario());
		gestionRepo.guardarImagen(idPokemon, f.getUrlImagen());
		gestionRepo.guardarRegiones(idEspecie, f.getIdsRegion());
		gestionRepo.guardarPreevolucion(idEspecie, f.getIdPreevolucion());
	}

	/**
	 * Elimina un Pokémon con todos sus datos llamando al procedimiento almacenado.
	 */
	public void eliminar(int idEspecie) {
		validarQueExista(idEspecie);
		gestionRepo.eliminar(idEspecie, USUARIO_APP);
	}

	// ------------------------------------------------------------------
	// Validaciones y conversiones
	// ------------------------------------------------------------------

	private void validarQueExista(int idEspecie) {
		if (!gestionRepo.existeEspecie(idEspecie)) {
			throw new RecursoNoEncontradoException("No existe un Pokémon con el número " + idEspecie);
		}
	}

	/** Reglas que no alcanzan a revisar las anotaciones del DTO. */
	private void validarReglas(int idEspecie, PokemonFormularioDTO f) {
		if (f.getIdTipoSecundario() != null && f.getIdTipoSecundario().equals(f.getIdTipoPrincipal())) {
			throw new DatosInvalidosException("El tipo secundario no puede ser igual al principal");
		}
		Integer pre = f.getIdPreevolucion();
		if (pre != null) {
			if (pre == idEspecie) {
				throw new DatosInvalidosException("Un Pokémon no puede evolucionar de sí mismo");
			}
			if (!gestionRepo.existeEspecie(pre)) {
				throw new DatosInvalidosException("No existe el Pokémon #" + pre + " para usarlo como preevolución");
			}
		}
		String url = f.getUrlImagen();
		if (url != null && !url.isBlank() && !url.trim().startsWith("http")) {
			throw new DatosInvalidosException("El link de la imagen debe empezar por http:// o https://");
		}
	}

	/**
	 * Genera el identificador en minúsculas y sin tildes a partir del nombre en
	 * inglés (o en español si no hay): "Mr. Mime" → "mr-mime". Si ya está ocupado
	 * le agrega el número: "pikachu-1026".
	 */
	private String generarIdentificador(int idEspecie, PokemonFormularioDTO f) {
		String base = f.getNombreIngles() != null && !f.getNombreIngles().isBlank() ? f.getNombreIngles()
				: f.getNombre();
		String identificador = Normalizer.normalize(base, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase()
				.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
		if (identificador.isBlank()) {
			identificador = "pokemon";
		}
		if (identificador.length() > 40) {
			identificador = identificador.substring(0, 40);
		}
		if (gestionRepo.existeIdentificador(identificador)) {
			identificador = identificador + "-" + idEspecie;
		}
		return identificador;
	}

	/** De metros (formulario) a decímetros (base de datos). */
	private int aDecimetros(double metros) {
		return (int) Math.round(metros * 10);
	}

	/** De kilogramos (formulario) a hectogramos (base de datos). */
	private int aHectogramos(double kilogramos) {
		return (int) Math.round(kilogramos * 10);
	}
}