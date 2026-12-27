package com.estacionamento.infrastructure.persistence;

import com.estacionamento.domain.model.ParkingSpot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Interface Spring Data JPA. Detalhe de persistência isolado na infraestrutura.
 */
public interface ParkingSpotJpaRepository extends JpaRepository<ParkingSpot, Long> {

    /**
     * Busca com trava pessimista (SELECT ... FOR UPDATE) para serializar
     * reservas concorrentes da mesma vaga.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM ParkingSpot p WHERE p.spotNumber = :spotNumber")
    Optional<ParkingSpot> findBySpotNumberWithLock(@Param("spotNumber") String spotNumber);

    @Query("SELECT p FROM ParkingSpot p WHERE p.available = true")
    List<ParkingSpot> findAllAvailableSpots();
}
