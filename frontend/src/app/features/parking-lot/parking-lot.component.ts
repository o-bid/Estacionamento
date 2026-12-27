import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { ParkingService } from '../../core/services/parking.service';
import {
  ApiErrorResponse,
  ParkingSpot,
  ParkingStats,
  ReserveSpotRequest,
  SpotType,
} from '../../core/models/parking.model';
import { SpotModalComponent, SpotModalPayload } from './spot-modal/spot-modal.component';
import { ConfirmModalComponent } from './confirm-modal/confirm-modal.component';

/** Filtro de status exibido na toolbar. */
export type StatusFilter = 'all' | 'available' | 'reserved';

/** Filtro de tipo exibido na toolbar. */
export type TypeFilter = 'all' | SpotType;

/** Estado atual dos filtros aplicados (todos client-side). */
export interface SpotFilters {
  search: string;
  status: StatusFilter;
  type: TypeFilter;
}

/** Estado do modal ativo na página. */
export type ActiveModal =
  | { mode: 'create'; spot?: undefined }
  | { mode: 'edit' | 'reserve' | 'delete'; spot: ParkingSpot };

/** Mensagem exibida na pilha de toasts. */
export interface Toast {
  id: number;
  type: 'success' | 'error';
  message: string;
}

const SPOT_TYPES: SpotType[] = ['CARRO', 'MOTO', 'ACESSIVEL'];

const TYPE_LABELS: Record<SpotType, string> = {
  CARRO: 'Carro',
  MOTO: 'Moto',
  ACESSIVEL: 'Acessível',
};

const TYPE_ICONS: Record<SpotType, string> = {
  CARRO: '🚗',
  MOTO: '🏍️',
  ACESSIVEL: '♿',
};

/**
 * Página principal do sistema: dashboard, filtros, grade de vagas
 * e orquestração dos modais de criação/edição/reserva/exclusão.
 */
@Component({
  selector: 'app-parking-lot',
  standalone: true,
  imports: [FormsModule, SpotModalComponent, ConfirmModalComponent],
  templateUrl: './parking-lot.component.html',
  styleUrl: './parking-lot.component.css',
})
export class ParkingLotComponent implements OnInit, OnDestroy {
  private readonly parkingService = inject(ParkingService);

  /** Lista completa de vagas retornada pela API. */
  readonly spots = signal<ParkingSpot[]>([]);

  /** Estatísticas gerais do estacionamento. */
  readonly stats = signal<ParkingStats | null>(null);

  /** Indica carregamento inicial em andamento. */
  readonly loading = signal(false);

  /** Indica mutação (criar/editar/reservar/liberar/excluir) em andamento. */
  readonly saving = signal(false);

  /** Filtros aplicados client-side. */
  readonly filters = signal<SpotFilters>({ search: '', status: 'all', type: 'all' });

  /** Modal atualmente aberto (null quando nenhum). */
  readonly activeModal = signal<ActiveModal | null>(null);

  /** Pilha de toasts de feedback. */
  readonly toasts = signal<Toast[]>([]);

  private toastCounter = 0;
  private readonly toastTimers = new Map<number, ReturnType<typeof setTimeout>>();

  /** Vagas após a aplicação dos filtros da toolbar. */
  readonly filteredSpots = computed(() => {
    const { search, status, type } = this.filters();
    const term = search.trim().toUpperCase();

    return this.spots().filter((spot) => {
      if (term.length > 0 && !spot.spotNumber.toUpperCase().startsWith(term)) {
        return false;
      }
      if (status === 'available' && !spot.available) {
        return false;
      }
      if (status === 'reserved' && spot.available) {
        return false;
      }
      if (type !== 'all' && spot.type !== type) {
        return false;
      }
      return true;
    });
  });

  /** Indica que há pelo menos um filtro ativo. */
  readonly hasActiveFilter = computed(() => {
    const { search, status, type } = this.filters();
    return search.trim().length > 0 || status !== 'all' || type !== 'all';
  });

  /** Chips de resumo por tipo de vaga ("disponível/total"). */
  readonly typeChips = computed(() => {
    const stats = this.stats();

    return SPOT_TYPES.map((type) => ({
      type,
      label: TYPE_LABELS[type],
      icon: TYPE_ICONS[type],
      available: stats?.byType[type]?.available ?? 0,
      total: stats?.byType[type]?.total ?? 0,
    }));
  });

  ngOnInit(): void {
    this.loadData();
  }

  ngOnDestroy(): void {
    for (const timer of this.toastTimers.values()) {
      clearTimeout(timer);
    }
    this.toastTimers.clear();
  }

  /** Carrega vagas e estatísticas em paralelo. */
  loadData(silent = false): void {
    if (!silent) {
      this.loading.set(true);
    }

    forkJoin({
      spots: this.parkingService.getSpots(),
      stats: this.parkingService.getStats(),
    }).subscribe({
      next: ({ spots, stats }) => {
        this.spots.set(spots);
        this.stats.set(stats);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.showToast(this.extractErrorMessage(error), 'error');
      },
    });
  }

  /** Atualiza um dos filtros da toolbar. */
  setFilter<K extends keyof SpotFilters>(key: K, value: SpotFilters[K]): void {
    this.filters.update((current) => ({ ...current, [key]: value }));
  }

  /** Limpa todos os filtros. */
  clearFilters(): void {
    this.filters.set({ search: '', status: 'all', type: 'all' });
  }

  /** Abre o modal de criação de vaga. */
  openCreate(): void {
    this.activeModal.set({ mode: 'create' });
  }

  /** Abre o modal de edição da vaga informada. */
  openEdit(spot: ParkingSpot): void {
    this.activeModal.set({ mode: 'edit', spot });
  }

