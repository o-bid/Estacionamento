package com.estacionamento.domain.exception;

/**
 * Exceção base para violações de regra de negócio do domínio.
 */
public abstract class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
