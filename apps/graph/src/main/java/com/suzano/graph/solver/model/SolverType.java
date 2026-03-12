package com.suzano.graph.solver.model;

/**
 * Tipos de algoritmos disponíveis para resolver o problema de fluxo de custo mínimo.
 */
public enum SolverType {

    /**
     * Successive Shortest Path - algoritmo iterativo que encontra caminhos
     * aumentadores de custo mínimo usando Dijkstra com potenciais.
     * Eficiente quando o fluxo total U é pequeno.
     */
    SSP,

    /**
     * Network Simplex - especialização do Simplex para redes.
     * Performance independe do fluxo total, ideal para instâncias grandes.
     */
    NETWORK_SIMPLEX,

    /**
     * Google OR-Tools - solver externo usado como referência para validação.
     * Disponível apenas em escopo de teste/benchmark.
     */
    OR_TOOLS
}
