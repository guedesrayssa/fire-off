package com.suzano.core.domain.resource;

import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;

import java.util.Objects;
import java.util.UUID;

/**
 * Agrupamento dinâmico de recursos para otimização de fluxo.
 * <p>
 * Em vez de modelar cada recurso como um nó individual no grafo de alocação
 * (o que faria o grafo crescer demais em cenários com milhares de recursos),
 * esta classe representa um conjunto de recursos próximos e do mesmo tipo
 * agregado num único nó.
 * <p>
 * A ideia é simples: antes de rodar o algoritmo de Min-Cost Flow, um
 * passo de pré-processamento agrupa recursos que estão geograficamente
 * próximos e compartilham o mesmo tipo. Cada cluster vira um nó no grafo
 * com capacidade igual à quantidade de recursos agrupados. Isso transforma
 * o problema de alocação binária (cada recurso vai ou não) em um problema
 * de fluxo (quantos recursos do cluster vão para cada ocorrência).
 * <p>
 * O centroide do cluster é usado para calcular distâncias e custos de
 * deslocamento até as ocorrências. Como os recursos estão próximos entre si,
 * essa aproximação é razoável e simplifica muito o grafo.
 * <p>
 * O algoritmo de agrupamento ainda não está definido. Algumas opções incluem:
 * <ul>
 *   <li>Agrupamento por grade espacial (dividir o mapa em células)</li>
 *   <li>K-means ou DBSCAN para clustering baseado em densidade</li>
 *   <li>Agrupamento por distância máxima entre recursos</li>
 *   <li>Uso de estruturas espaciais como R-tree ou quadtree</li>
 * </ul>
 * <p>
 * Esta classe é imutável após construção e deve ser gerada pelo algoritmo
 * de clustering antes de cada execução do MCF (Min-Cost Flow).
 *
 * @author Grupo 04
 * @version 0.2
 * @see Resource
 * @see ResourceType
 * @since Sprint 2
 */
public class DynamicResourceCluster {

    private final String id;
    private final ResourceType type;
    private final GeoPoint centroid;
    private final int resourceCount;
    private final double averageSpeedKmh;
    private final double averageMobilizationTimeMinutes;

    /**
     * Cria um novo cluster de recursos.
     *
     * @param id                             identificador único do cluster
     * @param type                           tipo dos recursos agrupados (todos devem ser do mesmo tipo)
     * @param centroid                       ponto central do cluster (média das localizações)
     * @param resourceCount                  quantidade de recursos no cluster
     * @param averageSpeedKmh                velocidade média dos recursos em km/h
     * @param averageMobilizationTimeMinutes tempo médio de mobilização em minutos
     */
    public DynamicResourceCluster(String id,
                                  ResourceType type,
                                  GeoPoint centroid,
                                  int resourceCount,
                                  double averageSpeedKmh,
                                  double averageMobilizationTimeMinutes) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.type = Objects.requireNonNull(type, "Tipo não pode ser nulo");
        this.centroid = Objects.requireNonNull(centroid, "Centróide não pode ser nulo");

        if (resourceCount <= 0) {
            throw new IllegalArgumentException("Cluster deve ter pelo menos 1 recurso");
        }
        this.resourceCount = resourceCount;

        if (averageSpeedKmh <= 0) {
            throw new IllegalArgumentException("Velocidade deve ser positiva");
        }
        this.averageSpeedKmh = averageSpeedKmh;

        if (averageMobilizationTimeMinutes < 0) {
            throw new IllegalArgumentException("Tempo de mobilização não pode ser negativo");
        }
        this.averageMobilizationTimeMinutes = averageMobilizationTimeMinutes;
    }

    /**
     * Cria um cluster com UUID gerado automaticamente.
     *
     * @param type                           tipo dos recursos
     * @param centroid                       ponto central
     * @param resourceCount                  quantidade de recursos
     * @param averageSpeedKmh                velocidade média
     * @param averageMobilizationTimeMinutes tempo de mobilização médio
     */
    public DynamicResourceCluster(ResourceType type,
                                  GeoPoint centroid,
                                  int resourceCount,
                                  double averageSpeedKmh,
                                  double averageMobilizationTimeMinutes) {
        this(UUID.randomUUID().toString(), type, centroid, resourceCount,
                averageSpeedKmh, averageMobilizationTimeMinutes);
    }

    /**
     * Cria um cluster usando os parâmetros padrão do tipo de recurso.
     *
     * @param type          tipo dos recursos
     * @param centroid      ponto central
     * @param resourceCount quantidade de recursos
     */
    public DynamicResourceCluster(ResourceType type, GeoPoint centroid, int resourceCount) {
        this(type, centroid, resourceCount,
                type.getAverageSpeedKmh(),
                type.getMobilizationTimeMinutes());
    }

    /**
     * Retorna o identificador único do cluster.
     *
     * @return ID do cluster
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o tipo dos recursos agrupados.
     * Todos os recursos em um cluster são do mesmo tipo.
     *
     * @return tipo do recurso
     */
    public ResourceType getType() {
        return type;
    }

    /**
     * Retorna o centróide do cluster.
     * Este ponto representa a localização média dos recursos agrupados
     * e é usado para calcular distâncias até as ocorrências.
     *
     * @return ponto central do cluster
     */
    public GeoPoint getCentroid() {
        return centroid;
    }

    /**
     * Retorna a quantidade de recursos no cluster.
     * Este valor define a capacidade do nó no grafo de fluxo.
     *
     * @return número de recursos agrupados
     */
    public int getResourceCount() {
        return resourceCount;
    }

    /**
     * Retorna a capacidade do cluster (sinônimo de resourceCount).
     * Usado para compatibilidade com a modelagem de fluxo.
     *
     * @return capacidade do nó no grafo
     */
    public int getCapacity() {
        return resourceCount;
    }

    /**
     * Retorna a velocidade média dos recursos em km/h.
     *
     * @return velocidade média
     */
    public double getAverageSpeedKmh() {
        return averageSpeedKmh;
    }

    /**
     * Retorna o tempo médio de mobilização em minutos.
     *
     * @return tempo de mobilização médio
     */
    public double getAverageMobilizationTimeMinutes() {
        return averageMobilizationTimeMinutes;
    }

    /**
     * Calcula a distância do centróide até um ponto de destino.
     *
     * @param destination ponto de destino
     * @return distância em km
     */
    public double distanceTo(GeoPoint destination) {
        return centroid.distanceTo(destination);
    }

    /**
     * Estima o tempo de resposta até um ponto de destino.
     * Considera o tempo de mobilização mais o tempo de deslocamento.
     *
     * @param destination ponto de destino
     * @return tempo estimado em minutos
     */
    public double estimateResponseTimeMinutes(GeoPoint destination) {
        double distanceKm = distanceTo(destination);
        double travelTimeMinutes = (distanceKm / averageSpeedKmh) * 60;
        return averageMobilizationTimeMinutes + travelTimeMinutes;
    }

    /**
     * Verifica se o cluster consegue atingir o destino dentro do tempo limite.
     *
     * @param destination ponto de destino
     * @param maxMinutes  tempo máximo em minutos
     * @return true se consegue chegar a tempo
     */
    public boolean canReachWithin(GeoPoint destination, double maxMinutes) {
        return estimateResponseTimeMinutes(destination) <= maxMinutes;
    }

}
