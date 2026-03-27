package com.suzano.backend.resource.controller;

import com.suzano.backend.resource.dto.ResourceResponseDTO;
import com.suzano.backend.resource.dto.UpdateResourceStatusDTO;
import com.suzano.backend.resource.service.ResourceService;
import com.suzano.backend.shared.exception.GlobalExceptionHandler;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ResourceController.class,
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
@DisplayName("ResourceController Tests")
class ResourceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ResourceService resourceService;

    private static final UUID RESOURCE_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID BASE_ID = UUID.fromString("660e8400-e29b-41d4-a716-446655440000");
    private static final UUID MISSING_ID = UUID.fromString("770e8400-e29b-41d4-a716-446655440000");
    private static final Instant TEST_TIME = Instant.parse("2026-03-23T10:00:00Z");

    private ResourceResponseDTO sampleResource(OperationalStatus status) {
        return new ResourceResponseDTO(
                RESOURCE_ID,
                "Recurso Teste",
                ResourceType.UTILITY_VEHICLE,
                ResourceType.UTILITY_VEHICLE.getDisplayName(),
                status,
                status.getDisplayName(),
                -23.5505,
                -46.6333,
                BASE_ID,
                null,
                TEST_TIME,
                TEST_TIME
        );
    }

    @Nested
    @DisplayName("GET /api/resources")
    class FindAllTests {

        @Test
        @DisplayName("should return all resources")
        void shouldReturnAllResources() throws Exception {
            when(resourceService.findAll()).thenReturn(List.of(sampleResource(OperationalStatus.AVAILABLE)));

            mockMvc.perform(get("/api/resources"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(RESOURCE_ID.toString()))
                    .andExpect(jsonPath("$[0].name").value("Recurso Teste"))
                    .andExpect(jsonPath("$[0].type").value("UTILITY_VEHICLE"))
                    .andExpect(jsonPath("$[0].typeDisplayName").value(ResourceType.UTILITY_VEHICLE.getDisplayName()))
                    .andExpect(jsonPath("$[0].status").value("AVAILABLE"))
                    .andExpect(jsonPath("$[0].statusDisplayName").value(OperationalStatus.AVAILABLE.getDisplayName()))
                    .andExpect(jsonPath("$[0].latitude").value(-23.5505))
                    .andExpect(jsonPath("$[0].longitude").value(-46.6333))
                    .andExpect(jsonPath("$[0].baseStationId").value(BASE_ID.toString()))
                    .andExpect(jsonPath("$[0].lastStatusChange").value(TEST_TIME.toString()))
                    .andExpect(jsonPath("$[0].createdAt").value(TEST_TIME.toString()));

            verify(resourceService).findAll();
        }
    }

    @Nested
    @DisplayName("GET /api/resources/{id}")
    class FindByIdTests {

        @Test
        @DisplayName("should return resource by id")
        void shouldReturnResourceById() throws Exception {
            when(resourceService.findById(RESOURCE_ID)).thenReturn(sampleResource(OperationalStatus.AVAILABLE));

            mockMvc.perform(get("/api/resources/{id}", RESOURCE_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(RESOURCE_ID.toString()))
                    .andExpect(jsonPath("$.name").value("Recurso Teste"))
                    .andExpect(jsonPath("$.status").value("AVAILABLE"))
                    .andExpect(jsonPath("$.statusDisplayName").value(OperationalStatus.AVAILABLE.getDisplayName()))
                    .andExpect(jsonPath("$.type").value("UTILITY_VEHICLE"))
                    .andExpect(jsonPath("$.typeDisplayName").value(ResourceType.UTILITY_VEHICLE.getDisplayName()))
                    .andExpect(jsonPath("$.latitude").value(-23.5505))
                    .andExpect(jsonPath("$.longitude").value(-46.6333))
                    .andExpect(jsonPath("$.baseStationId").value(BASE_ID.toString()))
                    .andExpect(jsonPath("$.lastStatusChange").value(TEST_TIME.toString()))
                    .andExpect(jsonPath("$.createdAt").value(TEST_TIME.toString()));

            verify(resourceService).findById(RESOURCE_ID);
        }

        @Test
        @DisplayName("should return 404 when resource is missing")
        void shouldReturnNotFoundWhenResourceIsMissing() throws Exception {
            when(resourceService.findById(MISSING_ID))
                    .thenThrow(NotFoundException.forEntity("Resource", MISSING_ID));

            mockMvc.perform(get("/api/resources/{id}", MISSING_ID))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.error").value("Not Found"))
                    .andExpect(jsonPath("$.message").value("Resource nao encontrado: " + MISSING_ID));

            verify(resourceService).findById(MISSING_ID);
        }
    }

    @Nested
    @DisplayName("GET /api/resources/base/{baseId}")
    class FindByBaseStationTests {

        @Test
        @DisplayName("should return resources for base")
        void shouldReturnResourcesForBase() throws Exception {
            when(resourceService.findByBaseStation(BASE_ID))
                    .thenReturn(List.of(sampleResource(OperationalStatus.AVAILABLE)));

            mockMvc.perform(get("/api/resources/base/{baseId}", BASE_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(RESOURCE_ID.toString()))
                    .andExpect(jsonPath("$[0].baseStationId").value(BASE_ID.toString()))
                    .andExpect(jsonPath("$[0].statusDisplayName").value(OperationalStatus.AVAILABLE.getDisplayName()));

            verify(resourceService).findByBaseStation(BASE_ID);
        }
    }

    @Nested
    @DisplayName("GET /api/resources/available")
    class FindAvailableTests {

        @Test
        @DisplayName("should return available resources")
        void shouldReturnAvailableResources() throws Exception {
            when(resourceService.findAvailable())
                    .thenReturn(List.of(sampleResource(OperationalStatus.AVAILABLE)));

            mockMvc.perform(get("/api/resources/available"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].status").value("AVAILABLE"))
                    .andExpect(jsonPath("$[0].statusDisplayName").value(OperationalStatus.AVAILABLE.getDisplayName()));

            verify(resourceService).findAvailable();
        }
    }

    @Nested
    @DisplayName("POST /api/resources")
    class CreateTests {

        @Test
        @DisplayName("should create resource")
        void shouldCreateResource() throws Exception {
            when(resourceService.create(any())).thenReturn(sampleResource(OperationalStatus.AVAILABLE));

            mockMvc.perform(post("/api/resources")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "name": "Recurso Teste",
                                      "type": "UTILITY_VEHICLE",
                                      "latitude": -23.5505,
                                      "longitude": -46.6333,
                                      "baseStationId": "660e8400-e29b-41d4-a716-446655440000"
                                    }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(RESOURCE_ID.toString()))
                    .andExpect(jsonPath("$.name").value("Recurso Teste"))
                    .andExpect(jsonPath("$.status").value("AVAILABLE"))
                    .andExpect(jsonPath("$.statusDisplayName").value(OperationalStatus.AVAILABLE.getDisplayName()))
                    .andExpect(jsonPath("$.type").value("UTILITY_VEHICLE"))
                    .andExpect(jsonPath("$.typeDisplayName").value(ResourceType.UTILITY_VEHICLE.getDisplayName()))
                    .andExpect(jsonPath("$.baseStationId").value(BASE_ID.toString()))
                    .andExpect(jsonPath("$.lastStatusChange").value(TEST_TIME.toString()))
                    .andExpect(jsonPath("$.createdAt").value(TEST_TIME.toString()));

            verify(resourceService).create(any());
        }
    }

    @Nested
    @DisplayName("PATCH /api/resources/{id}/status")
    class UpdateStatusTests {

        @Test
        @DisplayName("should update resource status")
        void shouldUpdateResourceStatus() throws Exception {
            when(resourceService.updateStatus(eq(RESOURCE_ID), any(UpdateResourceStatusDTO.class)))
                    .thenReturn(sampleResource(OperationalStatus.DISPATCHED));

            mockMvc.perform(patch("/api/resources/{id}/status", RESOURCE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "status": "DISPATCHED",
                                      "force": false
                                    }
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(RESOURCE_ID.toString()))
                    .andExpect(jsonPath("$.status").value("DISPATCHED"))
                    .andExpect(jsonPath("$.statusDisplayName").value(OperationalStatus.DISPATCHED.getDisplayName()))
                    .andExpect(jsonPath("$.typeDisplayName").value(ResourceType.UTILITY_VEHICLE.getDisplayName()))
                    .andExpect(jsonPath("$.baseStationId").value(BASE_ID.toString()));

            verify(resourceService).updateStatus(eq(RESOURCE_ID), any(UpdateResourceStatusDTO.class));
        }
    }
}
