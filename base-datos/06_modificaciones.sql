-- POKÉDEX REGIONAL — 06_modificaciones.sql
-- Sección 8 del documento: 8.1 UPDATE/DELETE y 8.2 ALTER TABLE.

USE pokedex;
SET SQL_SAFE_UPDATES = 0;


-- ==============================================================
-- 0. DATOS DE PRUEBA
-- ==============================================================

INSERT INTO especie (id_especie, identificador, id_generacion, id_genero, es_legendario, es_mitico) VALUES
  (9001, 'pruebamon', 9, 3, FALSE, FALSE),
  (9002, 'ensayix',   9, 4, FALSE, FALSE),
  (9003, 'borradon',  9, 1, FALSE, FALSE);

INSERT INTO especie_idioma (id_especie, id_idioma, nombre, categoria, descripcion) VALUES
  (9001, 7,  'Pruebamon', 'Pokémon Prueba', 'Pokémon creado para probar los UPDATE.'),
  (9001, 9,  'Testmon',   NULL, NULL),
  (9002, 7,  'Ensayix',   'Pokémon Ensayo', 'Pokémon creado para probar los DELETE.'),
  (9002, 9,  'Essayix',   NULL, NULL),
  (9002, 11, 'エッセイクス', NULL, NULL),
  (9003, 7,  'Borradon',  'Pokémon Borrador', 'Este Pokémon será eliminado.');

INSERT INTO pokemon (id_especie, identificador, altura, peso, experiencia_base, es_forma_base) VALUES
  (9001, 'pruebamon', 5, 60,  100, TRUE),
  (9002, 'ensayix',   8, 120, 150, TRUE),
  (9003, 'borradon',  3, 20,  50,  TRUE);

INSERT INTO pokemon_tipo (id_pokemon, slot, id_tipo) VALUES
  ((SELECT id_pokemon FROM pokemon WHERE identificador = 'pruebamon'), 1,
   (SELECT id_tipo FROM tipo WHERE identificador = 'electric')),
  ((SELECT id_pokemon FROM pokemon WHERE identificador = 'ensayix'), 1,
   (SELECT id_tipo FROM tipo WHERE identificador = 'water')),
  ((SELECT id_pokemon FROM pokemon WHERE identificador = 'borradon'), 1,
   (SELECT id_tipo FROM tipo WHERE identificador = 'normal'));

-- Consulta de control: se repite antes y después de cada cambio
SELECT e.id_especie,
       ei.nombre,
       ei.categoria,
       p.altura,
       p.peso,
       GROUP_CONCAT(t.nombre ORDER BY pt.slot SEPARATOR ' / ') AS tipos,
       (SELECT COUNT(*) FROM especie_idioma x
         WHERE x.id_especie = e.id_especie) AS idiomas
FROM especie e
JOIN especie_idioma ei ON ei.id_especie = e.id_especie AND ei.id_idioma = 7
JOIN pokemon p         ON p.id_especie  = e.id_especie AND p.es_forma_base = TRUE
LEFT JOIN pokemon_tipo pt ON pt.id_pokemon = p.id_pokemon
LEFT JOIN tipo t          ON t.id_tipo     = pt.id_tipo
WHERE e.id_especie BETWEEN 9001 AND 9003
GROUP BY e.id_especie, ei.nombre, ei.categoria, p.altura, p.peso;


-- ==============================================================
-- 1. UPDATE (3)
-- ==============================================================

-- UPDATE 1 — Cambiar texto: nueva categoría y descripción en español
-- ANTES
SELECT id_especie, nombre, categoria, descripcion
FROM especie_idioma
WHERE id_especie = 9001 AND id_idioma = 7;

UPDATE especie_idioma
SET categoria   = 'Pokémon Actualizado',
    descripcion = 'Su descripción fue modificada con un UPDATE.'
WHERE id_especie = 9001
  AND id_idioma  = 7;

