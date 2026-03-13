package com.suzano.graph.benchmark;

import com.suzano.graph.solver.model.SolverType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Gera relatórios comparativos a partir dos resultados de benchmark.
 * <p>
 * Agrupa resultados por configuração, calcula estatísticas (média, desvio padrão)
 * e valida as hipóteses definidas no documento de modelagem.
 */
public class BenchmarkReport {

    private static final double H2_VARIATION_THRESHOLD = 0.1;    // Simplex independe de U (variação < 10%)

    /**
     * Gera relatório em formato Markdown.
     *
     * @param results resultados do benchmark
     * @return relatório em Markdown
     */
    public String generateMarkdown(List<BenchmarkResult> results) {
        var sb = new StringBuilder();

        sb.append("# Relatório de Benchmark - Min-Cost Flow Solvers\n\n");
        sb.append("**Data:** ").append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n\n");

        // Agrupar por configuração
        var byInstance = results.stream()
                .collect(Collectors.groupingBy(BenchmarkResult::instanceId));

        var bySolver = results.stream()
                .collect(Collectors.groupingBy(BenchmarkResult::solverType));

        // Resumo geral
        appendSummary(sb, results, bySolver);

        // Tabela comparativa
        appendComparisonTable(sb, byInstance);

        // Estatísticas por solver
        appendSolverStatistics(sb, bySolver);

        // Validação de hipóteses
        appendHypothesisValidation(sb, results);

        return sb.toString();
    }

    private void appendSummary(StringBuilder sb, List<BenchmarkResult> results,
                               Map<SolverType, List<BenchmarkResult>> bySolver) {
        sb.append("## Resumo\n\n");

        int totalInstances = (int) results.stream().map(BenchmarkResult::instanceId).distinct().count();
        sb.append("- **Instâncias executadas:** ").append(totalInstances).append("\n");
        sb.append("- **Solvers comparados:** ").append(bySolver.keySet().size()).append("\n");

        for (var entry : bySolver.entrySet()) {
            var solverResults = entry.getValue();
            double avgTime = solverResults.stream()
                    .mapToDouble(BenchmarkResult::executionTimeMs)
                    .average().orElse(0);
            sb.append("- **").append(entry.getKey()).append(" tempo médio:** ")
                    .append(String.format("%.2f ms", avgTime)).append("\n");
        }

        sb.append("\n");
    }

    private void appendComparisonTable(StringBuilder sb, Map<String, List<BenchmarkResult>> byInstance) {
        sb.append("## Comparação por Instância\n\n");
        sb.append("| Instância | Solver | Custo | Fluxo | Tempo (ms) | Viável |\n");
        sb.append("|-----------|--------|-------|-------|------------|--------|\n");

        var sortedInstances = new ArrayList<>(byInstance.keySet());
        Collections.sort(sortedInstances);

        for (var instanceId : sortedInstances) {
            var instanceResults = byInstance.get(instanceId);
            instanceResults.sort(Comparator.comparing(BenchmarkResult::solverType));

            for (var result : instanceResults) {
                sb.append(String.format("| %s | %s | %.2f | %d | %.2f | %s |\n",
                        instanceId,
                        result.solverType(),
                        result.totalCost(),
                        result.totalFlow(),
                        result.executionTimeMs(),
                        result.feasible() ? "Sim" : "Não"
                ));
            }
        }

        sb.append("\n");
    }

    private void appendSolverStatistics(StringBuilder sb, Map<SolverType, List<BenchmarkResult>> bySolver) {
        sb.append("## Estatísticas por Solver\n\n");

        for (var entry : bySolver.entrySet()) {
            var solverType = entry.getKey();
            var solverResults = entry.getValue();

            sb.append("### ").append(solverType).append("\n\n");

            var times = solverResults.stream()
                    .mapToDouble(BenchmarkResult::executionTimeMs)
                    .toArray();

            double mean = Arrays.stream(times).average().orElse(0);
            double stdDev = calculateStdDev(times, mean);
            double min = Arrays.stream(times).min().orElse(0);
            double max = Arrays.stream(times).max().orElse(0);

            sb.append(String.format("- **Média:** %.2f ms\n", mean));
            sb.append(String.format("- **Desvio Padrão:** %.2f ms\n", stdDev));
            sb.append(String.format("- **Mínimo:** %.2f ms\n", min));
            sb.append(String.format("- **Máximo:** %.2f ms\n", max));

            long feasibleCount = solverResults.stream().filter(BenchmarkResult::feasible).count();
            sb.append(String.format("- **Taxa de sucesso:** %.1f%%\n",
                    100.0 * feasibleCount / solverResults.size()));

            sb.append("\n");
        }
    }

