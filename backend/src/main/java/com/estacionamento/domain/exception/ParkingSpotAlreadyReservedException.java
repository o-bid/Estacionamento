package com.estacionamento.domain.exception;

/**
 * Lançada quando se tenta reservar (ou operar em) uma vaga que já está ocupada.
 */
public class ParkingSpotAlreadyReservedException extends DomainException {

    public ParkingSpotAlreadyReservedException() {
        this("Essa vaga já está reservada!");
    }

    public ParkingSpotAlreadyReservedException(String message) {
        super(message);
    }
}
