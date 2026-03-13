package com.suzano.graph.solver.impl.ssp;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import com.suzano.graph.flow.Arc;
import com.suzano.graph.flow.Graph;

/**
 * Algoritmo de Dijkstra customizado para Redes de Fluxo.
 * <p>
 * Suporta multi-source: inicia de múltiplos nós fonte simultaneamente,
 * encontrando o caminho mais curto de QUALQUER fonte para QUALQUER destino.
 * <p>
 * Utiliza potenciais de nós (técnica de Johnson) para garantir custos reduzidos
 * não-negativos, permitindo uso de Dijkstra mesmo com arcos reversos de custo negativo.
 * <p>
 * Complexidade: O((V + E) × log V) com heap binário.
 */
public class Dijkstra {
    private final Graph graph;
    private final double[] dist;
    private final Arc[] parentArc;
    private final int[] sourceNode;  // Qual source originou o caminho para cada nó
    private static final double INF = Double.MAX_VALUE;

    public Dijkstra(Graph graph) {
        this.graph = graph;
        int n = graph.getNodeCount();
        this.dist = new double[n];
        this.parentArc = new Arc[n];
        this.sourceNode = new int[n];
    }

    /**
     * Calcula distâncias mínimas a partir de MÚLTIPLOS nós fonte simultaneamente.
     * Isso permite encontrar o caminho mais curto de qualquer fonte para qualquer destino.
     *
     * @param sources    Lista de nós fonte (todos com supply > 0)
     * @param potentials Array de potenciais π(v) atuais
     */
    public void computeDistancesFromSources(List<Integer> sources, double[] potentials) {
        Arrays.fill(dist, INF);
        Arrays.fill(parentArc, null);
        Arrays.fill(sourceNode, -1);

        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(
                Comparator.comparingDouble(nd -> nd.distance));

        // Inicializar todos os sources com distância 0
        for (int source : sources) {
            dist[source] = 0;
            sourceNode[source] = source;
            pq.add(new NodeDistance(source, 0));
        }

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            int u = current.node;

            // Skip se já encontramos caminho mais curto
            if (current.distance > dist[u]) continue;

            for (Arc arc : graph.getOutgoingArcs(u)) {
                if (arc.hasResidualCapacity()) {
                    int v = arc.getTo();

                    // Custo reduzido: c'(u,v) = c(u,v) + π(u) - π(v)
                    double reducedCost = arc.getCost() + potentials[u] - potentials[v];

                    // Tratamento de precisão numérica
                    if (reducedCost < 0) reducedCost = 0;

                    if (dist[v] > dist[u] + reducedCost) {
                        dist[v] = dist[u] + reducedCost;
                        parentArc[v] = arc;
                        sourceNode[v] = sourceNode[u];  // Propagar qual source originou
                        pq.add(new NodeDistance(v, dist[v]));
                    }
                }
            }
        }
    }

    /**
     * Retorna qual source originou o caminho mais curto para um nó.
     *
     * @param node Índice do nó
     * @return Índice do source que originou o caminho, ou -1 se não alcançável
     */
    public int getSourceFor(int node) {
        return sourceNode[node];
    }

    /**
     * Verifica se um nó é alcançável a partir de algum source.
     *
     * @param node Índice do nó
     * @return true se o nó foi alcançado
     */
    public boolean isReachable(int node) {
        return dist[node] != INF;
    }

    /**
     * Retorna a distância até um nó específico.
     *
     * @param node Índice do nó
     * @return Distância (INF se não alcançável)
     */
    public double getDistance(int node) {
        return dist[node];
    }

    /**
     * Retorna todas as distâncias calculadas.
     *
     * @return Array com distâncias para cada nó
     */
    public double[] getDistances() {
        return dist;
    }

    /**
     * Retorna os arcos predecessores para reconstruir caminhos.
     *
     * @return Array de arcos predecessores
     */
    public Arc[] getParentArcs() {
        return parentArc;
    }

    /**
     * Par (nó, distância) para uso na PriorityQueue.
     */
    private record NodeDistance(int node, double distance) {}
}
