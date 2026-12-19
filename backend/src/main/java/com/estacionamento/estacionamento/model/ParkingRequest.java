package com.estacionamento.estacionamento.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ParkingRequest {

    @NotBlank(message = "Número de vaga não pode estar em branco.")
    private String spotNumber;

}