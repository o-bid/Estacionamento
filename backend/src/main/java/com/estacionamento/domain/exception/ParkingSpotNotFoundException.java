package com.estacionamento.domain.exception;

/**
 * Lançada quando a vaga informada não existe.
 */
public class ParkingSpotNotFoundException extends DomainException {

    public ParkingSpotNotFoundException(String spotNumber) {
        super("Vaga não encontrada: " + spotNumber);
    }
}
