package com.suzano.backend.base.controller;

import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.service.BaseStationService;
import com.suzano.backend.shared.exception.GlobalExceptionHandler;
import com.suzano.backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.allocation.repository.AllocationDecisionRepository;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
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
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
    private ObjectMapper objectMapper;

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();
    private static final Instant TEST_TIME = Instant.parse("2024-01-01T00:00:00Z");

    private BaseStationResponseDTO testStationDTO;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testStationDTO = new BaseStationResponseDTO(
                testId,
                "Base Norte - São Paulo",
                -23.5505,
                -46.6333,
                TEST_TIME
        );
    }

    @Test
    @DisplayName("GET /api/bases - should return all base stations")
    void shouldReturnAllBaseStations() throws Exception {
        when(baseStationService.findAll()).thenReturn(List.of(testStationDTO));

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
    @DisplayName("GET /api/bases - should return empty list when no stations")
    void shouldReturnEmptyList() throws Exception {
        when(baseStationService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/bases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/bases/{id} - should return base station by id")
    void shouldReturnBaseStationById() throws Exception {
        when(baseStationService.findById(testId)).thenReturn(testStationDTO);

        mockMvc.perform(get("/api/bases/{id}", testId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testId.toString()))
                .andExpect(jsonPath("$.name").value("Base Norte - São Paulo"))
                .andExpect(jsonPath("$.latitude").value(-23.5505))
                .andExpect(jsonPath("$.longitude").value(-46.6333))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Nested
    @DisplayName("GET /api/bases/{id} - error cases")
    class GetByIdErrorTests {

        @Test
        @DisplayName("should return 404 when base station not found")
        void shouldReturn404WhenNotFound() throws Exception {
            UUID nonExistentId = UUID.randomUUID();
            when(baseStationService.findById(nonExistentId))
                    .thenThrow(new NotFoundException("Base station not found"));

            mockMvc.perform(get("/api/bases/{id}", nonExistentId))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("POST /api/bases")
    class CreateTests {

        @Test
        @DisplayName("should create a new base station")
        void shouldCreateBaseStation() throws Exception {
            String requestBody = """
                    {
                        "name": "Base Centro - Brasília",
                        "latitude": -15.7801,
                        "longitude": -47.9292
                    }
                    """;

            mockMvc.perform(post("/api/bases")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated());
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

            mockMvc.perform(post("/api/bases")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());
        }
    }
}