package com.estacionamento.estacionamento.repository;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    Optional<ParkingSpot> findBySpotNumber(String spotNumber);
}
