package com.suzano.graph.solver.impl.ssp;

import com.suzano.graph.flow.Arc;
import com.suzano.graph.flow.Graph;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Algoritmo de Dijkstra customizado para Redes de Fluxo.
 * Utiliza potenciais de nós para garantir custos não-negativos e
 * opera apenas sobre arestas com capacidade residual positiva.
 */
public class Dijkstra {
    private final Graph graph;
    private final double[] dist;
    private final Arc[] parentArc;
    private static final double INF = Double.MAX_VALUE;

    public Dijkstra(Graph graph) {
        this.graph = graph;
        int n = graph.getNodeCount();
        this.dist = new double[n];
        this.parentArc = new Arc[n];
    }

    /**
     * Encontra o caminho mais curto entre s e t usando custos reduzidos.
     * @param s Nó de origem
     * @param t Nó de destino
     * @param potentials Array de potenciais h(u) atuais do solver
     * @return true se um caminho foi encontrado, false caso contrário
     */
    public boolean findPath(int s, int t, double[] potentials) {
        Arrays.fill(dist, INF);
        Arrays.fill(parentArc, null);
        

        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.distance));
        
        dist[s] = 0;
        pq.add(new NodeDistance(s, 0));

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            int u = current.node;

            if (current.distance > dist[u]) continue;
            

            for (Arc arc : graph.getOutgoingArcs(u)) {
                if (arc.hasResidualCapacity()) {
                    int v = arc.getTo();
                    
                    // Cálculo do Custo Reduzido: cost_h = cost(u,v) + h(u) - h(v)
                    double reducedCost = arc.getCost() + potentials[u] - potentials[v];
                    
                    // Tratamento de precisão para evitar valores negativos por erro de float
                    if (reducedCost < 0) reducedCost = 0;

                    if (dist[v] > dist[u] + reducedCost) {
                        dist[v] = dist[u] + reducedCost;
                        parentArc[v] = arc;
                        pq.add(new NodeDistance(v, dist[v]));
                    }
                }
            }
        }

        return dist[t] != INF;
    }

    /**
     * Retorna os custos mínimos encontrados para cada nó.
     * @return Array com os custos mínimos
     */
    public double[] getDistances() {
        return dist;
    }

    /**
     * Retorna os arcos pais encontrados para cada nó.
     * @return Array com os arcos pais
     */
    public Arc[] getParentArcs() {
        return parentArc;
    }

    /**
     *@return Representa um par (nó, distância) para uso na PriorityQueue.
     */
    private record NodeDistance(int node, double distance) {}
}