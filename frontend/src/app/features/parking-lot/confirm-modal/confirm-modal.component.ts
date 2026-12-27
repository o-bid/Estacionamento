import { Component, HostListener, input, output } from '@angular/core';

/**
 * Modal de confirmação de exclusão de vaga.
 * Renderizado com backdrop próprio, sem dependência do JavaScript do Bootstrap.
 */
@Component({
  selector: 'app-confirm-modal',
  standalone: true,
  templateUrl: './confirm-modal.component.html',
  styleUrl: './confirm-modal.component.css',
})
export class ConfirmModalComponent {
  /** Número da vaga que será excluída. */
  readonly spotNumber = input.required<string>();

  /** Indica exclusão em andamento (desabilita botões). */
  readonly confirming = input(false);

  /** Solicita o fechamento do modal. */
  readonly close = output<void>();

  /** Confirma a exclusão da vaga. */
  readonly confirm = output<void>();

  /** Fecha o modal com a tecla ESC. */
  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (!this.confirming()) {
      this.close.emit();
    }
  }
}
