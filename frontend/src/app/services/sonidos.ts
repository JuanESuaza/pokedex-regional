import { Injectable } from '@angular/core';

/**
 * Servicio que maneja el sonido de la Pokédex:
 * los "bips" de los botones (generados con Web Audio, sin archivos)
 * y los gritos de los Pokémon.
 */
@Injectable({
  providedIn: 'root'
})
export class Sonidos {
  private contexto: AudioContext | null = null;
  private audioActual: HTMLAudioElement | null = null;
  public silenciado = false;

  /** Genera un bip corto, como los de una consola antigua. */
  private bip(frecuencia: number, duracion: number, retraso = 0): void {
    if (this.silenciado) {
      return;
    }
    try {
      this.contexto ??= new AudioContext();
      const inicio = this.contexto.currentTime + retraso;
      const oscilador = this.contexto.createOscillator();
      const volumen = this.contexto.createGain();
      oscilador.type = 'square';
      oscilador.frequency.value = frecuencia;
      volumen.gain.setValueAtTime(0.04, inicio);
      volumen.gain.exponentialRampToValueAtTime(0.0001, inicio + duracion);
      oscilador.connect(volumen);
      volumen.connect(this.contexto.destination);
      oscilador.start(inicio);
      oscilador.stop(inicio + duracion);
    } catch {
      // Si el navegador no soporta audio, la app sigue funcionando sin sonido
    }
  }

  /** Bip de un botón. */
  public clic(): void {
    this.bip(1200, 0.05);
  }

  /** Dos bips al abrir un Pokémon. */
  public abrir(): void {
    this.bip(660, 0.06);
    this.bip(990, 0.08, 0.07);
  }

  /** Bip agudo al activar el modo shiny. */
  public brillo(): void {
    this.bip(1320, 0.05);
    this.bip(1760, 0.07, 0.06);
  }

  /** Reproduce el grito de un Pokémon. */
  public reproducir(url: string | null): void {
    if (!url || this.silenciado) {
      return;
    }
    this.detener();
    this.audioActual = new Audio(url);
    this.audioActual.volume = 0.6;
    this.audioActual.play().catch(() => {
      // El navegador puede bloquear el audio si el usuario no ha hecho clic antes
    });
  }

  public detener(): void {
    this.audioActual?.pause();
    this.audioActual = null;
  }

  /** Activa o desactiva el sonido. Devuelve true si quedó silenciado. */
  public alternarSilencio(): boolean {
    this.silenciado = !this.silenciado;
    if (this.silenciado) {
      this.detener();
    }
    return this.silenciado;
  }
}
