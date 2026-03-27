package com.suzano.backend.incident.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import com.suzano.backend.incident.dto.IncidentResponseDTO;
import com.suzano.backend.incident.dto.UpdateIncidentRequestDTO;
import com.suzano.backend.incident.service.IncidentService;
import com.suzano.backend.shared.exception.GlobalExceptionHandler;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ReportSource;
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

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = IncidentController.class,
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
@DisplayName("IncidentController Tests")
class IncidentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IncidentService incidentService;

    private static final UUID INCIDENT_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID SECOND_INCIDENT_ID = UUID.fromString("660e8400-e29b-41d4-a716-446655440000");
    private static final UUID USER_ID = UUID.fromString("770e8400-e29b-41d4-a716-446655440000");
    private static final UUID PRODUCTIVE_UNIT_ID = UUID.fromString("880e8400-e29b-41d4-a716-446655440000");
    private static final Instant TEST_TIME = Instant.parse("2026-03-23T10:00:00Z");

    @Nested
    @DisplayName("GET /api/incidents")
    class FindAllTests {

        @Test
        @DisplayName("should return all incidents")
        void shouldReturnAllIncidents() throws Exception {
            when(incidentService.findAll()).thenReturn(List.of(
                    sampleIncidentResponse(INCIDENT_ID, IncidentStatus.OPEN),
                    sampleIncidentResponse(SECOND_INCIDENT_ID, IncidentStatus.IN_PROGRESS)
            ));

            mockMvc.perform(get("/api/incidents"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(INCIDENT_ID.toString()))
                    .andExpect(jsonPath("$[0].status").value("OPEN"))
                    .andExpect(jsonPath("$[1].id").value(SECOND_INCIDENT_ID.toString()))
                    .andExpect(jsonPath("$[1].status").value("IN_PROGRESS"));

            verify(incidentService).findAll();
        }
    }

    @Nested
    @DisplayName("GET /api/incidents/{id}")
    class FindByIdTests {

        @Test
        @DisplayName("should return incident by id")
        void shouldReturnIncidentById() throws Exception {
            when(incidentService.findById(INCIDENT_ID))
                    .thenReturn(sampleIncidentResponse(INCIDENT_ID, IncidentStatus.OPEN));

            mockMvc.perform(get("/api/incidents/{id}", INCIDENT_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(INCIDENT_ID.toString()))
                    .andExpect(jsonPath("$.status").value("OPEN"))
                    .andExpect(jsonPath("$.productiveUnit.id").value(PRODUCTIVE_UNIT_ID.toString()))
                    .andExpect(jsonPath("$.statusHistory[0].to").value("OPEN"));

            verify(incidentService).findById(INCIDENT_ID);
        }
    }

    @Nested
    @DisplayName("GET /api/incidents/status/{status}")
    class FindByStatusTests {

        @Test
        @DisplayName("should return incidents by status")
        void shouldReturnIncidentsByStatus() throws Exception {
            when(incidentService.findByStatus(IncidentStatus.IN_PROGRESS))
                    .thenReturn(List.of(sampleIncidentResponse(INCIDENT_ID, IncidentStatus.IN_PROGRESS)));

            mockMvc.perform(get("/api/incidents/status/{status}", IncidentStatus.IN_PROGRESS))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(INCIDENT_ID.toString()))
                    .andExpect(jsonPath("$[0].status").value("IN_PROGRESS"));

            verify(incidentService).findByStatus(IncidentStatus.IN_PROGRESS);
        }
    }

    @Test
    @DisplayName("GET /api/incidents/active")
    void shouldReturnActiveIncidents() throws Exception {
        when(incidentService.findAllActive()).thenReturn(List.of(
                sampleIncidentResponse(INCIDENT_ID, IncidentStatus.OPEN),
                sampleIncidentResponse(SECOND_INCIDENT_ID, IncidentStatus.IN_PROGRESS)
        ));

        mockMvc.perform(get("/api/incidents/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(INCIDENT_ID.toString()))
                .andExpect(jsonPath("$[0].status").value("OPEN"))
                .andExpect(jsonPath("$[1].id").value(SECOND_INCIDENT_ID.toString()))
                .andExpect(jsonPath("$[1].status").value("IN_PROGRESS"));

        verify(incidentService).findAllActive();
    }

    @Test
    @DisplayName("GET /api/incidents/nearby")
    void shouldReturnNearbyIncidents() throws Exception {
        when(incidentService.findWithinRadius(
                eq(-22.90),
                eq(-43.20),
                eq(15000.0),
                eq(true),
                eq(List.of(IncidentStatus.OPEN, IncidentStatus.IN_PROGRESS))
        )).thenReturn(List.of(sampleIncidentResponse(INCIDENT_ID, IncidentStatus.OPEN)));

        mockMvc.perform(get("/api/incidents/nearby")
                        .param("latitude", "-22.90")
                        .param("longitude", "-43.20")
                        .param("filterByStatus", "true")
                        .param("radiusMeters", "15000")
                        .param("status", "OPEN")
                        .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(INCIDENT_ID.toString()))
                .andExpect(jsonPath("$[0].status").value("OPEN"));

        verify(incidentService).findWithinRadius(
                -22.90,
                -43.20,
                15000.0,
                true,
                List.of(IncidentStatus.OPEN, IncidentStatus.IN_PROGRESS)
        );
    }

    @Test
    @DisplayName("POST /api/incidents")
    void shouldCreateIncident() throws Exception {
        when(incidentService.create(any(CreateIncidentRequestDTO.class), eq(USER_ID)))
                .thenReturn(sampleCreatedIncidentResponse(INCIDENT_ID));

        mockMvc.perform(post("/api/incidents")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateIncidentRequestDTO(
                                -22.90,
                                -43.20,
                                List.of(ReportSource.SATELLITE, ReportSource.TOWER),
                                false
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(INCIDENT_ID.toString()))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.confirmed").value(false))
                .andExpect(jsonPath("$.productiveUnit").value(nullValue()))
                .andExpect(jsonPath("$.statusHistory[0].from").value(nullValue()))
                .andExpect(jsonPath("$.statusHistory[0].to").value("OPEN"));

        verify(incidentService).create(any(CreateIncidentRequestDTO.class), eq(USER_ID));
    }

    @Test
    @DisplayName("PUT /api/incidents/{id}")
    void shouldUpdateIncident() throws Exception {
        UpdateIncidentRequestDTO request = new UpdateIncidentRequestDTO(-22.90, -43.20, 4, true, 17.5, PRODUCTIVE_UNIT_ID);

        when(incidentService.update(eq(INCIDENT_ID), any(UpdateIncidentRequestDTO.class)))
                .thenReturn(sampleIncidentResponse(INCIDENT_ID, IncidentStatus.IN_PROGRESS));

        mockMvc.perform(put("/api/incidents/{id}", INCIDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedAreaHectares").value(17.5))
                .andExpect(jsonPath("$.productiveUnit.id").value(PRODUCTIVE_UNIT_ID.toString()))
                .andExpect(jsonPath("$.productiveUnit.name").value("Talhao A"))
                .andExpect(jsonPath("$.statusHistory[0].to").value("IN_PROGRESS"));

        verify(incidentService).update(eq(INCIDENT_ID), any(UpdateIncidentRequestDTO.class));
    }

    @Test
    @DisplayName("PUT /api/incidents/{id}")
    void shouldValidateEditableFields() throws Exception {
        mockMvc.perform(put("/api/incidents/{id}", INCIDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "latitude": -22.90,
                                  "longitude": -43.20,
                                  "level": 7,
                                  "confirmed": true,
                                  "estimatedAreaHectares": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.level").value("Nivel deve ser <= 5"))
                .andExpect(jsonPath("$.fields.estimatedAreaHectares").value("Area estimada deve ser maior ou igual a zero"));
    }

    @Test
    @DisplayName("PATCH /api/incidents/{id}/status")
    void shouldUpdateIncidentStatus() throws Exception {
        when(incidentService.updateStatus(INCIDENT_ID, IncidentStatus.SOLVED))
                .thenReturn(sampleIncidentResponse(INCIDENT_ID, IncidentStatus.SOLVED));

        mockMvc.perform(patch("/api/incidents/{id}/status", INCIDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"SOLVED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOLVED"))
                .andExpect(jsonPath("$.statusHistory[0].to").value("SOLVED"))
                .andExpect(jsonPath("$.solvedAt").value(TEST_TIME.plusSeconds(1800).toString()));

        verify(incidentService).updateStatus(INCIDENT_ID, IncidentStatus.SOLVED);
    }

    @Test
    @DisplayName("PATCH /api/incidents/{id}/status")
    void shouldRejectInvalidStatus() throws Exception {
        mockMvc.perform(patch("/api/incidents/{id}/status", INCIDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"INVALID"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No enum constant com.suzano.core.enums.IncidentStatus.INVALID"));
    }

    @Test
    @DisplayName("PATCH /api/incidents/{id}/status")
    void shouldValidateStatusBody() throws Exception {
        mockMvc.perform(patch("/api/incidents/{id}/status", INCIDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.status").value("Status e obrigatorio"));
    }

    @Test
    @DisplayName("POST /api/incidents/{id}/confirm")
    void shouldConfirmIncident() throws Exception {
        when(incidentService.confirm(INCIDENT_ID, USER_ID))
                .thenReturn(sampleIncidentResponse(INCIDENT_ID, IncidentStatus.IN_PROGRESS));

        mockMvc.perform(post("/api/incidents/{id}/confirm", INCIDENT_ID)
                        .header("X-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.confirmed").value(true));

        verify(incidentService).confirm(INCIDENT_ID, USER_ID);
    }

    @Test
    @DisplayName("POST /api/incidents/{id}/solve")
    void shouldSolveIncident() throws Exception {
        when(incidentService.solve(INCIDENT_ID, USER_ID))
                .thenReturn(sampleIncidentResponse(INCIDENT_ID, IncidentStatus.SOLVED));

        mockMvc.perform(post("/api/incidents/{id}/solve", INCIDENT_ID)
                        .header("X-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOLVED"))
                .andExpect(jsonPath("$.solvedAt").value(TEST_TIME.plusSeconds(1800).toString()));

        verify(incidentService).solve(INCIDENT_ID, USER_ID);
    }

    @Test
    @DisplayName("DELETE /api/incidents/{id}")
    void shouldDeleteIncident() throws Exception {
        doNothing().when(incidentService).delete(INCIDENT_ID);

        mockMvc.perform(delete("/api/incidents/{id}", INCIDENT_ID))
                .andExpect(status().isNoContent());

        verify(incidentService).delete(INCIDENT_ID);
    }

    private IncidentResponseDTO sampleIncidentResponse(UUID incidentId, IncidentStatus status) {
        return new IncidentResponseDTO(
                incidentId,
                -22.90,
                -43.20,
                status == IncidentStatus.SOLVED ? 5.0 : 3.5,
                4,
                status,
                status.getDisplayName(),
                true,
                17.5,
                new IncidentResponseDTO.ProductiveUnitView(
                        PRODUCTIVE_UNIT_ID,
                        "Talhao A",
                        "TA-01",
                        55.0
                ),
                USER_ID,
                TEST_TIME,
                status == IncidentStatus.SOLVED ? TEST_TIME.plusSeconds(1800) : null,
                List.of(new IncidentResponseDTO.StatusHistoryEntry(
                        status == IncidentStatus.OPEN ? null : IncidentStatus.OPEN,
                        status,
                        status == IncidentStatus.OPEN ? TEST_TIME : TEST_TIME.plusSeconds(900)
                )),
                "1 Brigada, 1 Veículo",
                0
        );
    }

    private IncidentResponseDTO sampleCreatedIncidentResponse(UUID incidentId) {
        return new IncidentResponseDTO(
                incidentId,
                -22.90,
                -43.20,
                0.0,
                1,
                IncidentStatus.OPEN,
                IncidentStatus.OPEN.getDisplayName(),
                false,
                null,
                null,
                USER_ID,
                TEST_TIME,
                null,
                List.of(new IncidentResponseDTO.StatusHistoryEntry(null, IncidentStatus.OPEN, TEST_TIME)),
                "1 Brigada",
                0
        );
    }
}