  /** Abre o modal de reserva da vaga informada. */
  openReserve(spot: ParkingSpot): void {
    this.activeModal.set({ mode: 'reserve', spot });
  }

  /** Abre o modal de confirmação de exclusão da vaga informada. */
  openDelete(spot: ParkingSpot): void {
    this.activeModal.set({ mode: 'delete', spot });
  }

  /** Fecha o modal ativo (ignorado durante uma mutação). */
  closeModal(): void {
    if (!this.saving()) {
      this.activeModal.set(null);
    }
  }

  /** Processa o envio do modal de vaga (criar, editar ou reservar). */
  onSpotModalSubmit(payload: SpotModalPayload): void {
    const modal = this.activeModal();
    if (!modal || this.saving()) {
      return;
    }

    if (payload.mode === 'create') {
      this.saving.set(true);
      this.parkingService
        .createSpot({ spotNumber: payload.spotNumber, type: payload.type })
        .subscribe({
          next: () => this.onMutationSuccess('Vaga criada!'),
          error: (error: HttpErrorResponse) => this.onMutationError(error),
        });
      return;
    }

    if (payload.mode === 'edit') {
      const original = modal.spot;
      if (!original) {
        return;
      }

      this.saving.set(true);
      this.parkingService
        .updateSpot(original.spotNumber, { spotNumber: payload.spotNumber, type: payload.type })
        .subscribe({
          next: () => this.onMutationSuccess('Vaga atualizada!'),
          error: (error: HttpErrorResponse) => this.onMutationError(error),
        });
      return;
    }

    const request: ReserveSpotRequest = payload.plate
      ? { spotNumber: payload.spotNumber, plate: payload.plate }
      : { spotNumber: payload.spotNumber };

    this.saving.set(true);
    this.parkingService.reserveSpot(request).subscribe({
      next: () => this.onMutationSuccess(`Vaga ${payload.spotNumber} reservada com sucesso!`),
      error: (error: HttpErrorResponse) => this.onMutationError(error),
    });
  }

  /** Libera uma vaga reservada. */
  releaseSpot(spot: ParkingSpot): void {
    if (this.saving()) {
      return;
    }

    this.saving.set(true);
    this.parkingService.releaseSpot(spot.spotNumber).subscribe({
      next: () => this.onMutationSuccess('Vaga liberada!'),
      error: (error: HttpErrorResponse) => this.onMutationError(error),
    });
  }

  /** Confirma e executa a exclusão da vaga do modal ativo. */
  confirmDelete(): void {
    const modal = this.activeModal();
    if (!modal?.spot || this.saving()) {
      return;
    }

    this.saving.set(true);
    this.parkingService.deleteSpot(modal.spot.spotNumber).subscribe({
      next: () => this.onMutationSuccess('Vaga excluída!'),
      error: (error: HttpErrorResponse) => this.onMutationError(error),
    });
  }

  /** Fecha o modal, notifica o usuário e recarrega os dados. */
  private onMutationSuccess(message: string): void {
    this.saving.set(false);
    this.activeModal.set(null);
    this.showToast(message, 'success');
    this.loadData(true);
  }

  /** Libera o estado de mutação e exibe o erro da API. */
  private onMutationError(error: HttpErrorResponse): void {
    this.saving.set(false);
    this.showToast(this.extractErrorMessage(error), 'error');
  }

  /** Adiciona um toast com auto-dismiss de ~4 segundos. */
  private showToast(message: string, type: 'success' | 'error'): void {
    const id = ++this.toastCounter;
    this.toasts.update((current) => [...current, { id, type, message }]);

    const timer = setTimeout(() => this.dismissToast(id), 4000);
    this.toastTimers.set(id, timer);
  }

  /** Remove um toast da pilha. */
  dismissToast(id: number): void {
    const timer = this.toastTimers.get(id);
    if (timer !== undefined) {
      clearTimeout(timer);
      this.toastTimers.delete(id);
    }
    this.toasts.update((current) => current.filter((toast) => toast.id !== id));
  }

  /** Converte um erro HTTP em uma mensagem legível em português. */
  private extractErrorMessage(error: HttpErrorResponse): string {
    const apiError = error.error as ApiErrorResponse | null;

    if (apiError && typeof apiError.message === 'string' && apiError.message.length > 0) {
      if (apiError.errors && Object.keys(apiError.errors).length > 0) {
        const detalhes = Object.values(apiError.errors).join(', ');
        return `${apiError.message}: ${detalhes}`;
      }
      return apiError.message;
    }

    if (error.status === 0) {
      return 'Erro de rede. Verifique sua conexão.';
    }

    return `Erro inesperado (${error.status}). Tente novamente.`;
  }

  /** Rótulo do tipo de vaga. */
  typeLabel(type: SpotType): string {
    return TYPE_LABELS[type];
  }

  /** Ícone do tipo de vaga. */
  typeIcon(type: SpotType): string {
    return TYPE_ICONS[type];
  }

  /** Formata a taxa de ocupação com vírgula decimal (pt-BR). */
  formatOccupancy(rate?: number | null): string {
    if (rate === null || rate === undefined || Number.isNaN(rate)) {
      return '—';
    }
    return `${rate.toLocaleString('pt-BR', {
      minimumFractionDigits: 1,
      maximumFractionDigits: 1,
    })}%`;
  }

  /** Formata uma data ISO em padrão pt-BR curto com hora. */
  formatDate(iso: string): string {
    try {
      return new Intl.DateTimeFormat('pt-BR', {
        dateStyle: 'short',
        timeStyle: 'short',
      }).format(new Date(iso));
    } catch {
      return iso;
    }
  }
}
