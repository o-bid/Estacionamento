package com.estacionamento.estacionamento.controller;

import com.estacionamento.estacionamento.model.ParkingSpot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api;parking")
@CrossOrigin(origins = "*")
public class ParkingController {

    @Autowired
    private ParkingService parkingService;

    @PostMapping("/reserve")
    public ResponseEntity<String> reserveSpot(@Valid @RequestBody ParkingRequest request) {
        try {
            parkingService.reserveSpot(request.getSpotNumber());
            return ResponseEntity.ok(String.format("Vaga %s reservada com sucesso!", request.getSpotNumber()));
        } catch (RuntimeException e) {
            // Captura erros genéricos como "vaga ocupada"
            if (e.getMessage().contains("não encontrada")) {
                return ResponseEntity.status(404).body("🚫 Vaga não encontrada.");
            }
            if (e.getMessage().contains("já está ocupada")) {
                return ResponseEntity.status(409).body("🛑 Esta vaga já está reservada.");
            }
            return ResponseEntity.status(500).body("❌ Erro interno do sistema.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("🔴 Falha de conexão com o servidor.");
        }
    }


    @GetMapping
    public ResponseEntity<List<ParkingSpot>> getAvailableSpots() {
        try {
            List<ParkingSpot> spots = parkingService.getAvailableSpots();
            return ResponseEntity.ok(spots);
        } catch (Excption e) {
            return ResponseEntity.status(500).body(null);
        }
    }
}

