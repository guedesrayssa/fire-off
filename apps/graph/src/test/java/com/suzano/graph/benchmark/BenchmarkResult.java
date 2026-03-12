package com.suzano.graph.benchmark;

import com.suzano.graph.solver.model.SolverMetrics;
import com.suzano.graph.solver.model.SolverType;

import java.time.Instant;
import java.util.Objects;

/**
 * Resultado da execução de um solver em uma instância de benchmark.
 */
public record BenchmarkResult(
        String instanceId,
        SolverType solverType,
        double totalCost,
        int totalFlow,
        boolean feasible,
        SolverMetrics metrics,
        Instant timestamp
) {
    public BenchmarkResult {
        Objects.requireNonNull(instanceId, "instanceId não pode ser nulo");
        Objects.requireNonNull(solverType, "solverType não pode ser nulo");
        Objects.requireNonNull(metrics, "metrics não pode ser nulo");
        Objects.requireNonNull(timestamp, "timestamp não pode ser nulo");
    }

    /**
     * Construtor conveniente que usa timestamp atual.
     */
    public static BenchmarkResult of(
            String instanceId,
            SolverType solverType,
            double totalCost,
            int totalFlow,
            boolean feasible,
            SolverMetrics metrics
    ) {
        return new BenchmarkResult(
                instanceId, solverType, totalCost, totalFlow, feasible, metrics, Instant.now()
        );
    }

    /**
     * Tempo de execução em milissegundos.
     */
    public double executionTimeMs() {
        return metrics.executionTimeMillis();
    }
}
