-- ==============================================================
-- POKÉDEX REGIONAL — 07_alertas.sql
-- Sección 8.3 del documento: alertas antes de borrar.
--
--   Capa 1 (aplicación): ventana de confirmación en Angular.
--          → se muestra con captura de la app, no va en este script.
--   Capa 2 (BD, borrado de datos): trigger de auditoría.
--   Capa 3 (BD, datos con dependencias y tablas): trigger de alerta,
--          FOREIGN KEY con RESTRICT / CASCADE y procedimiento antes
--          de un DROP TABLE (respaldo previo).
--
-- CÓMO EJECUTARLO: sombrear cada sentencia y Ctrl + Shift + Enter.
-- Las marcadas con "DEBE DAR ERROR" fallan a propósito: el mensaje
-- de error en el panel Output ES la evidencia (tomar captura).
-- ==============================================================

USE pokedex_nacional;
SET SQL_SAFE_UPDATES = 0;


-- ==============================================================
-- CAPA 2 — TRIGGER DE AUDITORÍA (quién, cuándo y qué se borró)
-- ==============================================================

-- Código del trigger (para pegarlo en el documento)
SHOW CREATE TRIGGER trg_auditar_borrado_especie;

-- Contenido de la tabla de auditoría (captura)
SELECT * FROM auditoria_borrado ORDER BY id_auditoria;


-- ==============================================================
-- CAPA 3.1 — BORRAR UNA REGIÓN CON POKÉMON ASOCIADOS
-- ==============================================================

-- ANTES: cuántos Pokémon tiene cada región
SELECT r.id_region, r.nombre AS region,
       COUNT(DISTINCT es.id_especie) AS total_pokemon
FROM region r
LEFT JOIN subregion s          ON s.id_region     = r.id_region
LEFT JOIN especie_subregion es ON es.id_subregion = s.id_subregion
GROUP BY r.id_region, r.nombre
ORDER BY r.id_region;

-- Intento de borrar Kanto → DEBE DAR ERROR 1644:
-- "ALERTA: no se puede borrar la región Kanto porque tiene N Pokémon asociados"
-- (lo lanza el trigger trg_alerta_borrado_region)
DELETE FROM region WHERE id_region = 1;

-- DESPUÉS: Kanto sigue existiendo
SELECT * FROM region WHERE id_region = 1;


-- Una región SIN Pokémon (Orre) sí se deja borrar: el trigger solo
-- bloquea cuando hay datos asociados. Se hace dentro de una
-- transacción con ROLLBACK para no perder la región.
SELECT COUNT(*) AS subregiones_de_orre FROM subregion WHERE id_region = 11;

START TRANSACTION;
DELETE FROM region WHERE id_region = 11;
SELECT COUNT(*) AS existe_orre FROM region WHERE id_region = 11;   -- 0
ROLLBACK;
SELECT COUNT(*) AS existe_orre FROM region WHERE id_region = 11;   -- 1


-- ==============================================================
-- CAPA 3.2 — LA FOREIGN KEY LO IMPIDE (ON DELETE RESTRICT)
-- ==============================================================

-- Borrar una subregión que tiene Pokémon → DEBE DAR ERROR 1451:
-- "Cannot delete or update a parent row: a foreign key constraint fails"
-- (fk_es_subregion es RESTRICT: no se pierden números regionales)
SELECT s.id_subregion, s.nombre, COUNT(*) AS pokemon
FROM subregion s
JOIN especie_subregion es ON es.id_subregion = s.id_subregion
WHERE s.id_region = 1
GROUP BY s.id_subregion, s.nombre;

DELETE FROM subregion
WHERE id_subregion = (SELECT id FROM (SELECT MIN(id_subregion) AS id
                                       FROM subregion WHERE id_region = 1) x);

-- Borrar el tipo Fuego, que usan muchos Pokémon y ataques
-- → DEBE DAR ERROR 1451 (fk_pt_tipo y fk_mov_tipo son RESTRICT)
DELETE FROM tipo WHERE identificador = 'fire';

-- DESPUÉS: el tipo sigue ahí
SELECT * FROM tipo WHERE identificador = 'fire';


-- ==============================================================
-- CAPA 3.3 — LA FOREIGN KEY LO PROPAGA (ON DELETE CASCADE)
-- Ya quedó demostrado en 06_modificaciones.sql (DELETE 2): al borrar
-- la especie #9003 se borraron solos sus nombres, forma y tipos.
-- ==============================================================


-- ==============================================================
-- CAPA 3.4 — DROP TABLE: QUÉ PASA Y QUÉ PROCEDIMIENTO SE SIGUE
-- ==============================================================

-- Intento directo de borrar la tabla tipo → DEBE DAR ERROR 3730:
-- "Cannot drop table 'tipo' referenced by a foreign key constraint"
DROP TABLE tipo;

-- Procedimiento seguro antes de un DROP TABLE:

-- Paso 1: revisar qué tablas dependen de la que se quiere borrar
SELECT TABLE_NAME        AS tabla_hija,
       CONSTRAINT_NAME   AS llave_foranea,
       COLUMN_NAME       AS columna
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA          = DATABASE()
  AND REFERENCED_TABLE_NAME = 'region';

-- Paso 2: hacer un respaldo (misma estructura + mismos datos)
CREATE TABLE respaldo_region LIKE region;
INSERT INTO respaldo_region SELECT * FROM region;

-- Paso 3: comprobar que el respaldo está completo
SELECT (SELECT COUNT(*) FROM region)          AS filas_original,
       (SELECT COUNT(*) FROM respaldo_region) AS filas_respaldo;

-- Paso 4: intentar el DROP. Como subregion depende de region,
-- MySQL lo bloquea → DEBE DAR ERROR 3730. Para borrarla de verdad
-- habría que eliminar primero las tablas hijas (o sus FK), y por eso
-- el respaldo se hace antes.
DROP TABLE region;

-- Paso 5: el respaldo no tiene dependencias, así que ese sí se puede
-- borrar cuando ya no se necesite (se deja comentado para conservarlo)
-- DROP TABLE respaldo_region;

-- Respaldo completo de toda la base (fuera de MySQL, en cmd):
-- mysqldump -u root -p pokedex_nacional > respaldo_pokedex.sql


SET SQL_SAFE_UPDATES = 1;
