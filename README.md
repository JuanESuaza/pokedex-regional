# Pokédex Regional — Proyecto final Bases de Datos

Universidad El Bosque · Docente: David Esteban Rodriguez Gomez

Pokédex con las 9 regiones principales (1025 especies, 1351 formas, 919 ataques),
base de datos relacional normalizada a 3FN y aplicación web conectada a ella.

## Tecnologías
- **Base de datos:** MySQL 8.0 (Workbench)
- **Back-end:** Java 21 + Spring Boot 4.1.2, JdbcTemplate (sin ORM), arquitectura MVC
- **Front-end:** Angular 20
- **Datos:** CSV públicos de PokéAPI convertidos a scripts .sql con Node.js

## Estructura
```
base-datos/   scripts 01 a 07 y el generador de inserciones
backend/      API REST (Spring Boot)
frontend/     aplicación web (Angular)
```

## Cómo ejecutarlo
1. En MySQL Workbench ejecutar, en orden: `01_esquema.sql`, `02_insercion_pokemon.sql`,
   `03_insercion_ataques.sql`, `04_insercion_multimedia.sql`.
   Los scripts `05` (consultas), `06` (modificaciones) y `07` (alertas) se corren después.
2. Crear `backend/credenciales.properties` (no está en el repositorio):
   ```
   spring.datasource.username=root
   spring.datasource.password=TU_CONTRASEÑA
   ```
3. Las imágenes y gritos no están en el repositorio por su tamaño. Se descargan con
   `node base-datos/generador/descargar_multimedia.js` (quedan en `backend/media`).
4. Correr el back desde Eclipse (`PokedexapiApplication`) → http://localhost:8081
   (Swagger: http://localhost:8081/swagger-ui.html)
5. Correr el front desde WebStorm con el script `start` → http://localhost:4200
