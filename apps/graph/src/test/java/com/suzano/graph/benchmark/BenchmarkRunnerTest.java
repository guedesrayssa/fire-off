package com.suzano.graph.benchmark;

import com.suzano.graph.benchmark.BenchmarkInstance.InstanceConfig;
import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.impl.networksimplex.NetworkSimplex;
import com.suzano.graph.solver.impl.ortools.OrToolsMinCostFlowSolver;
import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BenchmarkRunner")
class BenchmarkRunnerTest {

    private BenchmarkInstanceGenerator generator;
    private Map<SolverType, Supplier<MinCostFlowSolver>> solverFactories;

    @BeforeEach
    void setUp() {
        generator = new BenchmarkInstanceGenerator();
        solverFactories = Map.of(
                SolverType.OR_TOOLS, OrToolsMinCostFlowSolver::new,
                SolverType.NETWORK_SIMPLEX, NetworkSimplex::new
        );
    }

    @Test
    @DisplayName("deve executar todos os solvers para uma instância")
    void shouldRunAllSolversForInstance() {
        var runner = new BenchmarkRunner(solverFactories, SolverType.OR_TOOLS);
        var config = new InstanceConfig(5, 2, 10, 30, 12345L);
        var instance = generator.generate(config);

        var results = runner.runInstance(instance);

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(r -> r.solverType() == SolverType.OR_TOOLS));
        assertTrue(results.stream().anyMatch(r -> r.solverType() == SolverType.NETWORK_SIMPLEX));
    }

    @Test
    @DisplayName("deve validar que custos são iguais entre solvers")
    void shouldValidateCostsAreEqual() {
        var runner = new BenchmarkRunner(solverFactories, SolverType.OR_TOOLS);
        var config = new InstanceConfig(10, 3, 20, 50, 12345L);
        var instance = generator.generate(config);

        var results = runner.runInstance(instance);

        // Se chegou aqui sem exceção, os custos são iguais (dentro da tolerância)
        var orToolsResult = results.stream()
                .filter(r -> r.solverType() == SolverType.OR_TOOLS)
                .findFirst().orElseThrow();
        var simplexResult = results.stream()
                .filter(r -> r.solverType() == SolverType.NETWORK_SIMPLEX)
                .findFirst().orElseThrow();

        assertEquals(orToolsResult.totalCost(), simplexResult.totalCost(), 1e-4);
    }

    @Test
    @DisplayName("deve executar múltiplas instâncias")
    void shouldRunMultipleInstances() {
        var runner = new BenchmarkRunner(solverFactories, SolverType.OR_TOOLS);
        var config = new InstanceConfig(5, 2, 10, 30, 12345L);
        var instances = generator.generateMultiple(config, 3, 1000L);

        var results = runner.run(instances);

        // 3 instâncias × 2 solvers = 6 resultados
        assertEquals(6, results.size());
    }

    @Test
    @DisplayName("deve registrar métricas de execução")
    void shouldRecordExecutionMetrics() {
        var runner = new BenchmarkRunner(solverFactories, SolverType.OR_TOOLS);
        var config = new InstanceConfig(10, 3, 20, 50, 12345L);
        var instance = generator.generate(config);

        var results = runner.runInstance(instance);

        for (var result : results) {
            assertNotNull(result.metrics());
            assertTrue(result.executionTimeMs() >= 0);
            assertNotNull(result.timestamp());
        }
    }

    @Test
    @DisplayName("deve rejeitar configuração sem solver de referência")
    void shouldRejectConfigWithoutReferenceSolver() {
        var incompleteSolvers = Map.<SolverType, Supplier<MinCostFlowSolver>>of(
                SolverType.NETWORK_SIMPLEX, NetworkSimplex::new
        );

        assertThrows(IllegalArgumentException.class, () ->
                new BenchmarkRunner(incompleteSolvers, SolverType.OR_TOOLS)
        );
    }

    @Test
    @DisplayName("deve permitir tolerância customizada")
    void shouldAllowCustomTolerance() {
        var runner = new BenchmarkRunner(solverFactories, SolverType.OR_TOOLS, 1e-3);

        assertEquals(1e-3, runner.getCostTolerance());
    }
}