-- DESPUÉS
SELECT id_especie, nombre, categoria, descripcion
FROM especie_idioma
WHERE id_especie = 9001 AND id_idioma = 7;


-- UPDATE 2 — Cálculo sobre varias filas: duplica el peso y suma
-- 5 dm de altura a las formas de #9001 y #9002
-- ANTES
SELECT id_especie, identificador, altura, peso
FROM pokemon
WHERE id_especie IN (9001, 9002);

UPDATE pokemon
SET peso   = peso * 2,
    altura = altura + 5
WHERE id_especie IN (9001, 9002);

-- DESPUÉS
SELECT id_especie, identificador, altura, peso
FROM pokemon
WHERE id_especie IN (9001, 9002);


-- UPDATE 3 — UPDATE con JOIN y subconsulta: el tipo principal de
-- #9002 pasa de Agua a Fuego
-- ANTES
SELECT p.id_especie, pt.slot, t.nombre AS tipo
FROM pokemon_tipo pt
JOIN pokemon p ON p.id_pokemon = pt.id_pokemon
JOIN tipo t    ON t.id_tipo    = pt.id_tipo
WHERE p.id_especie = 9002;

UPDATE pokemon_tipo pt
JOIN pokemon p ON p.id_pokemon = pt.id_pokemon
SET pt.id_tipo = (SELECT id_tipo FROM tipo WHERE identificador = 'fire')
WHERE p.id_especie = 9002
  AND pt.slot = 1;

-- DESPUÉS
SELECT p.id_especie, pt.slot, t.nombre AS tipo
FROM pokemon_tipo pt
JOIN pokemon p ON p.id_pokemon = pt.id_pokemon
JOIN tipo t    ON t.id_tipo    = pt.id_tipo
WHERE p.id_especie = 9002;


-- ==============================================================
-- 2. DELETE (2)
-- ==============================================================

-- DELETE 1 — Borrar una sola fila: el nombre japonés de #9002
-- ANTES
SELECT * FROM especie_idioma WHERE id_especie = 9002;

DELETE FROM especie_idioma
WHERE id_especie = 9002
  AND id_idioma  = 11;

-- DESPUÉS (quedan solo español e inglés)
SELECT * FROM especie_idioma WHERE id_especie = 9002;


-- DELETE 2 — Borrar la especie #9003 completa.
-- Las FK con ON DELETE CASCADE borran sola su forma, tipos y nombres,
-- y el trigger trg_auditar_borrado_especie deja registro en auditoría.
-- ANTES
SELECT 'especie' AS tabla, COUNT(*) AS filas FROM especie        WHERE id_especie = 9003
UNION ALL
SELECT 'especie_idioma', COUNT(*) FROM especie_idioma WHERE id_especie = 9003
UNION ALL
SELECT 'pokemon',        COUNT(*) FROM pokemon        WHERE id_especie = 9003;

DELETE FROM especie
WHERE id_especie = 9003;

-- DESPUÉS (todo en 0 gracias al CASCADE)
SELECT 'especie' AS tabla, COUNT(*) AS filas FROM especie        WHERE id_especie = 9003
UNION ALL
SELECT 'especie_idioma', COUNT(*) FROM especie_idioma WHERE id_especie = 9003
UNION ALL
SELECT 'pokemon',        COUNT(*) FROM pokemon        WHERE id_especie = 9003;

-- Evidencia del trigger de auditoría
SELECT * FROM auditoria_borrado ORDER BY id_auditoria DESC LIMIT 5;


-- ==============================================================
-- 3. TRANSACCIONES
-- ==============================================================

-- 3.1 ROLLBACK: se borra #9001 dentro de una transacción y luego se
-- deshace. El Pokémon vuelve y también se deshace el registro que
-- el trigger había escrito en la auditoría.
START TRANSACTION;

DELETE FROM especie WHERE id_especie = 9001;

