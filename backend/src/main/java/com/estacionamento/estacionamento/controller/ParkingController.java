package com.estacionamento.estacionamento.controller;

import com.estacionamento.estacionamento.model.ParkingSpot;
import com.estacionamento.estacionamento.model.ParkingRequest;
import com.estacionamento.estacionamento.service.ParkingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/parking")
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:4200}")
public class ParkingController {

    @Autowired
    private ParkingService parkingService;

    @PostMapping("/reserve")
    public ResponseEntity<String> reserveSpot(@Valid @RequestBody ParkingRequest request) {
        parkingService.reserveSpot(request.getSpotNumber());
        return ResponseEntity.ok("Vaga " + request.getSpotNumber() + " reservada com sucesso!");
    }

    @GetMapping
    public ResponseEntity<List<ParkingSpot>> getAvailableSpots() {
        List<ParkingSpot> spots = parkingService.getAvailableSpots();
        return ResponseEntity.ok(spots);
    }
}

