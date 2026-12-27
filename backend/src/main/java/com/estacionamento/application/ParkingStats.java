package com.estacionamento.application;

import com.estacionamento.domain.model.SpotType;

import java.util.Map;

/**
 * Leitura agregada das vagas para o dashboard.
 *
 * @param total         total de vagas
 * @param available     vagas disponíveis
 * @param reserved      vagas ocupadas
 * @param occupancyRate percentual de ocupação (0 a 100, 1 casa decimal)
 * @param byType        totais por tipo de vaga
 */
public record ParkingStats(
        long total,
        long available,
        long reserved,
        double occupancyRate,
        Map<SpotType, TypeStats> byType) {

    public record TypeStats(long total, long available) {
    }
}
