package com.suzano.graph.solver.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Resultado da execução de um algoritmo de fluxo de custo mínimo.
 *
 * @param assignments lista de alocações (recursos alocados de clusters para incidentes)
 * @param totalCost   custo total da solução (soma dos custos de todas as alocações)
 * @param feasible    indica se a solução é viável (toda demanda foi atendida)
 * @param metrics     métricas de execução do algoritmo
 */
public record FlowSolution(
        List<FlowAssignment> assignments,
        double totalCost,
        boolean feasible,
        SolverMetrics metrics
) {

    /**
     * Construtor com validação.
     */
    public FlowSolution {
        Objects.requireNonNull(assignments, "assignments não pode ser nulo");
        Objects.requireNonNull(metrics, "metrics não pode ser nulo");
        if (totalCost < 0) {
            throw new IllegalArgumentException("totalCost não pode ser negativo: " + totalCost);
        }
        assignments = Collections.unmodifiableList(List.copyOf(assignments));
    }

    /**
     * Retorna o fluxo total alocado (soma de todas as alocações).
     *
     * @return fluxo total
     */
    public int totalFlow() {
        return assignments.stream()
                .mapToInt(FlowAssignment::flow)
                .sum();
    }

    /**
     * Retorna o número de alocações na solução.
     *
     * @return quantidade de alocações
     */
    public int assignmentCount() {
        return assignments.size();
    }

    /**
     * Verifica se a solução está vazia (nenhuma alocação).
     *
     * @return true se não há alocações
     */
    public boolean isEmpty() {
        return assignments.isEmpty();
    }

    /**
     * Cria uma solução vazia indicando problema inviável.
     *
     * @param metrics métricas de execução
     * @return solução inviável vazia
     */
    public static FlowSolution infeasible(SolverMetrics metrics) {
        return new FlowSolution(List.of(), 0.0, false, metrics);
    }

    /**
     * Cria um builder para construção fluente de FlowSolution.
     *
     * @return novo builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder para construção fluente de FlowSolution.
     */
    public static final class Builder {
        private List<FlowAssignment> assignments = List.of();
        private double totalCost;
        private boolean feasible = true;
        private SolverMetrics metrics;

        private Builder() {
        }

        public Builder assignments(List<FlowAssignment> assignments) {
            this.assignments = assignments;
            return this;
        }

        public Builder totalCost(double totalCost) {
            this.totalCost = totalCost;
            return this;
        }

        public Builder feasible(boolean feasible) {
            this.feasible = feasible;
            return this;
        }

        public Builder metrics(SolverMetrics metrics) {
            this.metrics = metrics;
            return this;
        }

        public FlowSolution build() {
            Objects.requireNonNull(metrics, "metrics deve ser definido antes de build()");
            return new FlowSolution(assignments, totalCost, feasible, metrics);
        }
    }
}
