package com.estacionamento.estacionamento;

import com.estacionamento.estacionamento.exception.ParkingSpotAlreadyReservedException;
import com.estacionamento.estacionamento.exception.ParkingSpotNotFoundException;
import com.estacionamento.estacionamento.model.ParkingSpot;
import com.estacionamento.estacionamento.repository.ParkingSpotRepository;
import com.estacionamento.estacionamento.service.ParkingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {

    @Mock
    private ParkingSpotRepository repository;

    @InjectMocks
    private ParkingService service;

    private ParkingSpot spot;

    @BeforeEach
    void setUp() {
        spot = new ParkingSpot();
        spot.setId(1L);
        spot.setSpotNumber("A1");
        spot.setAvailable(true);
    }

    @Test
    void deveReservarVagaDisponível() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        service.reserveSpot("A1");

        assertThat(spot.isAvailable()).isFalse();
        verify(repository).save(spot);
    }

    @Test
    void deveLançarExceçãoQuandoVagaNãoEncontrada() {
        when(repository.findBySpotNumber("B2")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reserveSpot("B2"))
                .isInstanceOf(ParkingSpotNotFoundException.class)
                .hasMessageContaining("não encontrada");
    }

    @Test
    void deveLançarExceçãoQuandoVagaJáReservada() {
        spot.setAvailable(false);
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        assertThatThrownBy(() -> service.reserveSpot("A1"))
                .isInstanceOf(ParkingSpotAlreadyReservedException.class)
                .hasMessageContaining("já está reservada");
    }

    @Test
    void deveRetornarApenasVagasDisponíveis() {
        ParkingSpot unavailable = new ParkingSpot();
        unavailable.setId(2L);
        unavailable.setSpotNumber("A2");
        unavailable.setAvailable(false);

        when(repository.findByIsAvailableTrue()).thenReturn(List.of(spot));

        List<ParkingSpot> available = service.getAvailableSpots();

        assertThat(available).hasSize(1);
        assertThat(available.get(0).getSpotNumber()).isEqualTo("A1");
    }
}