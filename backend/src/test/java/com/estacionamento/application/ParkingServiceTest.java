package com.estacionamento.application;

import com.estacionamento.domain.exception.ParkingSpotAlreadyReservedException;
import com.estacionamento.domain.exception.ParkingSpotNotFoundException;
import com.estacionamento.domain.model.ParkingSpot;
import com.estacionamento.domain.repository.ParkingSpotRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {

    @Mock
    private ParkingSpotRepository repository;

    @InjectMocks
    private ParkingService service;

    private ParkingSpot spot;

    @BeforeEach
    void setUp() {
        spot = ParkingSpot.create("A1");
    }

    @Test
    void deveReservarVagaDisponivel() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        service.reserveSpot("A1");

        assertThat(spot.isAvailable()).isFalse();
        assertThat(spot.getReservedAt()).isNotNull();
        verify(repository).save(spot);
    }

    @Test
    void deveLancarExcecaoQuandoVagaNaoEncontrada() {
        when(repository.findBySpotNumber("B2")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reserveSpot("B2"))
                .isInstanceOf(ParkingSpotNotFoundException.class)
                .hasMessageContaining("não encontrada");
    }

    @Test
    void deveLancarExcecaoQuandoVagaJaReservada() {
        spot.reserve();
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        assertThatThrownBy(() -> service.reserveSpot("A1"))
                .isInstanceOf(ParkingSpotAlreadyReservedException.class)
                .hasMessageContaining("já está reservada");
    }

    @Test
    void deveRetornarApenasVagasDisponiveis() {
        when(repository.findAllAvailable()).thenReturn(List.of(spot));

        List<ParkingSpot> available = service.getAvailableSpots();

        assertThat(available).hasSize(1);
        assertThat(available.get(0).getSpotNumber()).isEqualTo("A1");
        assertThat(available.get(0).isAvailable()).isTrue();
    }
}
