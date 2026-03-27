
package com.suzano.backend.allocation.service;

import com.suzano.backend.config.entity.DemandByLevelEntity;
import com.suzano.backend.config.repository.DemandByLevelRepository;

import com.suzano.backend.allocation.entity.AllocationSuggestionEntity;
import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.base.entity.BaseStationEntity;
import com.suzano.backend.base.repository.BaseStationRepository;
import com.suzano.core.enums.AlgorithmType;
import com.suzano.core.enums.ResourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class AllocationServiceIntegrationTest {

    @Autowired
    private DemandByLevelRepository demandByLevelRepository;

    @Autowired
    private AllocationService allocationService;
    @Autowired
    private IncidentRepository incidentRepository;
    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private BaseStationRepository baseStationRepository;

    private IncidentEntity incident;

    @BeforeEach
    void setUp() {
        // Cria um Point válido para localização
        org.locationtech.jts.geom.GeometryFactory gf = new org.locationtech.jts.geom.GeometryFactory();
        org.locationtech.jts.geom.Point point = gf.createPoint(new org.locationtech.jts.geom.Coordinate(-46.6, -23.5));
        // Cria e salva uma base station de teste
        BaseStationEntity base = new BaseStationEntity(UUID.randomUUID(), "Base Teste", point, java.time.Instant.now());
        baseStationRepository.save(base);

        // Cria e salva um incidente de teste com alto risco e nível, para garantir demanda
        incident = new IncidentEntity(point, 1.0, 5, true, null); // risco 1.0, nível 5
        incidentRepository.save(incident);

        // Cria e salva múltiplos recursos disponíveis do mesmo tipo, próximos ao incidente
        for (int i = 0; i < 3; i++) {
            org.locationtech.jts.geom.Point resourcePoint = gf.createPoint(new org.locationtech.jts.geom.Coordinate(-46.6 + 0.001 * i, -23.5 - 0.001 * i));
            ResourceEntity r = new ResourceEntity("Brigada Teste " + i, ResourceType.UTILITY_VEHICLE, resourcePoint, base.getId());
            r.setStatus(com.suzano.core.enums.OperationalStatus.AVAILABLE);
            resourceRepository.save(r);
        }

        // Seed demand data for the test level and resource type
        demandByLevelRepository.save(
            new DemandByLevelEntity(5, ResourceType.UTILITY_VEHICLE, 2)
        );
    }

    @Test
    void testGenerateSuggestionsForIncident_withOrToolsAlgorithm() {
        allocationService.generateSuggestionsForIncident(incident.getId(), AlgorithmType.OR_TOOLS);
        var suggestions = allocationService.listSuggestions(incident.getId());
        assertThat(suggestions).isNotEmpty();
        assertThat(suggestions).allMatch(s -> s.incidentId().equals(incident.getId()));
        assertThat(suggestions).allMatch(s -> s.algorithm() == AlgorithmType.OR_TOOLS);
    }

    @Test
    void testGenerateSuggestionsForIncident_withNetworkSimplexAlgorithm() {
        allocationService.generateSuggestionsForIncident(incident.getId(), AlgorithmType.NETWORK_SIMPLEX);
        var suggestions = allocationService.listSuggestions(incident.getId());
        assertThat(suggestions).isNotEmpty();
        assertThat(suggestions).allMatch(s -> s.incidentId().equals(incident.getId()));
        assertThat(suggestions).allMatch(s -> s.algorithm() == AlgorithmType.NETWORK_SIMPLEX);
    }
}
