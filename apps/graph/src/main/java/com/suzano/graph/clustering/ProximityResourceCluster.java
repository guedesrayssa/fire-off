package com.suzano.graph.clustering;

import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.domain.resource.Resource;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Estratégia de agrupamento baseada em proximidade geográfica.
 * <p>
 * Agrupa recursos do mesmo tipo que estão dentro de um raio configurável.
 * Utiliza uma abordagem incremental: cada recurso é adicionado ao cluster
 * mais próximo compatível, ou cria um novo cluster se nenhum estiver no raio.
 * <p>
 * <b>Complexidade:</b> O(n²) no pior caso (recursos muito esparsos, cada um
 * forma seu próprio cluster). No caso típico, com recursos agrupados geograficamente,
 * a complexidade prática é O(n × k), onde k é o número de clusters formados.
 * O uso de {@link EnumMap} para indexar clusters por tipo evita comparações
 * desnecessárias entre tipos diferentes.
 * <p>
 * <b>Exemplo de uso:</b>
 * <pre>{@code
 * List<Resource> recursos = carregarRecursos();
 * ResourceCluster clusterer = new ProximityResourceCluster(3.0); // 3 km
 * List<DynamicResourceCluster> clusters = clusterer.cluster(recursos);
 * }</pre>
 *
 * @author Grupo 04
 * @version 1.0
 * @see ResourceCluster
 * @see DynamicResourceCluster
 * @since Sprint 2
 */
public class ProximityResourceCluster implements ResourceCluster {

    /** Raio padrão de agrupamento em quilômetros. */
    private static final double DEFAULT_GROUPING_RADIUS_KM = 5.0;

    private final double groupingRadiusKm;

    /**
     * Cria um agrupador com o raio padrão de 5 km.
     */
    public ProximityResourceCluster() {
        this(DEFAULT_GROUPING_RADIUS_KM);
    }

    /**
     * Cria um agrupador com raio customizado.
     *
     * @param groupingRadiusKm raio máximo para agrupar recursos (em km)
     * @throws IllegalArgumentException se o raio for menor ou igual a zero
     */
    public ProximityResourceCluster(double groupingRadiusKm) {
        if (groupingRadiusKm <= 0) {
            throw new IllegalArgumentException("Raio de agrupamento deve ser positivo: " + groupingRadiusKm);
        }
        this.groupingRadiusKm = groupingRadiusKm;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Implementação incremental com indexação por tipo de recurso.
     * Recursos sem localização definida são ignorados.
     */
    @Override
    public List<DynamicResourceCluster> cluster(List<Resource> resources) {
        Objects.requireNonNull(resources, "Lista de recursos não pode ser nula");

        // Usa builders temporários indexados por tipo para construção eficiente
        Map<ResourceType, List<ClusterBuilder>> buildersByType = new EnumMap<>(ResourceType.class);

        for (Resource resource : resources) {
            if (resource.getLocation() == null) {
                continue; // Ignora recursos sem localização
            }

            ResourceType type = resource.getType();
            List<ClusterBuilder> typeBuilders = buildersByType.computeIfAbsent(type, k -> new ArrayList<>());

            ClusterBuilder targetBuilder = findNearestBuilder(resource, typeBuilders);

            if (targetBuilder != null) {
                targetBuilder.addResource(resource);
            } else {
                typeBuilders.add(new ClusterBuilder(resource));
            }
        }

        // Converte builders para clusters imutáveis
        List<DynamicResourceCluster> result = new ArrayList<>();
        for (List<ClusterBuilder> typeBuilders : buildersByType.values()) {
            for (ClusterBuilder builder : typeBuilders) {
                result.add(builder.build());
            }
        }

        return result;
    }

    /**
     * Encontra o builder mais próximo que aceita o recurso.
     *
     * @param resource     recurso a ser agrupado
     * @param typeBuilders builders do mesmo tipo
     * @return builder encontrado ou null se nenhum estiver dentro do raio
     */
    private ClusterBuilder findNearestBuilder(Resource resource, List<ClusterBuilder> typeBuilders) {
        ClusterBuilder nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (ClusterBuilder builder : typeBuilders) {
            double distance = builder.distanceTo(resource);
            if (distance <= groupingRadiusKm && distance < minDistance) {
                minDistance = distance;
                nearest = builder;
            }
        }

        return nearest;
    }

    /**
     * Retorna o raio de agrupamento configurado.
     *
     * @return raio em quilômetros
     */
    public double getGroupingRadiusKm() {
        return groupingRadiusKm;
    }

    /**
     * Builder interno para construção incremental de clusters.
     * <p>
     * Acumula recursos e suas métricas durante o processo de agrupamento,
     * depois produz um {@link DynamicResourceCluster} imutável.
     */
    private static class ClusterBuilder {
        private final ResourceType type;
        private final List<Resource> resources = new ArrayList<>();
        private double sumLat = 0.0;
        private double sumLon = 0.0;
        private double sumAlt = 0.0;
        private double sumSpeed = 0.0;
        private double sumMobilization = 0.0;

        ClusterBuilder(Resource firstResource) {
            this.type = firstResource.getType();
            doAddResource(firstResource);
        }

        void addResource(Resource resource) {
            doAddResource(resource);
        }

        private void doAddResource(Resource resource) {
            resources.add(resource);
            GeoPoint loc = resource.getLocation();
            sumLat += loc.lat();
            sumLon += loc.lon();
            sumAlt += loc.altitude();
            sumSpeed += resource.getAverageSpeedKmh();
            sumMobilization += resource.getMobilizationTimeMinutes();
        }

        double distanceTo(Resource resource) {
            GeoPoint centroid = getCentroid();
            return centroid.preciseDistanceTo(resource.getLocation());
        }

        GeoPoint getCentroid() {
            int n = resources.size();
            return new GeoPoint(sumLat / n, sumLon / n, sumAlt / n);
        }

        DynamicResourceCluster build() {
            int n = resources.size();
            return new DynamicResourceCluster(
                    type,
                    getCentroid(),
                    n,
                    sumSpeed / n,
                    sumMobilization / n
            );
        }
    }
}
