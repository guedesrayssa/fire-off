package com.suzano.graph;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.resource.DynamicResourceCluster;

/**
 * Representa uma aresta no grafo, conectando um nó de origem (DynamicResourceCluster) a um nó de destino (Incident).<p>
 * Cada aresta tem um custo associado, que representa o tempo de deslocamento do nó de origem até o nó de destino, ajustado pelo risco do incidente.<p></p>
 * Além disso, cada aresta tem um fluxo, que representa a quantidade de recursos alocados para atender o incidente.<p>
 * O fluxo deve ser um número inteiro e não pode exceder a quantidade de recursos disponíveis no nó de origem.<p>
 *
 */
public class Arc {

    // Nó de origem; Reflete um nó com vários recursos, ou seja, um cluster de recursos
    private final DynamicResourceCluster origin;

    // Nó de destino; Reflete um nó com vários recursos, ou seja, um cluster de recursos
    private final Incident incident;

    // Custo da aresta (tempo de deslocamento do origin até o incident - risco do incidente)
    // Você pode encontrar mais detalhes sobre o cálculo do custo na documentação do projeto
    // Arquivo: artefatos/modelagem_matematica.md
    private final double cost;

    // Fluxo da aresta (quantidade de recursos alocados para atender o incidente)
    // O fluxo deve ser um número inteiro, e deve ser menor ou igual à quantidade de recursos disponíveis no nó de origem
    private int flow;

    public Arc(DynamicResourceCluster origin, Incident incident, double cost) {
        this.origin = origin;
        this.incident = incident;
        this.cost = cost;
    }

    public DynamicResourceCluster getOrigin() {
        return origin;
    }

    public Incident getIncident() {
        return incident;
    }

    public double getCost() {
        return cost;
    }

    public int getFlow() {
        return flow;
    }

    public void setFlow(int flow) {
        if (flow < 0 || flow > origin.getResourceCount()) {
            throw new IllegalArgumentException("Fluxo deve ser um número inteiro entre 0 e a quantidade de recursos disponíveis no nó de origem.");
        }

        this.flow = flow;
    }

}
