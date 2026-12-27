package com.estacionamento.web.dto;

import com.estacionamento.domain.model.SpotType;
import jakarta.validation.constraints.NotBlank;

/**
 * Payload de entrada para criação de vaga.
 *
 * @param spotNumber número da vaga (ex.: A1)
 * @param type       tipo da vaga; quando ausente, assume CARRO
 */
public record CreateSpotRequest(
        @NotBlank(message = "Número de vaga não pode estar em branco.") String spotNumber,
        SpotType type) {
}
