import { Component, ElementRef, HostListener, OnInit, ViewChild, computed, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ParkingSpot, SpotType } from '../../../core/models/parking.model';

/** Modos de operação do modal de vaga. */
export type SpotModalMode = 'create' | 'edit' | 'reserve';

/** Payload emitido pelo modal ao confirmar o formulário. */
export interface SpotModalPayload {
  mode: SpotModalMode;
  /** Número digitado para a vaga (novo número no modo edição). */
  spotNumber: string;
  /** Tipo selecionado (irrelevante no modo reserva, mas sempre enviado). */
  type: SpotType;
  /** Placa informada no modo reserva (null quando vazia). */
  plate: string | null;
}

/**
 * Modal genérico de formulário de vaga.
 * Suporta os modos: criação, edição e reserva.
 * Renderizado com backdrop próprio, sem dependência do JavaScript do Bootstrap.
 */
@Component({
  selector: 'app-spot-modal',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './spot-modal.component.html',
  styleUrl: './spot-modal.component.css',
})
export class SpotModalComponent implements OnInit {
  /** Modo de operação do modal (obrigatório). */
  readonly mode = input.required<SpotModalMode>();

  /** Vaga referenciada no modo edição/reserva (null na criação). */
  readonly spot = input<ParkingSpot | null>(null);

  /** Indica mutação em andamento (desabilita botões). */
  readonly saving = input(false);

  /** Solicita o fechamento do modal. */
  readonly close = output<void>();

  /** Emite o payload preenchido pelo usuário. */
  readonly save = output<SpotModalPayload>();

  /** Número da vaga digitado. */
  readonly spotNumber = signal('');

  /** Tipo de vaga selecionado. */
  readonly type = signal<SpotType>('CARRO');

  /** Placa digitada no modo reserva. */
  readonly plate = signal('');

  @ViewChild('primaryInput') private primaryInput?: ElementRef<HTMLInputElement>;

  /** Título do modal conforme o modo. */
  readonly title = computed(() => {
    const mode = this.mode();
    if (mode === 'create') {
      return 'Nova vaga';
    }
    const number = this.spot()?.spotNumber ?? '';
    return mode === 'edit' ? `Editar vaga ${number}` : `Reservar vaga ${number}`;
  });

  /** Rótulo do botão de confirmação conforme o modo. */
  readonly submitLabel = computed(() => {
    const mode = this.mode();
    if (mode === 'create') {
      return 'Criar vaga';
    }
    if (mode === 'edit') {
      return 'Salvar alterações';
    }
    return 'Reservar';
  });

  /** O envio é permitido apenas com número informado (reserva sempre permite). */
  readonly canSubmit = computed(() => {
    if (this.mode() === 'reserve') {
      return true;
    }
    return this.spotNumber().trim().length > 0;
  });

  ngOnInit(): void {
    const spot = this.spot();
    if (spot) {
      this.spotNumber.set(spot.spotNumber);
      this.type.set(spot.type);
    }
    setTimeout(() => this.primaryInput?.nativeElement.focus());
  }

  /** Atualiza o número da vaga em maiúsculas. */
  onSpotNumberChange(value: string): void {
    this.spotNumber.set(value.toUpperCase());
  }

  /** Atualiza a placa em maiúsculas. */
  onPlateChange(value: string): void {
    this.plate.set(value.toUpperCase());
  }

  /** Atualiza o tipo de vaga selecionado. */
  setType(value: string): void {
    this.type.set(value as SpotType);
  }

  /** Emite o payload do formulário, se válido. */
  onSave(): void {
    if (!this.canSubmit() || this.saving()) {
      return;
    }

    const plate = this.mode() === 'reserve' ? this.plate().trim() : '';

    this.save.emit({
      mode: this.mode(),
      spotNumber: this.spotNumber().trim().toUpperCase(),
      type: this.type(),
      plate: plate.length > 0 ? plate : null,
    });
  }

  /** Fecha o modal (ignorado durante uma mutação). */
  onClose(): void {
    if (!this.saving()) {
      this.close.emit();
    }
  }

  /** Fecha o modal com a tecla ESC. */
  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.onClose();
  }
}
