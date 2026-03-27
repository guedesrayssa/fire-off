package com.suzano.graph.solver;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import com.suzano.graph.solver.model.FlowAssignment;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.SolverMetrics;
import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FlowSolution - Resultado da solução de fluxo")
class FlowSolutionTest {

    private DynamicResourceCluster cluster1;
    private DynamicResourceCluster cluster2;
    private Incident incident1;
    private Incident incident2;
    private SolverMetrics metrics;

    @BeforeEach
    void setUp() {
        cluster1 = new DynamicResourceCluster(
            ResourceType.WATER_TRUCK,
            new GeoPoint(-23.5, -46.6),
            5
        );
        cluster2 = new DynamicResourceCluster(
            ResourceType.UTILITY_VEHICLE,
            new GeoPoint(-23.7, -46.8),
            3
        );

        Farm farm1 = new Farm("Fazenda 1");
        farm1.setLocation(new GeoPoint(-23.55, -46.65));
        incident1 = new Incident(
            1, farm1,
            new GeoPoint(-23.6, -46.7),
            IncidentStatus.OPEN,
            3, 2.5
        );

        Farm farm2 = new Farm("Fazenda 2");
        farm2.setLocation(new GeoPoint(-23.75, -46.85));
        incident2 = new Incident(
            2, farm2,
            new GeoPoint(-23.8, -46.9),
            IncidentStatus.OPEN,
            4, 3.0
        );

        metrics = SolverMetrics.builder(SolverType.SSP)
            .iterations(5)
            .executionTimeNanos(1_000_000L)
            .dijkstraCalls(4)
            .build();
    }

    @Test
    @DisplayName("Deve rejeitar assignments nulo")
    void shouldRejectNullAssignments() {
        assertThrows(NullPointerException.class, () ->
            new FlowSolution(null, 0.0, true, metrics)
        );
    }

    @Test
    @DisplayName("Deve rejeitar metrics nulo")
    void shouldRejectNullMetrics() {
        assertThrows(NullPointerException.class, () ->
            new FlowSolution(List.of(), 0.0, true, null)
        );
    }

    @Test
    @DisplayName("Lista de assignments deve ser imutável")
    void assignmentsShouldBeImmutable() {
        List<FlowAssignment> assignments = new ArrayList<>();
        assignments.add(new FlowAssignment(cluster1, incident1, 3, 4.5));

        FlowSolution solution = new FlowSolution(assignments, 4.5, true, metrics);

        assertThrows(UnsupportedOperationException.class, () ->
            solution.assignments().add(new FlowAssignment(cluster2, incident2, 2, 3.0))
        );
    }

    @Test
    @DisplayName("Deve calcular fluxo total corretamente")
    void shouldCalculateTotalFlow() {
        List<FlowAssignment> assignments = List.of(
            new FlowAssignment(cluster1, incident1, 3, 4.5),
            new FlowAssignment(cluster2, incident2, 2, 3.0)
        );

        FlowSolution solution = new FlowSolution(assignments, 7.5, true, metrics);

        assertEquals(5, solution.totalFlow());
    }

    @Test
    @DisplayName("infeasible deve criar solução inviável")
    void infeasibleShouldCreateInfeasibleSolution() {
        FlowSolution solution = FlowSolution.infeasible(metrics);

        assertTrue(solution.isEmpty());
        assertFalse(solution.feasible());
    }

    @Test
    @DisplayName("Builder deve exigir metrics")
    void builderShouldRequireMetrics() {
        assertThrows(NullPointerException.class, () ->
            FlowSolution.builder()
                .totalCost(10.0)
                .build()
        );
    }
}
