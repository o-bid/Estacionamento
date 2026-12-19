package com.estacionamento.estacionamento.service;

import com.estacionamento.model.ParkingSpot;
import com.estacionamento.repository.ParkingSpotRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor // Injeta todos os campos via construtor (lombok)
public class ParkingService {

    private final ParkingSpotRepository parkingSpotRepository;

    @Transactional
    public void reserveSpot(String spotNumber) {
        ParkingSpot spot = parkingSpotRepository.findBySpotNumber(spotNumber).orElseThrow(
                () -> new RuntimeException("Vaga não encontrada: " + spotNumber)
        );

        if (!spot.isAvailable()) {
            throw new IllegalStateException("Essa vaga já está ocupada!");
        }

        // Atualiza para indisponível
        spot.setIsAvailable(false);
        parkingSpotRepository.save(spot);
    }

    public List<ParkingSpot> getAvailableSpots() {
        return parkingSpotRepository.findAll().stream()
                .filter(ParkingSpot::getIsAvailable)
                .toList();
    }
}
