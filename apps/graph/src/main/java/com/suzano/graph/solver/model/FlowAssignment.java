package com.suzano.graph.solver.model;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.resource.DynamicResourceCluster;

import java.util.Objects;

/**
 * Representa uma alocação individual de recursos de um cluster para um incidente.
 *
 * @param cluster  cluster de origem dos recursos alocados
 * @param incident incidente de destino que receberá os recursos
 * @param flow     quantidade de recursos alocados (unidades)
 * @param cost     custo total desta alocação (flow * custo unitário)
 */
public record FlowAssignment(
        DynamicResourceCluster cluster,
        Incident incident,
        int flow,
        double cost
) {

    /**
     * Construtor com validação.
     */
    public FlowAssignment {
        Objects.requireNonNull(cluster, "cluster não pode ser nulo");
        Objects.requireNonNull(incident, "incident não pode ser nulo");
        if (flow < 0) {
            throw new IllegalArgumentException("flow não pode ser negativo: " + flow);
        }
        if (cost < 0) {
            throw new IllegalArgumentException("cost não pode ser negativo: " + cost);
        }
    }

    /**
     * Retorna o custo unitário desta alocação.
     *
     * @return custo por unidade de recurso alocado
     */
    public double unitCost() {
        return flow > 0 ? cost / flow : 0.0;
    }
}
