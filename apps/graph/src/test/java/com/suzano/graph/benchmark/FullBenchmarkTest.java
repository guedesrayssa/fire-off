package com.suzano.graph.benchmark;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.suzano.graph.benchmark.BenchmarkInstance.InstanceConfig;
import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.impl.networksimplex.NetworkSimplex;
import com.suzano.graph.solver.impl.ortools.OrToolsMinCostFlowSolver;
import com.suzano.graph.solver.impl.ssp.SuccessiveShortestPathSolver;
import com.suzano.graph.solver.model.SolverType;

@DisplayName("Full Benchmark Suite")
class FullBenchmarkTest {

    private static final int[] CLUSTERS = {10, 30, 50, 100};
    private static final int[] INCIDENTS = {20, 50, 100, 200};
    private static final int[] FLOWS = {50, 200, 500, 1000};
    private static final int INSTANCES_PER_CONFIG = 10;
    private static final long BASE_SEED = 42L;

    private static BenchmarkInstanceGenerator generator;
    private static BenchmarkRunner runner;
    private static BenchmarkReport report;

    @BeforeAll
    static void setUp() {
        generator = new BenchmarkInstanceGenerator();
        Map<SolverType, Supplier<MinCostFlowSolver>> solverFactories = Map.of(
                SolverType.OR_TOOLS, OrToolsMinCostFlowSolver::new,
                SolverType.NETWORK_SIMPLEX, NetworkSimplex::new,
                SolverType.SSP, SuccessiveShortestPathSolver::new
        );
        runner = new BenchmarkRunner(solverFactories, SolverType.OR_TOOLS);
        report = new BenchmarkReport();
    }

    @Test
    @DisplayName("Executa benchmark completo e gera relatório")
    void runFullBenchmark() throws IOException {
        List<BenchmarkResult> allResults = new ArrayList<>();

        int configCount = 0;
        int totalConfigs = CLUSTERS.length * INCIDENTS.length * FLOWS.length;

        for (int clusters : CLUSTERS) {
            for (int incidents : INCIDENTS) {
                for (int flow : FLOWS) {
                    configCount++;
                    System.out.printf("Config %d/%d: c=%d, i=%d, f=%d%n",
                            configCount, totalConfigs, clusters, incidents, flow);

                    var config = new InstanceConfig(clusters, 4, incidents, flow, BASE_SEED);
                    var instances = generator.generateMultiple(config, INSTANCES_PER_CONFIG, BASE_SEED);
                    var results = runner.run(instances);
                    allResults.addAll(results);
                }
            }
        }

        // Gerar relatório completo
        String markdown = report.generateMarkdown(allResults);

        // Imprimir tempo médio por configuração completa (c, i, f)
        printExecutionTimeByConfiguration(allResults);

        // Gerar tabelas agregadas
        StringBuilder sb = new StringBuilder();
        sb.append("\n\n## Tabelas Agregadas\n\n");

        // Por clusters
        sb.append("### Tempo Médio por Número de Clusters\n\n");
        sb.append("| Clusters | Network Simplex (ms) | SSP (ms) | OR-Tools (ms) | NS/ORT | SSP/ORT |\n");
        sb.append("|----------|---------------------|----------|---------------|--------|--------|\n");
        var byClusters = avgTimeBy(allResults, this::extractClusters);
        for (int c : CLUSTERS) {
            var ns = byClusters.getOrDefault(c, Map.of()).getOrDefault(SolverType.NETWORK_SIMPLEX, 0.0);
            var ssp = byClusters.getOrDefault(c, Map.of()).getOrDefault(SolverType.SSP, 0.0);
            var ort = byClusters.getOrDefault(c, Map.of()).getOrDefault(SolverType.OR_TOOLS, 0.0);
            sb.append(String.format("| %d | %.2f | %.2f | %.2f | %.2f | %.2f |\n",
                c, ns, ssp, ort, ort > 0 ? ns/ort : 0, ort > 0 ? ssp/ort : 0));
        }

        // Por incidentes
        sb.append("\n### Tempo Médio por Número de Incidentes\n\n");
        sb.append("| Incidentes | Network Simplex (ms) | SSP (ms) | OR-Tools (ms) | NS/ORT | SSP/ORT |\n");
        sb.append("|------------|---------------------|----------|---------------|--------|--------|\n");
        var byIncidents = avgTimeBy(allResults, this::extractIncidents);
        for (int i : INCIDENTS) {
            var ns = byIncidents.getOrDefault(i, Map.of()).getOrDefault(SolverType.NETWORK_SIMPLEX, 0.0);
            var ssp = byIncidents.getOrDefault(i, Map.of()).getOrDefault(SolverType.SSP, 0.0);
            var ort = byIncidents.getOrDefault(i, Map.of()).getOrDefault(SolverType.OR_TOOLS, 0.0);
            sb.append(String.format("| %d | %.2f | %.2f | %.2f | %.2f | %.2f |\n",
                i, ns, ssp, ort, ort > 0 ? ns/ort : 0, ort > 0 ? ssp/ort : 0));
        }

        // Por fluxo
        sb.append("\n### Tempo Médio por Fluxo\n\n");
        sb.append("| Fluxo | Network Simplex (ms) | SSP (ms) | OR-Tools (ms) | NS/ORT | SSP/ORT |\n");
        sb.append("|-------|---------------------|----------|---------------|--------|--------|\n");
        var byFlow = avgTimeBy(allResults, this::extractFlow);
        for (int f : FLOWS) {
            var ns = byFlow.getOrDefault(f, Map.of()).getOrDefault(SolverType.NETWORK_SIMPLEX, 0.0);
            var ssp = byFlow.getOrDefault(f, Map.of()).getOrDefault(SolverType.SSP, 0.0);
            var ort = byFlow.getOrDefault(f, Map.of()).getOrDefault(SolverType.OR_TOOLS, 0.0);
            sb.append(String.format("| %d | %.2f | %.2f | %.2f | %.2f | %.2f |\n",
                f, ns, ssp, ort, ort > 0 ? ns/ort : 0, ort > 0 ? ssp/ort : 0));
        }

        // Validação de corretude
        sb.append("\n### Validação de Corretude\n\n");

        var ortoolsResults = allResults.stream()
                .filter(r -> r.solverType() == SolverType.OR_TOOLS)
                .collect(Collectors.toMap(BenchmarkResult::instanceId, r -> r));

        // Network Simplex vs OR-Tools
        long nsTotal = allResults.stream()
                .filter(r -> r.solverType() == SolverType.NETWORK_SIMPLEX)
                .count();

        long nsMatches = allResults.stream()
                .filter(r -> r.solverType() == SolverType.NETWORK_SIMPLEX)
                .filter(r -> {
                    var ort = ortoolsResults.get(r.instanceId());
                    return ort != null && Math.abs(r.totalCost() - ort.totalCost()) < 1e-4;
                })
                .count();

        // SSP vs OR-Tools
        long sspTotal = allResults.stream()
                .filter(r -> r.solverType() == SolverType.SSP)
                .count();

        long sspMatches = allResults.stream()
                .filter(r -> r.solverType() == SolverType.SSP)
                .filter(r -> {
                    var ort = ortoolsResults.get(r.instanceId());
                    return ort != null && Math.abs(r.totalCost() - ort.totalCost()) < 1e-4;
                })
                .count();

        sb.append("| Algoritmo | Instâncias | Equivalentes | Taxa |\n");
        sb.append("|-----------|------------|--------------|------|\n");
        sb.append(String.format("| Network Simplex | %d | %d | %.1f%% |\n", nsTotal, nsMatches, 100.0 * nsMatches / nsTotal));
        sb.append(String.format("| SSP | %d | %d | %.1f%% |\n", sspTotal, sspMatches, 100.0 * sspMatches / sspTotal));
        sb.append("\n- **Tolerância:** < 10⁻⁴\n");

        String fullReport = markdown + sb.toString();

        // Salvar relatório
        Path outputPath = Path.of("target/benchmark-results.md");
        Files.writeString(outputPath, fullReport);
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Relatório salvo em: " + outputPath.toAbsolutePath());
        System.out.println("=".repeat(60));

        // Imprimir tabelas agregadas no console
        System.out.println(sb.toString());

        assertTrue(nsMatches == nsTotal, "Network Simplex: todos os custos devem ser equivalentes ao OR-Tools");
        assertTrue(sspMatches == sspTotal, "SSP: todos os custos devem ser equivalentes ao OR-Tools");
    }

