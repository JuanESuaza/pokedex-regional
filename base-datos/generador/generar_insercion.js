/**
 * ==============================================================
 *  PROYECTO FINAL BASES DE DATOS — POKEDEX POKEMON NACIONAL
 *  Paso 2: Generador de scripts de inserción
 *
 *  Este programa NO inserta nada en MySQL. Lee los CSV públicos
 *  del repositorio de PokéAPI (GitHub) y ESCRIBE dos archivos SQL:
 *
 *    02_insercion_pokemon.sql  → especies (con género), evoluciones, formas,
 *                                nombres, tipos, estadísticas, habilidades,
 *                                regiones y subregiones
 *    03_insercion_ataques.sql  → movimientos y qué ataques aprende
 *                                cada Pokémon
 *
 *  Esos .sql son los que se entregan y se ejecutan en Workbench.
 *
 *  Uso (Node 18 o superior, sin instalar nada):
 *      node generar_insercion.js
 * ==============================================================
 */

const fs = require('fs');
const path = require('path');

// --------------------------------------------------------------
// Configuración
// --------------------------------------------------------------

const URL_BASE_CSV =
  'https://raw.githubusercontent.com/PokeAPI/pokeapi/master/data/v2/csv/';

const CARPETA_CSV = path.join(__dirname, 'csv');          // aquí se guardan los CSV
const CARPETA_SALIDA = path.join(__dirname, '..');        // aquí quedan los .sql

const TAMANIO_LOTE = 1000; // filas por cada INSERT

// Idiomas que pide el proyecto (ids de PokéAPI)
const ES = 7;   // español
const EN = 9;   // inglés
const JA = 11;  // japonés
const JA_KANA = 1; // japonés en kana (respaldo si falta el 11)
const IDIOMAS = [ES, EN, JA];

const ARCHIVOS_CSV = [
  'generations.csv',
  'pokemon_species.csv',
  'pokemon_species_names.csv',
  'pokemon_species_flavor_text.csv',
  'pokemon.csv',
  'types.csv',
  'type_names.csv',
  'pokemon_types.csv',
  'pokemon_stats.csv',
  'moves.csv',
  'move_names.csv',
  'pokemon_move_methods.csv',
  'pokemon_moves.csv',
  'regions.csv',
  'region_names.csv',
  'pokedexes.csv',
  'pokedex_prose.csv',
  'pokemon_dex_numbers.csv',
  'abilities.csv',
  'ability_names.csv',
  'pokemon_abilities.csv',
];

// Ids de la tabla genero (ver 01_esquema.sql)
const SOLO_MACHO = 1;
const SOLO_HEMBRA = 2;
const MACHO_Y_HEMBRA = 3;
const SIN_GENERO = 4;

/**
 * Convierte gender_rate de PokéAPI en el id de la tabla genero.
 * gender_rate = probabilidad de ser hembra en octavos:
 *   -1 → sin género, 0 → solo macho, 8 → solo hembra, 1..7 → ambos
 */
function idGenero(genderRate) {
  const valor = parseInt(genderRate, 10);
  if (valor === -1) return SIN_GENERO;
  if (valor === 0) return SOLO_MACHO;
  if (valor === 8) return SOLO_HEMBRA;
  return MACHO_Y_HEMBRA;
}

/** Devuelve el número solo si cumple el CHECK (entre min y max); si no, null. */
function dentroDe(valor, min, max) {
  return valor !== null && valor >= min && valor <= max ? valor : null;
}

// Nombres en español de los métodos de aprendizaje
const METODOS_ES = {
  'level-up': 'Por nivel',
  egg: 'Movimiento huevo',
  tutor: 'Tutor de movimientos',
  machine: 'MT / MO',
  'stadium-surfing-pikachu': 'Pikachu surfista (Stadium)',
  'light-ball-egg': 'Huevo con Bola Luminosa',
  'colosseum-purification': 'Purificación (Colosseum)',
  'xd-shadow': 'Movimiento oscuro (XD)',
  'xd-purification': 'Purificación (XD)',
  'form-change': 'Cambio de forma',
  'zygarde-cube': 'Cubo Zygarde',
  train: 'Entrenamiento',
};

