/**
 * Modelos de dados do domínio de estacionamento.
 */

/** Tipos de vaga suportados pela API. */
export type SpotType = 'CARRO' | 'MOTO' | 'ACESSIVEL';

/** Estatísticas agregadas por tipo de vaga. */
export interface SpotTypeStats {
  total: number;
  available: number;
}

/** Representa uma vaga de estacionamento retornada pela API. */
export interface ParkingSpot {
  id: number;
  spotNumber: string;
  type: SpotType;
  available: boolean;
  /** Placa do veículo quando a vaga está ocupada (omitida quando nula). */
  plate?: string | null;
  /** Data/hora da reserva em formato ISO 8601 (omitida quando nula). */
  reservedAt?: string | null;
}

/** Estatísticas gerais do estacionamento. */
export interface ParkingStats {
  total: number;
  available: number;
  reserved: number;
  /** Taxa de ocupação em porcentagem (ex.: 25.0). */
  occupancyRate: number;
  /** Totais agregados por tipo de vaga. */
  byType: Partial<Record<SpotType, SpotTypeStats>>;
}

/** Corpo enviado na criação de uma nova vaga. */
export interface CreateSpotRequest {
  spotNumber: string;
  /** Opcional — a API assume CARRO quando ausente. */
  type?: SpotType;
}

/** Corpo enviado na atualização de uma vaga existente. */
export interface UpdateSpotRequest {
  spotNumber: string;
  type?: SpotType;
}

/** Corpo enviado na reserva de vaga. */
export interface ReserveSpotRequest {
  spotNumber: string;
  /** Opcional — a API valida o formato quando informada. */
  plate?: string;
}

/** Estrutura de erro padronizada retornada pela API. */
export interface ApiErrorResponse {
  status: number;
  message: string;
  /** Erros de validação por campo (ex.: { spotNumber: "não pode estar em branco" }). */
  errors?: Record<string, string>;
}
