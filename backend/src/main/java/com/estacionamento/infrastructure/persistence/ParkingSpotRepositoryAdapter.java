package com.estacionamento.infrastructure.persistence;

import com.estacionamento.domain.model.ParkingSpot;
import com.estacionamento.domain.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter que implementa a porta {@link ParkingSpotRepository} usando Spring Data JPA.
 *
 * <p>As transações são controladas pela camada de aplicação ({@code @Transactional}
 * no serviço); este adapter apenas executa as operações de persistência.</p>
 */
@Repository
@RequiredArgsConstructor
public class ParkingSpotRepositoryAdapter implements ParkingSpotRepository {

    private static final Sort BY_SPOT_NUMBER = Sort.by(Sort.Direction.ASC, "spotNumber");

    private final ParkingSpotJpaRepository jpaRepository;

    @Override
    public Optional<ParkingSpot> findBySpotNumber(String spotNumber) {
        return jpaRepository.findBySpotNumberWithLock(spotNumber);
    }

    @Override
    public boolean existsBySpotNumber(String spotNumber) {
        return jpaRepository.existsBySpotNumber(spotNumber);
    }

    @Override
    public List<ParkingSpot> findAll() {
        return jpaRepository.findAll(BY_SPOT_NUMBER);
    }

    @Override
    public ParkingSpot save(ParkingSpot spot) {
        return jpaRepository.save(spot);
    }

    @Override
    public void delete(ParkingSpot spot) {
        jpaRepository.delete(spot);
    }
}
