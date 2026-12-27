package com.estacionamento;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração ponta a ponta: Flyway (schema + seed), JPA, serviço e API REST.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ParkingReservationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveListarVagasSemeadasDisponiveis() throws Exception {
        mockMvc.perform(get("/api/parking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(9)))
                .andExpect(jsonPath("$[?(@.available == true)]").exists());
    }

    @Test
    void deveReservarVagaEBloquearNovaReserva() throws Exception {
        // Reserva com sucesso
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Vaga A1 reservada com sucesso!"));

        // Vaga não aparece mais como disponível
        mockMvc.perform(get("/api/parking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.spotNumber == 'A1')]").doesNotExist());

        // Segunda reserva da mesma vaga conflita
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deveRetornar404ParaVagaInexistente() throws Exception {
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"Z99\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Vaga não encontrada: Z99"));
    }

    @Test
    void deveRetornar400ParaCorpoInvalido() throws Exception {
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.spotNumber").exists());
    }
}
