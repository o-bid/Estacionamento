package com.estacionamento.web.dto;

import com.estacionamento.domain.model.ParkingSpot;
import com.estacionamento.domain.model.SpotType;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

/**
 * Projeção de uma vaga na API (evita expor a entidade JPA).
 * Campos nulos (placa/data de reserva em vagas disponíveis) são omitidos.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ParkingSpotResponse(
        Long id,
        String spotNumber,
        SpotType type,
        boolean available,
        String plate,
        LocalDateTime reservedAt) {

    public static ParkingSpotResponse from(ParkingSpot spot) {
        return new ParkingSpotResponse(
                spot.getId(),
                spot.getSpotNumber(),
                spot.getType(),
                spot.isAvailable(),
                spot.getPlate(),
                spot.getReservedAt());
    }
}
