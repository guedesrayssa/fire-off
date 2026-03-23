package com.suzano.backend.incident.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.incident.dto.IncidentResponseDTO;
import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import com.suzano.backend.incident.dto.UpdateIncidentRequestDTO;
import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.incident.entity.SimulacaoProductiveUnitEntity;
import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.incident.repository.ReportRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.backend.shared.geo.GeoPointConverter;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ReportSource;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private EntityManager entityManager;

    private IncidentService service;

    @BeforeEach
    void setUp() {
        service = new IncidentService(
                incidentRepository,
                reportRepository,
                entityManager,
                new ObjectMapper().findAndRegisterModules()
        );
    }

    @Test
    void updateShouldApplyEditableFieldsAndReturnProductiveUnitObject() {
        UUID incidentId = UUID.randomUUID();
        UUID productiveUnitId = UUID.randomUUID();

        IncidentEntity incident = new IncidentEntity(
                GeoPointConverter.createPoint(-23.55, -46.63),
                false,
                UUID.randomUUID()
        );
        ReflectionTestUtils.setField(incident, "id", incidentId);

        SimulacaoProductiveUnitEntity productiveUnit = mock(SimulacaoProductiveUnitEntity.class);
        when(productiveUnit.getId()).thenReturn(productiveUnitId);
        when(productiveUnit.getName()).thenReturn("Talhao A");
        when(productiveUnit.getCode()).thenReturn("TA-01");
        when(productiveUnit.getAreaHectares()).thenReturn(55.0d);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));
        when(entityManager.find(SimulacaoProductiveUnitEntity.class, productiveUnitId)).thenReturn(productiveUnit);
        when(incidentRepository.save(any(IncidentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IncidentResponseDTO response = service.update(
                incidentId,
                new UpdateIncidentRequestDTO(-22.90, -43.20, 4, true, 17.5, productiveUnitId)
        );

        assertEquals(-22.90, response.latitude());
        assertEquals(-43.20, response.longitude());
        assertEquals(4, response.level());
        assertEquals(true, response.confirmed());
        assertEquals(17.5, response.estimatedAreaHectares());
        assertNotNull(response.productiveUnit());
        assertEquals(productiveUnitId, response.productiveUnit().id());
        assertEquals("Talhao A", response.productiveUnit().name());
    }

    @Test
    void createShouldInitializeStatusHistoryWithOpenEntry() {
        UUID createdBy = UUID.randomUUID();
        IncidentEntity persistedIncident = new IncidentEntity(
                GeoPointConverter.createPoint(-23.55, -46.63),
                false,
                createdBy
        );
        UUID incidentId = UUID.randomUUID();
        ReflectionTestUtils.setField(persistedIncident, "id", incidentId);

        when(incidentRepository.save(any(IncidentEntity.class))).thenAnswer(invocation -> {
            IncidentEntity saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", incidentId);
            return saved;
        });
        when(reportRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        IncidentResponseDTO response = service.create(
                new CreateIncidentRequestDTO(-23.55, -46.63, List.of(ReportSource.SATELLITE), false),
                createdBy
        );

        assertEquals(IncidentStatus.OPEN, response.status());
        assertEquals(1, response.statusHistory().size());
        assertNull(response.statusHistory().get(0).from());
        assertEquals(IncidentStatus.OPEN, response.statusHistory().get(0).to());
        assertNotNull(response.statusHistory().get(0).changedAt());
    }

    @Test
    void updateStatusShouldAppendHistoryAndSetSolvedAt() {
        UUID incidentId = UUID.randomUUID();

        IncidentEntity incident = new IncidentEntity(
                GeoPointConverter.createPoint(-23.55, -46.63),
                true,
                UUID.randomUUID()
        );
        ReflectionTestUtils.setField(incident, "id", incidentId);
        incident.setStatus(IncidentStatus.IN_PROGRESS);
        incident.setStatusHistory("""
                [{"from":null,"to":"OPEN","changedAt":"2026-03-23T10:00:00Z"}]
                """);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));
        when(incidentRepository.save(any(IncidentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IncidentResponseDTO response = service.updateStatus(incidentId, IncidentStatus.SOLVED);

        assertEquals(IncidentStatus.SOLVED, response.status());
        assertNotNull(response.solvedAt());
        assertEquals(2, response.statusHistory().size());
        assertEquals(IncidentStatus.IN_PROGRESS, response.statusHistory().get(1).from());
        assertEquals(IncidentStatus.SOLVED, response.statusHistory().get(1).to());
        assertNotNull(response.statusHistory().get(1).changedAt());
    }

    @Test
    void updateStatusShouldClearSolvedAtWhenReopeningIncident() {
        UUID incidentId = UUID.randomUUID();

        IncidentEntity incident = new IncidentEntity(
                GeoPointConverter.createPoint(-23.55, -46.63),
                true,
                UUID.randomUUID()
        );
        ReflectionTestUtils.setField(incident, "id", incidentId);
        incident.setStatus(IncidentStatus.SOLVED);
        ReflectionTestUtils.setField(incident, "solvedAt", java.time.Instant.parse("2026-03-23T10:00:00Z"));
        incident.setStatusHistory("[]");

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));
        when(incidentRepository.save(any(IncidentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IncidentResponseDTO response = service.updateStatus(incidentId, IncidentStatus.IN_PROGRESS);

        assertEquals(IncidentStatus.IN_PROGRESS, response.status());
        assertNull(response.solvedAt());
    }

    @Test
    void updateShouldThrowWhenProductiveUnitDoesNotExist() {
        UUID incidentId = UUID.randomUUID();
        UUID productiveUnitId = UUID.randomUUID();

        IncidentEntity incident = new IncidentEntity(
                GeoPointConverter.createPoint(-23.55, -46.63),
                false,
                UUID.randomUUID()
        );
        ReflectionTestUtils.setField(incident, "id", incidentId);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));
        when(entityManager.find(SimulacaoProductiveUnitEntity.class, productiveUnitId)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.update(
                incidentId,
                new UpdateIncidentRequestDTO(-22.90, -43.20, 4, true, 17.5, productiveUnitId)
        ));
    }
}
