package com.suzano.graph.solver;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import com.suzano.graph.solver.model.FlowAssignment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("FlowAssignment - Alocação de recursos")
class FlowAssignmentTest {

    private DynamicResourceCluster cluster;
    private Incident incident;

    @BeforeEach
    void setUp() {
        cluster = new DynamicResourceCluster(
            ResourceType.WATER_TRUCK,
            new GeoPoint(-23.5, -46.6),
            5
        );

        Farm farm = new Farm("Fazenda Teste");
        farm.setLocation(new GeoPoint(-23.55, -46.65));
        incident = new Incident(
            1, farm,
            new GeoPoint(-23.6, -46.7),
            IncidentStatus.OPEN,
            3, 2.5
        );
    }

    @Test
    @DisplayName("Deve rejeitar cluster nulo")
    void shouldRejectNullCluster() {
        assertThrows(NullPointerException.class, () ->
            new FlowAssignment(null, incident, 3, 4.5)
        );
    }

    @Test
    @DisplayName("Deve rejeitar incident nulo")
    void shouldRejectNullIncident() {
        assertThrows(NullPointerException.class, () ->
            new FlowAssignment(cluster, null, 3, 4.5)
        );
    }

    @Test
    @DisplayName("Deve rejeitar flow negativo")
    void shouldRejectNegativeFlow() {
        assertThrows(IllegalArgumentException.class, () ->
            new FlowAssignment(cluster, incident, -1, 4.5)
        );
    }

    @Test
    @DisplayName("Deve rejeitar cost negativo")
    void shouldRejectNegativeCost() {
        assertThrows(IllegalArgumentException.class, () ->
            new FlowAssignment(cluster, incident, 3, -1.0)
        );
    }

    @Test
    @DisplayName("Deve calcular custo unitário corretamente")
    void shouldCalculateUnitCost() {
        FlowAssignment assignment = new FlowAssignment(cluster, incident, 4, 10.0);
        assertEquals(2.5, assignment.unitCost(), 0.001);
    }

    @Test
    @DisplayName("Custo unitário deve ser zero quando flow é zero")
    void unitCostShouldBeZeroWhenFlowIsZero() {
        FlowAssignment assignment = new FlowAssignment(cluster, incident, 0, 0.0);
        assertEquals(0.0, assignment.unitCost(), 0.001);
    }
}
