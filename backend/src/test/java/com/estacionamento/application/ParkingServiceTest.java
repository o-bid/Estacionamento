package com.estacionamento.application;

import com.estacionamento.domain.exception.InvalidVehiclePlateException;
import com.estacionamento.domain.exception.ParkingSpotAlreadyExistsException;
import com.estacionamento.domain.exception.ParkingSpotAlreadyReservedException;
import com.estacionamento.domain.exception.ParkingSpotNotFoundException;
import com.estacionamento.domain.exception.ParkingSpotNotReservedException;
import com.estacionamento.domain.model.ParkingSpot;
import com.estacionamento.domain.model.SpotType;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
        spot = ParkingSpot.create("A1", SpotType.CARRO);
    }

    // ------------------------------------------------------------------
    // Reserva / liberação
    // ------------------------------------------------------------------

    @Test
    void deveReservarVagaDisponivelComPlaca() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));
        when(repository.save(any(ParkingSpot.class))).thenAnswer(inv -> inv.getArgument(0));

        ParkingSpot result = service.reserveSpot("a1", "abc-1234");

        assertThat(result.isAvailable()).isFalse();
        assertThat(result.getPlate()).isEqualTo("ABC1234");
        assertThat(result.getReservedAt()).isNotNull();
        verify(repository).save(spot);
    }

    @Test
    void deveReservarVagaSemPlaca() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));
        when(repository.save(any(ParkingSpot.class))).thenAnswer(inv -> inv.getArgument(0));

        ParkingSpot result = service.reserveSpot("A1", null);

        assertThat(result.isAvailable()).isFalse();
        assertThat(result.getPlate()).isNull();
    }

    @Test
    void deveLancarExcecaoQuandoVagaNaoEncontrada() {
        when(repository.findBySpotNumber("B2")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reserveSpot("B2", null))
                .isInstanceOf(ParkingSpotNotFoundException.class)
                .hasMessageContaining("não encontrada");
    }

    @Test
    void deveLancarExcecaoQuandoVagaJaReservada() {
        spot.reserve(null);
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        assertThatThrownBy(() -> service.reserveSpot("A1", null))
                .isInstanceOf(ParkingSpotAlreadyReservedException.class)
                .hasMessageContaining("já está reservada");
    }

    @Test
    void deveLancarExcecaoQuandoPlacaInvalida() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        assertThatThrownBy(() -> service.reserveSpot("A1", "XYZ999"))
                .isInstanceOf(InvalidVehiclePlateException.class)
                .hasMessageContaining("Placa inválida");
        verify(repository, never()).save(any());
    }

    @Test
    void deveLiberarVagaReservada() {
        spot.reserve("ABC1D23");
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));
        when(repository.save(any(ParkingSpot.class))).thenAnswer(inv -> inv.getArgument(0));

        ParkingSpot result = service.releaseSpot("A1");

        assertThat(result.isAvailable()).isTrue();
        assertThat(result.getPlate()).isNull();
        assertThat(result.getReservedAt()).isNull();
        verify(repository).save(spot);
    }

    @Test
    void deveLancarExcecaoAoLiberarVagaNaoReservada() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        assertThatThrownBy(() -> service.releaseSpot("A1"))
                .isInstanceOf(ParkingSpotNotReservedException.class)
                .hasMessageContaining("não está reservada");
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------

    @Test
    void deveCriarVaga() {
        when(repository.existsBySpotNumber("E1")).thenReturn(false);
        when(repository.save(any(ParkingSpot.class))).thenAnswer(inv -> inv.getArgument(0));

        ParkingSpot created = service.createSpot("e1", SpotType.MOTO);

        assertThat(created.getSpotNumber()).isEqualTo("E1");
        assertThat(created.getType()).isEqualTo(SpotType.MOTO);
        assertThat(created.isAvailable()).isTrue();
    }

    @Test
    void deveLancarExcecaoAoCriarVagaDuplicada() {
        when(repository.existsBySpotNumber("A1")).thenReturn(true);

        assertThatThrownBy(() -> service.createSpot("A1", null))
                .isInstanceOf(ParkingSpotAlreadyExistsException.class)
                .hasMessageContaining("Já existe");
        verify(repository, never()).save(any());
    }

    @Test
    void deveAtualizarNumeroETipoDaVaga() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));
        when(repository.existsBySpotNumber("Z9")).thenReturn(false);
        when(repository.save(any(ParkingSpot.class))).thenAnswer(inv -> inv.getArgument(0));

        ParkingSpot updated = service.updateSpot("A1", "Z9", SpotType.ACESSIVEL);

        assertThat(updated.getSpotNumber()).isEqualTo("Z9");
        assertThat(updated.getType()).isEqualTo(SpotType.ACESSIVEL);
    }

    @Test
    void deveLancarExcecaoAoRenomearParaNumeroDeOutraVaga() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));
        when(repository.existsBySpotNumber("B1")).thenReturn(true);

        assertThatThrownBy(() -> service.updateSpot("A1", "B1", SpotType.CARRO))
                .isInstanceOf(ParkingSpotAlreadyExistsException.class);
    }

    @Test
    void deveExcluirVagaDisponivel() {
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        service.deleteSpot("A1");

        verify(repository).delete(spot);
    }

    @Test
    void deveLancarExcecaoAoExcluirVagaReservada() {
        spot.reserve(null);
        when(repository.findBySpotNumber("A1")).thenReturn(Optional.of(spot));

        assertThatThrownBy(() -> service.deleteSpot("A1"))
                .isInstanceOf(ParkingSpotAlreadyReservedException.class)
                .hasMessageContaining("Não é possível excluir");
        verify(repository, never()).delete(any());
    }

    // ------------------------------------------------------------------
    // Consultas / estatísticas
    // ------------------------------------------------------------------

    @Test
    void deveFiltrarVagasPorDisponibilidadeETipo() {
        ParkingSpot moto = ParkingSpot.create("B4", SpotType.MOTO);
        moto.reserve("ABC1234");
        when(repository.findAll()).thenReturn(List.of(spot, moto));

        List<ParkingSpot> available = service.getSpots(true, null);
        assertThat(available).containsExactly(spot);

        List<ParkingSpot> reserved = service.getSpots(false, null);
        assertThat(reserved).containsExactly(moto);

        List<ParkingSpot> motorcycles = service.getSpots(null, SpotType.MOTO);
        assertThat(motorcycles).containsExactly(moto);

        List<ParkingSpot> all = service.getSpots(null, null);
        assertThat(all).hasSize(2);
    }

    @Test
    void deveCalcularEstatisticas() {
        ParkingSpot moto = ParkingSpot.create("B4", SpotType.MOTO);
        moto.reserve("ABC1234");
        ParkingSpot acessivel = ParkingSpot.create("A5", SpotType.ACESSIVEL);
        when(repository.findAll()).thenReturn(List.of(spot, moto, acessivel));

        ParkingStats stats = service.getStats();

        assertThat(stats.total()).isEqualTo(3);
        assertThat(stats.available()).isEqualTo(2);
        assertThat(stats.reserved()).isEqualTo(1);
        assertThat(stats.occupancyRate()).isEqualTo(33.3);
        assertThat(stats.byType()).hasSize(3);
        assertThat(stats.byType().get(SpotType.MOTO).total()).isEqualTo(1);
        assertThat(stats.byType().get(SpotType.MOTO).available()).isEqualTo(0);
        assertThat(stats.byType().get(SpotType.CARRO).available()).isEqualTo(1);
    }
}
