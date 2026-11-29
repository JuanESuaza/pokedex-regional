/**
 * ==============================================================
 *  PROYECTO FINAL BASES DE DATOS — POKEDEX POKEMON NACIONAL
 *  Paso 3: Descarga de imágenes y sonidos
 *
 *  Descarga UNA SOLA VEZ, desde los repositorios públicos de PokéAPI
 *  en GitHub, los archivos de cada forma del Pokémon:
 *    - Imagen normal y shiny (arte oficial)
 *    - Grito actual y grito clásico (voces adicionales)
 *
 *  Los guarda en  Pokedex/backend/media/  y escribe el archivo
 *  04_insercion_multimedia.sql con la RUTA de cada archivo que sí
 *  se pudo descargar (en la BD se guarda la ruta, no el archivo).
 *
 *  Uso (requiere haber corrido antes generar_insercion.js):
 *      node descargar_multimedia.js
 *  Si se corta, se puede volver a correr: no descarga otra vez
 *  lo que ya existe.
 * ==============================================================
 */

const fs = require('fs');
const path = require('path');

// --------------------------------------------------------------
// Configuración
// --------------------------------------------------------------

const CARPETA_CSV = path.join(__dirname, 'csv');
const CARPETA_MEDIA = path.join(__dirname, '..', '..', 'backend', 'media');
const ARCHIVO_SQL = path.join(__dirname, '..', '04_insercion_multimedia.sql');

const DESCARGAS_SIMULTANEAS = 12;
const REINTENTOS = 3;
const TAMANIO_LOTE = 1000;

const URL_ARTE = 'https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/';
const URL_GRITOS = 'https://raw.githubusercontent.com/PokeAPI/cries/main/cries/pokemon/';

/**
 * Cada fuente indica de dónde se descarga, dónde se guarda y en qué
 * tabla de la BD queda registrada (con su id de variante o tipo de sonido).
 */
const FUENTES = [
  { tabla: 'pokemon_imagen', idTipo: 1, nombre: 'Imagen normal',
    url: (id) => `${URL_ARTE}${id}.png`, ruta: (id) => `media/img/normal/${id}.png` },
  { tabla: 'pokemon_imagen', idTipo: 2, nombre: 'Imagen shiny',
    url: (id) => `${URL_ARTE}shiny/${id}.png`, ruta: (id) => `media/img/shiny/${id}.png` },
  { tabla: 'pokemon_sonido', idTipo: 1, nombre: 'Grito actual',
    url: (id) => `${URL_GRITOS}latest/${id}.ogg`, ruta: (id) => `media/sonido/actual/${id}.ogg` },
  { tabla: 'pokemon_sonido', idTipo: 2, nombre: 'Grito clásico',
    url: (id) => `${URL_GRITOS}legacy/${id}.ogg`, ruta: (id) => `media/sonido/clasico/${id}.ogg` },
];

// --------------------------------------------------------------
// Lectura de los ids de pokemon.csv
// --------------------------------------------------------------

function leerIdsPokemon() {
  const archivo = path.join(CARPETA_CSV, 'pokemon.csv');
  if (!fs.existsSync(archivo)) {
    throw new Error('No existe csv/pokemon.csv. Primero ejecuta: node generar_insercion.js');
  }
  const lineas = fs.readFileSync(archivo, 'utf8').split(/\r?\n/).filter((l) => l.trim() !== '');
  lineas.shift(); // encabezado
  return lineas.map((l) => parseInt(l.split(',')[0], 10)).filter((n) => !isNaN(n));
}

// --------------------------------------------------------------
// Descarga de un archivo (con reintentos)
// --------------------------------------------------------------

/**
 * @returns 'ok' si quedó guardado, 'no-existe' si GitHub responde 404
 */
async function descargar(url, destino) {
  if (fs.existsSync(destino) && fs.statSync(destino).size > 0) return 'ok';

  for (let intento = 1; intento <= REINTENTOS; intento++) {
    try {
      const respuesta = await fetch(url);
      if (respuesta.status === 404) return 'no-existe';
      if (!respuesta.ok) throw new Error(`HTTP ${respuesta.status}`);
      const datos = Buffer.from(await respuesta.arrayBuffer());
      fs.mkdirSync(path.dirname(destino), { recursive: true });
      fs.writeFileSync(destino, datos);
      return 'ok';
    } catch (error) {
      if (intento === REINTENTOS) throw new Error(`${url} → ${error.message}`);
      await new Promise((r) => setTimeout(r, 1000 * intento));
    }
  }
}

