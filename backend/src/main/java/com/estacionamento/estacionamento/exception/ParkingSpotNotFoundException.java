package com.estacionamento.estacionamento.exception;

public class ParkingSpotNotFoundException extends RuntimeException {

    public ParkingSpotNotFoundException(String message) {
        super(message);
    }
}