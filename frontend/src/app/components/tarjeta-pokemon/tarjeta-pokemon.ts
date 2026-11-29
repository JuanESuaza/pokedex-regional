import { Component, Input } from '@angular/core';
import { PokemonResumen } from '../../models/pokemon.model';
import { PokedexApi } from '../../services/pokedex-api';
import { Sonidos } from '../../services/sonidos';
import { colorTipo, formatearNumero } from '../../utils/colores-tipo';

/**
 * Tarjeta de un Pokémon en el listado: número, imagen, nombre y tipos.
 * Al hacer clic abre el detalle.
 */
@Component({
  selector: 'app-tarjeta-pokemon',
  standalone: false,
  templateUrl: './tarjeta-pokemon.html',
  styleUrl: './tarjeta-pokemon.css'
})
export class TarjetaPokemon {
  @Input({ required: true }) pokemon!: PokemonResumen;

  imagenFallo = false;
  readonly colorTipo = colorTipo;

  constructor(private api: PokedexApi, private sonidos: Sonidos) {
  }

  get urlImagen(): string | null {
    return this.api.urlMedia(this.pokemon.imagen);
  }

  get numero(): string {
    return formatearNumero(this.pokemon.idEspecie);
  }

  /** Color del tipo principal, se usa para el fondo de la tarjeta. */
  get colorPrincipal(): string {
    return colorTipo(this.pokemon.tipos[0]?.identificador);
  }

  alAbrir(): void {
    this.sonidos.abrir();
  }
}
