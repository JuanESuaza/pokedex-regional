--  PROYECTO FINAL BASES DE DATOS — POKÉDEX REGIONAL
--  01_esquema.sql — Script de creación (DDL)

DROP DATABASE IF EXISTS pokedex_nacional;

-- utf8mb4 es obligatorio para guardar los nombres en japonés (ピカチュウ)
CREATE DATABASE pokedex_nacional
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE pokedex_nacional;


-- 2. CATÁLOGOS

CREATE TABLE idioma (
  id_idioma  INT          PRIMARY KEY,
  codigo     VARCHAR(10)  NOT NULL UNIQUE,   -- es, en, ja
  nombre     VARCHAR(30)  NOT NULL
);

-- Generación en la que apareció cada especie (I a IX)
CREATE TABLE generacion (
  id_generacion  INT          PRIMARY KEY,
  nombre         VARCHAR(30)  NOT NULL UNIQUE
);

-- Género posible de una especie
CREATE TABLE genero (
  id_genero  INT          PRIMARY KEY,
  nombre     VARCHAR(20)  NOT NULL UNIQUE    -- Solo macho, Solo hembra...
);

-- Tipos: Fuego, Agua, Planta...
CREATE TABLE tipo (
  id_tipo        INT          PRIMARY KEY,
  identificador  VARCHAR(30)  NOT NULL UNIQUE,  -- fire, water...
  nombre         VARCHAR(30)  NOT NULL          -- Fuego, Agua...
);

-- Categoría de un ataque: Físico, Especial, Estado
CREATE TABLE clase_danio (
  id_clase  INT          PRIMARY KEY,
  nombre    VARCHAR(20)  NOT NULL UNIQUE
);

-- Cómo se aprende un ataque: por nivel, MT, huevo, tutor...
CREATE TABLE metodo_aprendizaje (
  id_metodo      INT          PRIMARY KEY,
  identificador  VARCHAR(40)  NOT NULL UNIQUE,
  nombre         VARCHAR(40)  NOT NULL
);

-- Estadísticas base: PS, Ataque, Defensa, At. Esp., Def. Esp., Velocidad
CREATE TABLE estadistica (
  id_estadistica  INT          PRIMARY KEY,
  nombre          VARCHAR(30)  NOT NULL UNIQUE
);

-- Habilidades: Elec. Estática, Espesura, Mar Llamas...
CREATE TABLE habilidad (
  id_habilidad   INT          PRIMARY KEY,
  identificador  VARCHAR(50)  NOT NULL UNIQUE,
  nombre         VARCHAR(60)  NOT NULL
);

-- Variante de imagen: Normal o Shiny
CREATE TABLE variante (
  id_variante  INT          PRIMARY KEY,
  nombre       VARCHAR(20)  NOT NULL UNIQUE
);

-- Tipo de sonido: grito actual o grito clásico
CREATE TABLE tipo_sonido (
  id_tipo_sonido  INT          PRIMARY KEY,
  nombre          VARCHAR(20)  NOT NULL UNIQUE
);

-- 3. ESPECIE, EVOLUCIONES Y NOMBRES

