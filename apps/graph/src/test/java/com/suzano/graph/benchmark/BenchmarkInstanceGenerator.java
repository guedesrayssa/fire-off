package com.suzano.graph.benchmark;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import com.suzano.graph.benchmark.BenchmarkInstance.InstanceConfig;
import com.suzano.graph.flow.Graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Gera instâncias de benchmark híbridas (dados reais + variação sintética).
 * <p>
 * A geração usa como base a região do Vale do Paraíba em São Paulo,
 * onde a Suzano possui operações florestais. Os pontos são gerados
 * aleatoriamente dentro de um bounding box realista.
 */
public class BenchmarkInstanceGenerator {

    // Bounding box do Vale do Paraíba (SP) - região de operação da Suzano
    private static final double MIN_LAT = -23.8;
    private static final double MAX_LAT = -22.5;
    private static final double MIN_LON = -46.5;
    private static final double MAX_LON = -44.5;

    private static final ResourceType[] RESOURCE_TYPES = ResourceType.values();

    /**
     * Gera uma única instância de benchmark com a configuração especificada.
     *
     * @param config configuração da instância
     * @return instância de benchmark pronta para execução
     */
    public BenchmarkInstance generate(InstanceConfig config) {
        var random = new Random(config.seed());
        var instanceId = String.format("%s_%d", config.toKey(), config.seed());

        var clusters = generateClusters(config, random);
        var incidents = generateIncidents(config, random);
        var graph = buildGraph(clusters, incidents, config.targetFlow(), random);
        int expectedTotalFlow = calculateExpectedFlow(graph);

        return new BenchmarkInstance(instanceId, graph, config, expectedTotalFlow);
    }

    /**
     * Gera múltiplas instâncias para a mesma configuração com seeds diferentes.
     * Útil para análise estatística.
     *
     * @param config        configuração base
     * @param numInstances  quantidade de instâncias a gerar
     * @param baseSeed      seed inicial (cada instância usa baseSeed + i)
     * @return lista de instâncias geradas
     */
    public List<BenchmarkInstance> generateMultiple(InstanceConfig config, int numInstances, long baseSeed) {
        var instances = new ArrayList<BenchmarkInstance>(numInstances);
        for (int i = 0; i < numInstances; i++) {
            var instanceConfig = new InstanceConfig(
                    config.numClusters(),
                    config.numResourceTypes(),
                    config.numIncidents(),
                    config.targetFlow(),
                    baseSeed + i
            );
            instances.add(generate(instanceConfig));
        }
        return instances;
    }

    private List<DynamicResourceCluster> generateClusters(InstanceConfig config, Random random) {
        var clusters = new ArrayList<DynamicResourceCluster>(config.numClusters());
        int typesToUse = Math.min(config.numResourceTypes(), RESOURCE_TYPES.length);

        for (int i = 0; i < config.numClusters(); i++) {
            var type = RESOURCE_TYPES[i % typesToUse];
            var location = randomPoint(random);
            int resourceCount = 5 + random.nextInt(16); // 5-20 recursos por cluster

            clusters.add(new DynamicResourceCluster(type, location, resourceCount));
        }

        return clusters;
    }

    private List<Incident> generateIncidents(InstanceConfig config, Random random) {
        var incidents = new ArrayList<Incident>(config.numIncidents());

        for (int i = 0; i < config.numIncidents(); i++) {
            var location = randomPoint(random);
            var farm = new Farm("Fazenda " + (i + 1));
            farm.setLocation(location);

            // Risco entre 1 e 5 (distribuição uniforme)
            int risk = 1 + random.nextInt(5);
            // Demanda proporcional ao risco: ceiling(risk / 2)
            int demand = (int) Math.ceil(risk / 2.0);

            var incident = new Incident(
                    i + 1,
                    farm,
                    location,
                    IncidentStatus.OPEN,
                    risk,
                    1.0 + random.nextDouble() * 4.0 // área entre 1 e 5 hectares
            );

            incidents.add(incident);
        }

        return incidents;
    }

