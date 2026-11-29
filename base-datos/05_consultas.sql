--  PROYECTO FINAL BASES DE DATOS — POKÉDEX REGIONAL
--  05_consultas.sql — 12 consultas avanzadas (sección 7)


USE pokedex_nacional;

-- --------------------------------------------------------------
-- CONSULTA 1 — JOIN de 3 o más tablas
-- ¿Qué tipos tiene cada Pokémon y en qué regiones aparece?
-- Une 8 tablas: especie, especie_idioma, pokemon, pokemon_tipo,
-- tipo, especie_subregion, subregion y region.
-- --------------------------------------------------------------
SELECT e.id_especie                                      AS numero,
       ei.nombre                                         AS pokemon,
       GROUP_CONCAT(DISTINCT t.nombre SEPARATOR ' / ')   AS tipos,
       GROUP_CONCAT(DISTINCT r.nombre SEPARATOR ', ')    AS regiones
FROM especie e
JOIN especie_idioma ei    ON ei.id_especie = e.id_especie AND ei.id_idioma = 7
JOIN pokemon p            ON p.id_especie = e.id_especie AND p.es_forma_base = TRUE
JOIN pokemon_tipo pt      ON pt.id_pokemon = p.id_pokemon
JOIN tipo t               ON t.id_tipo = pt.id_tipo
LEFT JOIN especie_subregion es ON es.id_especie = e.id_especie
LEFT JOIN subregion s     ON s.id_subregion = es.id_subregion
LEFT JOIN region r        ON r.id_region = s.id_region
WHERE e.id_especie <= 30
GROUP BY e.id_especie, ei.nombre
ORDER BY e.id_especie;

-- --------------------------------------------------------------
-- CONSULTA 2 — Filtro con IN sobre varias regiones
-- ¿Qué Pokémon aparecen en Kanto (1) o en Johto (2)?
-- Es la misma idea del filtro de varias regiones de la app.
-- --------------------------------------------------------------
SELECT DISTINCT e.id_especie AS numero,
       ei.nombre             AS pokemon
FROM especie e
JOIN especie_idioma ei    ON ei.id_especie = e.id_especie AND ei.id_idioma = 7
JOIN especie_subregion es ON es.id_especie = e.id_especie
JOIN subregion s          ON s.id_subregion = es.id_subregion
WHERE s.id_region IN (1, 2)
ORDER BY e.id_especie;

-- --------------------------------------------------------------
-- CONSULTA 3 — JOIN + ORDER BY
-- Todos los ataques de Pikachu, del más fuerte al más débil.
-- Los ataques sin poder (NULL, ataques de estado) quedan al final.
-- --------------------------------------------------------------
SELECT m.nombre            AS ataque,
       t.nombre            AS tipo,
       c.nombre            AS categoria,
       m.potencia          AS poder,
       m.precision_ataque  AS precision_ataque
FROM pokemon_movimiento pm
JOIN movimiento m        ON m.id_movimiento = pm.id_movimiento
JOIN tipo t              ON t.id_tipo = m.id_tipo
LEFT JOIN clase_danio c  ON c.id_clase = m.id_clase
WHERE pm.id_pokemon = 25
GROUP BY m.id_movimiento, m.nombre, t.nombre, c.nombre, m.potencia, m.precision_ataque
ORDER BY m.potencia IS NULL, m.potencia DESC, m.nombre;

-- --------------------------------------------------------------
-- CONSULTA 4 — Filtro por género
-- ¿Qué Pokémon no tienen género?
-- (Se puede cambiar por 'Solo macho', 'Solo hembra' o 'Macho y hembra')
-- --------------------------------------------------------------
SELECT e.id_especie AS numero,
       ei.nombre    AS pokemon,
       g.nombre     AS genero
FROM especie e
JOIN genero g          ON g.id_genero = e.id_genero
JOIN especie_idioma ei ON ei.id_especie = e.id_especie AND ei.id_idioma = 7
WHERE g.nombre = 'Sin género'
ORDER BY e.id_especie;

-- --------------------------------------------------------------
-- CONSULTA 5 — GROUP BY + HAVING
-- En cada región, ¿qué tipos tienen más de 20 Pokémon?
-- --------------------------------------------------------------
SELECT r.nombre                      AS region,
       t.nombre                      AS tipo,
       COUNT(DISTINCT e.id_especie)  AS total_pokemon