CREATE TABLE especie (
  id_especie     INT          PRIMARY KEY,      -- número nacional (#0025)
  identificador  VARCHAR(50)  NOT NULL UNIQUE,  -- pikachu
  id_generacion  INT          NOT NULL,
  id_genero      INT          NOT NULL,
  es_legendario  BOOLEAN      NOT NULL DEFAULT FALSE,
  es_mitico      BOOLEAN      NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_especie_generacion FOREIGN KEY (id_generacion)
    REFERENCES generacion(id_generacion) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_especie_genero FOREIGN KEY (id_genero)
    REFERENCES genero(id_genero) ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE evolucion (
  id_preevolucion  INT  NOT NULL,
  id_evolucion     INT  NOT NULL,
  PRIMARY KEY (id_preevolucion, id_evolucion),
  CONSTRAINT fk_evolucion_pre FOREIGN KEY (id_preevolucion)
    REFERENCES especie(id_especie) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_evolucion_evo FOREIGN KEY (id_evolucion)
    REFERENCES especie(id_especie) ON DELETE CASCADE ON UPDATE CASCADE
);

-- Nombre, categoría y descripción de la especie en cada idioma.
CREATE TABLE especie_idioma (
  id_especie   INT           NOT NULL,
  id_idioma    INT           NOT NULL,
  nombre       VARCHAR(60)   NOT NULL,   -- Pikachu / ピカチュウ
  categoria    VARCHAR(60)   NULL,       -- Pokémon Ratón
  descripcion  VARCHAR(500)  NULL,       -- texto de la Pokédex
  PRIMARY KEY (id_especie, id_idioma),
  CONSTRAINT fk_ei_especie FOREIGN KEY (id_especie)
    REFERENCES especie(id_especie) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_ei_idioma FOREIGN KEY (id_idioma)
    REFERENCES idioma(id_idioma) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 4. POKÉMON (FORMAS), TIPOS, ESTADÍSTICAS Y HABILIDADES

CREATE TABLE pokemon (
  id_pokemon        INT          PRIMARY KEY AUTO_INCREMENT,
  id_especie        INT          NOT NULL,
  identificador     VARCHAR(60)  NOT NULL UNIQUE,  -- raichu-alola
  altura            INT          NOT NULL,         -- en decímetros
  peso              INT          NOT NULL,         -- en hectogramos
  experiencia_base  INT          NULL,
  es_forma_base     BOOLEAN      NOT NULL DEFAULT TRUE,
  CONSTRAINT chk_pokemon_altura CHECK (altura >= 0),
  CONSTRAINT chk_pokemon_peso   CHECK (peso >= 0),
  CONSTRAINT chk_pokemon_exp    CHECK (experiencia_base >= 0),
  CONSTRAINT fk_pokemon_especie FOREIGN KEY (id_especie)
    REFERENCES especie(id_especie) ON DELETE CASCADE ON UPDATE CASCADE
);

-- Un Pokémon tiene 1 o 2 tipos (slot 1 = primario, slot 2 = secundario)
CREATE TABLE pokemon_tipo (
  id_pokemon  INT  NOT NULL,
  slot        INT  NOT NULL,
  id_tipo     INT  NOT NULL,
  PRIMARY KEY (id_pokemon, slot),
  CONSTRAINT chk_pokemon_tipo_slot CHECK (slot BETWEEN 1 AND 2),
  CONSTRAINT fk_pt_pokemon FOREIGN KEY (id_pokemon)
    REFERENCES pokemon(id_pokemon) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_pt_tipo FOREIGN KEY (id_tipo)
    REFERENCES tipo(id_tipo) ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE pokemon_estadistica (
  id_pokemon      INT  NOT NULL,
  id_estadistica  INT  NOT NULL,
  valor_base      INT  NOT NULL,
  PRIMARY KEY (id_pokemon, id_estadistica),
  CONSTRAINT chk_pe_valor CHECK (valor_base BETWEEN 1 AND 255),
  CONSTRAINT fk_pe_pokemon FOREIGN KEY (id_pokemon)
    REFERENCES pokemon(id_pokemon) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_pe_estadistica FOREIGN KEY (id_estadistica)
    REFERENCES estadistica(id_estadistica) ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE pokemon_habilidad (
  id_pokemon    INT      NOT NULL,
  id_habilidad  INT      NOT NULL,
  es_oculta     BOOLEAN  NOT NULL DEFAULT FALSE,
  PRIMARY KEY (id_pokemon, id_habilidad),
  CONSTRAINT fk_ph_pokemon FOREIGN KEY (id_pokemon)
    REFERENCES pokemon(id_pokemon) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_ph_habilidad FOREIGN KEY (id_habilidad)
    REFERENCES habilidad(id_habilidad) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 5. ATAQUES (todos los que puede aprender cada Pokémon)


CREATE TABLE movimiento (
  id_movimiento     INT          PRIMARY KEY,
  identificador     VARCHAR(60)  NOT NULL UNIQUE,
  nombre            VARCHAR(60)  NOT NULL,      -- en español
  id_tipo           INT          NOT NULL,
  id_clase          INT          NULL,
  potencia          INT          NULL,          -- NULL = no hace daño
  pp                INT          NULL,
  precision_ataque  INT          NULL,          -- NULL = nunca falla
  CONSTRAINT chk_mov_potencia  CHECK (potencia > 0),
  CONSTRAINT chk_mov_pp        CHECK (pp > 0),
  CONSTRAINT chk_mov_precision CHECK (precision_ataque BETWEEN 1 AND 100),
  CONSTRAINT fk_mov_tipo FOREIGN KEY (id_tipo)
    REFERENCES tipo(id_tipo) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_mov_clase FOREIGN KEY (id_clase)
    REFERENCES clase_danio(id_clase) ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE pokemon_movimiento (
  id_pokemon     INT  NOT NULL,
  id_movimiento  INT  NOT NULL,
  id_metodo      INT  NOT NULL,
  nivel          INT  NULL,     -- solo aplica si el método es "por nivel"
  PRIMARY KEY (id_pokemon, id_movimiento, id_metodo),
  CONSTRAINT chk_pm_nivel CHECK (nivel BETWEEN 0 AND 100),
  CONSTRAINT fk_pm_pokemon FOREIGN KEY (id_pokemon)
    REFERENCES pokemon(id_pokemon) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_pm_movimiento FOREIGN KEY (id_movimiento)
    REFERENCES movimiento(id_movimiento) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_pm_metodo FOREIGN KEY (id_metodo)
    REFERENCES metodo_aprendizaje(id_metodo) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 6. REGIONES, SUBREGIONES Y NÚMERO REGIONAL

CREATE TABLE region (
  id_region      INT          PRIMARY KEY,
  identificador  VARCHAR(30)  NOT NULL UNIQUE,
  nombre         VARCHAR(30)  NOT NULL
);

CREATE TABLE subregion (
  id_subregion   INT          PRIMARY KEY,
  id_region      INT          NOT NULL,
  identificador  VARCHAR(50)  NOT NULL UNIQUE,
  nombre         VARCHAR(60)  NOT NULL,
  CONSTRAINT fk_subregion_region FOREIGN KEY (id_region)
    REFERENCES region(id_region) ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE especie_subregion (
  id_especie    INT  NOT NULL,
  id_subregion  INT  NOT NULL,
  numero        INT  NOT NULL,
  PRIMARY KEY (id_especie, id_subregion),
  CONSTRAINT chk_es_numero CHECK (numero >= 0),
  CONSTRAINT fk_es_especie FOREIGN KEY (id_especie)
    REFERENCES especie(id_especie) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_es_subregion FOREIGN KEY (id_subregion)
    REFERENCES subregion(id_subregion) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 7. MULTIMEDIA: imágenes (normal / shiny) y sonidos

CREATE TABLE pokemon_imagen (
  id_pokemon   INT           NOT NULL,
  id_variante  INT           NOT NULL,
  ruta         VARCHAR(200)  NOT NULL,   -- media/img/shiny/25.png
  PRIMARY KEY (id_pokemon, id_variante),
  CONSTRAINT fk_pi_pokemon FOREIGN KEY (id_pokemon)
    REFERENCES pokemon(id_pokemon) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_pi_variante FOREIGN KEY (id_variante)
    REFERENCES variante(id_variante) ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE pokemon_sonido (
  id_pokemon      INT           NOT NULL,
  id_tipo_sonido  INT           NOT NULL,
  ruta            VARCHAR(200)  NOT NULL,   -- media/sonido/actual/25.ogg
  PRIMARY KEY (id_pokemon, id_tipo_sonido),
  CONSTRAINT fk_ps_pokemon FOREIGN KEY (id_pokemon)
    REFERENCES pokemon(id_pokemon) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_ps_tipo_sonido FOREIGN KEY (id_tipo_sonido)
    REFERENCES tipo_sonido(id_tipo_sonido) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 8. AUDITORÍA DE BORRADOS

CREATE TABLE auditoria_borrado (
  id_auditoria  INT           PRIMARY KEY AUTO_INCREMENT,
  tabla         VARCHAR(40)   NOT NULL,
  id_registro   INT           NOT NULL,
  descripcion   VARCHAR(200)  NOT NULL,
  usuario       VARCHAR(100)  NOT NULL,
  fecha         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- 9. ÍNDICES

CREATE INDEX idx_especie_idioma_nombre ON especie_idioma (nombre);
CREATE INDEX idx_movimiento_nombre ON movimiento (nombre);
CREATE INDEX idx_pokemon_especie_base ON pokemon (id_especie, es_forma_base);
CREATE INDEX idx_pokemon_tipo_tipo ON pokemon_tipo (id_tipo);
CREATE INDEX idx_pokemon_movimiento_mov ON pokemon_movimiento (id_movimiento);
CREATE INDEX idx_especie_subregion_sub ON especie_subregion (id_subregion);
CREATE INDEX idx_especie_genero ON especie (id_genero);

-- 10. VISTAS

-- Resumen de cada especie con su forma base: nombres en los 3 idiomas,
-- género, generación, tipos e imagen. La usa el listado de la app.
CREATE VIEW v_pokemon_resumen AS
SELECT e.id_especie,
       p.id_pokemon,
       es.nombre  AS nombre,
       en.nombre  AS nombre_ingles,
       ja.nombre  AS nombre_japones,
       g.id_genero,
       g.nombre   AS genero,
       gen.nombre AS generacion,
       e.es_legendario,
       e.es_mitico,
       (SELECT GROUP_CONCAT(t.nombre ORDER BY pt.slot SEPARATOR ' / ')
          FROM pokemon_tipo pt
          JOIN tipo t ON t.id_tipo = pt.id_tipo
         WHERE pt.id_pokemon = p.id_pokemon) AS tipos,
       img.ruta   AS imagen
FROM especie e
JOIN pokemon p        ON p.id_especie = e.id_especie AND p.es_forma_base = TRUE
JOIN genero g         ON g.id_genero = e.id_genero
JOIN generacion gen   ON gen.id_generacion = e.id_generacion
LEFT JOIN especie_idioma es ON es.id_especie = e.id_especie AND es.id_idioma = 7
LEFT JOIN especie_idioma en ON en.id_especie = e.id_especie AND en.id_idioma = 9
LEFT JOIN especie_idioma ja ON ja.id_especie = e.id_especie AND ja.id_idioma = 11
LEFT JOIN pokemon_imagen img ON img.id_pokemon = p.id_pokemon AND img.id_variante = 1;

-- Todos los ataques de cada forma con su tipo, categoría, poder y precisión.
-- La usa el detalle de la app.
CREATE VIEW v_ataques_pokemon AS
SELECT pm.id_pokemon,
       p.identificador     AS pokemon,
       m.id_movimiento,
       m.nombre            AS ataque,
       t.id_tipo,
       t.identificador     AS tipo_identificador,
       t.nombre            AS tipo,
       c.nombre            AS categoria,
       m.potencia,
       m.precision_ataque,
       m.pp,
       pm.id_metodo,
       ma.nombre           AS metodo,
       pm.nivel
FROM pokemon_movimiento pm
JOIN pokemon p             ON p.id_pokemon = pm.id_pokemon
JOIN movimiento m          ON m.id_movimiento = pm.id_movimiento
JOIN tipo t                ON t.id_tipo = m.id_tipo
LEFT JOIN clase_danio c    ON c.id_clase = m.id_clase
JOIN metodo_aprendizaje ma ON ma.id_metodo = pm.id_metodo;

-- 11. FUNCIÓN Y PROCEDIMIENTO ALMACENADO

DELIMITER $$

-- Suma de las 6 estadísticas base de una forma (el "Total" de la Pokédex)
CREATE FUNCTION fn_total_estadisticas(p_id_pokemon INT)
RETURNS INT
READS SQL DATA
BEGIN
  DECLARE v_total INT;
  SELECT COALESCE(SUM(valor_base), 0) INTO v_total
    FROM pokemon_estadistica
   WHERE id_pokemon = p_id_pokemon;
  RETURN v_total;
END$$

-- Elimina una especie con todas sus formas y datos dentro de una
-- transacción: si algo falla, ROLLBACK y no se borra nada;
-- si todo sale bien, COMMIT.
-- p_usuario queda registrado en la auditoría (lo usa el trigger).
CREATE PROCEDURE sp_eliminar_pokemon(IN p_id_especie INT, IN p_usuario VARCHAR(100))
BEGIN
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    SET @usuario_app = NULL;
    RESIGNAL;   -- vuelve a lanzar el error para que la app lo vea
  END;

  IF NOT EXISTS (SELECT 1 FROM especie WHERE id_especie = p_id_especie) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'No existe un Pokémon con ese número';
  END IF;

  START TRANSACTION;
    SET @usuario_app = p_usuario;
    -- Las FK con ON DELETE CASCADE borran sus nombres, formas, tipos,
    -- ataques, habilidades, imágenes, sonidos, regiones y evoluciones
    DELETE FROM especie WHERE id_especie = p_id_especie;
  COMMIT;
  SET @usuario_app = NULL;
END$$


-- 12. TRIGGERS

-- Trigger 1 (auditoría): antes de borrar una especie guarda quién,
-- cuándo y qué se borró. Es BEFORE para poder leer todavía su nombre.
CREATE TRIGGER trg_auditar_borrado_especie
BEFORE DELETE ON especie
FOR EACH ROW
BEGIN
  INSERT INTO auditoria_borrado (tabla, id_registro, descripcion, usuario)
  VALUES (
    'especie',
    OLD.id_especie,
    CONCAT('Se eliminó el Pokémon #', OLD.id_especie, ' ',
           COALESCE((SELECT nombre FROM especie_idioma
                      WHERE id_especie = OLD.id_especie AND id_idioma = 7),
                    OLD.identificador)),
    COALESCE(@usuario_app, CURRENT_USER())
  );
END$$

-- Trigger 2 (alerta): impide borrar una región que tiene Pokémon
-- asociados y muestra un mensaje claro de por qué.
CREATE TRIGGER trg_alerta_borrado_region
BEFORE DELETE ON region
FOR EACH ROW
BEGIN
  DECLARE v_total INT;
  DECLARE v_mensaje VARCHAR(255);

  SELECT COUNT(DISTINCT es.id_especie) INTO v_total
    FROM subregion s
    JOIN especie_subregion es ON es.id_subregion = s.id_subregion
   WHERE s.id_region = OLD.id_region;

  IF v_total > 0 THEN
    SET v_mensaje = CONCAT('ALERTA: no se puede borrar la región ', OLD.nombre,
                           ' porque tiene ', v_total, ' Pokémon asociados');
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_mensaje;
  END IF;
END$$

-- Trigger 3 (validación): un Pokémon no puede evolucionar de sí mismo
CREATE TRIGGER trg_validar_evolucion
BEFORE INSERT ON evolucion
FOR EACH ROW
BEGIN
  IF NEW.id_preevolucion = NEW.id_evolucion THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Un Pokémon no puede evolucionar de sí mismo';
  END IF;
END$$

DELIMITER ;

-- 13. DATOS FIJOS DE LOS CATÁLOGOS

INSERT INTO idioma (id_idioma, codigo, nombre) VALUES
  (7,  'es', 'Español'),
  (9,  'en', 'Inglés'),
  (11, 'ja', 'Japonés');

INSERT INTO genero (id_genero, nombre) VALUES
  (1, 'Solo macho'),
  (2, 'Solo hembra'),
  (3, 'Macho y hembra'),
  (4, 'Sin género');

INSERT INTO clase_danio (id_clase, nombre) VALUES
  (1, 'Estado'),
  (2, 'Físico'),
  (3, 'Especial');

INSERT INTO estadistica (id_estadistica, nombre) VALUES
  (1, 'PS'),
  (2, 'Ataque'),
  (3, 'Defensa'),
  (4, 'Ataque Especial'),
  (5, 'Defensa Especial'),
  (6, 'Velocidad');

INSERT INTO variante (id_variante, nombre) VALUES
  (1, 'Normal'),
  (2, 'Shiny');

INSERT INTO tipo_sonido (id_tipo_sonido, nombre) VALUES
  (1, 'Grito actual'),
  (2, 'Grito clásico');

SHOW FULL TABLES;
