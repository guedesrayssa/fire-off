package com.suzano.backend.base.controller;

import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.service.BaseStationService;
import com.suzano.backend.shared.exception.GlobalExceptionHandler;
import com.suzano.backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.allocation.repository.AllocationDecisionRepository;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.test.util.AuthTestUtil;
import com.suzano.backend.auth.repository.UserRepository;
import com.suzano.backend.auth.dto.RegisterRequestDTO;
import com.suzano.core.enums.UserRole;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes unitarios para BaseStationController.
 * <p>
 * Utiliza @WebMvcTest para testar a camada de controller isoladamente,
 * mockando o service. Valida o comportamento dos endpoints REST.
 */
@WebMvcTest(
        controllers = BaseStationController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        },
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "com\\.suzano\\.backend\\.auth\\..*"
        )
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
@DisplayName("BaseStationController Tests")
class BaseStationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BaseStationService baseStationService;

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
                -23.5505,
                -46.6333,
                TEST_TIME
        );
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

    @Nested
    @DisplayName("POST /api/bases")
    class CreateTests {

        mockMvc.perform(get("/api/bases/{id}", nonExistentId).header("Authorization", "Bearer " + jwt))
                .andExpect(status().isNotFound());
    }

            String requestBody = """
                    {
                        "name": "Base Centro - Brasília",
                        "latitude": -15.7801,
                        "longitude": -47.9292
                    }
                    """;

        mockMvc.perform(get("/api/bases").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

        @Test
        @DisplayName("should reject invalid latitude (> 90)")
        void shouldRejectInvalidLatitude() throws Exception {
            String requestBody = """
                    {
                        "name": "Base Invalida",
                        "latitude": 91.0,
                        "longitude": -47.9292
                    }
                    """;

        mockMvc.perform(get("/api/bases").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Base Norte - São Paulo"))
                .andExpect(jsonPath("$[1].name").value("Base Sul - Rio de Janeiro"));
    }
}