FROM region r
JOIN subregion s          ON s.id_region = r.id_region
JOIN especie_subregion es ON es.id_subregion = s.id_subregion
JOIN especie e            ON e.id_especie = es.id_especie
JOIN pokemon p            ON p.id_especie = e.id_especie AND p.es_forma_base = TRUE
JOIN pokemon_tipo pt      ON pt.id_pokemon = p.id_pokemon
JOIN tipo t               ON t.id_tipo = pt.id_tipo
GROUP BY r.id_region, r.nombre, t.id_tipo, t.nombre
HAVING COUNT(DISTINCT e.id_especie) > 20
ORDER BY r.id_region, total_pokemon DESC;

-- --------------------------------------------------------------
-- CONSULTA 6 — Subconsulta en WHERE
-- ¿Qué Pokémon pueden aprender más ataques que el promedio?
-- La primera subconsulta (correlacionada) cuenta los ataques de cada
-- Pokémon; la segunda calcula el promedio de todos.
-- --------------------------------------------------------------
SELECT p.id_pokemon,
       ei.nombre AS pokemon,
       (SELECT COUNT(DISTINCT pm.id_movimiento)
          FROM pokemon_movimiento pm
         WHERE pm.id_pokemon = p.id_pokemon) AS total_ataques
FROM pokemon p
JOIN especie_idioma ei ON ei.id_especie = p.id_especie AND ei.id_idioma = 7
WHERE p.es_forma_base = TRUE
  AND (SELECT COUNT(DISTINCT pm.id_movimiento)
         FROM pokemon_movimiento pm
        WHERE pm.id_pokemon = p.id_pokemon)
      > (SELECT AVG(conteo.total)
           FROM (SELECT COUNT(DISTINCT id_movimiento) AS total
                   FROM pokemon_movimiento
                  GROUP BY id_pokemon) AS conteo)
ORDER BY total_ataques DESC
LIMIT 30;

-- --------------------------------------------------------------
-- CONSULTA 7 — NOT EXISTS
-- ¿Qué Pokémon no tienen ninguna evolución?
-- (No evolucionan de nadie y tampoco evolucionan a nadie)
-- --------------------------------------------------------------
SELECT e.id_especie AS numero,
       ei.nombre    AS pokemon
FROM especie e
JOIN especie_idioma ei ON ei.id_especie = e.id_especie AND ei.id_idioma = 7
WHERE NOT EXISTS (SELECT 1 FROM evolucion ev WHERE ev.id_preevolucion = e.id_especie)
  AND NOT EXISTS (SELECT 1 FROM evolucion ev WHERE ev.id_evolucion = e.id_especie)
ORDER BY e.id_especie;

-- --------------------------------------------------------------
-- CONSULTA 8 — LEFT JOIN para hallar faltantes
-- ¿Qué regiones no tienen ningún Pokémon asignado?
-- El LEFT JOIN conserva las regiones aunque no tengan subregiones
-- ni Pokémon; el COUNT de esas regiones da 0.
-- --------------------------------------------------------------
SELECT r.id_region,
       r.nombre                  AS region,
       COUNT(es.id_especie)      AS total_pokemon
FROM region r
LEFT JOIN subregion s          ON s.id_region = r.id_region
LEFT JOIN especie_subregion es ON es.id_subregion = s.id_subregion
GROUP BY r.id_region, r.nombre
HAVING COUNT(es.id_especie) = 0;

-- --------------------------------------------------------------
-- CONSULTA 9 — Funciones de agregación (COUNT, AVG, MAX)
-- Por cada tipo: cuántos Pokémon hay, su peso promedio y el
-- ataque con mayor poder de ese tipo.
-- --------------------------------------------------------------
SELECT t.nombre                               AS tipo,
       COUNT(DISTINCT p.id_pokemon)           AS total_pokemon,
       ROUND(AVG(p.peso) / 10, 1)             AS peso_promedio_kg,
       (SELECT MAX(m.potencia)
          FROM movimiento m
         WHERE m.id_tipo = t.id_tipo)         AS mayor_poder,
       (SELECT m.nombre
          FROM movimiento m
         WHERE m.id_tipo = t.id_tipo
         ORDER BY m.potencia DESC
         LIMIT 1)                             AS ataque_mas_fuerte
