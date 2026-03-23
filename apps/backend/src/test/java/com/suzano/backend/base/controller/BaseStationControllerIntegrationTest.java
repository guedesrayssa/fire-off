package com.suzano.backend.base.controller;

import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.service.BaseStationService;
import com.suzano.backend.shared.exception.GlobalExceptionHandler;
import com.suzano.backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    private static final UUID TEST_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final Instant TEST_TIME = Instant.parse("2026-03-23T10:00:00Z");

    private BaseStationResponseDTO createTestStation() {
        return new BaseStationResponseDTO(
                TEST_ID,
                "Base Norte - São Paulo",
                -23.5505,
                -46.6333,
                TEST_TIME
        );
    }

    @Nested
    @DisplayName("GET /api/bases")
    class FindAllTests {

        @Test
        @DisplayName("should return all base stations")
        void shouldReturnAllBaseStations() throws Exception {
            when(baseStationService.findAll()).thenReturn(List.of(createTestStation()));

            mockMvc.perform(get("/api/bases"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(TEST_ID.toString()))
                    .andExpect(jsonPath("$[0].name").value("Base Norte - São Paulo"))
                    .andExpect(jsonPath("$[0].latitude").value(-23.5505))
                    .andExpect(jsonPath("$[0].longitude").value(-46.6333))
                    .andExpect(jsonPath("$[0].createdAt", notNullValue()));
        }

        @Test
        @DisplayName("should return empty list when no bases exist")
        void shouldReturnEmptyListWhenNoBaseStationsExist() throws Exception {
            when(baseStationService.findAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/bases"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("should handle multiple base stations")
        void shouldHandleMultipleBaseStations() throws Exception {
            BaseStationResponseDTO station1 = new BaseStationResponseDTO(
                    TEST_ID,
                    "Base Norte - São Paulo",
                    -23.5505,
                    -46.6333,
                    TEST_TIME
            );
            BaseStationResponseDTO station2 = new BaseStationResponseDTO(
                    UUID.randomUUID(),
                    "Base Sul - Rio de Janeiro",
                    -22.9068,
                    -43.1729,
                    TEST_TIME
            );

            when(baseStationService.findAll()).thenReturn(List.of(station1, station2));

            mockMvc.perform(get("/api/bases"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].name").value("Base Norte - São Paulo"))
                    .andExpect(jsonPath("$[1].name").value("Base Sul - Rio de Janeiro"));
        }
    }

    @Nested
    @DisplayName("GET /api/bases/{id}")
    class FindByIdTests {

        @Test
        @DisplayName("should return base station by id")
        void shouldReturnBaseStationById() throws Exception {
            when(baseStationService.findById(TEST_ID)).thenReturn(createTestStation());

            mockMvc.perform(get("/api/bases/{id}", TEST_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(TEST_ID.toString()))
                    .andExpect(jsonPath("$.name").value("Base Norte - São Paulo"))
                    .andExpect(jsonPath("$.latitude").value(-23.5505))
                    .andExpect(jsonPath("$.longitude").value(-46.6333))
                    .andExpect(jsonPath("$.createdAt", notNullValue()));
        }

        @Test
        @DisplayName("should return 404 when base station not found")
        void shouldReturnNotFoundWhenBaseStationNotExists() throws Exception {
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
        @DisplayName("should create base station with valid data")
        void shouldCreateBaseStationWithValidData() throws Exception {
            BaseStationResponseDTO created = new BaseStationResponseDTO(
                    UUID.randomUUID(),
                    "Base Centro - Brasília",
                    -15.7801,
                    -47.9292,
                    Instant.now()
            );
            when(baseStationService.create(any())).thenReturn(created);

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
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", notNullValue()))
                    .andExpect(jsonPath("$.name").value("Base Centro - Brasília"))
                    .andExpect(jsonPath("$.latitude").value(-15.7801))
                    .andExpect(jsonPath("$.longitude").value(-47.9292))
                    .andExpect(jsonPath("$.createdAt", notNullValue()));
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

        @Test
        @DisplayName("should reject missing name")
        void shouldRejectMissingName() throws Exception {
            String requestBody = """
                    {
                        "name": "",
                        "latitude": -15.7801,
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
