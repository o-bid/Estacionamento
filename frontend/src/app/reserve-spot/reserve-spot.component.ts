import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {FormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';

interface ParkingRequest {
  spotNumber: string;
}

@Component({
  selector: 'app-reserve-spot',
  standalone : true,
  imports: [
    CommonModule,
    FormsModule
  ],
  template: `
    <div class="container mt-4">
  <div class="row justify-content-center mb-3">
    <h2 class="text-primary">🚗 Sistema de Estacionamento</h2>
  </div>

  <form (ngSubmit)="onReserve()" class="w-75 p-4 shadow-sm border rounded bg-light">
    <input
      type="text"
      placeholder="Digite o número da vaga (ex: A1)"
      [(ngModel)]="spotNumber"
      name="spotNumber"
      class="form-control mb-3 w-100"
      required
      [class.is-invalid]="!spotNumber && spotNumber.trim() === ''"
    />

    <button type="submit" [disabled]="loading" class="btn btn-primary w-100">
      {{ loading ? 'Reservando...' : '✅ Reservar Vaga' }}
    </button>
  </form>

  <div *ngIf="message && message.length > 0" class="mt-3 alert alert-info text-center fade show">
    {{ message }}
  </div>
</div>


  `,
  styles: [`
    .container { max-width: 600px; margin: auto; padding: 20px; }
    input { width: 100%; padding: 12px; border-radius: 8px; }
    button { background-color: #3498db; color:white; font-weight:bold; padding:12px 24px; border:none; cursor:pointer; margin-top:15px;}
    .alert-success { background:#d4edda; color:#155724; }
  `]
})
export class ReserveSpotComponent {
  spotNumber = '';
  message = '';
  loading = false;

  constructor(private http: HttpClient) {}

  onReserve() {
    this.loading = true;

    const request: ParkingRequest = { spotNumber: this.spotNumber.trim() };

    this.http.post<any>('/api/parking/reserve', request)
      .subscribe(
        (res) => {
          this.message = res.body || "Vaga reservada com sucesso!";
          this.loading = false;
        },
        err => {
          console.error('Erro na API:', err);

          if (err.status === 409) {
            this.message = '❌ Vaga já está ocupada! Tente outra.';
          } else if (err.status === 500) {
            this.message = '⚠️ Erro interno do servidor. Por favor, tente novamente.';
          } else if (err.status === 404 || err.status === 400) {
            this.message = '🔍 Vaga não encontrada ou campo inválido.';
          } else {
            this.message = `Erro de rede: ${err.message}`;
          }

          this.loading = false;
        }
      );
  }

}
