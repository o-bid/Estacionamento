package com.estacionamento.application;

import com.estacionamento.domain.exception.ParkingSpotNotFoundException;
import com.estacionamento.domain.model.ParkingSpot;
import com.estacionamento.domain.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Casos de uso de reservas de vagas.
 *
 * <p>Coordena o domínio (regras de negócio) e a persistência (porta {@link ParkingSpotRepository}),
 * sem conhecer detalhes de infraestrutura.</p>
 */
@Service
@RequiredArgsConstructor
public class ParkingService {

    private final ParkingSpotRepository parkingSpotRepository;

    /**
     * Reserva a vaga informada.
     *
     * <p>Executa em transação única com trava pessimista na linha, evitando que duas
     * requisições concorrentes reservem a mesma vaga.</p>
     *
     * @throws ParkingSpotNotFoundException se a vaga não existir
     */
    @Transactional
    public void reserveSpot(String spotNumber) {
        ParkingSpot spot = parkingSpotRepository.findBySpotNumber(spotNumber)
                .orElseThrow(() -> new ParkingSpotNotFoundException(spotNumber));

        spot.reserve();
        parkingSpotRepository.save(spot);
    }

    /**
     * Lista as vagas disponíveis.
     */
    @Transactional(readOnly = true)
    public List<ParkingSpot> getAvailableSpots() {
        return parkingSpotRepository.findAllAvailable();
    }
}
