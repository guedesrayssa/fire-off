package com.suzano.graph.benchmark;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import com.suzano.graph.benchmark.BenchmarkInstance.InstanceConfig;
import com.suzano.graph.flow.Graph;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BenchmarkInstance")
class BenchmarkInstanceTest {

    @Nested
    @DisplayName("InstanceConfig")
    class InstanceConfigTest {

        @Test
        @DisplayName("deve criar config válida")
        void shouldCreateValidConfig() {
            var config = new InstanceConfig(10, 3, 20, 50, 12345L);

            assertEquals(10, config.numClusters());
            assertEquals(3, config.numResourceTypes());
            assertEquals(20, config.numIncidents());
            assertEquals(50, config.targetFlow());
            assertEquals(12345L, config.seed());
        }

        @Test
        @DisplayName("deve gerar chave única para configuração")
        void shouldGenerateUniqueKey() {
            var config = new InstanceConfig(10, 3, 20, 50, 12345L);

            assertEquals("c10_t3_i20_f50", config.toKey());
        }

        @Test
        @DisplayName("deve rejeitar valores inválidos")
        void shouldRejectInvalidValues() {
            assertThrows(IllegalArgumentException.class, () -> new InstanceConfig(0, 3, 20, 50, 1L));
            assertThrows(IllegalArgumentException.class, () -> new InstanceConfig(10, 0, 20, 50, 1L));
            assertThrows(IllegalArgumentException.class, () -> new InstanceConfig(10, 3, 0, 50, 1L));
            assertThrows(IllegalArgumentException.class, () -> new InstanceConfig(10, 3, 20, 0, 1L));
        }
    }

    @Nested
    @DisplayName("BenchmarkInstance")
    class InstanceTest {

        @Test
        @DisplayName("deve criar instância válida")
        void shouldCreateValidInstance() {
            var graph = createSimpleGraph();
            var config = new InstanceConfig(1, 1, 1, 10, 1L);

            var instance = new BenchmarkInstance("test-001", graph, config, 5);

            assertEquals("test-001", instance.id());
            assertSame(graph, instance.graph());
            assertEquals(config, instance.config());
            assertEquals(5, instance.expectedTotalFlow());
        }

        @Test
        @DisplayName("deve rejeitar parâmetros nulos")
        void shouldRejectNullParameters() {
            var graph = createSimpleGraph();
            var config = new InstanceConfig(1, 1, 1, 10, 1L);

            assertThrows(NullPointerException.class, () -> new BenchmarkInstance(null, graph, config, 5));
            assertThrows(NullPointerException.class, () -> new BenchmarkInstance("id", null, config, 5));
            assertThrows(NullPointerException.class, () -> new BenchmarkInstance("id", graph, null, 5));
        }

        @Test
        @DisplayName("deve rejeitar fluxo esperado negativo")
        void shouldRejectNegativeExpectedFlow() {
            var graph = createSimpleGraph();
            var config = new InstanceConfig(1, 1, 1, 10, 1L);

            assertThrows(IllegalArgumentException.class, () -> new BenchmarkInstance("id", graph, config, -1));
        }
    }

    private Graph createSimpleGraph() {
        var cluster = new DynamicResourceCluster(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6), 5);
        var farm = new Farm("Fazenda 1");
        farm.setLocation(new GeoPoint(-23.6, -46.7));
        var incident = new Incident(1, farm, new GeoPoint(-23.6, -46.7), IncidentStatus.OPEN, 3, 2.5);
        return new Graph(List.of(cluster), List.of(incident));
    }
}
