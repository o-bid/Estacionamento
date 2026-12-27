package com.estacionamento.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload de entrada para reserva de vaga.
 */
public record ReserveSpotRequest(
        @NotBlank(message = "Número de vaga não pode estar em branco.") String spotNumber) {
}
