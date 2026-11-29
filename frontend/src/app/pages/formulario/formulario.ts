import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ItemCatalogo, PokemonFormulario, Region, Tipo } from '../../models/pokemon.model';
import { PokedexApi } from '../../services/pokedex-api';
import { Sonidos } from '../../services/sonidos';

/**
 * Página con el formulario para crear un Pokémon nuevo o editar uno
 * existente. Si la ruta trae un id (/pokemon/25/editar) entra en modo edición.
 */
@Component({
  selector: 'app-formulario',
  standalone: false,
  templateUrl: './formulario.html',
  styleUrl: './formulario.css'
})
export class Formulario implements OnInit {
  modoEdicion = false;
  idEditando: number | null = null;

  formulario: PokemonFormulario = this.formularioVacio();

  tipos: Tipo[] = [];
  regiones: Region[] = [];
  generos: ItemCatalogo[] = [];
  generaciones: ItemCatalogo[] = [];

  cargando = false;
  guardando = false;
  error = '';

  constructor(
    private api: PokedexApi,
    private sonidos: Sonidos,
    private route: ActivatedRoute,
    private router: Router
  ) {
  }

  ngOnInit(): void {
    this.api.listarTipos().subscribe({ next: (tipos) => (this.tipos = tipos) });
    this.api.listarRegiones().subscribe({ next: (regiones) => (this.regiones = regiones) });
    this.api.listarGeneros().subscribe({ next: (generos) => (this.generos = generos) });
    this.api.listarGeneraciones().subscribe({ next: (generaciones) => (this.generaciones = generaciones) });

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.modoEdicion = true;
      this.idEditando = Number(id);
      this.cargarDatos(this.idEditando);
    }
  }

  /** En modo edición trae los datos actuales del Pokémon. */
  private cargarDatos(idEspecie: number): void {
    this.cargando = true;
    this.api.obtenerFormulario(idEspecie).subscribe({
      next: (datos) => {
        this.formulario = { ...this.formularioVacio(), ...datos };
        this.cargando = false;
      },
      error: (respuesta) => {
        this.error = this.api.mensajeError(respuesta);
        this.cargando = false;
      }
    });
  }

  private formularioVacio(): PokemonFormulario {
    return {
      idEspecie: null,
      nombre: '',
      nombreIngles: null,
      nombreJapones: null,
      categoria: null,
      descripcion: null,
      idGeneracion: null,
      idGenero: null,
      idTipoPrincipal: null,
      idTipoSecundario: null,
      alturaMetros: null,
      pesoKilogramos: null,
      esLegendario: false,
      esMitico: false,
      idsRegion: [],
      idPreevolucion: null,
      urlImagen: null
    };
  }

  // ------------------------------------------------------------------
  // Regiones (selección múltiple)
  // ------------------------------------------------------------------

  regionSeleccionada(idRegion: number): boolean {
    return this.formulario.idsRegion.includes(idRegion);
  }

  alternarRegion(idRegion: number): void {
    this.sonidos.clic();
    this.formulario.idsRegion = this.regionSeleccionada(idRegion)
      ? this.formulario.idsRegion.filter((id) => id !== idRegion)
      : [...this.formulario.idsRegion, idRegion];
  }

  // ------------------------------------------------------------------
  // Guardar
  // ------------------------------------------------------------------

  /** Revisión rápida antes de enviar; el back vuelve a validar todo. */
  private validar(): string {
    const f = this.formulario;
    if (!f.idEspecie || f.idEspecie < 1) return 'Escribe un número nacional mayor a 0.';
    if (!f.nombre.trim()) return 'El nombre en español es obligatorio.';
    if (f.idTipoPrincipal === null) return 'Elige el tipo principal.';
    if (f.idTipoSecundario !== null && f.idTipoSecundario === f.idTipoPrincipal) {
      return 'El tipo secundario no puede ser igual al principal.';
    }
    if (f.idGeneracion === null) return 'Elige la generación.';
    if (f.idGenero === null) return 'Elige el género.';
    if (f.alturaMetros === null || f.alturaMetros < 0) return 'Escribe una altura válida.';
    if (f.pesoKilogramos === null || f.pesoKilogramos < 0) return 'Escribe un peso válido.';
    if (f.idPreevolucion !== null && f.idPreevolucion === f.idEspecie) {
      return 'Un Pokémon no puede evolucionar de sí mismo.';
    }
    return '';
  }

  guardar(): void {
    this.error = this.validar();
    if (this.error) {
      return;
    }
    this.guardando = true;
    this.sonidos.clic();

    const peticion = this.modoEdicion && this.idEditando !== null
      ? this.api.actualizarPokemon(this.idEditando, this.formulario)
      : this.api.crearPokemon(this.formulario);

    peticion.subscribe({
      next: (respuesta) => {
        this.guardando = false;
        this.sonidos.abrir();
        this.router.navigate(['/pokemon', respuesta.idEspecie]);
      },
      error: (respuesta) => {
        this.guardando = false;
        this.error = this.api.mensajeError(respuesta);
      }
    });
  }

  cancelar(): void {
    this.sonidos.clic();
    if (this.modoEdicion && this.idEditando !== null) {
      this.router.navigate(['/pokemon', this.idEditando]);
    } else {
      this.router.navigateByUrl(this.api.urlLista);
    }
  }
}
