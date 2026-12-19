package com.estacionamento.estacionamento.repository;

import com.estacionamento.estacionamento.model.ParkingSpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    Optional<ParkingSpot> findBySpotNumber(String spotNumber);

    @Query("SELECT p FROM ParkingSpot p WHERE p.isAvailable = true")
    List<ParkingSpot> findByIsAvailableTrue();

    boolean existsBySpotNumber(String spotNumber);
}
