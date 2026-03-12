package com.suzano.graph.benchmark;

import com.suzano.graph.solver.model.SolverMetrics;
import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BenchmarkResult")
class BenchmarkResultTest {

    @Test
    @DisplayName("deve criar resultado via factory method")
    void shouldCreateResultViaFactoryMethod() {
        var metrics = createMetrics(5_000_000L);

        var result = BenchmarkResult.of("inst-001", SolverType.NETWORK_SIMPLEX, 100.0, 10, true, metrics);

        assertEquals("inst-001", result.instanceId());
        assertEquals(SolverType.NETWORK_SIMPLEX, result.solverType());
        assertEquals(100.0, result.totalCost(), 0.001);
        assertEquals(10, result.totalFlow());
        assertTrue(result.feasible());
        assertNotNull(result.timestamp());
    }

    @Test
    @DisplayName("deve calcular tempo de execução em ms")
    void shouldCalculateExecutionTimeInMs() {
        var metrics = createMetrics(5_000_000L); // 5ms

        var result = BenchmarkResult.of("inst-001", SolverType.OR_TOOLS, 50.0, 5, true, metrics);

        assertEquals(5.0, result.executionTimeMs(), 0.001);
    }

    @Test
    @DisplayName("deve rejeitar parâmetros nulos")
    void shouldRejectNullParameters() {
        var metrics = createMetrics(1_000_000L);
        var timestamp = Instant.now();

        assertThrows(NullPointerException.class, () ->
                new BenchmarkResult(null, SolverType.NETWORK_SIMPLEX, 100.0, 10, true, metrics, timestamp));
        assertThrows(NullPointerException.class, () ->
                new BenchmarkResult("id", null, 100.0, 10, true, metrics, timestamp));
        assertThrows(NullPointerException.class, () ->
                new BenchmarkResult("id", SolverType.NETWORK_SIMPLEX, 100.0, 10, true, null, timestamp));
        assertThrows(NullPointerException.class, () ->
                new BenchmarkResult("id", SolverType.NETWORK_SIMPLEX, 100.0, 10, true, metrics, null));
    }

    private SolverMetrics createMetrics(long executionTimeNanos) {
        return SolverMetrics.builder(SolverType.NETWORK_SIMPLEX)
                .executionTimeNanos(executionTimeNanos)
                .build();
    }
}
