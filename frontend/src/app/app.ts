import { Component } from '@angular/core';
import { Sonidos } from './services/sonidos';

/**
 * Componente raíz: dibuja el "cuerpo" de la Pokédex y dentro
 * muestra la página actual (lista o detalle).
 */
@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  standalone: false,
  styleUrl: './app.css'
})
export class App {
  silenciado = false;

  constructor(private sonidos: Sonidos) {
  }

  alternarSonido(): void {
    this.silenciado = this.sonidos.alternarSilencio();
    this.sonidos.clic();
  }
}
