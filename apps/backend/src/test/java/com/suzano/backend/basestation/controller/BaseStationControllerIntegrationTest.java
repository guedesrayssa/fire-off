package com.suzano.backend.baseStation.controller;

import com.suzano.backend.baseStation.entity.BaseStationEntity;
import com.suzano.backend.baseStation.repository.BaseStationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para BaseStationController.
 * <p>
 * Testa os endpoints REST contra um banco de dados real (H2 em testes).
 * Valida o fluxo completo: EntidadeEntity → Service → Controller → JSON.
 *
 * @author Grupo 04
 * @version 1.0
 * @since Sprint 2
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("BaseStationController Integration Tests")
class BaseStationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BaseStationRepository baseStationRepository;

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();
    private BaseStationEntity testStation;

    @BeforeEach
    void setUp() {
        // Limpar dados anteriores
        baseStationRepository.deleteAll();

        // Criar estação base de teste com coordenadas São Paulo
        Point location = GEOMETRY_FACTORY.createPoint(new Coordinate(-46.6333, -23.5505));
        testStation = new BaseStationEntity(
                UUID.randomUUID(),
                "Base Norte - São Paulo",
                location,
                Instant.now()
        );
        baseStationRepository.save(testStation);
    }

    @Test
    @DisplayName("GET /api/bases - should return all base stations")
    void shouldReturnAllBaseStations() throws Exception {
        mockMvc.perform(get("/api/bases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].name").value("Base Norte - São Paulo"))
                .andExpect(jsonPath("$[0].latitude").value(-23.5505))
                .andExpect(jsonPath("$[0].longitude").value(-46.6333))
                .andExpect(jsonPath("$[0].createdAt", notNullValue()));
    }

    @Test
    @DisplayName("GET /api/bases/{id} - should return base station by id")
    void shouldReturnBaseStationById() throws Exception {
        mockMvc.perform(get("/api/bases/{id}", testStation.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testStation.getId().toString()))
                .andExpect(jsonPath("$.name").value("Base Norte - São Paulo"))
                .andExpect(jsonPath("$.latitude").value(-23.5505))
                .andExpect(jsonPath("$.longitude").value(-46.6333))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    @DisplayName("GET /api/bases/{id} - should return 404 when base station not found")
    void shouldReturnNotFoundWhenBaseStationNotExists() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get("/api/bases/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/bases - should return empty list when no bases exist")
    void shouldReturnEmptyListWhenNoBaseStationsExist() throws Exception {
        // Limpar banco de dados
        baseStationRepository.deleteAll();

        mockMvc.perform(get("/api/bases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/bases - should handle multiple base stations")
    void shouldHandleMultipleBaseStations() throws Exception {
        // Adicionar segunda estação (Rio de Janeiro)
        Point rjLocation = GEOMETRY_FACTORY.createPoint(new Coordinate(-43.1729, -22.9068));
        BaseStationEntity rjStation = new BaseStationEntity(
                UUID.randomUUID(),
                "Base Sul - Rio de Janeiro",
                rjLocation,
                Instant.now()
        );
        baseStationRepository.save(rjStation);

        mockMvc.perform(get("/api/bases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Base Norte - São Paulo"))
                .andExpect(jsonPath("$[1].name").value("Base Sul - Rio de Janeiro"));
    }
}
