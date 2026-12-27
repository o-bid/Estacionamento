package com.estacionamento.application;

import com.estacionamento.domain.exception.ParkingSpotAlreadyExistsException;
import com.estacionamento.domain.exception.ParkingSpotAlreadyReservedException;
import com.estacionamento.domain.exception.ParkingSpotNotFoundException;
import com.estacionamento.domain.model.ParkingSpot;
import com.estacionamento.domain.model.SpotType;
import com.estacionamento.domain.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Casos de uso do estacionamento: CRUD de vagas, reserva, liberação e estatísticas.
 *
 * <p>Coordena o domínio (regras de negócio) e a persistência (porta {@link ParkingSpotRepository}),
 * sem conhecer detalhes de infraestrutura.</p>
 */
@Service
@RequiredArgsConstructor
public class ParkingService {

    private final ParkingSpotRepository parkingSpotRepository;

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /**
     * Lista vagas com filtros opcionais (null = sem filtro).
     */
    @Transactional(readOnly = true)
    public List<ParkingSpot> getSpots(Boolean available, SpotType type) {
        return parkingSpotRepository.findAll().stream()
                .filter(spot -> available == null || spot.isAvailable() == available)
                .filter(spot -> type == null || spot.getType() == type)
                .toList();
    }

    /**
     * Agrega estatísticas para o dashboard.
     */
    @Transactional(readOnly = true)
    public ParkingStats getStats() {
        List<ParkingSpot> spots = parkingSpotRepository.findAll();

        long total = spots.size();
        long available = spots.stream().filter(ParkingSpot::isAvailable).count();
        long reserved = total - available;
        double occupancyRate = total == 0 ? 0.0 : Math.round(reserved * 1000.0 / total) / 10.0;

        Map<SpotType, ParkingStats.TypeStats> byType = new EnumMap<>(SpotType.class);
        for (SpotType spotType : SpotType.values()) {
            long typeTotal = spots.stream().filter(s -> s.getType() == spotType).count();
            long typeAvailable = spots.stream()
                    .filter(s -> s.getType() == spotType && s.isAvailable()).count();
            if (typeTotal > 0) {
                byType.put(spotType, new ParkingStats.TypeStats(typeTotal, typeAvailable));
            }
        }

        return new ParkingStats(total, available, reserved, occupancyRate, byType);
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------

    /**
     * Cria uma nova vaga.
     *
     * @throws ParkingSpotAlreadyExistsException se o número já existir
     */
    @Transactional
    public ParkingSpot createSpot(String spotNumber, SpotType type) {
        String number = ParkingSpot.normalizeNumber(spotNumber);
        if (parkingSpotRepository.existsBySpotNumber(number)) {
            throw new ParkingSpotAlreadyExistsException(number);
        }
        return parkingSpotRepository.save(ParkingSpot.create(number, type));
    }

    /**
     * Atualiza número e/ou tipo de uma vaga existente.
     *
     * @throws ParkingSpotNotFoundException        se a vaga não existir
     * @throws ParkingSpotAlreadyExistsException  se o novo número já pertencer a outra vaga
     */
    @Transactional
    public ParkingSpot updateSpot(String currentNumber, String newNumber, SpotType newType) {
        String current = ParkingSpot.normalizeNumber(currentNumber);
        ParkingSpot spot = findByNumber(current);

        String target = newNumber == null || newNumber.isBlank()
                ? current
                : ParkingSpot.normalizeNumber(newNumber);

        if (!target.equals(current) && parkingSpotRepository.existsBySpotNumber(target)) {
            throw new ParkingSpotAlreadyExistsException(target);
        }

        spot.changeDetails(target, newType == null ? spot.getType() : newType);
        return parkingSpotRepository.save(spot);
    }

    /**
     * Exclui uma vaga (somente se estiver disponível).
     *
     * @throws ParkingSpotNotFoundException      se a vaga não existir
     * @throws ParkingSpotAlreadyReservedException se estiver reservada
     */
    @Transactional
    public void deleteSpot(String spotNumber) {
        String number = ParkingSpot.normalizeNumber(spotNumber);
        ParkingSpot spot = findByNumber(number);
        if (!spot.isAvailable()) {
            throw new ParkingSpotAlreadyReservedException(
                    "Não é possível excluir a vaga: ela está reservada.");
        }
        parkingSpotRepository.delete(spot);
    }

    // ------------------------------------------------------------------
    // Reserva / liberação
    // ------------------------------------------------------------------

    /**
     * Reserva a vaga informada para um veículo (placa opcional).
     *
     * <p>Executa em transação única com trava pessimista na linha, evitando que duas
     * requisições concorrentes reservem a mesma vaga.</p>
     *
     * @throws ParkingSpotNotFoundException se a vaga não existir
     */
    @Transactional
    public ParkingSpot reserveSpot(String spotNumber, String plate) {
        String number = ParkingSpot.normalizeNumber(spotNumber);
        ParkingSpot spot = findByNumber(number);
        spot.reserve(plate);
        return parkingSpotRepository.save(spot);
    }

    /**
     * Libera a vaga reservada.
     *
     * @throws ParkingSpotNotFoundException se a vaga não existir
     * @throws com.estacionamento.domain.exception.ParkingSpotNotReservedException
     *                                        se a vaga não estiver reservada
     */
    @Transactional
    public ParkingSpot releaseSpot(String spotNumber) {
        String number = ParkingSpot.normalizeNumber(spotNumber);
        ParkingSpot spot = findByNumber(number);
        spot.release();
        return parkingSpotRepository.save(spot);
    }

    private ParkingSpot findByNumber(String number) {
        return parkingSpotRepository.findBySpotNumber(number)
                .orElseThrow(() -> new ParkingSpotNotFoundException(number));
    }
}