const ROMANOS = ['', 'I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X', 'XI', 'XII'];

// --------------------------------------------------------------
// 1. Descarga de los CSV (solo la primera vez)
// --------------------------------------------------------------

async function descargarCsv() {
  if (!fs.existsSync(CARPETA_CSV)) fs.mkdirSync(CARPETA_CSV);

  for (const archivo of ARCHIVOS_CSV) {
    const destino = path.join(CARPETA_CSV, archivo);
    if (fs.existsSync(destino)) continue;

    process.stdout.write(`Descargando ${archivo}... `);
    const respuesta = await fetch(URL_BASE_CSV + archivo);
    if (!respuesta.ok) {
      throw new Error(`No se pudo descargar ${archivo} (HTTP ${respuesta.status})`);
    }
    fs.writeFileSync(destino, await respuesta.text(), 'utf8');
    console.log('listo');
  }
}

// --------------------------------------------------------------
// 2. Lectura de CSV (soporta comillas y saltos de línea dentro
//    de un campo, que aparecen en las descripciones)
// --------------------------------------------------------------

function leerCsv(archivo) {
  let texto = fs.readFileSync(path.join(CARPETA_CSV, archivo), 'utf8');
  if (texto.charCodeAt(0) === 0xfeff) texto = texto.slice(1); // quita BOM

  const filas = [];
  let fila = [];
  let campo = '';
  let entreComillas = false;

  for (let i = 0; i < texto.length; i++) {
    const c = texto[i];
    if (entreComillas) {
      if (c === '"') {
        if (texto[i + 1] === '"') { campo += '"'; i++; }
        else entreComillas = false;
      } else campo += c;
    } else if (c === '"') entreComillas = true;
    else if (c === ',') { fila.push(campo); campo = ''; }
    else if (c === '\n' || c === '\r') {
      if (c === '\r' && texto[i + 1] === '\n') i++;
      fila.push(campo); campo = '';
      if (fila.length > 1 || fila[0] !== '') filas.push(fila);
      fila = [];
    } else campo += c;
  }
  if (campo !== '' || fila.length > 0) { fila.push(campo); filas.push(fila); }

  // Convierte cada fila en objeto usando el encabezado
  const encabezado = filas.shift();
  return filas.map((f) => {
    const obj = {};
    encabezado.forEach((col, i) => { obj[col] = f[i] === undefined ? '' : f[i]; });
    return obj;
  });
}

// --------------------------------------------------------------
// 3. Utilidades para escribir SQL
// --------------------------------------------------------------

