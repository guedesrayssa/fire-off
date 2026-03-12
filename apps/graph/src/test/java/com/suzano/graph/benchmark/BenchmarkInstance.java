package com.suzano.graph.benchmark;

import com.suzano.graph.flow.Graph;

import java.util.Objects;

/**
 * Representa uma instância de benchmark.
 * Contém o grafo construído e metadados para rastreabilidade.
 */
public record BenchmarkInstance(
        String id,
        Graph graph,
        InstanceConfig config,
        int expectedTotalFlow
) {
    public BenchmarkInstance {
        Objects.requireNonNull(id, "id não pode ser nulo");
        Objects.requireNonNull(graph, "graph não pode ser nulo");
        Objects.requireNonNull(config, "config não pode ser nulo");
        if (expectedTotalFlow < 0) {
            throw new IllegalArgumentException("expectedTotalFlow deve ser >= 0");
        }
    }

    /**
     * Configuração usada para gerar a instância.
     * Permite reprodutibilidade dos benchmarks.
     */
    public record InstanceConfig(
            int numClusters,
            int numResourceTypes,
            int numIncidents,
            int targetFlow,
            long seed
    ) {
        public InstanceConfig {
            if (numClusters <= 0) throw new IllegalArgumentException("numClusters deve ser > 0");
            if (numResourceTypes <= 0) throw new IllegalArgumentException("numResourceTypes deve ser > 0");
            if (numIncidents <= 0) throw new IllegalArgumentException("numIncidents deve ser > 0");
            if (targetFlow <= 0) throw new IllegalArgumentException("targetFlow deve ser > 0");
        }

        public String toKey() {
            return String.format("c%d_t%d_i%d_f%d", numClusters, numResourceTypes, numIncidents, targetFlow);
        }
    }
}