    private void appendHypothesisValidation(StringBuilder sb, List<BenchmarkResult> results) {
        sb.append("## Validação de Hipóteses\n\n");

        // H1: SSP escala linearmente com U (correlação > 0.9)
        // Nota: SSP ainda não está implementado, então pulamos esta validação por enquanto
        sb.append("### H1: SSP escala linearmente com U\n");
        sb.append("*SSP ainda não implementado - validação pendente*\n\n");

        // H2: Network Simplex independe de U (variação < 10%)
        var simplexResults = results.stream()
                .filter(r -> r.solverType() == SolverType.NETWORK_SIMPLEX)
                .toList();

        if (!simplexResults.isEmpty()) {
            sb.append("### H2: Network Simplex independe de U\n");
            var times = simplexResults.stream()
                    .mapToDouble(BenchmarkResult::executionTimeMs)
                    .toArray();
            double mean = Arrays.stream(times).average().orElse(0);
            double stdDev = calculateStdDev(times, mean);
            double coeffOfVariation = mean > 0 ? stdDev / mean : 0;

            boolean h2Valid = coeffOfVariation < H2_VARIATION_THRESHOLD;
            sb.append(String.format("- Coeficiente de variação: %.2f%%\n", coeffOfVariation * 100));
            sb.append(String.format("- Limite: %.0f%%\n", H2_VARIATION_THRESHOLD * 100));
            sb.append(String.format("- **Resultado:** %s\n\n", h2Valid ? "✅ VÁLIDA" : "❌ INVÁLIDA"));
        }

        // H3: SSP superior para U < 200 (pendente - SSP não implementado)
        sb.append("### H3: SSP superior para U < 200\n");
        sb.append("*SSP ainda não implementado - validação pendente*\n\n");

        // H4: Network Simplex superior para U > 500 (pendente - SSP não implementado)
        sb.append("### H4: Network Simplex superior para U > 500\n");
        sb.append("*SSP ainda não implementado - validação pendente*\n\n");
    }

    private double calculateStdDev(double[] values, double mean) {
        if (values.length <= 1) return 0;

        double sumSquaredDiff = Arrays.stream(values)
                .map(v -> Math.pow(v - mean, 2))
                .sum();

        return Math.sqrt(sumSquaredDiff / (values.length - 1));
    }

    /**
     * Agrupa resultados por configuração e calcula estatísticas.
     */
    public Map<String, SolverStats> calculateStatsByConfig(List<BenchmarkResult> results) {
        var statsByConfig = new HashMap<String, SolverStats>();

        var bySolverAndConfig = results.stream()
                .collect(Collectors.groupingBy(
                        r -> r.solverType() + "_" + extractConfigKey(r.instanceId())
                ));

        for (var entry : bySolverAndConfig.entrySet()) {
            var groupResults = entry.getValue();
            var times = groupResults.stream()
                    .mapToDouble(BenchmarkResult::executionTimeMs)
                    .toArray();

            double mean = Arrays.stream(times).average().orElse(0);
            double stdDev = calculateStdDev(times, mean);

            statsByConfig.put(entry.getKey(), new SolverStats(
                    groupResults.get(0).solverType(),
                    extractConfigKey(groupResults.get(0).instanceId()),
                    mean,
                    stdDev,
                    groupResults.size()
            ));
        }

        return statsByConfig;
    }

    private String extractConfigKey(String instanceId) {
        // instanceId format: "c10_t3_i20_f50_12345"
        int lastUnderscore = instanceId.lastIndexOf('_');
        return lastUnderscore > 0 ? instanceId.substring(0, lastUnderscore) : instanceId;
    }

    /**
     * Estatísticas agregadas para um solver/configuração.
     */
    public record SolverStats(
            SolverType solverType,
            String configKey,
            double meanTimeMs,
            double stdDevTimeMs,
            int sampleCount
    ) {}
}
