package com.suzano.graph.solver;

import com.suzano.graph.solver.model.SolverMetrics;
import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SolverMetrics - Métricas de execução")
class SolverMetricsTest {

    @Test
    @DisplayName("Deve rejeitar solverType nulo")
    void shouldRejectNullSolverType() {
        assertThrows(NullPointerException.class, () ->
            new SolverMetrics(null, 10, 5_000_000L, 8, 0, null)
        );
    }

    @Test
    @DisplayName("Deve rejeitar valores negativos")
    void shouldRejectNegativeValues() {
        assertThrows(IllegalArgumentException.class, () ->
            new SolverMetrics(SolverType.SSP, -1, 5_000_000L, 8, 0, null)
        );
    }

    @Test
    @DisplayName("Mapa extra deve ser imutável")
    void extraMapShouldBeImmutable() {
        SolverMetrics metrics = new SolverMetrics(
            SolverType.SSP, 10, 5_000_000L, 8, 0, Map.of("key", "value")
        );

        assertThrows(UnsupportedOperationException.class, () ->
            metrics.extra().put("newKey", "newValue")
        );
    }

    @Test
    @DisplayName("Deve converter tempo corretamente")
    void shouldConvertTimeCorrectly() {
        SolverMetrics metrics = new SolverMetrics(
            SolverType.SSP, 10, 5_000_000L, 8, 0, null
        );

        assertEquals(5.0, metrics.executionTimeMillis(), 0.001);
    }

    @Test
    @DisplayName("Builder deve criar métricas corretamente")
    void builderShouldCreateMetrics() {
        SolverMetrics metrics = SolverMetrics.builder(SolverType.SSP)
            .iterations(15)
            .executionTimeNanos(10_000_000L)
            .dijkstraCalls(12)
            .build();

        assertEquals(15, metrics.iterations());
        assertEquals(12, metrics.dijkstraCalls());
    }
}
