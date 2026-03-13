package com.suzano.graph.benchmark;

import com.suzano.graph.benchmark.BenchmarkInstance.InstanceConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BenchmarkInstanceGenerator")
class BenchmarkInstanceGeneratorTest {

    private BenchmarkInstanceGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new BenchmarkInstanceGenerator();
    }

    @Test
    @DisplayName("deve gerar instância válida com configuração mínima")
    void shouldGenerateValidInstanceWithMinimalConfig() {
        var config = new InstanceConfig(10, 3, 20, 50, 12345L);

        var instance = generator.generate(config);

        assertNotNull(instance);
        assertEquals(config, instance.config());
        assertNotNull(instance.graph());
        assertTrue(instance.expectedTotalFlow() > 0);
    }

    @Test
    @DisplayName("deve gerar instância com número correto de clusters e incidentes")
    void shouldGenerateCorrectNumberOfNodesAndEdges() {
        var config = new InstanceConfig(10, 3, 20, 50, 12345L);

        var instance = generator.generate(config);
        var graph = instance.graph();

        assertEquals(10, graph.getNumClusters());
        assertEquals(20, graph.getNumIncidents());
        assertEquals(30, graph.getNodeCount()); // clusters + incidentes
    }

    @Test
    @DisplayName("deve criar arcos conectando todos os clusters a todos os incidentes")
    void shouldCreateArcsBetweenAllClustersAndIncidents() {
        var config = new InstanceConfig(5, 2, 10, 30, 12345L);

        var instance = generator.generate(config);
        var graph = instance.graph();

        // Cada cluster deve ter arcos para cada incidente
        int expectedArcs = config.numClusters() * config.numIncidents();
        assertEquals(expectedArcs, graph.getAllArcs().size());
    }

    @Test
    @DisplayName("deve gerar instâncias reproduzíveis com mesma seed")
    void shouldGenerateReproducibleInstances() {
        var config = new InstanceConfig(10, 3, 20, 50, 12345L);

        var instance1 = generator.generate(config);
        var instance2 = generator.generate(config);

        assertEquals(instance1.expectedTotalFlow(), instance2.expectedTotalFlow());
        assertEquals(instance1.graph().getAllArcs().size(), instance2.graph().getAllArcs().size());
    }

    @Test
    @DisplayName("deve gerar instâncias diferentes com seeds diferentes")
    void shouldGenerateDifferentInstancesWithDifferentSeeds() {
        var config1 = new InstanceConfig(10, 3, 20, 50, 12345L);
        var config2 = new InstanceConfig(10, 3, 20, 50, 67890L);

        var instance1 = generator.generate(config1);
        var instance2 = generator.generate(config2);

        // IDs devem ser diferentes
        assertNotEquals(instance1.id(), instance2.id());
    }

    @Test
    @DisplayName("deve gerar múltiplas instâncias para análise estatística")
    void shouldGenerateMultipleInstances() {
        var config = new InstanceConfig(10, 3, 20, 50, 12345L);

        var instances = generator.generateMultiple(config, 5, 1000L);

        assertEquals(5, instances.size());

        // Todas devem ter a mesma estrutura básica
        for (var instance : instances) {
            assertEquals(10, instance.graph().getNumClusters());
            assertEquals(20, instance.graph().getNumIncidents());
        }

        // Mas devem ter IDs diferentes
        var uniqueIds = instances.stream().map(BenchmarkInstance::id).distinct().count();
        assertEquals(5, uniqueIds);
    }

    @Test
    @DisplayName("deve gerar grafo balanceado onde supply >= demand")
    void shouldGenerateBalancedGraph() {
        var config = new InstanceConfig(30, 4, 50, 100, 12345L);

        var instance = generator.generate(config);
        var graph = instance.graph();

        int totalSupply = 0;
        int totalDemand = 0;
        for (int i = 0; i < graph.getNodeCount(); i++) {
            totalSupply += graph.getSupply(i);
            totalDemand += graph.getDemand(i);
        }

        // Para garantir viabilidade, supply deve ser >= demand
        assertTrue(totalSupply >= totalDemand,
                "Supply (" + totalSupply + ") deve ser >= demand (" + totalDemand + ")");
    }

    @Test
    @DisplayName("deve respeitar targetFlow na geração")
    void shouldRespectTargetFlow() {
        var config = new InstanceConfig(50, 4, 100, 200, 12345L);

        var instance = generator.generate(config);

        // O fluxo esperado não deve exceder o targetFlow
        assertTrue(instance.expectedTotalFlow() <= config.targetFlow(),
                "Fluxo esperado (" + instance.expectedTotalFlow() + ") não deve exceder targetFlow (" + config.targetFlow() + ")");
    }

    @Test
    @DisplayName("deve gerar instâncias grandes sem erro")
    void shouldGenerateLargeInstances() {
        var config = new InstanceConfig(100, 4, 200, 1000, 12345L);

        var instance = generator.generate(config);

        assertEquals(100, instance.graph().getNumClusters());
        assertEquals(200, instance.graph().getNumIncidents());
        assertEquals(100 * 200, instance.graph().getAllArcs().size());
    }
}
