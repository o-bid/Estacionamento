package com.estacionamento.web;

import com.estacionamento.application.ParkingService;
import com.estacionamento.domain.model.SpotType;
import com.estacionamento.web.dto.CreateSpotRequest;
import com.estacionamento.web.dto.ParkingSpotResponse;
import com.estacionamento.web.dto.ParkingStatsResponse;
import com.estacionamento.web.dto.ReserveSpotRequest;
import com.estacionamento.web.dto.UpdateSpotRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoint REST de vagas de estacionamento.
 *
 * <p>Converte DTOs de entrada/saída para o domínio; nenhuma regra de negócio aqui.</p>
 */
@RestController
@RequestMapping("/api/parking")
@RequiredArgsConstructor
public class ParkingController {

    private final ParkingService parkingService;

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    @GetMapping
    public ResponseEntity<List<ParkingSpotResponse>> getSpots(
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) SpotType type) {
        List<ParkingSpotResponse> spots = parkingService.getSpots(available, type).stream()
                .map(ParkingSpotResponse::from)
                .toList();
        return ResponseEntity.ok(spots);
    }

    @GetMapping("/stats")
    public ResponseEntity<ParkingStatsResponse> getStats() {
        return ResponseEntity.ok(ParkingStatsResponse.from(parkingService.getStats()));
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------

    @PostMapping
    public ResponseEntity<ParkingSpotResponse> createSpot(
            @Valid @RequestBody CreateSpotRequest request) {
        ParkingSpotResponse created = ParkingSpotResponse.from(
                parkingService.createSpot(request.spotNumber(), request.type()));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{spotNumber}")
    public ResponseEntity<ParkingSpotResponse> updateSpot(
            @PathVariable String spotNumber,
            @Valid @RequestBody UpdateSpotRequest request) {
        return ResponseEntity.ok(ParkingSpotResponse.from(
                parkingService.updateSpot(spotNumber, request.spotNumber(), request.type())));
    }

    @DeleteMapping("/{spotNumber}")
    public ResponseEntity<Void> deleteSpot(@PathVariable String spotNumber) {
        parkingService.deleteSpot(spotNumber);
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------------
    // Reserva / liberação
    // ------------------------------------------------------------------

    @PostMapping("/reserve")
    public ResponseEntity<ParkingSpotResponse> reserveSpot(
            @Valid @RequestBody ReserveSpotRequest request) {
        return ResponseEntity.ok(ParkingSpotResponse.from(
                parkingService.reserveSpot(request.spotNumber(), request.plate())));
    }

    @PostMapping("/{spotNumber}/release")
    public ResponseEntity<ParkingSpotResponse> releaseSpot(@PathVariable String spotNumber) {
        return ResponseEntity.ok(ParkingSpotResponse.from(parkingService.releaseSpot(spotNumber)));
    }
}
