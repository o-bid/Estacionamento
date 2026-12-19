package com.estacionamento.estacionamento.service;

import com.estacionamento.estacionamento.exception.ParkingSpotAlreadyReservedException;
import com.estacionamento.estacionamento.exception.ParkingSpotNotFoundException;
import com.estacionamento.estacionamento.model.ParkingSpot;
import com.estacionamento.estacionamento.repository.ParkingSpotRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingService {

    private final ParkingSpotRepository parkingSpotRepository;

    @Transactional
    public void reserveSpot(String spotNumber) {
        ParkingSpot spot = parkingSpotRepository.findBySpotNumber(spotNumber)
                .orElseThrow(() -> new ParkingSpotNotFoundException("Vaga não encontrada: " + spotNumber));

        if (!spot.isAvailable()) {
            throw new ParkingSpotAlreadyReservedException("Essa vaga já está reservada!");
        }

        spot.setAvailable(false);
        parkingSpotRepository.save(spot);
    }

    public List<ParkingSpot> getAvailableSpots() {
        return parkingSpotRepository.findByIsAvailableTrue();
    }
}