-- Dentro de la transacción ya no aparece
SELECT COUNT(*) AS existe_9001 FROM especie WHERE id_especie = 9001;

ROLLBACK;

-- Después del ROLLBACK vuelve a existir (debe dar 1)
SELECT COUNT(*) AS existe_9001 FROM especie WHERE id_especie = 9001;


-- 3.2 COMMIT: dos cambios que deben quedar juntos o no quedar.
-- #9001 pasa a ser legendario y se le sube la experiencia base.
START TRANSACTION;

UPDATE especie
SET es_legendario = TRUE
WHERE id_especie = 9001;

UPDATE pokemon
SET experiencia_base = 300
WHERE id_especie = 9001;

COMMIT;

SELECT e.id_especie, e.es_legendario, p.experiencia_base
FROM especie e
JOIN pokemon p ON p.id_especie = e.id_especie
WHERE e.id_especie = 9001;


-- ==============================================================
-- 4. ALTER TABLE (3)
-- ==============================================================

-- ALTER 1 — ADD COLUMN: fecha en que se registró cada especie.
-- Lleva DEFAULT, así las 1025 filas que ya existen la reciben sola.
-- ANTES
DESCRIBE especie;

ALTER TABLE especie
  ADD COLUMN fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- DESPUÉS
DESCRIBE especie;
SELECT id_especie, identificador, fecha_registro FROM especie LIMIT 5;


-- ALTER 2 — MODIFY COLUMN: la descripción de la Pokédex pasa de
-- 500 a 600 caracteres para textos más largos.
-- ANTES
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'pokedex'
  AND TABLE_NAME   = 'especie_idioma'
  AND COLUMN_NAME  = 'descripcion';

ALTER TABLE especie_idioma
  MODIFY COLUMN descripcion VARCHAR(600) NULL;

-- DESPUÉS
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'pokedex'
  AND TABLE_NAME   = 'especie_idioma'
  AND COLUMN_NAME  = 'descripcion';


-- ALTER 3 — Cambiar una restricción: la experiencia base solo decía
-- ">= 0"; ahora además tiene un máximo de 1000.
-- Primero se comprueba que ningún dato actual rompe la nueva regla.
SELECT MAX(experiencia_base) AS maxima_actual FROM pokemon;

-- ANTES
SELECT CONSTRAINT_NAME, CHECK_CLAUSE
FROM information_schema.CHECK_CONSTRAINTS
WHERE CONSTRAINT_SCHEMA = 'pokedex'
  AND CONSTRAINT_NAME   = 'chk_pokemon_exp';

ALTER TABLE pokemon
  DROP CHECK chk_pokemon_exp,
  ADD CONSTRAINT chk_pokemon_exp CHECK (experiencia_base BETWEEN 0 AND 1000);

-- DESPUÉS
SELECT CONSTRAINT_NAME, CHECK_CLAUSE
FROM information_schema.CHECK_CONSTRAINTS
WHERE CONSTRAINT_SCHEMA = 'pokedex'
  AND CONSTRAINT_NAME   = 'chk_pokemon_exp';

-- Prueba de la nueva regla (DEBE DAR ERROR 3819, es lo esperado):
-- UPDATE pokemon SET experiencia_base = 5000 WHERE id_especie = 9001;


-- ==============================================================
-- 5. LIMPIEZA: se borran los Pokémon de prueba con el procedimiento
-- (que usa su propia transacción con COMMIT / ROLLBACK)
-- ==============================================================

CALL sp_eliminar_pokemon(9001, 'script-06');
CALL sp_eliminar_pokemon(9002, 'script-06');

-- La auditoría muestra los 3 borrados: #9003 (DELETE directo) y
-- #9001, #9002 (procedimiento, con usuario 'script-06')
SELECT * FROM auditoria_borrado ORDER BY id_auditoria DESC LIMIT 5;

SET SQL_SAFE_UPDATES = 1;
