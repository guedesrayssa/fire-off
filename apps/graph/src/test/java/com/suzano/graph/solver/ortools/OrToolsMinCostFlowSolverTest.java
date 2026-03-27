package com.suzano.graph.solver.ortools;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.impl.ortools.OrToolsMinCostFlowSolver;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrToolsMinCostFlowSolver")
class OrToolsMinCostFlowSolverTest {

    private OrToolsMinCostFlowSolver solver;

    @BeforeEach
    void setUp() {
        solver = new OrToolsMinCostFlowSolver();
    }

    @Test
    @DisplayName("deve resolver grafo simples com um cluster e um incidente")
    void shouldSolveSimpleGraph() {
        DynamicResourceCluster cluster = createCluster(-23.5, -46.6, 5);
        Incident incident = createIncident(1, -23.6, -46.7);

        Graph graph = new Graph(List.of(cluster), List.of(incident));
        graph.addArc(cluster, incident, 10.0, 5);
        graph.setSupply(cluster, 5);
        graph.setDemand(incident, 3);

        FlowSolution solution = solver.solve(graph);

        assertTrue(solution.feasible());
        assertEquals(3, solution.totalFlow());
        assertEquals(30.0, solution.totalCost(), 0.01);
        assertEquals(SolverType.OR_TOOLS, solution.metrics().solverType());
    }

    @Test
    @DisplayName("deve resolver grafo com multiplos clusters e incidentes")
    void shouldSolveMultipleNodesGraph() {
        DynamicResourceCluster c1 = createCluster(-23.5, -46.6, 10);
        DynamicResourceCluster c2 = createCluster(-23.4, -46.5, 10);
        Incident i1 = createIncident(1, -23.6, -46.7);
        Incident i2 = createIncident(2, -23.7, -46.8);

        Graph graph = new Graph(List.of(c1, c2), List.of(i1, i2));
        graph.addArc(c1, i1, 5.0, 10);
        graph.addArc(c1, i2, 15.0, 10);
        graph.addArc(c2, i1, 12.0, 10);
        graph.addArc(c2, i2, 8.0, 10);

        graph.setSupply(c1, 10);
        graph.setSupply(c2, 10);
        graph.setDemand(i1, 5);
        graph.setDemand(i2, 8);

        FlowSolution solution = solver.solve(graph);

        assertTrue(solution.feasible());
        assertEquals(13, solution.totalFlow());
        // Solucao otima: c1->i1 (5*5=25) + c2->i2 (8*8=64) = 89
        assertEquals(89.0, solution.totalCost(), 0.01);
    }

    @Test
    @DisplayName("deve escolher caminho de menor custo")
    void shouldChooseLowestCostPath() {
        DynamicResourceCluster c1 = createCluster(-23.5, -46.6, 10);
        DynamicResourceCluster c2 = createCluster(-23.4, -46.5, 10);
        Incident incident = createIncident(1, -23.6, -46.7);

        Graph graph = new Graph(List.of(c1, c2), List.of(incident));
        graph.addArc(c1, incident, 5.0, 10);
        graph.addArc(c2, incident, 20.0, 10);

        graph.setSupply(c1, 10);
        graph.setSupply(c2, 10);
        graph.setDemand(incident, 5);

        FlowSolution solution = solver.solve(graph);

        assertTrue(solution.feasible());
        assertEquals(25.0, solution.totalCost(), 0.01);
        assertEquals(1, solution.assignmentCount());
    }

    @Test
    @DisplayName("deve enviar fluxo maximo quando demanda excede oferta")
    void shouldSendMaxFlowWhenDemandExceedsSupply() {
        DynamicResourceCluster cluster = createCluster(-23.5, -46.6, 5);
        Incident incident = createIncident(1, -23.6, -46.7);

        Graph graph = new Graph(List.of(cluster), List.of(incident));
        graph.addArc(cluster, incident, 10.0, 5);
        graph.setSupply(cluster, 5);
        graph.setDemand(incident, 10);

        FlowSolution solution = solver.solve(graph);

        assertTrue(solution.feasible());
        assertEquals(5, solution.totalFlow()); // Envia todo o supply disponivel
        assertEquals(50.0, solution.totalCost(), 0.01); // 5 * 10.0
    }

    @Test
    @DisplayName("deve retornar inviavel quando capacidade dos arcos insuficiente")
    void shouldReturnInfeasibleWhenArcCapacityInsufficient() {
        DynamicResourceCluster cluster = createCluster(-23.5, -46.6, 10);
        Incident incident = createIncident(1, -23.6, -46.7);

        Graph graph = new Graph(List.of(cluster), List.of(incident));
        graph.addArc(cluster, incident, 10.0, 3);
        graph.setSupply(cluster, 10);
        graph.setDemand(incident, 5);

        FlowSolution solution = solver.solve(graph);

        assertFalse(solution.feasible());
    }

    @Test
    @DisplayName("deve usar multiplos arcos quando necessario")
    void shouldUseMultipleArcsWhenNeeded() {
        DynamicResourceCluster c1 = createCluster(-23.5, -46.6, 5);
        DynamicResourceCluster c2 = createCluster(-23.4, -46.5, 5);
        Incident incident = createIncident(1, -23.6, -46.7);

        Graph graph = new Graph(List.of(c1, c2), List.of(incident));
        graph.addArc(c1, incident, 10.0, 5);
        graph.addArc(c2, incident, 12.0, 5);

        graph.setSupply(c1, 5);
        graph.setSupply(c2, 5);
        graph.setDemand(incident, 8);

        FlowSolution solution = solver.solve(graph);

        assertTrue(solution.feasible());
        assertEquals(8, solution.totalFlow());
        // 5*10 + 3*12 = 86
        assertEquals(86.0, solution.totalCost(), 0.01);
        assertEquals(2, solution.assignmentCount());
    }

    // --- Helpers ---

    private DynamicResourceCluster createCluster(double lat, double lon, int count) {
        return new DynamicResourceCluster(ResourceType.WATER_TRUCK, new GeoPoint(lat, lon), count);
    }

    private Incident createIncident(int id, double lat, double lon) {
        Farm farm = new Farm("Fazenda " + id);
        farm.setLocation(new GeoPoint(lat, lon));
        return new Incident(id, farm, new GeoPoint(lat, lon), IncidentStatus.OPEN, 3, 2.5);
    }
}
