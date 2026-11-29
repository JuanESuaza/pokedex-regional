import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription } from 'rxjs';
import {
  EspecieRef,
  Forma,
  Movimiento,
  NombreIdioma,
  NumeroRegional,
  PokemonDetalle,
} from '../../models/pokemon.model';
import { PokedexApi } from '../../services/pokedex-api';
import { Sonidos } from '../../services/sonidos';
import { colorTipo, formatearNumero } from '../../utils/colores-tipo';

/** Números regionales agrupados por región, para mostrarlos ordenados. */
interface GrupoRegion {
  region: string;
  entradas: NumeroRegional[];
}

/**
 * Página de detalle de un Pokémon: imagen normal/shiny, gritos, nombres en
 * 3 idiomas, género, formas, habilidades, estadísticas, evoluciones,
 * números regionales y ataques. También permite editarlo o eliminarlo.
 */
@Component({
  selector: 'app-detalle',
  standalone: false,
  templateUrl: './detalle.html',
  styleUrl: './detalle.css'
})
export class Detalle implements OnInit, OnDestroy {
  readonly TOTAL_ESPECIES = 1025;
  readonly MAXIMO_ESTADISTICA = 255;
  readonly colorTipo = colorTipo;
  readonly formatearNumero = formatearNumero;

  detalle: PokemonDetalle | null = null;
  forma: Forma | null = null;
  gruposRegion: GrupoRegion[] = [];

  movimientos: Movimiento[] = [];
  metodos: string[] = [];
  metodoSeleccionado = '';
  cargandoMovimientos = false;

  idioma = 'es';
  verShiny = false;
  imagenFallo = false;
  cargando = true;
  error = '';

  /** Ventana de confirmación para eliminar. */
  mostrarModal = false;
  eliminando = false;
  errorEliminar = '';

  private suscripcion?: Subscription;
  private ultimaFormaPedida = 0;

  constructor(
    private api: PokedexApi,
    private sonidos: Sonidos,
    private route: ActivatedRoute,
    private router: Router
  ) {
  }

  ngOnInit(): void {
    // Se escucha el id de la URL para poder navegar entre Pokémon sin salir de la página
    this.suscripcion = this.route.paramMap.subscribe((params) => {
      this.cargar(Number(params.get('id')));
    });
  }

  ngOnDestroy(): void {
    this.suscripcion?.unsubscribe();
    this.sonidos.detener();
  }

  /** Consulta el detalle de una especie al back. */
  cargar(idEspecie: number): void {
    this.cargando = true;
    this.error = '';
    this.verShiny = false;
    this.api.obtenerDetalle(idEspecie).subscribe({
      next: (detalle) => {
        this.detalle = detalle;
        this.gruposRegion = this.agruparRegiones(detalle.numerosRegionales);
        this.cargando = false;
        this.seleccionarForma(detalle.formas[0], false);
        this.reproducirGrito('Grito actual');
      },
      error: (respuesta) => {
        this.cargando = false;
        this.error = respuesta.status === 404
          ? `No existe un Pokémon con el número ${idEspecie}.`
          : 'No se pudo conectar con el servidor. Revisa que el back esté corriendo.';
      }
    });
  }

  // ------------------------------------------------------------------
  // Formas y ataques
  // ------------------------------------------------------------------

  seleccionarForma(forma: Forma, conSonido = true): void {
    if (conSonido) {
      this.sonidos.clic();
    }
    this.forma = forma;
    this.imagenFallo = false;
    this.cargarMovimientos(forma.idPokemon);
  }

  private cargarMovimientos(idPokemon: number): void {
    this.ultimaFormaPedida = idPokemon;
    this.cargandoMovimientos = true;
    this.api.listarMovimientos(idPokemon).subscribe({
      next: (movimientos) => {
        // Si el usuario ya cambió de forma, se ignora esta respuesta vieja
        if (idPokemon !== this.ultimaFormaPedida) {
          return;
        }
        this.movimientos = movimientos;
        this.metodos = [...new Set(movimientos.map((m) => m.metodo))];
        this.metodoSeleccionado = this.metodos[0] ?? '';
        this.cargandoMovimientos = false;
      },
      error: () => {
        this.movimientos = [];
        this.metodos = [];
        this.cargandoMovimientos = false;
      }
    });
  }

  seleccionarMetodo(metodo: string): void {
    this.sonidos.clic();
    this.metodoSeleccionado = metodo;
  }

  get movimientosFiltrados(): Movimiento[] {
    return this.movimientos.filter((m) => m.metodo === this.metodoSeleccionado);
  }

  /** Convierte "raichu-alola" en "Alola" para mostrar el nombre de la forma. */
  nombreForma(forma: Forma): string {
    if (forma.esFormaBase || !this.detalle) {
      return 'Normal';
    }
    const sinEspecie = forma.identificador.replace(`${this.detalle.identificador}-`, '');
    return sinEspecie
      .split('-')
      .map((palabra) => palabra.charAt(0).toUpperCase() + palabra.slice(1))
      .join(' ');
  }

  // ------------------------------------------------------------------
  // Imagen y sonido
  // ------------------------------------------------------------------

  get urlImagen(): string | null {
    if (!this.forma) {
      return null;
    }
    const variante = this.verShiny ? 'Shiny' : 'Normal';
    const imagen = this.forma.imagenes.find((i) => i.tipo === variante) ?? this.forma.imagenes[0];
    return this.api.urlMedia(imagen?.ruta);
  }

