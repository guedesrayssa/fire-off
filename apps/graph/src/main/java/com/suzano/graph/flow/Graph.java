package com.suzano.graph.flow;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.resource.DynamicResourceCluster;

import java.util.*;

/**
 * Grafo bipartido para o problema de Fluxo de Custo Mínimo (Min-Cost Flow).
 * <p>
 * Estrutura do grafo:
 * <ul>
 *   <li>Lado esquerdo (nós de oferta): Clusters de recursos (índices 0 a numClusters-1)</li>
 *   <li>Lado direito (nós de demanda): Incidentes (índices numClusters a nodeCount-1)</li>
 * </ul>
 * <p>
 * Implementação usa lista de adjacência com ArrayList para eficiência nos algoritmos
 * SSP (Successive Shortest Path) e Network Simplex:
 * <ul>
 *   <li>Iteração sobre vizinhos: O(grau do nó)</li>
 *   <li>Espaço: O(V + E) ao invés de O(V²) da matriz de adjacência</li>
 *   <li>Melhor localidade de cache que LinkedList</li>
 * </ul>
 *
 * @see Arc
 */
public class Graph {

    // Número total de nós no grafo
    private final int nodeCount;

    // Número de clusters (nós de oferta)
    private final int numClusters;

    // Lista de adjacência: adjacencyList.get(i) contém todos os arcos saindo do nó i
    private final List<List<Arc>> adjacencyList;

    // Mapeamento bidirecional entre entidades de domínio e índices
    private final Map<DynamicResourceCluster, Integer> clusterToIndex;
    private final Map<Incident, Integer> incidentToIndex;
    private final List<DynamicResourceCluster> indexToCluster;
    private final List<Incident> indexToIncident;

    // Lista de todos os arcos (útil para Network Simplex e iterações globais)
    private final List<Arc> allArcs;

    // Oferta de cada nó de cluster (quantidade de recursos disponíveis)
    private final int[] supply;

    // Demanda de cada nó de incidente (quantidade de recursos necessários)
    private final int[] demand;

    // Valores originais de supply/demand para reset
    private int[] originalSupply;
    private int[] originalDemand;

    /**
     * Constrói um grafo bipartido a partir das listas de clusters e incidentes.
     *
     * @param clusters  lista de clusters de recursos (nós de oferta)
     * @param incidents lista de incidentes (nós de demanda)
     */
    public Graph(List<DynamicResourceCluster> clusters, List<Incident> incidents) {
        this.numClusters = clusters.size();
        this.nodeCount = clusters.size() + incidents.size();

        // Inicializar lista de adjacência
        this.adjacencyList = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            adjacencyList.add(new ArrayList<>());
        }

        // Inicializar mapeamentos
        this.clusterToIndex = new HashMap<>();
        this.incidentToIndex = new HashMap<>();
        this.indexToCluster = new ArrayList<>(clusters.size());
        this.indexToIncident = new ArrayList<>(incidents.size());

        // Mapear clusters para índices 0 a numClusters-1
        for (int i = 0; i < clusters.size(); i++) {
            DynamicResourceCluster cluster = clusters.get(i);
            clusterToIndex.put(cluster, i);
            indexToCluster.add(cluster);
        }

        // Mapear incidentes para índices numClusters a nodeCount-1
        for (int i = 0; i < incidents.size(); i++) {
            Incident incident = incidents.get(i);
            int index = numClusters + i;
            incidentToIndex.put(incident, index);
            indexToIncident.add(incident);
        }