    private void printExecutionTimeByConfiguration(List<BenchmarkResult> results) {
        Map<ConfigKey, Map<SolverType, Double>> avgByConfig = results.stream()
                .collect(Collectors.groupingBy(
                        r -> new ConfigKey(
                                extractClusters(r.instanceId()),
                                extractIncidents(r.instanceId()),
                                extractFlow(r.instanceId())
                        ),
                        Collectors.groupingBy(
                                BenchmarkResult::solverType,
                                Collectors.averagingDouble(BenchmarkResult::executionTimeMs)
                        )
                ));

        System.out.println("\n" + "=".repeat(90));
        System.out.println("TEMPO MEDIO POR CONFIGURACAO (clusters, incidentes, fluxo)");
        System.out.println("=".repeat(90));
        System.out.printf("%-9s | %-10s | %-7s | %16s | %10s | %13s | %8s | %8s%n",
                "Clusters", "Incidentes", "Fluxo", "OR-Tools (ms)", "NS (ms)", "SSP (ms)", "NS/ORT", "SSP/ORT");
        System.out.println("-".repeat(90));

        avgByConfig.keySet().stream()
                .sorted(Comparator
                        .comparingInt(ConfigKey::clusters)
                        .thenComparingInt(ConfigKey::incidents)
                        .thenComparingInt(ConfigKey::flow))
                .forEach(config -> {
                    var bySolver = avgByConfig.getOrDefault(config, Map.of());
                    double ort = bySolver.getOrDefault(SolverType.OR_TOOLS, 0.0);
                    double ns = bySolver.getOrDefault(SolverType.NETWORK_SIMPLEX, 0.0);
                    double ssp = bySolver.getOrDefault(SolverType.SSP, 0.0);

                    System.out.printf("%-9d | %-10d | %-7d | %16.4f | %10.4f | %13.4f | %8.2f | %8.2f%n",
                            config.clusters(),
                            config.incidents(),
                            config.flow(),
                            ort,
                            ns,
                            ssp,
                            ort > 0 ? ns / ort : 0,
                            ort > 0 ? ssp / ort : 0);
                });

        System.out.println("=".repeat(90));
    }

