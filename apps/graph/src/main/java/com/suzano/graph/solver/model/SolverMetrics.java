package com.suzano.graph.solver.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Métricas de execução coletadas durante a resolução do problema de fluxo.
 *
 * @param solverType         tipo do solver que gerou estas métricas
 * @param iterations         número de iterações até convergência
 * @param executionTimeNanos tempo total de execução em nanosegundos
 * @param dijkstraCalls      chamadas ao algoritmo de Dijkstra (específico do SSP)
 * @param pivotOperations    operações de pivoteamento (específico do Network Simplex)
 * @param extra              dados adicionais para extensibilidade futura
 */
public record SolverMetrics(
        SolverType solverType,
        int iterations,
        long executionTimeNanos,
        int dijkstraCalls,
        int pivotOperations,
        Map<String, Object> extra
) {

    /**
     * Construtor com validação.
     */
    public SolverMetrics {
        Objects.requireNonNull(solverType, "solverType não pode ser nulo");
        if (iterations < 0) {
            throw new IllegalArgumentException("iterations não pode ser negativo: " + iterations);
        }
        if (executionTimeNanos < 0) {
            throw new IllegalArgumentException("executionTimeNanos não pode ser negativo: " + executionTimeNanos);
        }
        if (dijkstraCalls < 0) {
            throw new IllegalArgumentException("dijkstraCalls não pode ser negativo: " + dijkstraCalls);
        }
        if (pivotOperations < 0) {
            throw new IllegalArgumentException("pivotOperations não pode ser negativo: " + pivotOperations);
        }
        extra = extra != null ? Collections.unmodifiableMap(new HashMap<>(extra)) : Collections.emptyMap();
    }

    /**
     * Retorna o tempo de execução em milissegundos.
     *
     * @return tempo de execução em ms
     */
    public double executionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }

    /**
     * Retorna o tempo de execução em segundos.
     *
     * @return tempo de execução em segundos
     */
    public double executionTimeSeconds() {
        return executionTimeMillis() / 1_000.0; // 1000 ms = 1 s
    }

    /**
     * Cria um builder para construção fluente de SolverMetrics.
     *
     * @param solverType tipo do solver
     * @return novo builder
     */
    public static Builder builder(SolverType solverType) {
        return new Builder(solverType);
    }

    /**
     * Builder para construção fluente de SolverMetrics.
     */
    public static final class Builder {
        private final SolverType solverType;
        private int iterations;
        private long executionTimeNanos;
        private int dijkstraCalls;
        private int pivotOperations;
        private final Map<String, Object> extra;

        private Builder(SolverType solverType) {
            this.solverType = Objects.requireNonNull(solverType, "solverType não pode ser nulo");
            this.extra = new HashMap<>();
        }

        public Builder iterations(int iterations) {
            this.iterations = iterations;
            return this;
        }

        public Builder executionTimeNanos(long executionTimeNanos) {
            this.executionTimeNanos = executionTimeNanos;
            return this;
        }

        public Builder dijkstraCalls(int dijkstraCalls) {
            this.dijkstraCalls = dijkstraCalls;
            return this;
        }

        public Builder pivotOperations(int pivotOperations) {
            this.pivotOperations = pivotOperations;
            return this;
        }

        public Builder extra(String key, Object value) {
            this.extra.put(key, value);
            return this;
        }

        public Builder extra(Map<String, Object> extra) {
            if (extra != null) {
                this.extra.putAll(extra);
            }
            return this;
        }

        public SolverMetrics build() {
            return new SolverMetrics(
                    solverType,
                    iterations,
                    executionTimeNanos,
                    dijkstraCalls,
                    pivotOperations,
                    extra
            );
        }
    }
}
