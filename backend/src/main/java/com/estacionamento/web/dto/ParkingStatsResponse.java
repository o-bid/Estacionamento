package com.estacionamento.web.dto;

import com.estacionamento.application.ParkingStats;
import com.estacionamento.domain.model.SpotType;

import java.util.Map;

/**
 * Estatísticas do estacionamento para o dashboard.
 */
public record ParkingStatsResponse(
        long total,
        long available,
        long reserved,
        double occupancyRate,
        Map<SpotType, TypeStats> byType) {

    public record TypeStats(long total, long available) {
    }

    public static ParkingStatsResponse from(ParkingStats stats) {
        Map<SpotType, TypeStats> byType = stats.byType().entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(
                        Map.Entry::getKey,
                        e -> new TypeStats(e.getValue().total(), e.getValue().available())));
        return new ParkingStatsResponse(
                stats.total(), stats.available(), stats.reserved(),
                stats.occupancyRate(), byType);
    }
}
