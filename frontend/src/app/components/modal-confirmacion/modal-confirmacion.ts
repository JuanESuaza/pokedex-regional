import { Component, EventEmitter, HostListener, Input, Output } from '@angular/core';

/**
 * Ventana de confirmación que se muestra antes de borrar un dato.
 * Dice exactamente qué se va a eliminar y pide confirmar o cancelar.
 */
@Component({
  selector: 'app-modal-confirmacion',
  standalone: false,
  templateUrl: './modal-confirmacion.html',
  styleUrl: './modal-confirmacion.css'
})
export class ModalConfirmacion {
  @Input() titulo = '¿Estás seguro?';
  @Input() mensaje = '';
  /** Lista de lo que se va a borrar, una línea por elemento. */
  @Input() detalles: string[] = [];
  @Input() textoConfirmar = 'Eliminar';
  /** Mientras es true se deshabilitan los botones (esperando al back). */
  @Input() procesando = false;
  /** Mensaje de error si el back no pudo borrar. */
  @Input() error = '';

  @Output() confirmar = new EventEmitter<void>();
  @Output() cancelar = new EventEmitter<void>();

  /** La tecla Escape cierra la ventana. */
  @HostListener('document:keydown.escape')
  alPresionarEscape(): void {
    if (!this.procesando) {
      this.cancelar.emit();
    }
  }
}
