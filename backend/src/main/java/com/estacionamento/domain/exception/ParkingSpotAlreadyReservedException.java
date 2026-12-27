package com.estacionamento.domain.exception;

/**
 * Lançada quando se tenta reservar uma vaga que já está ocupada.
 */
public class ParkingSpotAlreadyReservedException extends DomainException {

    public ParkingSpotAlreadyReservedException() {
        super("Essa vaga já está reservada!");
    }
}
