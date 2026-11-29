import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { ItemCatalogo, PokemonResumen, Region, Tipo } from '../../models/pokemon.model';
import { PokedexApi } from '../../services/pokedex-api';
import { Sonidos } from '../../services/sonidos';

/**
 * Página principal: muestra los Pokémon en una cuadrícula con buscador,
 * filtros (tipo, varias regiones a la vez, género y ataque) y paginación.
 *
 * Los filtros se guardan en la URL (?busqueda=pika&regiones=1,2&pagina=2)
 * para que al volver desde el detalle la lista quede como estaba.
 */
@Component({
  selector: 'app-lista',
  standalone: false,
  templateUrl: './lista.html',
  styleUrl: './lista.css'
})
export class Lista implements OnInit, OnDestroy {
  readonly tamanio = 24;

  pokemones: PokemonResumen[] = [];
  tipos: Tipo[] = [];
  regiones: Region[] = [];
  generos: ItemCatalogo[] = [];
  ataques: ItemCatalogo[] = [];

  busqueda = '';
  idTipo: number | null = null;
  idsRegion: number[] = [];
  idGenero: number | null = null;
  idMovimiento: number | null = null;
  /** Texto escrito en el campo de ataque (se busca en la lista de ataques). */
  textoAtaque = '';
  pagina = 0;
  totalPaginas = 0;
  totalElementos = 0;

  cargando = false;
  error = false;
  /** Mensaje que llega desde otra página, por ejemplo después de eliminar. */
  mensajeExito = '';

  private temporizador?: ReturnType<typeof setTimeout>;
  private suscripcion?: Subscription;

  constructor(
    private api: PokedexApi,
    private sonidos: Sonidos,
    private route: ActivatedRoute,
    private router: Router
  ) {
  }

  ngOnInit(): void {
    this.mensajeExito = history.state?.mensaje ?? '';

    this.api.listarTipos().subscribe({ next: (tipos) => (this.tipos = tipos) });
    this.api.listarRegiones().subscribe({ next: (regiones) => (this.regiones = regiones) });
    this.api.listarGeneros().subscribe({ next: (generos) => (this.generos = generos) });
    this.api.listarAtaques().subscribe({
      next: (ataques) => {
        this.ataques = ataques;
        this.textoAtaque = this.ataques.find((a) => a.id === this.idMovimiento)?.nombre ?? '';
      }
    });

    // Cada vez que cambian los filtros en la URL se vuelve a consultar
    this.suscripcion = this.route.queryParamMap.subscribe((params) => {
      this.busqueda = params.get('busqueda') ?? '';
      this.idTipo = params.has('tipo') ? Number(params.get('tipo')) : null;
      this.idsRegion = params.has('regiones')
        ? (params.get('regiones') ?? '').split(',').filter((r) => r !== '').map(Number)
        : [];
      this.idGenero = params.has('genero') ? Number(params.get('genero')) : null;
      this.idMovimiento = params.has('ataque') ? Number(params.get('ataque')) : null;
      this.textoAtaque = this.ataques.find((a) => a.id === this.idMovimiento)?.nombre ?? this.textoAtaque;
      this.pagina = params.has('pagina') ? Number(params.get('pagina')) : 0;
      this.api.urlLista = this.router.url;
      this.cargar();
    });
  }

  ngOnDestroy(): void {
    this.suscripcion?.unsubscribe();
    clearTimeout(this.temporizador);
  }

  /** Consulta la página actual al back. */
  cargar(): void {
    this.cargando = true;
    this.error = false;
    this.api.listarPokemon({
      busqueda: this.busqueda,
      idTipo: this.idTipo,
      idsRegion: this.idsRegion,
      idGenero: this.idGenero,
      idMovimiento: this.idMovimiento,
      pagina: this.pagina,
      tamanio: this.tamanio
    }).subscribe({
      next: (respuesta) => {
        this.pokemones = respuesta.contenido;
        this.totalPaginas = respuesta.totalPaginas;
        this.totalElementos = respuesta.totalElementos;
        this.cargando = false;
      },
      error: () => {
        this.error = true;
        this.cargando = false;
      }
    });
  }

  /** Pone los filtros en la URL; eso dispara la consulta. */
  private aplicarFiltros(pagina = 0, reemplazar = false): void {
    this.router.navigate([], {
      relativeTo: this.route,
      replaceUrl: reemplazar,
      queryParams: {
        busqueda: this.busqueda.trim() || null,
        tipo: this.idTipo,
        regiones: this.idsRegion.length > 0 ? this.idsRegion.join(',') : null,
        genero: this.idGenero,
        ataque: this.idMovimiento,
        pagina: pagina > 0 ? pagina : null
      }
    });
  }

  /** Espera a que el usuario deje de escribir para buscar. */
  alEscribir(texto: string): void {
    this.busqueda = texto;
    clearTimeout(this.temporizador);
    this.temporizador = setTimeout(() => this.aplicarFiltros(0, true), 350);
  }

  alCambiarTipo(idTipo: number | null): void {
    this.idTipo = idTipo;
    this.sonidos.clic();
    this.aplicarFiltros();
  }

  alCambiarGenero(idGenero: number | null): void {
    this.idGenero = idGenero;
    this.sonidos.clic();
    this.aplicarFiltros();
  }

  // ------------------------------------------------------------------
  // Varias regiones a la vez
  // ------------------------------------------------------------------

  regionSeleccionada(idRegion: number): boolean {
    return this.idsRegion.includes(idRegion);
  }

  alternarRegion(idRegion: number): void {
    this.sonidos.clic();
    this.idsRegion = this.regionSeleccionada(idRegion)
      ? this.idsRegion.filter((id) => id !== idRegion)
      : [...this.idsRegion, idRegion];
    this.aplicarFiltros();
  }

  // ------------------------------------------------------------------
  // Filtro por ataque
  // ------------------------------------------------------------------

  /** Se ejecuta al elegir un ataque de la lista o al borrar el campo. */
  alCambiarAtaque(texto: string): void {
    this.textoAtaque = texto;
    if (texto.trim() === '') {
      if (this.idMovimiento !== null) {
        this.idMovimiento = null;
        this.aplicarFiltros();
      }
      return;
    }
    const ataque = this.ataques.find((a) => a.nombre.toLowerCase() === texto.trim().toLowerCase());
    if (ataque && ataque.id !== this.idMovimiento) {
      this.idMovimiento = ataque.id;
      this.sonidos.clic();
      this.aplicarFiltros();
    }
  }

  get hayFiltros(): boolean {
    return this.busqueda.trim() !== '' || this.idTipo !== null || this.idsRegion.length > 0
      || this.idGenero !== null || this.idMovimiento !== null;
  }

  limpiarFiltros(): void {
    this.busqueda = '';
    this.idTipo = null;
    this.idsRegion = [];
    this.idGenero = null;
    this.idMovimiento = null;
    this.textoAtaque = '';
    this.sonidos.clic();
    this.aplicarFiltros();
  }

  irAPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPaginas) {
      return;
    }
    this.sonidos.clic();
    this.aplicarFiltros(pagina);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cerrarMensaje(): void {
    this.mensajeExito = '';
  }
}
