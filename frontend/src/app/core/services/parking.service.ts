import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  CreateSpotRequest,
  ParkingSpot,
  ParkingStats,
  ReserveSpotRequest,
  SpotType,
  UpdateSpotRequest,
} from '../models/parking.model';

/** Filtros opcionais aceitos pelo endpoint de listagem de vagas. */
export interface SpotFiltersRequest {
  available?: boolean;
  type?: SpotType;
}

/**
 * Serviço de acesso à API de estacionamento.
 * Em produção o nginx faz proxy de /api para o backend;
 * em desenvolvimento o proxy.conf.json do Angular faz o mesmo.
 */
@Injectable({ providedIn: 'root' })
export class ParkingService {
  private readonly http = inject(HttpClient);

  private readonly apiUrl = '/api/parking';

  /** Lista as vagas de estacionamento, com filtros opcionais. */
  getSpots(filters?: SpotFiltersRequest): Observable<ParkingSpot[]> {
    let params = new HttpParams();

    if (filters?.available !== undefined) {
      params = params.set('available', String(filters.available));
    }
    if (filters?.type) {
      params = params.set('type', filters.type);
    }

    return this.http.get<ParkingSpot[]>(this.apiUrl, { params });
  }

  /** Retorna as estatísticas gerais do estacionamento. */
  getStats(): Observable<ParkingStats> {
    return this.http.get<ParkingStats>(`${this.apiUrl}/stats`);
  }

  /** Cria uma nova vaga. */
  createSpot(request: CreateSpotRequest): Observable<ParkingSpot> {
    return this.http.post<ParkingSpot>(this.apiUrl, request);
  }

  /** Atualiza número e/ou tipo de uma vaga existente. */
  updateSpot(spotNumber: string, request: UpdateSpotRequest): Observable<ParkingSpot> {
    return this.http.put<ParkingSpot>(`${this.apiUrl}/${spotNumber}`, request);
  }

  /** Exclui uma vaga (apenas quando disponível). */
  deleteSpot(spotNumber: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${spotNumber}`);
  }

  /** Reserva a vaga indicada pelo número (placa opcional). */
  reserveSpot(request: ReserveSpotRequest): Observable<ParkingSpot> {
    return this.http.post<ParkingSpot>(`${this.apiUrl}/reserve`, request);
  }

  /** Libera uma vaga reservada, tornando-a disponível novamente. */
  releaseSpot(spotNumber: string): Observable<ParkingSpot> {
    return this.http.post<ParkingSpot>(`${this.apiUrl}/${spotNumber}/release`, {});
  }
}
