package com.suzano.graph.flow;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.resource.DynamicResourceCluster;

/**
 * Representa uma aresta no grafo de fluxo, conectando um nó de origem a um nó de destino.
 * <p>
 * A aresta possui índices inteiros (from, to) para eficiência nos algoritmos de fluxo,
 * além de referências opcionais às entidades de domínio para rastreabilidade.
 * <p>
 * Para suportar o grafo residual em algoritmos de Min-Cost Flow (SSP, Network Simplex),
 * cada aresta mantém uma referência ao seu arco reverso.
 */
public class Arc {

    // Índices dos nós no grafo (usados pelos algoritmos de fluxo)
    private final int from;
    private final int to;

    // Custo unitário da aresta (c_{i,j,t} = α·T̂ + β·(1-R̂))
    private final double cost;

    // Capacidade máxima da aresta (quantidade de recursos disponíveis)
    private final int capacity;

    // Fluxo atual passando pela aresta
    private int flow;

    // Referência ao arco reverso (para grafo residual)
    private Arc reverse;

    // Referências às entidades de domínio
    private final DynamicResourceCluster cluster;
    private final Incident incident;

    /**
     * Construtor completo para arcos do grafo de fluxo.
     *
     * @param from     índice do nó de origem
     * @param to       índice do nó de destino
     * @param cost     custo unitário de fluxo
     * @param capacity capacidade máxima da aresta
     * @param cluster  cluster de recursos de origem (pode ser null para arcos reversos)
     * @param incident incidente de destino (pode ser null para arcos reversos)
     */
    public Arc(int from, int to, double cost, int capacity,
               DynamicResourceCluster cluster, Incident incident) {
        this.from = from;
        this.to = to;
        this.cost = cost;
        this.capacity = capacity;
        this.cluster = cluster;
        this.incident = incident;
        this.flow = 0;
    }

    /**
     * Construtor simplificado para arcos sem referência às entidades de domínio.
     * Útil para arcos reversos do grafo residual.
     */
    public Arc(int from, int to, double cost, int capacity) {
        this(from, to, cost, capacity, null, null);
    }

    /**
     * Retorna a capacidade residual disponível nesta aresta.
     * Para arcos diretos: capacity - flow
     * Para arcos reversos: flow do arco direto (permite "desfazer" alocações)
     */
    public int getResidualCapacity() {
        return capacity - flow;
    }

    /**
     * Adiciona fluxo a esta aresta e subtrai do arco reverso.
     * Usado pelos algoritmos SSP e Network Simplex para enviar fluxo.
     * <p>
     * Para arcos reversos, o fluxo pode ser negativo - isso representa o
     * "crédito" de cancelamento disponível do fluxo enviado pelo arco direto.
     *
     * @param delta quantidade de fluxo a adicionar
     * @throws IllegalArgumentException se o fluxo resultante exceder a capacidade residual
     */
    public void addFlow(int delta) {
        if (delta > getResidualCapacity()) {
            throw new IllegalArgumentException(
                    "Fluxo excede capacidade residual. Residual: " + getResidualCapacity() +
                            ", delta: " + delta);
        }

        this.flow += delta;
        if (this.reverse != null) {
            this.reverse.flow -= delta;
        }
    }

    /**
     * Verifica se esta aresta tem capacidade residual para enviar mais fluxo.
     */
    public boolean hasResidualCapacity() {
        return getResidualCapacity() > 0;
    }

    /**
     * Verifica se este é um arco reverso (capacidade 0, usado para desfazer fluxo).
     */
    public boolean isReverseArc() {
        return capacity == 0 && cluster == null;
    }

    /**
     * Retorna o nó oposto ao nó informado nesta aresta.
     * <p>
     * Útil para navegar pela árvore geradora sem precisar verificar
     * explicitamente qual extremo é origem e qual é destino.
     *
     * @param node índice do nó de referência (deve ser {@code from} ou {@code to})
     * @return índice do nó oposto
     * @throws IllegalArgumentException se {@code node} não for nenhum dos extremos desta aresta
     */
    public int other(int node) {
        if (node == from) return to;
        if (node == to) return from;
        throw new IllegalArgumentException(
                "Nó " + node + " não pertence a este arco " + this);
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    public double getCost() {
        return cost;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getFlow() {
        return flow;
    }

    public void setFlow(int flow) {
        if (flow < 0 || flow > capacity) {
            throw new IllegalArgumentException(
                    "Fluxo deve estar entre 0 e " + capacity + ". Recebido: " + flow);
        }
        this.flow = flow;
    }

    public Arc getReverse() {
        return reverse;
    }

    public void setReverse(Arc reverse) {
        this.reverse = reverse;
    }

    public DynamicResourceCluster getCluster() {
        return cluster;
    }

    public Incident getIncident() {
        return incident;
    }

    @Override
    public String toString() {
        return String.format("Arc[%d -> %d, cost=%.2f, flow=%d/%d%s]",
                from, to, cost, flow, capacity,
                isReverseArc() ? " (reverse)" : "");
    }
}
