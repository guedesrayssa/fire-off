package com.suzano.graph.clustering;

import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.domain.resource.Resource;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProximityResourceCluster - Agrupamento por proximidade")
class ProximityResourceClusterTest {

    private ProximityResourceCluster clusterer;

    @BeforeEach
    void setUp() {
        clusterer = new ProximityResourceCluster();
    }

    @Nested
    @DisplayName("Construção")
    class Construction {

        @Test
        @DisplayName("Deve criar com raio padrão de 5 km")
        void shouldCreateWithDefaultRadius() {
            ProximityResourceCluster defaultClusterer = new ProximityResourceCluster();
            assertEquals(5.0, defaultClusterer.getGroupingRadiusKm());
        }

        @Test
        @DisplayName("Deve criar com raio customizado")
        void shouldCreateWithCustomRadius() {
            ProximityResourceCluster customClusterer = new ProximityResourceCluster(10.0);
            assertEquals(10.0, customClusterer.getGroupingRadiusKm());
        }

        @Test
        @DisplayName("Deve rejeitar raio zero ou negativo")
        void shouldRejectInvalidRadius() {
            assertThrows(IllegalArgumentException.class, () -> new ProximityResourceCluster(0));
            assertThrows(IllegalArgumentException.class, () -> new ProximityResourceCluster(-1));
        }
    }

    @Nested
    @DisplayName("Agrupamento básico")
    class BasicClustering {

        @Test
        @DisplayName("Deve retornar lista vazia para entrada vazia")
        void shouldReturnEmptyListForEmptyInput() {
            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of());
            assertTrue(clusters.isEmpty());
        }

        @Test
        @DisplayName("Deve criar cluster único para recurso único")
        void shouldCreateSingleClusterForSingleResource() {
            Resource resource = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(resource));

