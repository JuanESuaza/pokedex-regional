import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  FiltroPokemon,
  ItemCatalogo,
  Movimiento,
  Pagina,
  PokemonDetalle,
  PokemonFormulario,
  PokemonResumen,
  Region,
  RespuestaGestion,
  Tipo,
} from '../models/pokemon.model';

/**
 * Servicio encargado de consumir la API REST del back (Spring Boot).
 */
@Injectable({
  providedIn: 'root'
})
export class PokedexApi {
  /**
   * Dirección del back. Se usa el mismo host de la página para que también
   * funcione al abrir la app desde el celular en la misma red WiFi.
   */
  private readonly urlApi = `http://${window.location.hostname}:8081`;

  /** Última dirección de la lista (con sus filtros), para volver a ella desde el detalle. */
  public urlLista = '/';

  constructor(private http: HttpClient) {
  }

  // ------------------------------------------------------------------
  // Consultas
  // ------------------------------------------------------------------

  /** Lista una página de Pokémon aplicando búsqueda y filtros. */
  public listarPokemon(filtro: FiltroPokemon): Observable<Pagina<PokemonResumen>> {
    let params = new HttpParams()
      .set('pagina', filtro.pagina)
      .set('tamanio', filtro.tamanio);
    if (filtro.busqueda.trim() !== '') {
      params = params.set('busqueda', filtro.busqueda.trim());
    }
    if (filtro.idTipo !== null) {
      params = params.set('idTipo', filtro.idTipo);
    }
    if (filtro.idsRegion.length > 0) {
      // Varias regiones a la vez: idsRegion=1,2,3
      params = params.set('idsRegion', filtro.idsRegion.join(','));
    }
    if (filtro.idGenero !== null) {
      params = params.set('idGenero', filtro.idGenero);
    }
    if (filtro.idMovimiento !== null) {
      params = params.set('idMovimiento', filtro.idMovimiento);
    }
    return this.http.get<Pagina<PokemonResumen>>(`${this.urlApi}/pokemon/findAll`, { params });
  }

  /** Trae toda la información de una especie. */
  public obtenerDetalle(idEspecie: number): Observable<PokemonDetalle> {
    return this.http.get<PokemonDetalle>(`${this.urlApi}/pokemon/${idEspecie}`);
  }

  /** Trae los ataques que puede aprender una forma. */
  public listarMovimientos(idPokemon: number): Observable<Movimiento[]> {
    return this.http.get<Movimiento[]>(`${this.urlApi}/pokemon/forma/${idPokemon}/movimientos`);
  }

  // ------------------------------------------------------------------
  // Catálogos (filtros y formulario)
  // ------------------------------------------------------------------

  public listarTipos(): Observable<Tipo[]> {
    return this.http.get<Tipo[]>(`${this.urlApi}/tipo/findAll`);
  }

  public listarRegiones(): Observable<Region[]> {
    return this.http.get<Region[]>(`${this.urlApi}/region/findAll`);
  }

  public listarGeneros(): Observable<ItemCatalogo[]> {
    return this.http.get<ItemCatalogo[]>(`${this.urlApi}/catalogo/generos`);
  }

  public listarGeneraciones(): Observable<ItemCatalogo[]> {
    return this.http.get<ItemCatalogo[]>(`${this.urlApi}/catalogo/generaciones`);
  }

  public listarAtaques(): Observable<ItemCatalogo[]> {
    return this.http.get<ItemCatalogo[]>(`${this.urlApi}/catalogo/movimientos`);
  }

  // ------------------------------------------------------------------
  // Crear, editar y eliminar
  // ------------------------------------------------------------------

  /** Datos actuales de un Pokémon para llenar el formulario de edición. */
  public obtenerFormulario(idEspecie: number): Observable<PokemonFormulario> {
    return this.http.get<PokemonFormulario>(`${this.urlApi}/pokemon/${idEspecie}/formulario`);
  }

  public crearPokemon(formulario: PokemonFormulario): Observable<RespuestaGestion> {
    return this.http.post<RespuestaGestion>(`${this.urlApi}/pokemon`, formulario);
  }

  public actualizarPokemon(idEspecie: number, formulario: PokemonFormulario): Observable<RespuestaGestion> {
    return this.http.put<RespuestaGestion>(`${this.urlApi}/pokemon/${idEspecie}`, formulario);
  }

  public eliminarPokemon(idEspecie: number): Observable<RespuestaGestion> {
    return this.http.delete<RespuestaGestion>(`${this.urlApi}/pokemon/${idEspecie}`);
  }

  // ------------------------------------------------------------------
  // Utilidades
  // ------------------------------------------------------------------

  /**
   * Convierte la ruta guardada en la BD en una URL completa.
   * - media/img/... (descargada) → se le pega la dirección del back
   * - https://...   (link de internet, Pokémon creados) → se deja igual
   */
  public urlMedia(ruta: string | null | undefined): string | null {
    if (!ruta) {
      return null;
    }
    return ruta.startsWith('http') ? ruta : `${this.urlApi}/${ruta}`;
  }

  /** Saca el mensaje de error que manda el back (GlobalExceptionController). */
  public mensajeError(respuesta: { status?: number; error?: { message?: string } }): string {
    if (respuesta.status === 0) {
      return 'No se pudo conectar con el servidor. Revisa que el back esté corriendo.';
    }
    return respuesta.error?.message ?? 'Ocurrió un error inesperado.';
  }
}
