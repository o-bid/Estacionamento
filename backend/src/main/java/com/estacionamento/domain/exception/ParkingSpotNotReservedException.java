package com.estacionamento.domain.exception;

/**
 * Lançada quando se tenta liberar uma vaga que não está reservada.
 */
public class ParkingSpotNotReservedException extends DomainException {

    public ParkingSpotNotReservedException() {
        super("Essa vaga não está reservada!");
    }
}
