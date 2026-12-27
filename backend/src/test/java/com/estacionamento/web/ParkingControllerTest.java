package com.estacionamento.web;

import com.estacionamento.application.ParkingService;
import com.estacionamento.domain.exception.ParkingSpotNotFoundException;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ParkingController.class)
class ParkingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParkingService parkingService;

    @Test
    void deveReservarVagaComSucesso() throws Exception {
        doNothing().when(parkingService).reserveSpot("A1");

        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Vaga A1 reservada com sucesso!"));
    }

    @Test
    void deveRetornar404QuandoVagaNaoEncontrada() throws Exception {
        doThrow(new ParkingSpotNotFoundException("B2"))
                .when(parkingService).reserveSpot("B2");

        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"B2\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Vaga não encontrada: B2"));
    }

    @Test
    void deveRetornar400QuandoSpotNumberEmBranco() throws Exception {
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.spotNumber").exists());
    }

    @Test
    void deveRetornar400QuandoCorpoInvalido() throws Exception {
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void deveListarVagasDisponiveis() throws Exception {
        when(parkingService.getAvailableSpots()).thenReturn(List.of());

        mockMvc.perform(get("/api/parking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
