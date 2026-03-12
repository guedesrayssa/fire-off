package com.suzano.graph.solver.impl.ortools;

import com.google.ortools.Loader;
import com.google.ortools.graph.MinCostFlow;
import com.google.ortools.graph.MinCostFlowBase;
import com.suzano.graph.flow.Arc;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.model.FlowAssignment;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.model.SolverMetrics;
import com.suzano.graph.solver.model.SolverType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Implementacao do MinCostFlowSolver usando Google OR-Tools.
 * Este algoritmo é apenas para validação/comparação futura nos benchmarks.
 * Serve como referência de validacao para os algoritmos internos (SSP, Network Simplex).
 */
public class OrToolsMinCostFlowSolver implements MinCostFlowSolver {

    private static final long COST_SCALE_FACTOR = 1_000_000L;
    private static volatile boolean nativeLibraryLoaded = false;

    private static void ensureNativeLibraryLoaded() {
        if (!nativeLibraryLoaded) {
            synchronized (OrToolsMinCostFlowSolver.class) {
                if (!nativeLibraryLoaded) {
                    Loader.loadNativeLibraries();
                    nativeLibraryLoaded = true;
                }
            }
        }
    }

    @Override
    public FlowSolution solve(Graph graph) {
        Objects.requireNonNull(graph, "graph nao pode ser nulo");
        ensureNativeLibraryLoaded();

        long startTime = System.nanoTime();

        // Calcular supply e demand totais
        int totalSupply = 0;
        int totalDemand = 0;
        for (int i = 0; i < graph.getNodeCount(); i++) {
            totalSupply += graph.getSupply(i);
            totalDemand += graph.getDemand(i);
        }

        MinCostFlow solver = new MinCostFlow();

        // Mapear arcos do Graph para indices do OR-Tools
        List<Arc> originalArcs = graph.getAllArcs();
        Map<Integer, Arc> orToolsArcToGraphArc = new HashMap<>();

        for (Arc arc : originalArcs) {
            long scaledCost = Math.round(arc.getCost() * COST_SCALE_FACTOR);
            int orToolsArcIndex = solver.addArcWithCapacityAndUnitCost(
                    arc.getFrom(),
                    arc.getTo(),
                    arc.getCapacity(),
                    scaledCost
            );
            orToolsArcToGraphArc.put(orToolsArcIndex, arc);
        }

        // OR-Tools requer soma de supplies = 0
        // Precisamos balancear o grafo adicionando nos virtuais
        int nextVirtualNode = graph.getNodeCount();

        if (totalSupply > totalDemand) {
            // Excesso de supply: adicionar sink para absorver
            int sinkNode = nextVirtualNode++;
            for (int i = 0; i < graph.getNumClusters(); i++) {
                int clusterSupply = graph.getSupply(i);
                if (clusterSupply > 0) {
                    solver.addArcWithCapacityAndUnitCost(i, sinkNode, clusterSupply, 0);
                }
            }
            solver.setNodeSupply(sinkNode, -(totalSupply - totalDemand));
        } else if (totalDemand > totalSupply) {
            // Deficit de supply: adicionar source virtual para preencher
            // Isso permite enviar o maximo possivel do supply real
            int slackSourceNode = nextVirtualNode++;
            int deficit = totalDemand - totalSupply;
            for (int i = graph.getNumClusters(); i < graph.getNodeCount(); i++) {
                int demand = graph.getDemand(i);
                if (demand > 0) {
                    // Arco do slack source para cada incidente com custo 0
                    solver.addArcWithCapacityAndUnitCost(slackSourceNode, i, demand, 0);
                }
            }
            solver.setNodeSupply(slackSourceNode, deficit);
        }

        // Configurar supply/demand dos nos originais
        for (int i = 0; i < graph.getNodeCount(); i++) {
            int netSupply = graph.getSupply(i) - graph.getDemand(i);
            solver.setNodeSupply(i, netSupply);
        }

        MinCostFlowBase.Status status = solver.solve();
        long endTime = System.nanoTime();

        boolean partialSolution = totalDemand > totalSupply;
        SolverMetrics metrics = SolverMetrics.builder(SolverType.OR_TOOLS)
                .executionTimeNanos(endTime - startTime)
                .extra("orToolsStatus", status.name())
                .extra("totalSupply", totalSupply)
                .extra("totalDemand", totalDemand)
                .extra("partialSolution", partialSolution)
                .build();

        if (status != MinCostFlowBase.Status.OPTIMAL) {
            return FlowSolution.infeasible(metrics);
        }

        // Extrair solucao
        List<FlowAssignment> assignments = new ArrayList<>();
        double totalCost = 0.0;

        for (int i = 0; i < solver.getNumArcs(); i++) {
            long flow = solver.getFlow(i);
            if (flow > 0) {
                Arc originalArc = orToolsArcToGraphArc.get(i);
                if (originalArc != null && originalArc.getCluster() != null) {
                    double arcCost = originalArc.getCost() * flow;
                    totalCost += arcCost;
                    assignments.add(new FlowAssignment(
                            originalArc.getCluster(),
                            originalArc.getIncident(),
                            (int) flow,
                            arcCost
                    ));
                }
            }
        }

        return FlowSolution.builder()
                .assignments(assignments)
                .totalCost(totalCost)
                .feasible(true)
                .metrics(metrics)
                .build();
    }

    @Override
    public SolverType getType() {
        return SolverType.OR_TOOLS;
    }
}
