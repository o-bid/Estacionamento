package com.estacionamento.web.dto;

import com.estacionamento.domain.model.ParkingSpot;

import java.time.LocalDateTime;

/**
 * Projeção de uma vaga na API (evita expor a entidade JPA).
 */
public record ParkingSpotResponse(Long id, String spotNumber, boolean available, LocalDateTime reservedAt) {

    public static ParkingSpotResponse from(ParkingSpot spot) {
        return new ParkingSpotResponse(
                spot.getId(),
                spot.getSpotNumber(),
                spot.isAvailable(),
                spot.getReservedAt());
    }
}
