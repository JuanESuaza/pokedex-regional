package co.edu.unbosque.pokedexapi.exceptions;

import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Controlador global de excepciones que centraliza las respuestas de error de
 * la API.
 */
@RestControllerAdvice
public class GlobalExceptionController {

	/**
	 * Arma el cuerpo de la respuesta de error.
	 */
	private ResponseEntity<Object> respuesta(String error, String mensaje, HttpStatus estado) {
		Map<String, Object> body = new HashMap<>();
		body.put("error", error);
		body.put("message", mensaje);
		return new ResponseEntity<>(body, estado);
	}

	/**
	 * Recurso que no existe → 404 Not Found.
	 */
	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<Object> handleRecursoNoEncontrado(RecursoNoEncontradoException ex) {
		return respuesta("Recurso no encontrado", ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	/**
	 * Registro repetido → 409 Conflict.
	 */
	@ExceptionHandler(RecursoDuplicadoException.class)
	public ResponseEntity<Object> handleRecursoDuplicado(RecursoDuplicadoException ex) {
		return respuesta("Dato duplicado", ex.getMessage(), HttpStatus.CONFLICT);
	}

	/**
	 * Regla del negocio incumplida → 400 Bad Request.
	 */
	@ExceptionHandler(DatosInvalidosException.class)
	public ResponseEntity<Object> handleDatosInvalidos(DatosInvalidosException ex) {
		return respuesta("Datos inválidos", ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	/**
	 * Errores de las anotaciones de validación (@NotBlank, @Min...) → 400. Devuelve
	 * el primer mensaje para mostrarlo en el formulario.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Object> handleValidacion(MethodArgumentNotValidException ex) {
		String mensaje = ex.getBindingResult().getFieldErrors().stream().map(error -> error.getDefaultMessage())
				.findFirst().orElse("Datos inválidos");
		return respuesta("Datos inválidos", mensaje, HttpStatus.BAD_REQUEST);
	}

	/**
	 * La base de datos rechazó la operación por una restricción (FOREIGN KEY,
	 * UNIQUE, CHECK) → 409 Conflict.
	 */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Object> handleIntegridad(DataIntegrityViolationException ex) {
		String mensaje = ex.getMostSpecificCause().getMessage();
		return respuesta("La base de datos rechazó la operación", mensaje, HttpStatus.CONFLICT);
	}

	/**
	 * Cualquier otra excepción no controlada → 500.
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Object> handleGeneral(Exception ex) {
		return respuesta("Error interno del servidor", ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
	}
}