package com.suzano.backend.base.controller;

import com.suzano.backend.base.entity.BaseStationEntity;
import com.suzano.backend.base.repository.BaseStationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.allocation.repository.AllocationDecisionRepository;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.test.util.AuthTestUtil;
import com.suzano.backend.auth.repository.UserRepository;
import com.suzano.backend.auth.dto.RegisterRequestDTO;
import com.suzano.core.enums.UserRole;

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private AllocationDecisionRepository decisionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private String jwt;
    private String userId;

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();
    private BaseStationEntity testStation;

    @BeforeEach
    void setUp() throws Exception {
        // Limpar dados anteriores (decisoes -> recursos -> bases para evitar violacoes de FK)
        decisionRepository.deleteAll();
        resourceRepository.deleteAll();
        baseStationRepository.deleteAll();

        // Registrar usuario de teste e obter JWT
        String email = "basetest@integration.com";
        String password = "testpass123";
        userRepository.findByEmail(email).ifPresent(userRepository::delete);
        RegisterRequestDTO registerRequest = new RegisterRequestDTO("Base Test", email, password, UserRole.OPERADOR);
        String registerResponse = mockMvc.perform(post("/api/auth/register")
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registerRequest)))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isCreated())
            .andReturn().getResponse().getContentAsString();
        userId = objectMapper.readTree(registerResponse).get("user").get("id").asText();
        jwt = AuthTestUtil.obtainAccessToken(mockMvc, objectMapper, email, password);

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
        mockMvc.perform(get("/api/bases").header("Authorization", "Bearer " + jwt))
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
        mockMvc.perform(get("/api/bases/{id}", testStation.getId()).header("Authorization", "Bearer " + jwt))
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

        mockMvc.perform(get("/api/bases/{id}", nonExistentId).header("Authorization", "Bearer " + jwt))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/bases - should return empty list when no bases exist")
    void shouldReturnEmptyListWhenNoBaseStationsExist() throws Exception {
        // Limpar banco de dados
        baseStationRepository.deleteAll();

        mockMvc.perform(get("/api/bases").header("Authorization", "Bearer " + jwt))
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

        mockMvc.perform(get("/api/bases").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Base Norte - São Paulo"))
                .andExpect(jsonPath("$[1].name").value("Base Sul - Rio de Janeiro"));
    }
}
