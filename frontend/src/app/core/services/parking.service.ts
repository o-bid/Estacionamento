import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ParkingSpot,
  ReserveSpotRequest,
  ReserveSpotResponse,
} from '../models/parking.model';

/**
 * Serviço de acesso à API de estacionamento.
 * Em produção o nginx faz proxy de /api para o backend;
 * em desenvolvimento o proxy.conf.json do Angular faz o mesmo.
 */
@Injectable({ providedIn: 'root' })
export class ParkingService {
  private readonly http = inject(HttpClient);

  private readonly apiUrl = '/api/parking';

  /** Lista as vagas de estacionamento. */
  getAvailableSpots(): Observable<ParkingSpot[]> {
    return this.http.get<ParkingSpot[]>(this.apiUrl);
  }

  /** Reserva a vaga indicada pelo número. */
  reserveSpot(request: ReserveSpotRequest): Observable<ReserveSpotResponse> {
    return this.http.post<ReserveSpotResponse>(`${this.apiUrl}/reserve`, request);
  }
}
