package com.estacionamento.estacionamento;

import com.estacionamento.estacionamento.controller.ParkingController;
import com.estacionamento.estacionamento.model.ParkingRequest;
import com.estacionamento.estacionamento.service.ParkingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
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
        ParkingRequest request = new ParkingRequest();
        request.setSpotNumber("A1");

        doNothing().when(parkingService).reserveSpot("A1");

        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A1\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornar404QuandoVagaNãoEncontrada() throws Exception {
        doThrow(new com.estacionamento.estacionamento.exception.ParkingSpotNotFoundException("não encontrada"))
                .when(parkingService).reserveSpot("B2");

        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"B2\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar400QuandoSpotNumberEmBranco() throws Exception {
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveListarVagasDisponíveis() throws Exception {
        mockMvc.perform(get("/api/parking"))
                .andExpect(status().isOk());
    }
}