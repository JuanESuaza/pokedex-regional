package co.edu.unbosque.pokedexapi.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 * Configuración de OpenAPI (Swagger) para documentar la API REST de la Pokédex
 * Nacional.
 */
@Configuration
public class OpenApiConfig {

	/**
	 * Define la información general que aparece en Swagger.
	 *
	 * @return configuración personalizada de OpenAPI
	 */
	@Bean
	public OpenAPI customOpenAPI() {
		String descripcion = """
				<h2>API REST de la Pokédex Pokémon Nacional</h2>
				<p>Provee endpoints para consultar los Pokémon de la base de datos
				MySQL: nombres en español, inglés y japonés, tipos, estadísticas,
				ataques, regiones, imágenes y sonidos.</p>
				<p>Las consultas se hacen con <strong>JdbcTemplate y SQL</strong>,
				sin ningún ORM.</p>
				""";

		return new OpenAPI()
				.info(new Info().title("API Pokédex Pokémon Nacional").version("1.0").description(descripcion));
	}
}