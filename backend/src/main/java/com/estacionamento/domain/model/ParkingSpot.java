package com.estacionamento.domain.model;

import com.estacionamento.domain.exception.ParkingSpotAlreadyReservedException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Agregado que representa uma vaga de estacionamento.
 *
 * <p>As regras de negócio de reserva vivem no próprio domínio ({@link #reserve()}),
 * mantendo o modelo rico e a camada de aplicação orquestradora.</p>
 */
@Entity
@Table(name = "parking_spots")
@Getter
public class ParkingSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "spot_number", nullable = false, unique = true, length = 10)
    private String spotNumber;

    @Column(name = "is_available", nullable = false)
    private boolean available = true;

    @Column(name = "reserved_at")
    private LocalDateTime reservedAt;

    /** Somente para JPA. */
    protected ParkingSpot() {
    }

    /**
     * Cria uma vaga disponível com o número informado.
     */
    public static ParkingSpot create(String spotNumber) {
        ParkingSpot spot = new ParkingSpot();
        spot.spotNumber = spotNumber;
        return spot;
    }

    /**
     * Reserva a vaga, aplicando a regra de negócio de disponibilidade.
     *
     * @throws ParkingSpotAlreadyReservedException se a vaga já estiver reservada
     */
    public void reserve() {
        if (!this.available) {
            throw new ParkingSpotAlreadyReservedException();
        }
        this.available = false;
        this.reservedAt = LocalDateTime.now();
    }
}