        this.allArcs = new ArrayList<>();
        this.supply = new int[nodeCount];
        this.demand = new int[nodeCount];
    }

    /**
     * Adiciona um arco do cluster para o incidente com custo e capacidade especificados.
     * Também cria automaticamente o arco reverso para o grafo residual.
     *
     * @param cluster  cluster de origem
     * @param incident incidente de destino
     * @param cost     custo unitário (c_{i,j,t})
     * @param capacity capacidade máxima (recursos disponíveis no cluster)
     * @return o arco criado
     * @throws IllegalArgumentException se cluster ou incident não existir no grafo
     */
    public Arc addArc(DynamicResourceCluster cluster, Incident incident, double cost, int capacity) {
        Integer fromIndex = clusterToIndex.get(cluster);
        Integer toIndex = incidentToIndex.get(incident);

        if (fromIndex == null) {
            throw new IllegalArgumentException("Cluster não encontrado no grafo: " + cluster);
        }
        if (toIndex == null) {
            throw new IllegalArgumentException("Incidente não encontrado no grafo: " + incident);
        }

        return addArc(fromIndex, toIndex, cost, capacity, cluster, incident);
    }

    /**
     * Adiciona um arco usando índices diretamente.
     * Cria automaticamente o arco reverso para o grafo residual.
     *
     * @param from     índice do nó de origem
     * @param to       índice do nó de destino
     * @param cost     custo unitário
     * @param capacity capacidade máxima
     * @return o arco criado
     */
    public Arc addArc(int from, int to, double cost, int capacity) {
        DynamicResourceCluster cluster = from < numClusters ? indexToCluster.get(from) : null;
        Incident incident = to >= numClusters ? indexToIncident.get(to - numClusters) : null;
        return addArc(from, to, cost, capacity, cluster, incident);
    }

    private Arc addArc(int from, int to, double cost, int capacity,
                       DynamicResourceCluster cluster, Incident incident) {
        validateNodeIndex(from);
        validateNodeIndex(to);

        // Criar arco direto (cluster -> incident)
        Arc forward = new Arc(from, to, cost, capacity, cluster, incident);

        // Criar arco reverso (incident -> cluster) com custo negativo e capacidade 0
        // O arco reverso permite "desfazer" alocações no grafo residual
        Arc reverse = new Arc(to, from, -cost, 0);

        // Conectar os arcos
        forward.setReverse(reverse);
        reverse.setReverse(forward);

        // Adicionar à lista de adjacência
        adjacencyList.get(from).add(forward);
        adjacencyList.get(to).add(reverse);

        // Adicionar apenas o arco direto à lista global
        allArcs.add(forward);

        return forward;
    }

    /**
     * Define a oferta (supply) de um nó de cluster.
     * Oferta representa a quantidade de recursos disponíveis para envio.
     *
     * @param cluster cluster de recursos
     * @param supply  quantidade disponível (deve ser >= 0)
     */
    public void setSupply(DynamicResourceCluster cluster, int supply) {
        Integer index = clusterToIndex.get(cluster);
        if (index == null) {
            throw new IllegalArgumentException("Cluster não encontrado: " + cluster);
        }
        if (supply < 0) {
            throw new IllegalArgumentException("Supply não pode ser negativo: " + supply);
        }
        this.supply[index] = supply;
    }

    /**
     * Define a demanda de um nó de incidente.
     * Demanda representa a quantidade mínima de recursos necessários.
     *
     * @param incident incidente
     * @param demand   quantidade necessária (deve ser >= 0)
     */
    public void setDemand(Incident incident, int demand) {
        Integer index = incidentToIndex.get(incident);
        if (index == null) {
            throw new IllegalArgumentException("Incidente não encontrado: " + incident);
        }
        if (demand < 0) {
            throw new IllegalArgumentException("Demand não pode ser negativo: " + demand);
        }
        this.demand[index] = demand;
    }

    /**
     * Retorna todos os arcos saindo de um nó (incluindo arcos reversos).
     * Usado pelo algoritmo de Dijkstra no SSP.
     *
     * @param nodeIndex índice do nó
     * @return lista imutável de arcos saindo do nó
     */
    public List<Arc> getOutgoingArcs(int nodeIndex) {
        validateNodeIndex(nodeIndex);
        return Collections.unmodifiableList(adjacencyList.get(nodeIndex));
    }

    /**
     * Retorna todos os arcos saindo de um nó que têm capacidade residual.
     * Útil para construir o grafo residual durante execução dos algoritmos.
     *
     * @param nodeIndex índice do nó
     * @return lista de arcos com capacidade residual > 0
     */
    public List<Arc> getResidualArcs(int nodeIndex) {
        validateNodeIndex(nodeIndex);
        List<Arc> residual = new ArrayList<>();
        for (Arc arc : adjacencyList.get(nodeIndex)) {
            if (arc.hasResidualCapacity()) {
                residual.add(arc);
            }
        }
        return residual;
    }

    /**
     * Retorna todos os arcos diretos do grafo (sem arcos reversos).
     * Útil para Network Simplex e para extrair a solução final.
     *
     * @return lista imutável de todos os arcos diretos
     */
    public List<Arc> getAllArcs() {
        return Collections.unmodifiableList(allArcs);
    }

    /**
     * Retorna apenas os arcos com fluxo positivo (alocações realizadas).
     * Usado para extrair a solução após execução do algoritmo.
     *
     * @return lista de arcos que fazem parte da solução
     */
    public List<Arc> getSolutionArcs() {
        List<Arc> solution = new ArrayList<>();
        for (Arc arc : allArcs) {
            if (arc.getFlow() > 0) {
                solution.add(arc);
            }
        }
        return solution;
    }

    /**
     * Calcula o custo total da solução atual (soma de custo * fluxo para cada arco).
     *
     * @return custo total da alocação
     */
    public double getTotalCost() {
        double total = 0;
        for (Arc arc : allArcs) {
            total += arc.getCost() * arc.getFlow();
        }
        return total;
    }

    /**
     * Reseta todos os fluxos para zero.
     * Útil para re-executar algoritmos com novos parâmetros.
     */
    public void resetFlows() {
        for (Arc arc : allArcs) {
            arc.setFlow(0);
            arc.getReverse().setFlow(0);
        }
    }

    /**
     * Salva o estado atual de supply/demand como estado original.
     * Deve ser chamado após configurar o grafo e antes de executar solvers.
     */
    public void saveOriginalState() {
        this.originalSupply = Arrays.copyOf(supply, supply.length);
        this.originalDemand = Arrays.copyOf(demand, demand.length);
    }

    /**
     * Reseta completamente o grafo para o estado original.
     * Restaura fluxos, supply e demand para valores iniciais.
     */
    public void fullReset() {
        resetFlows();
        if (originalSupply != null) {
            System.arraycopy(originalSupply, 0, supply, 0, supply.length);
        }
        if (originalDemand != null) {
            System.arraycopy(originalDemand, 0, demand, 0, demand.length);
        }
    }

    public int getNodeCount() {
        return nodeCount;
    }

    public int getNumClusters() {
        return numClusters;
    }

    public int getNumIncidents() {
        return nodeCount - numClusters;
    }

    public int getArcCount() {
        return allArcs.size();
    }

    public int getSupply(int nodeIndex) {
        validateNodeIndex(nodeIndex);
        return supply[nodeIndex];
    }

    public int getDemand(int nodeIndex) {
        validateNodeIndex(nodeIndex);
        return demand[nodeIndex];
    }

    /**
     * Retorna o net supply de um nó (supply - demand).
     * Positivo para nós de oferta, negativo para nós de demanda.
     */
    public int getNetSupply(int nodeIndex) {
        return supply[nodeIndex] - demand[nodeIndex];
    }

    public int getClusterIndex(DynamicResourceCluster cluster) {
        Integer index = clusterToIndex.get(cluster);
        if (index == null) {
            throw new IllegalArgumentException("Cluster não encontrado: " + cluster);
        }
        return index;
    }

    public int getIncidentIndex(Incident incident) {
        Integer index = incidentToIndex.get(incident);
        if (index == null) {
            throw new IllegalArgumentException("Incidente não encontrado: " + incident);
        }
        return index;
    }

    public DynamicResourceCluster getCluster(int index) {
        if (index < 0 || index >= numClusters) {
            throw new IndexOutOfBoundsException(
                    "Índice de cluster inválido: " + index + ". Deve estar entre 0 e " + (numClusters - 1));
        }
        return indexToCluster.get(index);
    }

    public Incident getIncident(int index) {
        int adjustedIndex = index - numClusters;
        if (adjustedIndex < 0 || adjustedIndex >= indexToIncident.size()) {
            throw new IndexOutOfBoundsException(
                    "Índice de incidente inválido: " + index +
                            ". Deve estar entre " + numClusters + " e " + (nodeCount - 1));
        }
        return indexToIncident.get(adjustedIndex);
    }

    /**
     * Verifica se um índice corresponde a um nó de cluster (oferta).
     */
    public boolean isClusterNode(int index) {
        return index >= 0 && index < numClusters;
    }

    /**
     * Verifica se um índice corresponde a um nó de incidente (demanda).
     */
    public boolean isIncidentNode(int index) {
        return index >= numClusters && index < nodeCount;
    }

    private void validateNodeIndex(int index) {
        if (index < 0 || index >= nodeCount) {
            throw new IndexOutOfBoundsException(
                    "Índice de nó inválido: " + index + ". Deve estar entre 0 e " + (nodeCount - 1));
        }
    }

    @Override
    public String toString() {
        return String.format("Graph[nodes=%d (clusters=%d, incidents=%d), arcs=%d]",
                nodeCount, numClusters, getNumIncidents(), allArcs.size());
    }

    /**
     * Ajusta a oferta de um nó de cluster (delta pode ser negativo).
     * A validação de sinal é feita pelo chamador.
     */
    public void adjustSupply(int nodeIndex, int delta) {
        validateNodeIndex(nodeIndex);
        supply[nodeIndex] += delta;
    }

    /**
     * Ajusta a demanda de um nó de incidente (delta pode ser negativo).
     */
    public void adjustDemand(int nodeIndex, int delta) {
        validateNodeIndex(nodeIndex);
        demand[nodeIndex] += delta;
    }
}
