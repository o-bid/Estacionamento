package com.estacionamento.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ParkingRequest {
    @NotBlank(message = "Número de vaga não pode estar em branco.")
    private String spotNumber;

    public String getSpotNumber() {
        return spotNumber;
    }

    public void setSpotNumber(String spotNumber) {
        this.spotNumber = spotNumber;
    }
}