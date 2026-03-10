package com.suzano.graph.clustering;

import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.domain.resource.Resource;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;

import org.apache.commons.math3.ml.clustering.Cluster;
import org.apache.commons.math3.ml.clustering.Clusterable;
import org.apache.commons.math3.ml.clustering.DBSCANClusterer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Estratégia de agrupamento baseada no algoritmo DBSCAN.
 * <p>
 * DBSCAN (Density-Based Spatial Clustering of Applications with Noise) é um
 * algoritmo de clustering baseado em densidade que agrupa pontos próximos e
 * marca pontos isolados como ruído. Diferente do agrupamento por proximidade
 * simples, DBSCAN consegue identificar clusters de formas arbitrárias.
 * <p>
 * <b>Parâmetros:</b>
 * <ul>
 *   <li><b>eps (ε):</b> Raio máximo da vizinhança de um ponto (em km)</li>
 *   <li><b>minPts:</b> Número mínimo de pontos para formar um cluster denso</li>
 * </ul>
 * <p>
 * <b>Complexidade:</b> O(n²) no pior caso sem índice espacial. A implementação
 * do Apache Commons Math usa busca linear, mas para conjuntos pequenos de
 * recursos de combate a incêndio isso é aceitável.
 * <p>
 * <b>Vantagens sobre ProximityResourceCluster:</b>
 * <ul>
 *   <li>Detecta clusters de formas arbitrárias (não apenas circulares)</li>
 *   <li>Identifica pontos de ruído (recursos muito isolados)</li>
 *   <li>Não depende da ordem de processamento dos recursos</li>
 * </ul>
 * <p>
 * <b>Exemplo de uso:</b>
 * <pre>{@code
 * List<Resource> recursos = carregarRecursos();
 * ResourceCluster clusterer = new DBScanResourceCluster(3.0, 2); // 3km, min 2 pontos
 * List<DynamicResourceCluster> clusters = clusterer.cluster(recursos);
 * }</pre>
 *
 * @author Grupo 04
 * @version 1.0
 * @see ResourceCluster
 * @see DynamicResourceCluster
 * @see <a href="https://commons.apache.org/proper/commons-math/javadocs/api-3.6.1/org/apache/commons/math3/ml/clustering/DBSCANClusterer.html">
 *      Apache Commons Math DBSCANClusterer</a>
 * @since Sprint 2
 */
public class DBScanResourceCluster implements ResourceCluster {

    /** Raio padrão de vizinhança em quilômetros. */
    private static final double DEFAULT_EPS_KM = 5.0;

    /** Número mínimo padrão de pontos para formar um cluster. */
    private static final int DEFAULT_MIN_POINTS = 2;

    /** Fator de conversão aproximado de km para graus (na latitude do Brasil). */
    private static final double KM_TO_DEGREES = 1.0 / 111.0;

    private final double epsKm;
    private final int minPoints;

    /**
     * Cria um agrupador DBSCAN com parâmetros padrão (5 km, 2 pontos mínimos).
     */
    public DBScanResourceCluster() {
        this(DEFAULT_EPS_KM, DEFAULT_MIN_POINTS);
    }