    private Graph buildGraph(List<DynamicResourceCluster> clusters, List<Incident> incidents,
                             int targetFlow, Random random) {
        var graph = new Graph(clusters, incidents);

        // Calcular supply total disponível
        int totalSupply = clusters.stream().mapToInt(DynamicResourceCluster::getResourceCount).sum();

        // Calcular demand total dos incidentes
        int baseDemand = incidents.size() * 2; // média de 2 por incidente

        // Ajustar supply para atingir o targetFlow
        // Se targetFlow > totalSupply, ajustamos as demandas
        int effectiveFlow = Math.min(targetFlow, totalSupply);

        // Distribuir supply entre clusters
        distributeSupply(graph, clusters, effectiveFlow);

        // Distribuir demand entre incidentes
        distributeDemand(graph, incidents, effectiveFlow, random);

        // Criar arcos entre clusters e incidentes
        for (var cluster : clusters) {
            for (var incident : incidents) {
                double distance = cluster.getCentroid().distanceTo(incident.getCenterLocation());
                double cost = calculateCost(cluster, incident, distance);
                int capacity = cluster.getResourceCount();

                graph.addArc(cluster, incident, cost, capacity);
            }
        }

        // Salvar estado original para permitir múltiplas execuções
        graph.saveOriginalState();

        return graph;
    }

    private void distributeSupply(Graph graph, List<DynamicResourceCluster> clusters, int targetFlow) {
        int totalCapacity = clusters.stream().mapToInt(DynamicResourceCluster::getResourceCount).sum();

        if (totalCapacity <= targetFlow) {
            // Todos os recursos disponíveis como supply
            for (var cluster : clusters) {
                graph.setSupply(cluster, cluster.getResourceCount());
            }
        } else {
            // Distribuir proporcionalmente até atingir targetFlow
            int remaining = targetFlow;
            for (int i = 0; i < clusters.size() && remaining > 0; i++) {
                var cluster = clusters.get(i);
                int supply = Math.min(cluster.getResourceCount(), remaining);
                graph.setSupply(cluster, supply);
                remaining -= supply;
            }
        }
    }

    private void distributeDemand(Graph graph, List<Incident> incidents, int targetFlow, Random random) {
        // Distribuir demanda baseada no nível de cada incidente
        int totalLevel = incidents.stream().mapToInt(Incident::getLevel).sum();

        int remaining = targetFlow;
        for (int i = 0; i < incidents.size() && remaining > 0; i++) {
            var incident = incidents.get(i);
            // Demanda proporcional ao nível de risco
            int demand = (int) Math.ceil((double) incident.getLevel() / totalLevel * targetFlow);
            demand = Math.min(demand, remaining);
            demand = Math.max(demand, 1); // pelo menos 1
            graph.setDemand(incident, demand);
            remaining -= demand;
        }

        // Se sobrou, distribuir no último incidente
        if (remaining > 0 && !incidents.isEmpty()) {
            var last = incidents.get(incidents.size() - 1);
            graph.setDemand(last, graph.getDemand(graph.getIncidentIndex(last)) + remaining);
        }
    }

    private double calculateCost(DynamicResourceCluster cluster, Incident incident, double distanceKm) {
        // Custo = tempo de resposta estimado em minutos
        // Combina tempo de mobilização + tempo de viagem
        return cluster.estimateResponseTimeMinutes(incident.getCenterLocation());
    }

    private int calculateExpectedFlow(Graph graph) {
        int totalSupply = 0;
        int totalDemand = 0;

        for (int i = 0; i < graph.getNodeCount(); i++) {
            totalSupply += graph.getSupply(i);
            totalDemand += graph.getDemand(i);
        }

        return Math.min(totalSupply, totalDemand);
    }

    private GeoPoint randomPoint(Random random) {
        double lat = MIN_LAT + random.nextDouble() * (MAX_LAT - MIN_LAT);
        double lon = MIN_LON + random.nextDouble() * (MAX_LON - MIN_LON);
        return new GeoPoint(lat, lon);
    }
}
