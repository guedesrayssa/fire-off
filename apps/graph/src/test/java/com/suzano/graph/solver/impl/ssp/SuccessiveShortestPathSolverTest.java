package com.suzano.graph.solver.impl.ssp;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.impl.ortools.OrToolsMinCostFlowSolver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SSP Solver Tests")
class SuccessiveShortestPathSolverTest {

    @Test
    @DisplayName("Caso simples: 2 clusters -> 2 incidentes")
    void testSimpleCase() {
        // Setup: 2 clusters, 2 incidents
        var c1 = new DynamicResourceCluster(ResourceType.UTILITY_VEHICLE, new GeoPoint(-23.0, -46.0), 5);
        var c2 = new DynamicResourceCluster(ResourceType.UTILITY_VEHICLE, new GeoPoint(-23.1, -46.1), 4);

        var farm1 = new Farm("Farm1");
        farm1.setLocation(new GeoPoint(-23.05, -46.05));
        var farm2 = new Farm("Farm2");
        farm2.setLocation(new GeoPoint(-23.15, -46.15));

        var i1 = new Incident(1, farm1, new GeoPoint(-23.05, -46.05), IncidentStatus.OPEN, 3, 1.0);
        var i2 = new Incident(2, farm2, new GeoPoint(-23.15, -46.15), IncidentStatus.OPEN, 4, 1.0);

        var graph = new Graph(List.of(c1, c2), List.of(i1, i2));

        // Add arcs with costs
        // c1 -> i1: cost 10, c1 -> i2: cost 20
        // c2 -> i1: cost 15, c2 -> i2: cost 8
        graph.addArc(c1, i1, 10, 5);
        graph.addArc(c1, i2, 20, 5);
        graph.addArc(c2, i1, 15, 4);
        graph.addArc(c2, i2, 8, 4);

        // Set supply/demand
        graph.setSupply(c1, 5);
        graph.setSupply(c2, 4);
        graph.setDemand(i1, 3);
        graph.setDemand(i2, 4);

        graph.saveOriginalState();

        // Solve with SSP
        var sspSolver = new SuccessiveShortestPathSolver();
        var sspSolution = sspSolver.solve(graph);

        System.out.println("SSP Solution:");
        System.out.println("  Total cost: " + sspSolution.totalCost());
        System.out.println("  Total flow: " + sspSolution.totalFlow());
        System.out.println("  Feasible: " + sspSolution.feasible());
        for (var assignment : sspSolution.assignments()) {
            System.out.println("  " + assignment);
        }

        // Reset and solve with OR-Tools
        graph.fullReset();
        var ortSolver = new OrToolsMinCostFlowSolver();
        var ortSolution = ortSolver.solve(graph);

        System.out.println("\nOR-Tools Solution:");
        System.out.println("  Total cost: " + ortSolution.totalCost());
        System.out.println("  Total flow: " + ortSolution.totalFlow());
        System.out.println("  Feasible: " + ortSolution.feasible());
        for (var assignment : ortSolution.assignments()) {
            System.out.println("  " + assignment);
        }

        // Expected optimal: c1->i1: 3 (cost 30), c2->i2: 4 (cost 32), total = 62
        assertEquals(62.0, ortSolution.totalCost(), 0.01, "OR-Tools should find optimal cost of 62");
        assertEquals(62.0, sspSolution.totalCost(), 0.01, "SSP should find optimal cost of 62");
    }

    @Test
    @DisplayName("Verifica estado do grafo após SSP")
    void testGraphStateAfterSsp() {
        var c1 = new DynamicResourceCluster(ResourceType.UTILITY_VEHICLE, new GeoPoint(-23.0, -46.0), 5);
        var farm1 = new Farm("Farm1");
        farm1.setLocation(new GeoPoint(-23.05, -46.05));
        var i1 = new Incident(1, farm1, new GeoPoint(-23.05, -46.05), IncidentStatus.OPEN, 3, 1.0);

        var graph = new Graph(List.of(c1), List.of(i1));
        graph.addArc(c1, i1, 10, 5);
        graph.setSupply(c1, 3);
        graph.setDemand(i1, 3);
        graph.saveOriginalState();

        // Initial state
        System.out.println("Initial state:");
        System.out.println("  Supply[0]: " + graph.getSupply(0));
        System.out.println("  Demand[1]: " + graph.getDemand(1));
        System.out.println("  NetSupply[0]: " + graph.getNetSupply(0));
        System.out.println("  NetSupply[1]: " + graph.getNetSupply(1));

        var sspSolver = new SuccessiveShortestPathSolver();
        var solution = sspSolver.solve(graph);

        System.out.println("\nAfter SSP:");
        System.out.println("  Supply[0]: " + graph.getSupply(0));
        System.out.println("  Demand[1]: " + graph.getDemand(1));
        System.out.println("  NetSupply[0]: " + graph.getNetSupply(0));
        System.out.println("  NetSupply[1]: " + graph.getNetSupply(1));
        System.out.println("  Solution cost: " + solution.totalCost());
        System.out.println("  Solution flow: " + solution.totalFlow());

        assertEquals(30.0, solution.totalCost(), 0.01);
        assertEquals(3, solution.totalFlow());
        assertTrue(solution.feasible());
    }
}