    /**
     * Cria um agrupador DBSCAN com parâmetros customizados.
     *
     * @param epsKm     raio da vizinhança em quilômetros
     * @param minPoints número mínimo de pontos para formar um cluster
     * @throws IllegalArgumentException se epsKm <= 0 ou minPoints < 1
     */
    public DBScanResourceCluster(double epsKm, int minPoints) {
        if (epsKm <= 0) {
            throw new IllegalArgumentException("Epsilon deve ser positivo: " + epsKm);
        }
        if (minPoints < 1) {
            throw new IllegalArgumentException("MinPoints deve ser >= 1: " + minPoints);
        }
        this.epsKm = epsKm;
        this.minPoints = minPoints;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Implementação usando DBSCAN do Apache Commons Math. Recursos são agrupados
     * separadamente por tipo, e recursos sem localização ou classificados como
     * ruído pelo DBSCAN formam clusters individuais.
     */
    @Override
    public List<DynamicResourceCluster> cluster(List<Resource> resources) {
        Objects.requireNonNull(resources, "Lista de recursos não pode ser nula");

        // Separa recursos por tipo para clustering independente
        Map<ResourceType, List<Resource>> resourcesByType = new EnumMap<>(ResourceType.class);

        for (Resource resource : resources) {
            if (resource.getLocation() != null) {
                resourcesByType
                        .computeIfAbsent(resource.getType(), k -> new ArrayList<>())
                        .add(resource);
            }
        }

        List<DynamicResourceCluster> result = new ArrayList<>();

        // Aplica DBSCAN para cada tipo separadamente
        for (Map.Entry<ResourceType, List<Resource>> entry : resourcesByType.entrySet()) {
            List<DynamicResourceCluster> typeClusters = clusterByType(entry.getValue());
            result.addAll(typeClusters);
        }

        return result;
    }

    /**
     * Aplica DBSCAN a uma lista de recursos do mesmo tipo.
     */
    private List<DynamicResourceCluster> clusterByType(List<Resource> resources) {
        if (resources.isEmpty()) {
            return List.of();
        }

        // Converte recursos para pontos clusterizáveis
        List<ResourcePoint> points = new ArrayList<>(resources.size());
        for (Resource r : resources) {
            points.add(new ResourcePoint(r));
        }

        // Epsilon em graus (aproximação para lat/lon)
        double epsDegrees = epsKm * KM_TO_DEGREES;

        DBSCANClusterer<ResourcePoint> dbscan = new DBSCANClusterer<>(epsDegrees, minPoints);
        List<Cluster<ResourcePoint>> clusters = dbscan.cluster(points);

        List<DynamicResourceCluster> result = new ArrayList<>();

        // Converte clusters do DBSCAN para DynamicResourceCluster
        for (Cluster<ResourcePoint> cluster : clusters) {
            DynamicResourceCluster drc = buildCluster(cluster.getPoints());
            result.add(drc);
        }

        // Recursos marcados como ruído (não pertencem a nenhum cluster) formam clusters individuais
        for (ResourcePoint point : points) {
            if (!isInAnyCluster(point, clusters)) {
                result.add(buildSingleResourceCluster(point.getResource()));
            }
        }

        return result;
    }

    /**
     * Verifica se um ponto está em algum dos clusters.
     */
    private boolean isInAnyCluster(ResourcePoint point, List<Cluster<ResourcePoint>> clusters) {
        for (Cluster<ResourcePoint> cluster : clusters) {
            if (cluster.getPoints().contains(point)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Constrói um DynamicResourceCluster a partir de uma lista de pontos.
     */
    private DynamicResourceCluster buildCluster(List<ResourcePoint> points) {
        double sumLat = 0, sumLon = 0, sumAlt = 0;
        double sumSpeed = 0, sumMobilization = 0;
        ResourceType type = null;

        for (ResourcePoint point : points) {
            Resource r = point.getResource();
            GeoPoint loc = r.getLocation();

            if (type == null) {
                type = r.getType();
            }

            sumLat += loc.lat();
            sumLon += loc.lon();
            sumAlt += loc.altitude();
            sumSpeed += r.getAverageSpeedKmh();
            sumMobilization += r.getMobilizationTimeMinutes();
        }

        int n = points.size();
        GeoPoint centroid = new GeoPoint(sumLat / n, sumLon / n, sumAlt / n);

        return new DynamicResourceCluster(
                type,
                centroid,
                n,
                sumSpeed / n,
                sumMobilization / n
        );
    }

    /**
     * Constrói um cluster contendo um único recurso (para pontos de ruído).
     */
    private DynamicResourceCluster buildSingleResourceCluster(Resource resource) {
        return new DynamicResourceCluster(
                resource.getType(),
                resource.getLocation(),
                1,
                resource.getAverageSpeedKmh(),
                resource.getMobilizationTimeMinutes()
        );
    }

    /**
     * Retorna o raio de vizinhança configurado.
     *
     * @return epsilon em quilômetros
     */
    public double getEpsKm() {
        return epsKm;
    }

    /**
     * Retorna o número mínimo de pontos para formar um cluster.
     *
     * @return minPoints
     */
    public int getMinPoints() {
        return minPoints;
    }

    /**
     * Wrapper que adapta Resource para a interface Clusterable do Commons Math.
     * <p>
     * Usa coordenadas lat/lon como ponto 2D para o algoritmo de distância
     * euclidiana. Esta é uma aproximação razoável para áreas regionais.
     */
    private static class ResourcePoint implements Clusterable {
        private final Resource resource;
        private final double[] point;

        ResourcePoint(Resource resource) {
            this.resource = resource;
            GeoPoint loc = resource.getLocation();
            this.point = new double[]{loc.lat(), loc.lon()};
        }

        @Override
        public double[] getPoint() {
            return point;
        }

        Resource getResource() {
            return resource;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ResourcePoint that)) return false;
            return resource.equals(that.resource);
        }

        @Override
        public int hashCode() {
            return resource.hashCode();
        }
    }
}