FROM tipo t
JOIN pokemon_tipo pt ON pt.id_tipo = t.id_tipo
JOIN pokemon p       ON p.id_pokemon = pt.id_pokemon AND p.es_forma_base = TRUE
GROUP BY t.id_tipo, t.nombre
ORDER BY peso_promedio_kg DESC;

-- --------------------------------------------------------------
-- CONSULTA 10 — INTERSECT
-- ¿Qué Pokémon aparecen en Kanto (1) y también en Johto (2)?
-- INTERSECT existe desde MySQL 8.0.31 (revisa con SELECT VERSION();).
-- Si tu versión es más vieja, usa la versión con IN de abajo.
-- --------------------------------------------------------------
SELECT e.id_especie AS numero, ei.nombre AS pokemon
FROM especie e
JOIN especie_idioma ei    ON ei.id_especie = e.id_especie AND ei.id_idioma = 7
JOIN especie_subregion es ON es.id_especie = e.id_especie
JOIN subregion s          ON s.id_subregion = es.id_subregion
WHERE s.id_region = 1
INTERSECT
SELECT e.id_especie AS numero, ei.nombre AS pokemon
FROM especie e
JOIN especie_idioma ei    ON ei.id_especie = e.id_especie AND ei.id_idioma = 7
JOIN especie_subregion es ON es.id_especie = e.id_especie
JOIN subregion s          ON s.id_subregion = es.id_subregion
WHERE s.id_region = 2
ORDER BY numero;

-- --------------------------------------------------------------
-- CONSULTA 11 — CTE recursiva
-- Cadena completa de evolución de Eevee (#133).
-- La parte de arriba del UNION es el punto de partida; la de abajo
-- se repite buscando la siguiente evolución hasta que no haya más.
-- --------------------------------------------------------------
WITH RECURSIVE cadena AS (
  SELECT id_especie, 0 AS etapa
  FROM especie
  WHERE id_especie = 133
  UNION ALL
  SELECT ev.id_evolucion, c.etapa + 1
  FROM evolucion ev
  JOIN cadena c ON ev.id_preevolucion = c.id_especie
)
SELECT c.etapa,
       c.id_especie AS numero,
       ei.nombre    AS pokemon
FROM cadena c
JOIN especie_idioma ei ON ei.id_especie = c.id_especie AND ei.id_idioma = 7
ORDER BY c.etapa, c.id_especie;

-- --------------------------------------------------------------
-- CONSULTA 12 — Función de ventana (RANK)
-- Top 3 de ataques con más poder dentro de cada tipo.
-- RANK() numera los ataques de cada tipo (PARTITION BY) ordenados
-- por poder; los empates reciben el mismo puesto.
-- --------------------------------------------------------------
SELECT tipo, ataque, poder, puesto
FROM (
  SELECT t.nombre   AS tipo,
         m.nombre   AS ataque,
         m.potencia AS poder,
         RANK() OVER (PARTITION BY m.id_tipo ORDER BY m.potencia DESC) AS puesto
  FROM movimiento m
  JOIN tipo t ON t.id_tipo = m.id_tipo
  WHERE m.potencia IS NOT NULL
) AS ranking
WHERE puesto <= 3
ORDER BY tipo, puesto, ataque;

-- --------------------------------------------------------------
-- CONSULTA 13 (opcional, suma puntos) — Vista + función + CASE
-- Usa la vista v_pokemon_resumen y la función fn_total_estadisticas,
-- y clasifica a cada legendario según el total de sus estadísticas.
-- --------------------------------------------------------------
SELECT v.id_especie                         AS numero,
       v.nombre                             AS pokemon,
       v.tipos,
       fn_total_estadisticas(v.id_pokemon)  AS total_estadisticas,
       CASE
         WHEN fn_total_estadisticas(v.id_pokemon) >= 670 THEN 'Muy fuerte'
         WHEN fn_total_estadisticas(v.id_pokemon) >= 580 THEN 'Fuerte'
         ELSE 'Normal'
       END                                  AS clasificacion
FROM v_pokemon_resumen v
WHERE v.es_legendario = TRUE
ORDER BY total_estadisticas DESC;