// --------------------------------------------------------------
// Utilidades SQL
// --------------------------------------------------------------

function bloqueInsert(tabla, columnas, filas) {
  if (filas.length === 0) return `-- (sin datos para ${tabla})\n\n`;
  let salida = `-- ${tabla}: ${filas.length} filas\n`;
  for (let i = 0; i < filas.length; i += TAMANIO_LOTE) {
    const lote = filas.slice(i, i + TAMANIO_LOTE);
    salida += `INSERT INTO ${tabla} (${columnas.join(', ')}) VALUES\n`;
    salida += lote.map((f) => `  (${f[0]}, ${f[1]}, '${f[2]}')`).join(',\n');
    salida += ';\n';
  }
  return salida + '\n';
}

// --------------------------------------------------------------
// Programa principal
// --------------------------------------------------------------

async function main() {
  console.log('== Descarga de imágenes y sonidos ==\n');
  const ids = leerIdsPokemon();

  // Lista de todas las descargas pendientes
  const tareas = [];
  for (const id of ids) {
    for (const fuente of FUENTES) {
      tareas.push({ id, fuente });
    }
  }
  console.log(`${ids.length} formas × ${FUENTES.length} archivos = ${tareas.length} descargas`);
  console.log(`Destino: ${CARPETA_MEDIA}\n`);

  const imagenes = [];
  const sonidos = [];
  const conteo = {};
  FUENTES.forEach((f) => { conteo[f.nombre] = { descargados: 0, 'no existen': 0 }; });
  const errores = [];

  let siguiente = 0;
  let terminadas = 0;

  // Varios "trabajadores" toman tareas de la lista al mismo tiempo
  async function trabajador() {
    while (siguiente < tareas.length) {
      const { id, fuente } = tareas[siguiente++];
      const ruta = fuente.ruta(id);
      try {
        const resultado = await descargar(fuente.url(id), path.join(CARPETA_MEDIA, '..', ruta));
        if (resultado === 'ok') {
          const fila = [id, fuente.idTipo, ruta];
          (fuente.tabla === 'pokemon_imagen' ? imagenes : sonidos).push(fila);
          conteo[fuente.nombre].descargados++;
        } else {
          conteo[fuente.nombre]['no existen']++;
        }
      } catch (error) {
        errores.push(error.message);
      }
      terminadas++;
      if (terminadas % 200 === 0 || terminadas === tareas.length) {
        process.stdout.write(`\rProgreso: ${terminadas} / ${tareas.length}`);
      }
    }
  }

  await Promise.all(Array.from({ length: DESCARGAS_SIMULTANEAS }, trabajador));
  console.log('\n');

  // Orden por id para que el SQL quede ordenado
  const ordenar = (a, b) => a[0] - b[0] || a[1] - b[1];
  imagenes.sort(ordenar);
  sonidos.sort(ordenar);

  let sql = `-- ==============================================================
--  PROYECTO FINAL BASES DE DATOS — POKEDEX POKEMON NACIONAL
--  04_insercion_multimedia.sql
--  Rutas de las imágenes (normal / shiny) y sonidos (gritos)
--  Generado automáticamente por descargar_multimedia.js
--  Los archivos están en la carpeta backend/media
-- ==============================================================

USE pokedex_nacional;

-- Se borran las rutas anteriores por si el script se ejecuta otra vez
DELETE FROM pokemon_imagen WHERE id_pokemon > 0;
DELETE FROM pokemon_sonido WHERE id_pokemon > 0;

`;
  sql += bloqueInsert('pokemon_imagen', ['id_pokemon', 'id_variante', 'ruta'], imagenes);
  sql += bloqueInsert('pokemon_sonido', ['id_pokemon', 'id_tipo_sonido', 'ruta'], sonidos);
  fs.writeFileSync(ARCHIVO_SQL, sql, 'utf8');

  console.log('Resultado por tipo de archivo:');
  console.table(conteo);
  if (errores.length > 0) {
    console.log(`\n${errores.length} archivos fallaron por la conexión. Vuelve a ejecutar el script`);
    console.log('para reintentarlos (lo que ya bajó no se descarga otra vez). Primeros errores:');
    errores.slice(0, 5).forEach((e) => console.log('  ' + e));
  }
  console.log(`\nArchivo creado: ${path.resolve(ARCHIVO_SQL)}`);
}

main().catch((error) => {
  console.error('\nERROR:', error.message);
  process.exit(1);
});
