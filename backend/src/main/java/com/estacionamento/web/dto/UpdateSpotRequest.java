package com.estacionamento.web.dto;

import com.estacionamento.domain.model.SpotType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Payload de entrada para edição de vaga.
 *
 * @param spotNumber novo número da vaga (ou o atual, para manter)
 * @param type       novo tipo da vaga
 */
public record UpdateSpotRequest(
        @NotBlank(message = "Número de vaga não pode estar em branco.") String spotNumber,
        @NotNull(message = "Tipo da vaga não pode ser nulo.") SpotType type) {
}
