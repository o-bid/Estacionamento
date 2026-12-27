package com.estacionamento.domain.exception;

/**
 * Lançada quando a placa do veículo não segue o padrão brasileiro
 * (antigo ABC1234 ou Mercosul ABC1D23).
 */
public class InvalidVehiclePlateException extends DomainException {

    public InvalidVehiclePlateException(String plate) {
        super("Placa inválida: " + plate + ". Use o formato ABC1234 ou ABC1D23.");
    }
}
