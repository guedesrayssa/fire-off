package com.suzano.graph.solver.impl.ssp;

import com.suzano.graph.flow.Arc;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.model.FlowAssignment;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.SolverMetrics;
import com.suzano.graph.solver.model.SolverType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementação do Successive Shortest Path (SSP) com Dijkstra + Potenciais.
 * <p>
 * O algoritmo encontra iterativamente o caminho de custo mínimo no grafo residual
 * para enviar fluxo de nós com oferta para nós com demanda.
 * <p>
 * Usa a técnica de Johnson (potenciais) para transformar custos negativos
 * em não-negativos, permitindo uso de Dijkstra em vez de Bellman-Ford.
 * <p>
 * Implementação usa Dijkstra multi-source para considerar todos os sources
 * simultaneamente, garantindo otimalidade global.
 * <p>
 * Complexidade: O(U × (V + E) × log V), onde U é o fluxo total.
 *
 * @see Dijkstra
 */
public class SuccessiveShortestPathSolver implements MinCostFlowSolver {

    private static final double INF = Double.MAX_VALUE;

    @Override
    public FlowSolution solve(Graph graph) {
        long startTime = System.nanoTime();
        int n = graph.getNodeCount();
        double[] potentials = new double[n];
        Dijkstra dijkstra = new Dijkstra(graph);

        int iterCount = 0;

        while (true) {
            // 1. Encontrar TODOS os nós com oferta (supply > 0)
            List<Integer> sources = findAllSources(graph);
            if (sources.isEmpty()) break; // Sem mais oferta

            // 2. Executar Dijkstra multi-source
            dijkstra.computeDistancesFromSources(sources, potentials);

            // 3. Encontrar o sink mais próximo com demanda pendente
            int sink = findClosestSink(graph, dijkstra);
            if (sink == -1) break; // Sem sink alcançável

            // 4. Identificar qual source foi usado para este sink
            int source = dijkstra.getSourceFor(sink);
            if (source == -1) break; // Não deveria acontecer

            // 5. Atualizar potenciais (Johnson's technique)
            double[] dist = dijkstra.getDistances();
            for (int i = 0; i < n; i++) {
                if (dist[i] != INF) {
                    potentials[i] += dist[i];
                }
            }

            // 6. Calcular gargalo e aumentar fluxo
            Arc[] parentArcs = dijkstra.getParentArcs();
            int push = calculateBottleneck(graph, source, sink, parentArcs);
            augmentFlow(graph, source, sink, push, parentArcs);

            iterCount++;
        }

        long durationNs = System.nanoTime() - startTime;
        return buildSolution(graph, durationNs, iterCount);
    }

    /**
     * Encontra todos os nós com oferta positiva (net supply > 0).
     */
    private List<Integer> findAllSources(Graph graph) {
        List<Integer> sources = new ArrayList<>();
        for (int i = 0; i < graph.getNodeCount(); i++) {
            if (graph.getNetSupply(i) > 0) {
                sources.add(i);
            }
        }
        return sources;
    }

    /**
     * Encontra o sink alcançável mais próximo (menor distância) com demanda pendente.
     * Este é o passo crucial que garante otimalidade do SSP.
     */
    private int findClosestSink(Graph graph, Dijkstra dijkstra) {
        int bestSink = -1;
        double bestDistance = INF;

        for (int i = 0; i < graph.getNodeCount(); i++) {
            // Procura nós com demanda pendente (net supply < 0)
            if (graph.getNetSupply(i) < 0) {
                double dist = dijkstra.getDistance(i);
                if (dist < bestDistance) {
                    bestDistance = dist;
                    bestSink = i;
                }
            }
        }

        return bestSink;
    }

    /**
     * Calcula o gargalo (máximo fluxo possível) no caminho de source a sink.
     */
    private int calculateBottleneck(Graph graph, int source, int sink, Arc[] parentArcs) {
        // Fluxo limitado pela oferta do source e demanda do sink
        int flow = Math.min(graph.getNetSupply(source), -graph.getNetSupply(sink));

        // Percorrer caminho de sink até source para encontrar gargalo
        int curr = sink;
        while (curr != source) {
            Arc arc = parentArcs[curr];
            flow = Math.min(flow, arc.getResidualCapacity());
            curr = arc.getFrom();
        }

        return flow;
    }

    /**
     * Aumenta o fluxo ao longo do caminho de source a sink.
     */
    private void augmentFlow(Graph graph, int source, int sink, int push, Arc[] parentArcs) {
        int curr = sink;
        while (curr != source) {
            Arc arc = parentArcs[curr];
            arc.addFlow(push);
            curr = arc.getFrom();
        }

        // Atualizar supply/demand
        graph.adjustSupply(source, -push);
        graph.adjustDemand(sink, -push);
    }

    /**
     * Constrói a solução final a partir do estado do grafo.
     */
    private FlowSolution buildSolution(Graph graph, long durationNs, int iterCount) {
        List<FlowAssignment> assignments = new ArrayList<>();
        for (Arc arc : graph.getSolutionArcs()) {
            assignments.add(new FlowAssignment(
                    graph.getCluster(arc.getFrom()),
                    graph.getIncident(arc.getTo()),
                    arc.getFlow(),
                    arc.getCost()));
        }

        double totalCost = graph.getTotalCost();

        // Verificar viabilidade: toda demanda deve estar atendida
        // (supply restante é permitido, mas demanda não atendida não é)
        boolean feasible = true;
        for (int i = 0; i < graph.getNodeCount(); i++) {
            // Se net supply < 0, há demanda não atendida
            if (graph.getNetSupply(i) < 0) {
                feasible = false;
                break;
            }
        }

        SolverMetrics metrics = new SolverMetrics(
                getType(),
                iterCount,
                durationNs,
                0,
                0,
                Collections.emptyMap()
        );

        return new FlowSolution(assignments, totalCost, feasible, metrics);
    }

    @Override
    public SolverType getType() {
        return SolverType.SSP;
    }
}
