package com.estacionamento;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração ponta a ponta: Flyway (schema + seed fake), JPA, serviço e API REST.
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
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(10)))
                .andExpect(jsonPath("$[?(@.available == true)]").exists());
    }

    @Test
    void deveRetornarEstatisticasDoSeed() throws Exception {
        mockMvc.perform(get("/api/parking/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(20))
                .andExpect(jsonPath("$.available").value(15))
                .andExpect(jsonPath("$.reserved").value(5))
                .andExpect(jsonPath("$.occupancyRate").value(25.0))
                .andExpect(jsonPath("$.byType.ACESSIVEL.total").value(3));
    }

    @Test
    void deveExecutarCicloCompletoDaVaga() throws Exception {
        // 1. Criar
        mockMvc.perform(post("/api/parking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"E1\",\"type\":\"MOTO\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.spotNumber").value("E1"))
                .andExpect(jsonPath("$.available").value(true));

        // 2. Reservar com placa Mercosul
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"E1\",\"plate\":\"XYZ9W87\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.plate").value("XYZ9W87"))
                .andExpect(jsonPath("$.reservedAt").isNotEmpty());

        // 3. Não aparece como disponível
        mockMvc.perform(get("/api/parking").param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.spotNumber == 'E1')]").doesNotExist());

        // 4. Estatísticas mudam
        mockMvc.perform(get("/api/parking/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(21))
                .andExpect(jsonPath("$.available").value(15))
                .andExpect(jsonPath("$.reserved").value(6));

        // 5. Editar (renomear e trocar tipo)
        mockMvc.perform(put("/api/parking/E1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"E9\",\"type\":\"CARRO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spotNumber").value("E9"))
                .andExpect(jsonPath("$.type").value("CARRO"));

        // 6. Liberar
        mockMvc.perform(post("/api/parking/E9/release"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.plate").doesNotExist())
                .andExpect(jsonPath("$.reservedAt").doesNotExist());

        // 7. Excluir
        mockMvc.perform(delete("/api/parking/E9"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/parking/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(20));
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
    void deveRetornar409AoReservarVagaOcupadaDoSeed() throws Exception {
        // A2 vem ocupada no seed fake (V4)
        mockMvc.perform(post("/api/parking/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"A2\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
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
