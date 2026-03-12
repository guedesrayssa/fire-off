package com.suzano.graph.benchmark;

import com.suzano.graph.solver.model.SolverMetrics;
import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BenchmarkReport")
class BenchmarkReportTest {

    private BenchmarkReport report;

    @BeforeEach
    void setUp() {
        report = new BenchmarkReport();
    }

    @Test
    @DisplayName("deve gerar relatório Markdown válido")
    void shouldGenerateValidMarkdownReport() {
        var results = createMockResults();

        var markdown = report.generateMarkdown(results);

        assertNotNull(markdown);
        assertTrue(markdown.contains("# Relatório de Benchmark"));
        assertTrue(markdown.contains("## Resumo"));
        assertTrue(markdown.contains("## Comparação por Instância"));
        assertTrue(markdown.contains("## Estatísticas por Solver"));
        assertTrue(markdown.contains("## Validação de Hipóteses"));
    }

    @Test
    @DisplayName("deve incluir dados de todos os solvers no relatório")
    void shouldIncludeAllSolversInReport() {
        var results = createMockResults();

        var markdown = report.generateMarkdown(results);

        assertTrue(markdown.contains("NETWORK_SIMPLEX"));
        assertTrue(markdown.contains("OR_TOOLS"));
    }

    @Test
    @DisplayName("deve calcular estatísticas corretamente")
    void shouldCalculateStatisticsCorrectly() {
        var results = createMockResults();

        var stats = report.calculateStatsByConfig(results);

        assertFalse(stats.isEmpty());

        // Verificar que existem stats para cada solver/config
        assertTrue(stats.values().stream().anyMatch(s -> s.solverType() == SolverType.NETWORK_SIMPLEX));
        assertTrue(stats.values().stream().anyMatch(s -> s.solverType() == SolverType.OR_TOOLS));
    }

    @Test
    @DisplayName("deve incluir tabela comparativa com formato correto")
    void shouldIncludeComparisonTableWithCorrectFormat() {
        var results = createMockResults();

        var markdown = report.generateMarkdown(results);

        // Verificar cabeçalho da tabela
        assertTrue(markdown.contains("| Instância | Solver | Custo | Fluxo | Tempo (ms) | Viável |"));
        assertTrue(markdown.contains("|-----------|--------|-------|-------|------------|--------|"));
    }

    @Test
    @DisplayName("deve calcular média e desvio padrão")
    void shouldCalculateMeanAndStdDev() {
        var results = List.of(
                createResult("c5_t2_i10_f30_1", SolverType.NETWORK_SIMPLEX, 10.0),
                createResult("c5_t2_i10_f30_2", SolverType.NETWORK_SIMPLEX, 12.0),
                createResult("c5_t2_i10_f30_3", SolverType.NETWORK_SIMPLEX, 11.0)
        );

        var stats = report.calculateStatsByConfig(results);

        var simplexStats = stats.values().stream()
                .filter(s -> s.solverType() == SolverType.NETWORK_SIMPLEX)
                .findFirst().orElseThrow();

        assertEquals(11.0, simplexStats.meanTimeMs(), 0.01);
        assertEquals(3, simplexStats.sampleCount());
        assertTrue(simplexStats.stdDevTimeMs() > 0);
    }

    @Test
    @DisplayName("deve validar hipótese H2 no relatório")
    void shouldValidateH2Hypothesis() {
        var results = createMockResults();

        var markdown = report.generateMarkdown(results);

        assertTrue(markdown.contains("### H2: Network Simplex independe de U"));
        assertTrue(markdown.contains("Coeficiente de variação"));
    }

    private List<BenchmarkResult> createMockResults() {
        return List.of(
                createResult("c5_t2_i10_f30_1", SolverType.NETWORK_SIMPLEX, 5.0),
                createResult("c5_t2_i10_f30_1", SolverType.OR_TOOLS, 50.0),
                createResult("c5_t2_i10_f30_2", SolverType.NETWORK_SIMPLEX, 5.5),
                createResult("c5_t2_i10_f30_2", SolverType.OR_TOOLS, 48.0),
                createResult("c10_t3_i20_f50_1", SolverType.NETWORK_SIMPLEX, 8.0),
                createResult("c10_t3_i20_f50_1", SolverType.OR_TOOLS, 55.0)
        );
    }

    private BenchmarkResult createResult(String instanceId, SolverType solverType, double timeMs) {
        var metrics = SolverMetrics.builder(solverType)
                .executionTimeNanos((long) (timeMs * 1_000_000))
                .build();

        return BenchmarkResult.of(
                instanceId,
                solverType,
                100.0,  // totalCost
                30,     // totalFlow
                true,   // feasible
                metrics
        );
    }
}
