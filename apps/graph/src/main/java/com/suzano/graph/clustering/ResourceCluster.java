package com.suzano.graph.clustering;

import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.domain.resource.Resource;

import java.util.List;

/**
 * Interface para estratégias de agrupamento de recursos de combate a incêndio.
 * <p>
 * Define o contrato para algoritmos que agrupam recursos próximos do mesmo tipo,
 * reduzindo a complexidade do grafo de fluxo usado no algoritmo de alocação.
 * Diferentes implementações podem usar critérios distintos (proximidade geográfica,
 * capacidade, tempo de resposta, etc.).
 *
 * @author Grupo 04
 * @version 1.0
 * @see DynamicResourceCluster
 * @see ProximityResourceCluster
 * @since Sprint 2
 */
public interface ResourceCluster {

    /**
     * Agrupa uma lista de recursos em clusters dinâmicos.
     * <p>
     * Recursos do mesmo tipo que atendem aos critérios de agrupamento da implementação
     * são combinados em um único {@link DynamicResourceCluster}. Recursos que não
     * podem ser agrupados formam clusters individuais.
     *
     * @param resources lista de recursos a serem agrupados (não pode ser nula)
     * @return lista de clusters contendo todos os recursos agrupados
     * @throws NullPointerException se resources for nulo
     */
    List<DynamicResourceCluster> cluster(List<Resource> resources);
}
