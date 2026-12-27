package com.estacionamento.web;

import com.estacionamento.application.ParkingService;
import com.estacionamento.web.dto.ParkingSpotResponse;
import com.estacionamento.web.dto.ReserveSpotRequest;
import com.estacionamento.web.dto.ReserveSpotResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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

    @PostMapping("/reserve")
    public ResponseEntity<ReserveSpotResponse> reserveSpot(
            @Valid @RequestBody ReserveSpotRequest request) {
        parkingService.reserveSpot(request.spotNumber());
        return ResponseEntity.ok(
                new ReserveSpotResponse("Vaga " + request.spotNumber() + " reservada com sucesso!"));
    }

    @GetMapping
    public ResponseEntity<List<ParkingSpotResponse>> getAvailableSpots() {
        List<ParkingSpotResponse> spots = parkingService.getAvailableSpots().stream()
                .map(ParkingSpotResponse::from)
                .toList();
        return ResponseEntity.ok(spots);
    }
}
