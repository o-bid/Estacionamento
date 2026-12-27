import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ParkingService } from '../core/services/parking.service';
import { ApiErrorResponse, ParkingSpot } from '../core/models/parking.model';

type MessageType = 'success' | 'error';

@Component({
  selector: 'app-reserve-spot',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './reserve-spot.component.html',
  styleUrl: './reserve-spot.component.css',
})
export class ReserveSpotComponent implements OnInit {
  private readonly parkingService = inject(ParkingService);

  /** Lista de vagas retornada pela API. */
  readonly spots = signal<ParkingSpot[]>([]);
  /** Indica carregamento em andamento (listagem ou reserva). */
  readonly loading = signal(false);
  /** Mensagem de feedback exibida ao usuário. */
  readonly message = signal<string | null>(null);
  /** Tipo da mensagem de feedback: sucesso ou erro. */
  readonly messageType = signal<MessageType | null>(null);

  /** Valor do campo de texto (vaga a reservar). */
  spotNumber = '';

  ngOnInit(): void {
    this.loadSpots();
  }

  /** Carrega a lista de vagas do servidor. */
  loadSpots(): void {
    this.loading.set(true);
    this.parkingService.getAvailableSpots().subscribe({
      next: (spots) => {
        this.spots.set(spots);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.showMessage(this.extractErrorMessage(error), 'error');
      },
    });
  }

  /** Reserva a vaga digitada e, em caso de sucesso, recarrega a lista. */
  onReserve(): void {
    const spot = this.spotNumber.trim();
    if (!spot) {
      this.showMessage('Informe o número da vaga (ex: A1).', 'error');
      return;
    }

    this.loading.set(true);
    this.parkingService.reserveSpot({ spotNumber: spot }).subscribe({
      next: (response) => {
        this.loading.set(false);
        this.spotNumber = '';
        this.showMessage(response.message || 'Vaga reservada com sucesso!', 'success');
        this.loadSpots();
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.showMessage(this.extractErrorMessage(error), 'error');
      },
    });
  }

  /** Vagas disponíveis (available === true). */
  availableSpots(): ParkingSpot[] {
    return this.spots().filter((spot) => spot.available);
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
      return 'Não foi possível conectar ao servidor. Verifique sua conexão.';
    }

    return `Erro inesperado (${error.status}). Tente novamente.`;
  }

  private showMessage(text: string, type: MessageType): void {
    this.message.set(text);
    this.messageType.set(type);
  }
}