    private Map<Integer, Map<SolverType, Double>> avgTimeBy(
            List<BenchmarkResult> results,
            java.util.function.Function<String, Integer> extractor) {
        return results.stream()
                .collect(Collectors.groupingBy(
                        r -> extractor.apply(r.instanceId()),
                        Collectors.groupingBy(
                                BenchmarkResult::solverType,
                                Collectors.averagingDouble(BenchmarkResult::executionTimeMs)
                        )
                ));
    }

    private int extractClusters(String instanceId) {
        return Integer.parseInt(instanceId.split("_")[0].substring(1));
    }

    private int extractIncidents(String instanceId) {
        return Integer.parseInt(instanceId.split("_")[2].substring(1));
    }

    private int extractFlow(String instanceId) {
        return Integer.parseInt(instanceId.split("_")[3].substring(1));
    }

    private record ConfigKey(int clusters, int incidents, int flow) {
    }

    @Test
    @DisplayName("Imprime tempo médio de execução por algoritmo")
    void printAverageExecutionTimePerAlgorithm() {
        // Configuração de teste reduzida para execução rápida
        int clusters = 50;
        int incidents = 100;
        int flow = 500;
        int numInstances = 20;

        var config = new InstanceConfig(clusters, 4, incidents, flow, BASE_SEED);
        var instances = generator.generateMultiple(config, numInstances, BASE_SEED);
        var results = runner.run(instances);

        // Calcular tempo médio por algoritmo
        Map<SolverType, Double> avgTimePerSolver = results.stream()
                .collect(Collectors.groupingBy(
                        BenchmarkResult::solverType,
                        Collectors.averagingDouble(BenchmarkResult::executionTimeMs)
                ));

        // Calcular desvio padrão por algoritmo
        Map<SolverType, Double> stdDevPerSolver = results.stream()
                .collect(Collectors.groupingBy(
                        BenchmarkResult::solverType,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    double avg = list.stream()
                                            .mapToDouble(BenchmarkResult::executionTimeMs)
                                            .average().orElse(0);
                                    double variance = list.stream()
                                            .mapToDouble(r -> Math.pow(r.executionTimeMs() - avg, 2))
                                            .average().orElse(0);
                                    return Math.sqrt(variance);
                                }
                        )
                ));

        // Imprimir resultados
        System.out.println("\n" + "=".repeat(70));
        System.out.println("TEMPO MÉDIO DE EXECUÇÃO POR ALGORITMO");
        System.out.println("=".repeat(70));
        System.out.printf("Configuração: %d clusters, %d incidentes, %d fluxo, %d instâncias%n",
                clusters, incidents, flow, numInstances);
        System.out.println("-".repeat(70));
        System.out.printf("%-20s | %12s | %12s | %12s%n", "Algoritmo", "Média (ms)", "Desvio (ms)", "Iterações");
        System.out.println("-".repeat(70));

        // Calcular iterações médias
        Map<SolverType, Double> avgIterations = results.stream()
                .collect(Collectors.groupingBy(
                        BenchmarkResult::solverType,
                        Collectors.averagingDouble(r -> r.metrics().iterations())
                ));

        for (SolverType solver : List.of(SolverType.OR_TOOLS, SolverType.NETWORK_SIMPLEX, SolverType.SSP)) {
            double avgTime = avgTimePerSolver.getOrDefault(solver, 0.0);
            double stdDev = stdDevPerSolver.getOrDefault(solver, 0.0);
            double avgIter = avgIterations.getOrDefault(solver, 0.0);
            System.out.printf("%-20s | %12.4f | %12.4f | %12.1f%n", solver, avgTime, stdDev, avgIter);
        }

        System.out.println("-".repeat(70));

        // Comparação relativa (OR-Tools como baseline)
        double ortTime = avgTimePerSolver.getOrDefault(SolverType.OR_TOOLS, 1.0);
        System.out.println("\nComparação relativa (OR-Tools = 1.0x):");
        for (SolverType solver : List.of(SolverType.NETWORK_SIMPLEX, SolverType.SSP)) {
            double ratio = avgTimePerSolver.getOrDefault(solver, 0.0) / ortTime;
            System.out.printf("  %s: %.2fx%n", solver, ratio);
        }
        System.out.println("=".repeat(70) + "\n");

        // Verificar que todos os algoritmos foram executados
        assertTrue(avgTimePerSolver.containsKey(SolverType.OR_TOOLS), "OR-Tools deve estar presente");
        assertTrue(avgTimePerSolver.containsKey(SolverType.NETWORK_SIMPLEX), "Network Simplex deve estar presente");
        assertTrue(avgTimePerSolver.containsKey(SolverType.SSP), "SSP deve estar presente");
    }
}
