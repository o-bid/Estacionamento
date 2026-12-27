package com.estacionamento.domain.exception;

/**
 * Lançada quando já existe uma vaga com o número informado.
 */
public class ParkingSpotAlreadyExistsException extends DomainException {

    public ParkingSpotAlreadyExistsException(String spotNumber) {
        super("Já existe uma vaga com o número " + spotNumber);
    }
}
