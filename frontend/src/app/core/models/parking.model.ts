/**
 * Modelos de dados do domínio de estacionamento.
 */

/** Representa uma vaga de estacionamento retornada pela API. */
export interface ParkingSpot {
  id: number;
  spotNumber: string;
  available: boolean;
  /** Data/hora da reserva em formato ISO 8601, ou null se a vaga está livre. */
  reservedAt: string | null;
}

/** Corpo enviado na requisição de reserva de vaga. */
export interface ReserveSpotRequest {
  spotNumber: string;
}

/** Resposta bem-sucedida da reserva de vaga. */
export interface ReserveSpotResponse {
  message: string;
}

/** Estrutura de erro padronizada retornada pela API. */
export interface ApiErrorResponse {
  status: number;
  message: string;
  /** Erros de validação por campo (ex.: { spotNumber: "não pode estar em branco" }). */
  errors?: Record<string, string>;
}
