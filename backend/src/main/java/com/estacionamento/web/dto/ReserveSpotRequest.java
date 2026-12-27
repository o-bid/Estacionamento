package com.estacionamento.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload de entrada para reserva de vaga.
 *
 * @param spotNumber número da vaga
 * @param plate      placa do veículo (opcional; formato ABC1234 ou ABC1D23)
 */
public record ReserveSpotRequest(
        @NotBlank(message = "Número de vaga não pode estar em branco.") String spotNumber,
        String plate) {
}