/** Convierte un valor de JavaScript a literal SQL */
function sql(valor) {
  if (valor === null || valor === undefined || valor === '') return 'NULL';
  if (typeof valor === 'boolean') return valor ? 'TRUE' : 'FALSE';
  if (typeof valor === 'number') return String(valor);
  return "'" + String(valor).replace(/\\/g, '\\\\').replace(/'/g, "''") + "'";
}

/** Número entero o null si viene vacío */
function num(texto) {
  return texto === '' || texto === undefined ? null : parseInt(texto, 10);
}

/** Limpia saltos de línea raros de las descripciones */
function limpiarTexto(texto, maximo) {
  const limpio = texto.replace(/[\s\u000c­]+/g, ' ').trim();
  return limpio.length > maximo ? limpio.slice(0, maximo - 3) + '...' : limpio;
}

/** Escribe INSERT agrupados de TAMANIO_LOTE filas */
function bloqueInsert(tabla, columnas, filas) {
  if (filas.length === 0) return `-- (sin datos para ${tabla})\n\n`;
  let salida = `-- ${tabla}: ${filas.length} filas\n`;
  for (let i = 0; i < filas.length; i += TAMANIO_LOTE) {
    const lote = filas.slice(i, i + TAMANIO_LOTE);
    salida += `INSERT INTO ${tabla} (${columnas.join(', ')}) VALUES\n`;
    salida += lote.map((f) => '  (' + f.map(sql).join(', ') + ')').join(',\n');
    salida += ';\n';
  }
  return salida + '\n';
}

/** Busca un nombre por idioma con respaldo en inglés */
function nombreEn(mapa, id, idioma = ES) {
  return mapa.get(`${id}|${idioma}`) || mapa.get(`${id}|${EN}`) || null;
}

const conteo = {}; // resumen final por tabla

// --------------------------------------------------------------
// 4. Construcción de los datos de cada tabla
// --------------------------------------------------------------

function generarPokemon() {
  let sqlTexto = encabezadoSql('02_insercion_pokemon.sql',
    'Especies, formas, nombres en 3 idiomas, tipos, estadísticas, regiones y subregiones');

  // ---------- generacion ----------
  const generaciones = leerCsv('generations.csv').map((g) => {
    const n = num(g.id);
    return [n, `Generación ${ROMANOS[n] || n}`];
  });
  sqlTexto += bloqueInsert('generacion', ['id_generacion', 'nombre'], generaciones);
  conteo.generacion = generaciones.length;

  // ---------- tipo ----------
  const nombresTipo = new Map();
  leerCsv('type_names.csv').forEach((t) => nombresTipo.set(`${t.type_id}|${t.local_language_id}`, t.name));
  const idsTipo = new Set();
  const tipos = leerCsv('types.csv')
    .filter((t) => num(t.id) < 10000) // se excluyen tipos especiales (???, Oscuro de XD)
    .map((t) => {
      idsTipo.add(num(t.id));
      return [num(t.id), t.identifier, nombreEn(nombresTipo, t.id) || t.identifier];
    });
  sqlTexto += bloqueInsert('tipo', ['id_tipo', 'identificador', 'nombre'], tipos);
  conteo.tipo = tipos.length;

  // ---------- especie (con su género) ----------
  const especiesCsv = leerCsv('pokemon_species.csv');
  const idsEspecie = new Set();
  const especies = especiesCsv.map((e) => {
    idsEspecie.add(num(e.id));
    return [num(e.id), e.identifier, num(e.generation_id), idGenero(e.gender_rate),
      e.is_legendary === '1', e.is_mythical === '1'];
  });
  sqlTexto += bloqueInsert('especie',
    ['id_especie', 'identificador', 'id_generacion', 'id_genero', 'es_legendario', 'es_mitico'],
    especies);
  conteo.especie = especies.length;

  // ---------- evolucion (preevolución → evolución) ----------
  // Va después de insertar TODAS las especies porque a veces la preevolución
  // tiene un número mayor (ej. Pichu #172 → Pikachu #25)
  const evoluciones = especiesCsv
    .filter((e) => e.evolves_from_species_id !== '' && idsEspecie.has(num(e.evolves_from_species_id)))
    .map((e) => [num(e.evolves_from_species_id), num(e.id)]);
  sqlTexto += bloqueInsert('evolucion', ['id_preevolucion', 'id_evolucion'], evoluciones);
  conteo.evolucion = evoluciones.length;

  // ---------- especie_idioma (nombre, categoría y descripción) ----------
  const nombres = new Map();
  leerCsv('pokemon_species_names.csv').forEach((n) =>
    nombres.set(`${n.pokemon_species_id}|${n.local_language_id}`, n));

  // Descripción: la del juego más reciente en cada idioma
  const descripciones = new Map();
  leerCsv('pokemon_species_flavor_text.csv').forEach((d) => {
    const clave = `${d.species_id}|${d.language_id}`;
    const actual = descripciones.get(clave);
    if (!actual || num(d.version_id) > actual.version) {
      descripciones.set(clave, { version: num(d.version_id), texto: d.flavor_text });
    }
  });

  const especieIdioma = [];
  for (const idEspecie of idsEspecie) {
    for (const idioma of IDIOMAS) {
      let registro = nombres.get(`${idEspecie}|${idioma}`);
      let desc = descripciones.get(`${idEspecie}|${idioma}`);
      if (idioma === JA) {
        registro = registro || nombres.get(`${idEspecie}|${JA_KANA}`);
        desc = desc || descripciones.get(`${idEspecie}|${JA_KANA}`);
      }
      if (!registro || registro.name === '') continue;
      especieIdioma.push([
        idEspecie, idioma, registro.name,
        registro.genus || null,
        desc ? limpiarTexto(desc.texto, 500) : null,
      ]);
    }
  }
  sqlTexto += bloqueInsert('especie_idioma',
    ['id_especie', 'id_idioma', 'nombre', 'categoria', 'descripcion'], especieIdioma);
  conteo.especie_idioma = especieIdioma.length;

  // ---------- pokemon (todas las formas) ----------
  const idsPokemon = new Set();
  const pokemones = leerCsv('pokemon.csv')
    .filter((p) => idsEspecie.has(num(p.species_id)))
    .map((p) => {
      idsPokemon.add(num(p.id));
      return [num(p.id), num(p.species_id), p.identifier,
        Math.max(num(p.height) || 0, 0), Math.max(num(p.weight) || 0, 0),
        dentroDe(num(p.base_experience), 0, 100000), p.is_default === '1'];
    });
  sqlTexto += bloqueInsert('pokemon',
    ['id_pokemon', 'id_especie', 'identificador', 'altura', 'peso', 'experiencia_base', 'es_forma_base'],
    pokemones);
  conteo.pokemon = pokemones.length;

  // ---------- pokemon_tipo ----------
  const pokemonTipo = leerCsv('pokemon_types.csv')
    .filter((t) => idsPokemon.has(num(t.pokemon_id)) && idsTipo.has(num(t.type_id))
      && dentroDe(num(t.slot), 1, 2) !== null)
    .map((t) => [num(t.pokemon_id), num(t.slot), num(t.type_id)]);
  sqlTexto += bloqueInsert('pokemon_tipo', ['id_pokemon', 'slot', 'id_tipo'], pokemonTipo);
  conteo.pokemon_tipo = pokemonTipo.length;

  // ---------- pokemon_estadistica (solo las 6 principales) ----------
  const estadisticas = leerCsv('pokemon_stats.csv')
    .filter((s) => idsPokemon.has(num(s.pokemon_id)) && num(s.stat_id) <= 6
      && dentroDe(num(s.base_stat), 1, 255) !== null)
    .map((s) => [num(s.pokemon_id), num(s.stat_id), num(s.base_stat)]);
  sqlTexto += bloqueInsert('pokemon_estadistica',
    ['id_pokemon', 'id_estadistica', 'valor_base'], estadisticas);
  conteo.pokemon_estadistica = estadisticas.length;

  // ---------- habilidad (solo las que tiene algún Pokémon) ----------
  const relacionesHabilidad = leerCsv('pokemon_abilities.csv')
    .filter((h) => idsPokemon.has(num(h.pokemon_id)));
  const idsHabilidadUsadas = new Set(relacionesHabilidad.map((h) => num(h.ability_id)));
  const nombresHabilidad = new Map();
  leerCsv('ability_names.csv').forEach((h) => nombresHabilidad.set(`${h.ability_id}|${h.local_language_id}`, h.name));
  const idsHabilidad = new Set();
  const habilidades = leerCsv('abilities.csv')
    .filter((h) => idsHabilidadUsadas.has(num(h.id)))
    .map((h) => {
      idsHabilidad.add(num(h.id));
      return [num(h.id), h.identifier, nombreEn(nombresHabilidad, h.id) || h.identifier];
    });
  sqlTexto += bloqueInsert('habilidad', ['id_habilidad', 'identificador', 'nombre'], habilidades);
  conteo.habilidad = habilidades.length;

  // ---------- pokemon_habilidad ----------
  // Si una habilidad aparece dos veces para el mismo Pokémon se deja una sola fila
  const vistasHabilidad = new Set();
  const pokemonHabilidad = [];
  relacionesHabilidad
    .sort((a, b) => num(a.is_hidden) - num(b.is_hidden))
    .forEach((h) => {
      const clave = `${h.pokemon_id}|${h.ability_id}`;
      if (idsHabilidad.has(num(h.ability_id)) && !vistasHabilidad.has(clave)) {
        vistasHabilidad.add(clave);
        pokemonHabilidad.push([num(h.pokemon_id), num(h.ability_id), h.is_hidden === '1']);
      }
    });
  pokemonHabilidad.sort((a, b) => a[0] - b[0] || a[1] - b[1]);
  sqlTexto += bloqueInsert('pokemon_habilidad', ['id_pokemon', 'id_habilidad', 'es_oculta'], pokemonHabilidad);
  conteo.pokemon_habilidad = pokemonHabilidad.length;

  // ---------- region ----------
  const nombresRegion = new Map();
  leerCsv('region_names.csv').forEach((r) => nombresRegion.set(`${r.region_id}|${r.local_language_id}`, r.name));
  const idsRegion = new Set();
  const regiones = leerCsv('regions.csv').map((r) => {
    idsRegion.add(num(r.id));
    return [num(r.id), r.identifier, nombreEn(nombresRegion, r.id) || r.identifier];
  });
  sqlTexto += bloqueInsert('region', ['id_region', 'identificador', 'nombre'], regiones);
  conteo.region = regiones.length;

  // ---------- subregion (cada Pokédex regional) ----------
  const nombresDex = new Map();
  leerCsv('pokedex_prose.csv').forEach((d) => nombresDex.set(`${d.pokedex_id}|${d.local_language_id}`, d.name));
  const idsSubregion = new Set();
  const subregiones = leerCsv('pokedexes.csv')
    .filter((d) => d.region_id !== '' && idsRegion.has(num(d.region_id))) // la Nacional no tiene región
    .map((d) => {
      idsSubregion.add(num(d.id));
      return [num(d.id), num(d.region_id), d.identifier, nombreEn(nombresDex, d.id) || d.identifier];
    });
  sqlTexto += bloqueInsert('subregion',
    ['id_subregion', 'id_region', 'identificador', 'nombre'], subregiones);
  conteo.subregion = subregiones.length;

  // ---------- especie_subregion (número regional) ----------
  const vistos = new Set();
  const numerosRegionales = [];
  leerCsv('pokemon_dex_numbers.csv').forEach((n) => {
    const clave = `${n.species_id}|${n.pokedex_id}`;
    if (idsEspecie.has(num(n.species_id)) && idsSubregion.has(num(n.pokedex_id)) && !vistos.has(clave)
        && num(n.pokedex_number) >= 0) {
      vistos.add(clave);
      numerosRegionales.push([num(n.species_id), num(n.pokedex_id), num(n.pokedex_number)]);
    }
  });
  sqlTexto += bloqueInsert('especie_subregion',
    ['id_especie', 'id_subregion', 'numero'], numerosRegionales);
  conteo.especie_subregion = numerosRegionales.length;

  fs.writeFileSync(path.join(CARPETA_SALIDA, '02_insercion_pokemon.sql'), sqlTexto, 'utf8');
  return { idsPokemon, idsTipo };
}

function generarAtaques({ idsPokemon, idsTipo }) {
  let sqlTexto = encabezadoSql('03_insercion_ataques.sql',
    'Métodos de aprendizaje, movimientos y todos los ataques que puede aprender cada Pokémon');

  // ---------- metodo_aprendizaje ----------
  const idsMetodo = new Set();
  const metodos = leerCsv('pokemon_move_methods.csv').map((m) => {
    idsMetodo.add(num(m.id));
    return [num(m.id), m.identifier, METODOS_ES[m.identifier] || m.identifier];
  });
  sqlTexto += bloqueInsert('metodo_aprendizaje', ['id_metodo', 'identificador', 'nombre'], metodos);
  conteo.metodo_aprendizaje = metodos.length;

  // ---------- movimiento ----------
  const nombresMov = new Map();
  leerCsv('move_names.csv').forEach((m) => nombresMov.set(`${m.move_id}|${m.local_language_id}`, m.name));
  const idsMovimiento = new Set();
  const movimientos = leerCsv('moves.csv')
    .filter((m) => num(m.id) < 10000 && idsTipo.has(num(m.type_id))) // sin movimientos oscuros de XD
    .map((m) => {
      idsMovimiento.add(num(m.id));
      return [num(m.id), m.identifier, nombreEn(nombresMov, m.id) || m.identifier,
        num(m.type_id), num(m.damage_class_id),
        // Valores fuera de los CHECK quedan en NULL (sin dato)
        dentroDe(num(m.power), 1, 1000), dentroDe(num(m.pp), 1, 1000), dentroDe(num(m.accuracy), 1, 100)];
    });
  sqlTexto += bloqueInsert('movimiento',
    ['id_movimiento', 'identificador', 'nombre', 'id_tipo', 'id_clase', 'potencia', 'pp', 'precision_ataque'],
    movimientos);
  conteo.movimiento = movimientos.length;

  // ---------- pokemon_movimiento ----------
  // El CSV repite cada ataque por cada juego. Se deja una sola fila por
  // (pokemon, ataque, método) y el nivel del juego más reciente.
  const unicos = new Map();
  leerCsv('pokemon_moves.csv').forEach((pm) => {
    const idPokemon = num(pm.pokemon_id);
    const idMov = num(pm.move_id);
    const idMetodo = num(pm.pokemon_move_method_id);
    if (!idsPokemon.has(idPokemon) || !idsMovimiento.has(idMov) || !idsMetodo.has(idMetodo)) return;

    const clave = `${idPokemon}|${idMov}|${idMetodo}`;
    const version = num(pm.version_group_id);
    const actual = unicos.get(clave);
    if (!actual || version > actual.version) {
      const nivel = idMetodo === 1 ? dentroDe(num(pm.level), 0, 100) : null; // 1 = por nivel
      unicos.set(clave, { version, fila: [idPokemon, idMov, idMetodo, nivel] });
    }
  });
  const pokemonMovimiento = [...unicos.values()].map((u) => u.fila);
  pokemonMovimiento.sort((a, b) => a[0] - b[0] || a[1] - b[1] || a[2] - b[2]);
  sqlTexto += bloqueInsert('pokemon_movimiento',
    ['id_pokemon', 'id_movimiento', 'id_metodo', 'nivel'], pokemonMovimiento);
  conteo.pokemon_movimiento = pokemonMovimiento.length;

  fs.writeFileSync(path.join(CARPETA_SALIDA, '03_insercion_ataques.sql'), sqlTexto, 'utf8');
}

function encabezadoSql(nombreArchivo, descripcion) {
  return `-- ==============================================================
--  PROYECTO FINAL BASES DE DATOS — POKEDEX POKEMON NACIONAL
--  ${nombreArchivo}
--  ${descripcion}
--  Generado automáticamente por generar_insercion.js
--  Fuente de datos: CSV públicos del repositorio PokeAPI (GitHub)
-- ==============================================================

USE pokedex_nacional;

`;
}

// --------------------------------------------------------------
// Programa principal
// --------------------------------------------------------------

async function main() {
  console.log('== Generador de inserciones Pokédex ==\n');
  await descargarCsv();

  console.log('\nGenerando 02_insercion_pokemon.sql...');
  const ids = generarPokemon();
  console.log('Generando 03_insercion_ataques.sql...');
  generarAtaques(ids);

  console.log('\nFilas generadas por tabla:');
  console.table(conteo);
  console.log(`Archivos creados en: ${path.resolve(CARPETA_SALIDA)}`);
}

main().catch((error) => {
  console.error('\nERROR:', error.message);
  process.exit(1);
});
