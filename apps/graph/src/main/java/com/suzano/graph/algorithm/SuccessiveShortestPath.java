package com.suzano.graph.algorithm;

import com.suzano.graph.algorithm.Dijkstra;
import com.suzano.graph.flow.Arc;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.FlowAssignment;
import com.suzano.graph.solver.FlowSolution;
import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.SolverMetrics;
import com.suzano.graph.solver.SolverType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementação do solver Successive Shortest Path (SSP).
 * * O algoritmo busca iterativamente o caminho mais barato no grafo residual
 * para alocar recursos de clusters para focos de incêndio, minimizando o custo total.
 */
public class SuccessiveShortestPath implements MinCostFlowSolver {
        @Override
    public FlowSolution solve(Graph graph) {
        long startTime = System.nanoTime();
        int n = graph.getNodeCount();
        double[] potentials = new double[n];
        Dijkstra dijkstra = new Dijkstra(graph);

        int iterCount = 0;
        while (true) {
            iterCount++;
            
            int s = findSource(graph);
            int t = findSink(graph);
            if (s == -1 || t == -1) break;

            

            if (!dijkstra.findPath(s, t, potentials)) {
                break;
            }

            double[] dist = dijkstra.getDistances();
            for (int i = 0; i < n; i++) {
                if (dist[i] != Double.MAX_VALUE) {
                    potentials[i] += dist[i];
                }
            }

            int push = calculateBottleneck(graph, s, t, dijkstra.getParentArcs());
            augmentFlow(graph, s, t, push, dijkstra.getParentArcs());
        }

        long durationNs = System.nanoTime() - startTime;
        return buildSolution(graph, durationNs, iterCount);
    }


    private void augmentFlow(Graph graph, int s, int t, int push, Arc[] parentArc) {
        int curr = t;
        while (curr != s) {
            Arc arc = parentArc[curr];
            arc.addFlow(push);
            curr = arc.getFrom();
        }
        

        graph.adjustSupply(s, -push);
        graph.adjustDemand(t, -push);
    }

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

        boolean feasible = true;
        for (int i = 0; i < graph.getNodeCount(); i++) {
            if (graph.getNetSupply(i) != 0) {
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



/**
 * @param graph O grafo de fluxo com oferta, demanda, capacidades e custos definidos.
*/
private int findSource(Graph graph) {
    for (int i = 0; i < graph.getNodeCount(); i++) {
        if (graph.getNetSupply(i) > 0) return i;
    }
    return -1;
}

    /**
     * 
     * @return Índice de um nó com demanda negativa ou -1 caso não haja.
     */
    private int findSink(Graph graph) {
        for (int i = 0; i < graph.getNodeCount(); i++) {
            if (graph.getNetSupply(i) < 0) return i;
        }
        return -1;
    }

    private int calculateBottleneck(Graph graph, int s, int t, Arc[] parentArc) {
        int flow = Math.min(graph.getNetSupply(s), -graph.getNetSupply(t));
        int curr = t;
        while (curr != s) {
            Arc arc = parentArc[curr];
            flow = Math.min(flow, arc.getResidualCapacity());
            curr = arc.getFrom();
        }
        return flow;
    }

    public SolverType getType() {
        return SolverType.SSP;
    }
}