  tieneShiny(): boolean {
    return !!this.forma?.imagenes.some((i) => i.tipo === 'Shiny');
  }

  alternarShiny(): void {
    this.verShiny = !this.verShiny;
    this.imagenFallo = false;
    this.sonidos.brillo();
  }

  tieneGrito(tipo: string): boolean {
    return !!this.forma?.sonidos.some((s) => s.tipo === tipo);
  }

  reproducirGrito(tipo: string): void {
    const sonido = this.forma?.sonidos.find((s) => s.tipo === tipo);
    this.sonidos.reproducir(this.api.urlMedia(sonido?.ruta));
  }

  urlReferencia(especie: EspecieRef): string | null {
    return this.api.urlMedia(especie.imagen);
  }

  // ------------------------------------------------------------------
  // Datos para la vista
  // ------------------------------------------------------------------

  get numero(): string {
    return this.detalle ? formatearNumero(this.detalle.idEspecie) : '';
  }

  get nombreEspanol(): string {
    return this.detalle?.nombres.find((n) => n.codigoIdioma === 'es')?.nombre ?? '';
  }

  get nombreActual(): NombreIdioma | undefined {
    return this.detalle?.nombres.find((n) => n.codigoIdioma === this.idioma) ?? this.detalle?.nombres[0];
  }

  seleccionarIdioma(codigo: string): void {
    this.sonidos.clic();
    this.idioma = codigo;
  }

  get colorPrincipal(): string {
    return colorTipo(this.forma?.tipos[0]?.identificador);
  }

  get totalEstadisticas(): number {
    return this.forma?.estadisticas.reduce((suma, e) => suma + e.valorBase, 0) ?? 0;
  }

  porcentaje(valor: number): number {
    return Math.min(100, (valor / this.MAXIMO_ESTADISTICA) * 100);
  }

  /** Color de la barra según qué tan alta es la estadística. */
  colorEstadistica(valor: number): string {
    if (valor < 50) return '#f34444';
    if (valor < 80) return '#ff7f0f';
    if (valor < 100) return '#ffdd57';
    if (valor < 130) return '#a0e515';
    return '#23cd5e';
  }

  private agruparRegiones(numeros: NumeroRegional[]): GrupoRegion[] {
    const grupos: GrupoRegion[] = [];
    for (const numero of numeros) {
      let grupo = grupos.find((g) => g.region === numero.region);
      if (!grupo) {
        grupo = { region: numero.region, entradas: [] };
        grupos.push(grupo);
      }
      grupo.entradas.push(numero);
    }
    return grupos;
  }

  /** Va al Pokémon anterior o siguiente. */
  irA(idEspecie: number): void {
    if (idEspecie < 1 || idEspecie > this.TOTAL_ESPECIES) {
      return;
    }
    this.sonidos.abrir();
    this.router.navigate(['/pokemon', idEspecie]);
  }

  // ------------------------------------------------------------------
  // Género
  // ------------------------------------------------------------------

  /** Símbolo que acompaña el género: ♂, ♀, ♂♀ o ⚲ (sin género). */
  get simboloGenero(): string {
    switch (this.detalle?.genero) {
      case 'Solo macho': return '♂';
      case 'Solo hembra': return '♀';
      case 'Macho y hembra': return '♂♀';
      default: return '⚲';
    }
  }

  // ------------------------------------------------------------------
  // Editar y eliminar
  // ------------------------------------------------------------------

  editar(): void {
    this.sonidos.clic();
    if (this.detalle) {
      this.router.navigate(['/pokemon', this.detalle.idEspecie, 'editar']);
    }
  }

  abrirEliminar(): void {
    this.sonidos.clic();
    this.errorEliminar = '';
    this.mostrarModal = true;
  }

  cerrarModal(): void {
    this.mostrarModal = false;
  }

  /** Lista de todo lo que se va a borrar, para mostrarla en la ventana de confirmación. */
  get detallesEliminar(): string[] {
    if (!this.detalle) {
      return [];
    }
    const d = this.detalle;
    const lineas = [
      `El Pokémon ${this.numero} ${this.nombreEspanol}`,
      `${d.formas.length} forma(s) con sus tipos, estadísticas, habilidades, ataques, imágenes y sonidos`,
      `Sus nombres en ${d.nombres.length} idioma(s)`,
    ];
    if (d.numerosRegionales.length > 0) {
      lineas.push(`Su número en ${d.numerosRegionales.length} Pokédex regional(es)`);
    }
    if (d.evolucionaDe || d.evolucionaA.length > 0) {
      lineas.push('Sus relaciones de evolución');
    }
    return lineas;
  }

  /** Llama al back (que usa el procedimiento sp_eliminar_pokemon) y vuelve a la lista. */
  confirmarEliminar(): void {
    if (!this.detalle) {
      return;
    }
    const nombre = `${this.numero} ${this.nombreEspanol}`;
    this.eliminando = true;
    this.errorEliminar = '';
    this.api.eliminarPokemon(this.detalle.idEspecie).subscribe({
      next: () => {
        this.eliminando = false;
        this.mostrarModal = false;
        this.sonidos.detener();
        this.router.navigateByUrl(this.api.urlLista, { state: { mensaje: `Se eliminó el Pokémon ${nombre}` } });
      },
      error: (respuesta) => {
        this.eliminando = false;
        this.errorEliminar = this.api.mensajeError(respuesta);
      }
    });
  }

  /** Vuelve a la lista con los mismos filtros que tenía. */
  volver(): void {
    this.sonidos.clic();
    this.router.navigateByUrl(this.api.urlLista);
  }
}
