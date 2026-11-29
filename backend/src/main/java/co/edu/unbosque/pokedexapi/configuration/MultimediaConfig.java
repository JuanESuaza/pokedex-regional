package co.edu.unbosque.pokedexapi.configuration;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración que publica la carpeta media (imágenes y sonidos de los
 * Pokémon) para que el front pueda mostrarlos.
 *
 * Ejemplo: http://localhost:8081/media/img/normal/25.png
 */
@Configuration
public class MultimediaConfig implements WebMvcConfigurer {

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		String carpetaMedia = Paths.get("media").toAbsolutePath().toUri().toString();
		registry.addResourceHandler("/media/**").addResourceLocations(carpetaMedia);
	}
}