            assertEquals(1, clusters.size());
            assertEquals(1, clusters.get(0).getResourceCount());
            assertEquals(ResourceType.WATER_TRUCK, clusters.get(0).getType());
        }

        @Test
        @DisplayName("Deve ignorar recursos sem localização")
        void shouldIgnoreResourcesWithoutLocation() {
            Resource withLocation = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));
            Resource withoutLocation = new Resource(ResourceType.WATER_TRUCK);

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(withLocation, withoutLocation));

            assertEquals(1, clusters.size());
            assertEquals(1, clusters.get(0).getResourceCount());
        }

        @Test
        @DisplayName("Deve lançar exceção para lista nula")
        void shouldThrowForNullInput() {
            assertThrows(NullPointerException.class, () -> clusterer.cluster(null));
        }
    }

    @Nested
    @DisplayName("Agrupamento por proximidade")
    class ProximityClustering {

        @Test
        @DisplayName("Deve agrupar recursos próximos do mesmo tipo")
        void shouldGroupNearbyResourcesOfSameType() {
            // Dois recursos TRUCK a ~1.5 km de distância (dentro do raio de 5 km)
            Resource truck1 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.500, -46.600));
            Resource truck2 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.510, -46.605));

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(truck1, truck2));

            assertEquals(1, clusters.size());
            assertEquals(2, clusters.get(0).getResourceCount());
        }

        @Test
        @DisplayName("Deve separar recursos distantes do mesmo tipo")
        void shouldSeparateDistantResourcesOfSameType() {
            // Dois recursos TRUCK a ~50 km de distância (fora do raio de 5 km)
            Resource truck1 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));
            Resource truck2 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-24.0, -47.0));

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(truck1, truck2));

            assertEquals(2, clusters.size());
            assertTrue(clusters.stream().allMatch(c -> c.getResourceCount() == 1));
        }

        @Test
        @DisplayName("Deve separar recursos próximos de tipos diferentes")
        void shouldSeparateNearbyResourcesOfDifferentTypes() {
            // Dois recursos no mesmo local, mas tipos diferentes
            GeoPoint sameLocation = new GeoPoint(-23.5, -46.6);
            Resource truck = new Resource(ResourceType.WATER_TRUCK, sameLocation);
            Resource brigade = new Resource(ResourceType.UTILITY_VEHICLE, sameLocation);

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(truck, brigade));

            assertEquals(2, clusters.size());
            assertTrue(clusters.stream().anyMatch(c -> c.getType() == ResourceType.WATER_TRUCK));
            assertTrue(clusters.stream().anyMatch(c -> c.getType() == ResourceType.UTILITY_VEHICLE));
        }
    }

    @Nested
    @DisplayName("Cálculo do centroide")
    class CentroidCalculation {

        @Test
        @DisplayName("Centroide deve ser média das localizações")
        void centroidShouldBeAverageOfLocations() {
            // Recursos próximos o suficiente para agrupar (dentro de 5 km)
            Resource r1 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.500, -46.600));
            Resource r2 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.520, -46.620));

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(r1, r2));

            assertEquals(1, clusters.size());
            GeoPoint centroid = clusters.get(0).getCentroid();
            assertEquals(-23.510, centroid.lat(), 0.001);
            assertEquals(-46.610, centroid.lon(), 0.001);
        }
    }

    @Nested
    @DisplayName("Cenários complexos")
    class ComplexScenarios {

        @Test
        @DisplayName("Deve formar múltiplos clusters para múltiplos tipos")
        void shouldFormMultipleClustersForMultipleTypes() {
            List<Resource> resources = new ArrayList<>();

            // 3 trucks próximos
            resources.add(new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.50, -46.60)));
            resources.add(new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.51, -46.61)));
            resources.add(new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.52, -46.62)));

            // 2 brigades próximas
            resources.add(new Resource(ResourceType.UTILITY_VEHICLE, new GeoPoint(-23.50, -46.60)));
            resources.add(new Resource(ResourceType.UTILITY_VEHICLE, new GeoPoint(-23.51, -46.61)));

            // 1 aircraft isolado
            resources.add(new Resource(ResourceType.AIRPLANE, new GeoPoint(-24.0, -47.0)));

            List<DynamicResourceCluster> clusters = clusterer.cluster(resources);

            assertEquals(3, clusters.size());

            DynamicResourceCluster truckCluster = clusters.stream()
                    .filter(c -> c.getType() == ResourceType.WATER_TRUCK)
                    .findFirst().orElseThrow();
            assertEquals(3, truckCluster.getResourceCount());

            DynamicResourceCluster brigadeCluster = clusters.stream()
                    .filter(c -> c.getType() == ResourceType.UTILITY_VEHICLE)
                    .findFirst().orElseThrow();
            assertEquals(2, brigadeCluster.getResourceCount());

            DynamicResourceCluster aircraftCluster = clusters.stream()
                    .filter(c -> c.getType() == ResourceType.AIRPLANE)
                    .findFirst().orElseThrow();
            assertEquals(1, aircraftCluster.getResourceCount());
        }

        @Test
        @DisplayName("Deve usar raio customizado corretamente")
        void shouldUseCustomRadiusCorrectly() {
            // Recursos a ~3 km de distância
            Resource r1 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.500, -46.600));
            Resource r2 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.527, -46.600)); // ~3 km

            // Com raio de 5 km: deve agrupar
            ProximityResourceCluster largeRadius = new ProximityResourceCluster(5.0);
            List<DynamicResourceCluster> clustersLarge = largeRadius.cluster(List.of(r1, r2));
            assertEquals(1, clustersLarge.size());

            // Com raio de 2 km: deve separar
            ProximityResourceCluster smallRadius = new ProximityResourceCluster(2.0);
            List<DynamicResourceCluster> clustersSmall = smallRadius.cluster(List.of(r1, r2));
            assertEquals(2, clustersSmall.size());
        }
    }

    @Nested
    @DisplayName("Métricas do cluster")
    class ClusterMetrics {

        @Test
        @DisplayName("Deve calcular velocidade média dos recursos")
        void shouldCalculateAverageSpeed() {
            // ResourceType.WATER_TRUCK tem velocidade padrão definida no enum
            Resource r1 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6));
            Resource r2 = new Resource(ResourceType.WATER_TRUCK, new GeoPoint(-23.51, -46.61));

            List<DynamicResourceCluster> clusters = clusterer.cluster(List.of(r1, r2));

            // Velocidade média deve ser a do tipo TRUCK
            double expectedSpeed = ResourceType.WATER_TRUCK.getAverageSpeedKmh();
            assertEquals(expectedSpeed, clusters.get(0).getAverageSpeedKmh(), 0.001);
        }
    }
}