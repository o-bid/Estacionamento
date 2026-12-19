package com.estacionamento.estacionamento.exception;

public class ParkingSpotAlreadyReservedException extends RuntimeException {

    public ParkingSpotAlreadyReservedException(String message) {
        super(message);
    }
}