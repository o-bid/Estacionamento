package com.estacionamento.domain.repository;

import com.estacionamento.domain.model.ParkingSpot;

import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência do agregado {@link ParkingSpot}, definida pela camada de domínio.
 *
 * <p>A implementação (adapter) fica em {@code infrastructure.persistence}, de modo que
 * o domínio não depende de nenhum framework de persistência.</p>
 */
public interface ParkingSpotRepository {

    /**
     * Busca a vaga pelo número aplicando trava pessimista (lock de escrita),
     * garantindo que reservas concorrentes na mesma vaga não se sobreponham.
     */
    Optional<ParkingSpot> findBySpotNumber(String spotNumber);

    /**
     * Persiste o estado atual da vaga.
     */
    ParkingSpot save(ParkingSpot spot);

    /**
     * Retorna todas as vagas disponíveis.
     */
    List<ParkingSpot> findAllAvailable();
}
