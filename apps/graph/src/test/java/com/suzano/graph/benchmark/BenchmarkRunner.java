package com.suzano.graph.benchmark;

import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.SolverType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Orquestra a execução de benchmarks comparativos entre diferentes solvers.
 * <p>
 * Para cada instância, executa todos os solvers configurados e valida que
 * os custos obtidos são equivalentes (dentro de uma tolerância).
 */
public class BenchmarkRunner {

    private static final double DEFAULT_COST_TOLERANCE = 1e-6;

    private final Map<SolverType, Supplier<MinCostFlowSolver>> solverFactories;
    private final double costTolerance;
    private final SolverType referenceSolver;

    /**
     * Cria um runner com os solvers especificados.
     *
     * @param solverFactories mapa de tipo de solver para factory de criação
     * @param referenceSolver solver usado como referência para validação
     * @param costTolerance   tolerância para comparação de custos
     */
    public BenchmarkRunner(
            Map<SolverType, Supplier<MinCostFlowSolver>> solverFactories,
            SolverType referenceSolver,
            double costTolerance
    ) {
        this.solverFactories = Objects.requireNonNull(solverFactories, "solverFactories não pode ser nulo");
        this.referenceSolver = Objects.requireNonNull(referenceSolver, "referenceSolver não pode ser nulo");
        this.costTolerance = costTolerance;

        if (!solverFactories.containsKey(referenceSolver)) {
            throw new IllegalArgumentException("referenceSolver deve estar presente em solverFactories");
        }
    }

    /**
     * Cria um runner com tolerância padrão (10^-6).
     */
    public BenchmarkRunner(Map<SolverType, Supplier<MinCostFlowSolver>> solverFactories, SolverType referenceSolver) {
        this(solverFactories, referenceSolver, DEFAULT_COST_TOLERANCE);
    }

    /**
     * Executa benchmarks para uma lista de instâncias.
     *
     * @param instances instâncias a executar
     * @return resultados de todos os solvers para todas as instâncias
     */
    public List<BenchmarkResult> run(List<BenchmarkInstance> instances) {
        var results = new ArrayList<BenchmarkResult>();

        for (var instance : instances) {
            results.addAll(runInstance(instance));
        }

        return results;
    }

    /**
     * Executa benchmarks para uma única instância.
     *
     * @param instance instância a executar
     * @return resultados de todos os solvers para esta instância
     */
    public List<BenchmarkResult> runInstance(BenchmarkInstance instance) {
        var results = new ArrayList<BenchmarkResult>();

        // Primeiro executar o solver de referência
        var referenceSolution = runSolver(instance, referenceSolver);
        results.add(referenceSolution);

        // Depois executar os outros solvers e validar
        for (var solverType : solverFactories.keySet()) {
            if (solverType == referenceSolver) {
                continue;
            }

            var result = runSolver(instance, solverType);
            results.add(result);

            // Validar corretude se ambas soluções são viáveis
            if (referenceSolution.feasible() && result.feasible()) {
                validateCosts(instance.id(), referenceSolution, result);
            }
        }

        return results;
    }

    private BenchmarkResult runSolver(BenchmarkInstance instance, SolverType solverType) {
        // Reset do grafo para garantir estado limpo entre solvers
        instance.graph().fullReset();

        var solver = solverFactories.get(solverType).get();
        FlowSolution solution = solver.solve(instance.graph());

        return BenchmarkResult.of(
                instance.id(),
                solverType,
                solution.totalCost(),
                solution.totalFlow(),
                solution.feasible(),
                solution.metrics()
        );
    }

    private void validateCosts(String instanceId, BenchmarkResult reference, BenchmarkResult other) {
        double diff = Math.abs(reference.totalCost() - other.totalCost());

        if (diff > costTolerance) {
            throw new AssertionError(String.format(
                    "Diferença de custo excede tolerância para instância %s: " +
                            "%s=%.6f, %s=%.6f, diff=%.6f, tolerance=%.6f",
                    instanceId,
                    reference.solverType(), reference.totalCost(),
                    other.solverType(), other.totalCost(),
                    diff, costTolerance
            ));
        }
    }

    /**
     * Retorna a tolerância de custo configurada.
     */
    public double getCostTolerance() {
        return costTolerance;
    }

    /**
     * Retorna o solver de referência.
     */
    public SolverType getReferenceSolver() {
        return referenceSolver;
    }
}
