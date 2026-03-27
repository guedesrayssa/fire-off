package com.suzano.graph.clustering;

import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.domain.resource.Resource;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DBScanResourceCluster - Agrupamento DBSCAN")
class DBScanResourceClusterTest {

    @Nested
    @DisplayName("Construção")
    class Construction {

        @Test
        @DisplayName("Deve criar com parâmetros padrão (5 km, 2 pontos)")
        void shouldCreateWithDefaultParameters() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster();
            assertEquals(5.0, clusterer.getEpsKm());
            assertEquals(2, clusterer.getMinPoints());
        }

        @Test
        @DisplayName("Deve criar com parâmetros customizados")
        void shouldCreateWithCustomParameters() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster(10.0, 3);
            assertEquals(10.0, clusterer.getEpsKm());
            assertEquals(3, clusterer.getMinPoints());
        }

        @Test
        @DisplayName("Deve rejeitar epsilon zero ou negativo")
        void shouldRejectInvalidEpsilon() {
            assertThrows(IllegalArgumentException.class, () -> new DBScanResourceCluster(0, 2));
            assertThrows(IllegalArgumentException.class, () -> new DBScanResourceCluster(-1, 2));
        }

        @Test
        @DisplayName("Deve rejeitar minPoints menor que 1")
        void shouldRejectInvalidMinPoints() {
            assertThrows(IllegalArgumentException.class, () -> new DBScanResourceCluster(5.0, 0));
            assertThrows(IllegalArgumentException.class, () -> new DBScanResourceCluster(5.0, -1));
        }
    }

    @Nested
    @DisplayName("Agrupamento básico")
    class BasicClustering {

        @Test
        @DisplayName("Deve retornar lista vazia para entrada vazia")
        void shouldReturnEmptyListForEmptyInput() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster();
            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of());
            assertTrue(clusters.isEmpty());
        }

        @Test
        @DisplayName("Deve processar recurso único como cluster individual")
        void shouldProcessSingleResourceAsIndividualCluster() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster();
            Resource resource = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(resource));

            assertEquals(1, clusters.size());
            assertEquals(1, clusters.get(0).getResourceCount());
        }

        @Test
        @DisplayName("Deve ignorar recursos sem localização")
        void shouldIgnoreResourcesWithoutLocation() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster();
            Resource withLocation = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));
            Resource withoutLocation = new Resource(ResourceType.WATER_TRUCK);

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(withLocation, withoutLocation));

            int totalResources = clusters.stream()
                    .mapToInt(DynamicResourceCluster::getResourceCount)
                    .sum();
            assertEquals(1, totalResources);
        }

        @Test
        @DisplayName("Deve lançar exceção para lista nula")
        void shouldThrowForNullInput() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster();
            assertThrows(NullPointerException.class, () -> clusterer.cluster(null));
        }
    }

    @Nested
    @DisplayName("Agrupamento por tipo")
    class TypeBasedClustering {

        @Test
        @DisplayName("Deve separar recursos de tipos diferentes mesmo se próximos")
        void shouldSeparateResourcesOfDifferentTypes() {
            // Usar eps muito grande para garantir que distância não é o fator
            DBScanResourceCluster clusterer = new DBScanResourceCluster(1000.0, 1);

            GeoPoint location = new GeoPoint(-23.5, -46.6);
            Resource truck = new Resource(ResourceType.WATER_TRUCK, location);
            Resource brigade = new Resource(ResourceType.UTILITY_VEHICLE, location);

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(truck, brigade));

            // Deve ter exatamente 2 clusters (um para cada tipo)
            assertEquals(2, clusters.size());
            assertTrue(clusters.stream().anyMatch(c -> c.getType() == ResourceType.WATER_TRUCK));
            assertTrue(clusters.stream().anyMatch(c -> c.getType() == ResourceType.UTILITY_VEHICLE));
        }

        @Test
        @DisplayName("Deve processar múltiplos tipos corretamente")
        void shouldProcessMultipleTypesCorrectly() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster(1000.0, 1);

            List<Resource> resources = List.of(
                    new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6)),
                    new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6)),
                    new Resource(ResourceType.UTILITY_VEHICLE, new GeoPoint(-23.5, -46.6)),
                    new Resource(ResourceType.AIRPLANE, new GeoPoint(-23.5, -46.6))
            );

            List<DynamicResourceCluster> clusters = clusterer.cluster(resources);

            // Total de recursos deve ser mantido
            int totalResources = clusters.stream()
                    .mapToInt(DynamicResourceCluster::getResourceCount)
                    .sum();
            assertEquals(4, totalResources);

            // Deve ter clusters para cada tipo
            assertTrue(clusters.stream().anyMatch(c -> c.getType() == ResourceType.WATER_TRUCK));
            assertTrue(clusters.stream().anyMatch(c -> c.getType() == ResourceType.UTILITY_VEHICLE));
            assertTrue(clusters.stream().anyMatch(c -> c.getType() == ResourceType.AIRPLANE));
        }
    }

    @Nested
    @DisplayName("Comportamento DBSCAN")
    class DBScanBehavior {

        @Test
        @DisplayName("Com minPoints=1, cada recurso pode formar seu próprio cluster")
        void withMinPointsOneShouldAllowSingleResourceClusters() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster(1000.0, 1);

            List<Resource> resources = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                resources.add(new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5 + i, -46.6 + i)));
            }

            List<DynamicResourceCluster> clusters = clusterer.cluster(resources);

            // Todos devem ser processados
            int totalResources = clusters.stream()
                    .mapToInt(DynamicResourceCluster::getResourceCount)
                    .sum();
            assertEquals(5, totalResources);
        }

        @Test
        @DisplayName("Recursos muito próximos devem tender a formar clusters")
        void veryCloseResourcesShouldTendToCluster() {
            // Usar eps grande e minPoints baixo
            DBScanResourceCluster clusterer = new DBScanResourceCluster(100.0, 2);

            // Recursos no mesmo ponto
            List<Resource> resources = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                resources.add(new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6)));
            }

            List<DynamicResourceCluster> clusters = clusterer.cluster(resources);

            // Todos devem estar em um único cluster
            assertEquals(1, clusters.size());
            assertEquals(10, clusters.get(0).getResourceCount());
        }
    }

    @Nested
    @DisplayName("Cenários complexos")
    class ComplexScenarios {

        @Test
        @DisplayName("Deve lidar com grande número de recursos")
        void shouldHandleLargeNumberOfResources() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster(100.0, 2);

            List<Resource> resources = new ArrayList<>();

            // 50 recursos no mesmo ponto
            for (int i = 0; i < 50; i++) {
                resources.add(new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6)));
            }

            List<DynamicResourceCluster> clusters = clusterer.cluster(resources);

            assertNotNull(clusters);
            assertFalse(clusters.isEmpty());

            int totalResources = clusters.stream()
                    .mapToInt(DynamicResourceCluster::getResourceCount)
                    .sum();
            assertEquals(50, totalResources);
        }

        @Test
        @DisplayName("Deve preservar integridade dos dados nos clusters")
        void shouldPreserveDataIntegrityInClusters() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster(100.0, 1);

            Resource truck = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(truck));

            assertEquals(1, clusters.size());
            DynamicResourceCluster cluster = clusters.get(0);

            assertEquals(ResourceType.WATER_TRUCK, cluster.getType());
            assertEquals(1, cluster.getResourceCount());
            assertEquals(-23.5, cluster.getCentroid().lat(), 0.001);
            assertEquals(-46.6, cluster.getCentroid().lon(), 0.001);
        }
    }

    @Nested
    @DisplayName("Métricas do cluster")
    class ClusterMetrics {

        @Test
        @DisplayName("Centroide deve ser a localização do único recurso")
        void centroidShouldBeResourceLocationForSingleResource() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster(100.0, 1);

            Resource resource = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));
            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(resource));

            assertEquals(1, clusters.size());
            GeoPoint centroid = clusters.get(0).getCentroid();
            assertEquals(-23.5, centroid.lat(), 0.001);
            assertEquals(-46.6, centroid.lon(), 0.001);
        }

        @Test
        @DisplayName("Centroide deve ser média para recursos no mesmo ponto")
        void centroidShouldBeAverageForSameLocationResources() {
            DBScanResourceCluster clusterer = new DBScanResourceCluster(100.0, 2);

            // 3 recursos no mesmo ponto
            List<Resource> resources = List.of(
                    new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6)),
                    new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6)),
                    new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6))
            );

            List<DynamicResourceCluster> clusters = clusterer.cluster(resources);

            assertEquals(1, clusters.size());
            GeoPoint centroid = clusters.get(0).getCentroid();
            assertEquals(-23.5, centroid.lat(), 0.001);
            assertEquals(-46.6, centroid.lon(), 0.001);
        }

        @Test
        @DisplayName("Deve calcular velocidade média dos recursos")
        void shouldCalculateAverageSpeed() {
            // Usar minPoints=1 para garantir que recursos formem cluster
            DBScanResourceCluster clusterer = new DBScanResourceCluster(100.0, 1);

            Resource resource = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));
            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(resource));

            assertEquals(1, clusters.size());
            double expectedSpeed = ResourceType.WATER_TRUCK.getAverageSpeedKmh();
            assertEquals(expectedSpeed, clusters.get(0).getAverageSpeedKmh(), 0.001);
        }
    }
}