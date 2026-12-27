package com.estacionamento.web;

import com.estacionamento.application.ParkingService;
import com.estacionamento.domain.exception.InvalidVehiclePlateException;
import com.estacionamento.domain.exception.ParkingSpotAlreadyExistsException;
import com.estacionamento.domain.exception.ParkingSpotAlreadyReservedException;
import com.estacionamento.domain.exception.ParkingSpotNotFoundException;
import com.estacionamento.domain.exception.ParkingSpotNotReservedException;
import com.estacionamento.domain.model.ParkingSpot;
import com.estacionamento.domain.model.SpotType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ParkingController.class)
class ParkingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParkingService parkingService;

    // ------------------------------------------------------------------
    // Reserva / liberação
    // ------------------------------------------------------------------

    @Test
    void deveReservarVagaComSucesso() throws Exception {
        ParkingSpot reserved = ParkingSpot.create("A1", SpotType.CARRO);
        reserved.reserve("ABC1D23");
        when(parkingService.reserveSpot("A1", "ABC1D23")).thenReturn(reserved);

        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A1\",\"plate\":\"ABC1D23\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spotNumber").value("A1"))
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.plate").value("ABC1D23"));
    }

    @Test
    void deveRetornar404QuandoVagaNaoEncontrada() throws Exception {
        doThrow(new ParkingSpotNotFoundException("B2"))
                .when(parkingService).reserveSpot("B2", null);

        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"B2\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Vaga não encontrada: B2"));
    }

    @Test
    void deveRetornar409QuandoVagaJaReservada() throws Exception {
        doThrow(new ParkingSpotAlreadyReservedException())
                .when(parkingService).reserveSpot("A1", null);

        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deveRetornar400QuandoPlacaInvalida() throws Exception {
        doThrow(new InvalidVehiclePlateException("XYZ1"))
                .when(parkingService).reserveSpot("A1", "XYZ1");

        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A1\",\"plate\":\"XYZ1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void deveLiberarVagaComSucesso() throws Exception {
        ParkingSpot released = ParkingSpot.create("A1", SpotType.CARRO);
        when(parkingService.releaseSpot("A1")).thenReturn(released);

        mockMvc.perform(post("/api/parking/A1/release"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spotNumber").value("A1"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void deveRetornar409AoLiberarVagaNaoReservada() throws Exception {
        doThrow(new ParkingSpotNotReservedException())
                .when(parkingService).releaseSpot("A2");

        mockMvc.perform(post("/api/parking/A2/release"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    @Test
    void deveListarVagasComFiltros() throws Exception {
        when(parkingService.getSpots(true, SpotType.MOTO))
                .thenReturn(List.of(ParkingSpot.create("B4", SpotType.MOTO)));

        mockMvc.perform(get("/api/parking").param("available", "true").param("type", "MOTO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].spotNumber").value("B4"))
                .andExpect(jsonPath("$[0].type").value("MOTO"));
    }

    @Test
    void deveRetornarEstatisticas() throws Exception {
        var stats = new com.estacionamento.application.ParkingStats(
                20, 15, 5, 25.0, java.util.Map.of(
                        SpotType.CARRO, new com.estacionamento.application.ParkingStats.TypeStats(13, 8)));
        when(parkingService.getStats()).thenReturn(stats);

        mockMvc.perform(get("/api/parking/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(20))
                .andExpect(jsonPath("$.available").value(15))
                .andExpect(jsonPath("$.reserved").value(5))
                .andExpect(jsonPath("$.occupancyRate").value(25.0))
                .andExpect(jsonPath("$.byType.CARRO.total").value(13));
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------

    @Test
    void deveCriarVagaCom201() throws Exception {
        when(parkingService.createSpot("E1", SpotType.MOTO))
                .thenReturn(ParkingSpot.create("E1", SpotType.MOTO));

        mockMvc.perform(post("/api/parking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"E1\",\"type\":\"MOTO\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.spotNumber").value("E1"))
                .andExpect(jsonPath("$.type").value("MOTO"));
    }

    @Test
    void deveRetornar409AoCriarVagaDuplicada() throws Exception {
        doThrow(new ParkingSpotAlreadyExistsException("A1"))
                .when(parkingService).createSpot("A1", null);

        mockMvc.perform(post("/api/parking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deveRetornar400QuandoSpotNumberEmBranco() throws Exception {
        mockMvc.perform(post("/api/parking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.spotNumber").exists());
    }

    @Test
    void deveAtualizarVaga() throws Exception {
        when(parkingService.updateSpot("A1", "A10", SpotType.ACESSIVEL))
                .thenReturn(ParkingSpot.create("A10", SpotType.ACESSIVEL));

        mockMvc.perform(put("/api/parking/A1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A10\",\"type\":\"ACESSIVEL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spotNumber").value("A10"))
                .andExpect(jsonPath("$.type").value("ACESSIVEL"));
    }

    @Test
    void deveExcluirVagaCom204() throws Exception {
        doNothing().when(parkingService).deleteSpot("A1");

        mockMvc.perform(delete("/api/parking/A1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar409AoExcluirVagaReservada() throws Exception {
        doThrow(new ParkingSpotAlreadyReservedException("Não é possível excluir a vaga: ela está reservada."))
                .when(parkingService).deleteSpot("A2");

        mockMvc.perform(delete("/api/parking/A2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deveRetornar400QuandoCorpoInvalido() throws Exception {
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
