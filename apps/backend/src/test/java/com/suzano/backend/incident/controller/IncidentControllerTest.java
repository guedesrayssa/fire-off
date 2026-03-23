package com.suzano.backend.incident.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.incident.dto.IncidentResponseDTO;
import com.suzano.backend.incident.dto.UpdateIncidentRequestDTO;
import com.suzano.backend.incident.service.IncidentService;
import com.suzano.backend.shared.exception.GlobalExceptionHandler;
import com.suzano.core.enums.IncidentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class IncidentControllerTest {

    @Mock
    private IncidentService incidentService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().findAndRegisterModules();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new IncidentController(incidentService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void putShouldUpdateIncident() throws Exception {
        UUID incidentId = UUID.randomUUID();
        UpdateIncidentRequestDTO request = new UpdateIncidentRequestDTO(-22.90, -43.20, 4, true, 17.5, UUID.randomUUID());

        when(incidentService.update(eq(incidentId), any(UpdateIncidentRequestDTO.class)))
                .thenReturn(sampleResponse(incidentId, IncidentStatus.IN_PROGRESS));

        mockMvc.perform(put("/api/incidents/{id}", incidentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedAreaHectares").value(17.5))
                .andExpect(jsonPath("$.productiveUnit.name").value("Talhao A"))
                .andExpect(jsonPath("$.statusHistory[0].to").value("IN_PROGRESS"));
    }

    @Test
    void putShouldValidateEditableFields() throws Exception {
        UUID incidentId = UUID.randomUUID();

        mockMvc.perform(put("/api/incidents/{id}", incidentId)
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
    void patchShouldUpdateIncidentStatus() throws Exception {
        UUID incidentId = UUID.randomUUID();

        when(incidentService.updateStatus(incidentId, IncidentStatus.SOLVED))
                .thenReturn(sampleResponse(incidentId, IncidentStatus.SOLVED));

        mockMvc.perform(patch("/api/incidents/{id}/status", incidentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"SOLVED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOLVED"))
                .andExpect(jsonPath("$.statusHistory[0].to").value("SOLVED"));
    }

    @Test
    void patchShouldRejectInvalidStatus() throws Exception {
        UUID incidentId = UUID.randomUUID();

        mockMvc.perform(patch("/api/incidents/{id}/status", incidentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"INVALID"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No enum constant com.suzano.core.enums.IncidentStatus.INVALID"));
    }

    @Test
    void patchShouldValidateBody() throws Exception {
        UUID incidentId = UUID.randomUUID();

        mockMvc.perform(patch("/api/incidents/{id}/status", incidentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.status").value("Status e obrigatorio"));
    }

    private IncidentResponseDTO sampleResponse(UUID incidentId, IncidentStatus status) {
        return new IncidentResponseDTO(
                incidentId,
                -22.90,
                -43.20,
                3.5,
                4,
                status,
                status.getDisplayName(),
                true,
                17.5,
                new IncidentResponseDTO.ProductiveUnitView(UUID.randomUUID(), "Talhao A", "TA-01", 55.0),
                UUID.randomUUID(),
                Instant.parse("2026-03-23T10:00:00Z"),
                status == IncidentStatus.SOLVED ? Instant.parse("2026-03-23T10:30:00Z") : null,
                List.of(new IncidentResponseDTO.StatusHistoryEntry(IncidentStatus.OPEN, status, Instant.parse("2026-03-23T10:15:00Z")))
        );
    }
}
