/**
 * Interfaces que representan los DTO que envía el back (Spring Boot).
 * Cada una tiene los mismos campos que su clase DTO en Java.
 */

export interface Tipo {
  idTipo: number;
  identificador: string;
  nombre: string;
}

export interface Region {
  idRegion: number;
  nombre: string;
}

/** Elemento de un catálogo (géneros, generaciones, ataques). */
export interface ItemCatalogo {
  id: number;
  nombre: string;
}

export interface Habilidad {
  nombre: string;
  esOculta: boolean;
}

export interface PokemonResumen {
  idEspecie: number;
  idPokemon: number;
  nombre: string;
  imagen: string | null;
  tipos: Tipo[];
}

export interface Pagina<T> {
  contenido: T[];
  pagina: number;
  tamanio: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface NombreIdioma {
  codigoIdioma: string;
  idioma: string;
  nombre: string;
  categoria: string | null;
  descripcion: string | null;
}

export interface EspecieRef {
  idEspecie: number;
  nombre: string;
  imagen: string | null;
}

export interface Estadistica {
  nombre: string;
  valorBase: number;
}

export interface Multimedia {
  tipo: string;
  ruta: string;
}

export interface NumeroRegional {
  region: string;
  subregion: string;
  numero: number;
}

export interface Forma {
  idPokemon: number;
  identificador: string;
  esFormaBase: boolean;
  alturaMetros: number;
  pesoKilogramos: number;
  experienciaBase: number | null;
  tipos: Tipo[];
  estadisticas: Estadistica[];
  habilidades: Habilidad[];
  imagenes: Multimedia[];
  sonidos: Multimedia[];
}

export interface PokemonDetalle {
  idEspecie: number;
  identificador: string;
  generacion: string;
  genero: string;
  esLegendario: boolean;
  esMitico: boolean;
  nombres: NombreIdioma[];
  evolucionaDe: EspecieRef | null;
  evolucionaA: EspecieRef[];
  formas: Forma[];
  numerosRegionales: NumeroRegional[];
}

export interface Movimiento {
  idMovimiento: number;
  nombre: string;
  tipo: Tipo;
  clase: string | null;
  potencia: number | null;
  pp: number | null;
  precision: number | null;
  metodo: string;
  nivel: number | null;
}

/** Filtros que se envían al listado de Pokémon. */
export interface FiltroPokemon {
  busqueda: string;
  idTipo: number | null;
  idsRegion: number[];
  idGenero: number | null;
  idMovimiento: number | null;
  pagina: number;
  tamanio: number;
}

/** Datos del formulario para crear o editar (igual a PokemonFormularioDTO en Java). */
export interface PokemonFormulario {
  idEspecie: number | null;
  nombre: string;
  nombreIngles: string | null;
  nombreJapones: string | null;
  categoria: string | null;
  descripcion: string | null;
  idGeneracion: number | null;
  idGenero: number | null;
  idTipoPrincipal: number | null;
  idTipoSecundario: number | null;
  alturaMetros: number | null;
  pesoKilogramos: number | null;
  esLegendario: boolean;
  esMitico: boolean;
  idsRegion: number[];
  idPreevolucion: number | null;
  urlImagen: string | null;
}

/** Respuesta del back al crear, editar o eliminar. */
export interface RespuestaGestion {
  message: string;
  idEspecie: number;
  status: number;
}
