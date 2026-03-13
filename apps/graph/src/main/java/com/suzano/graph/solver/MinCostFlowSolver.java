package com.suzano.graph.solver;

import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.SolverType;

/**
 * Interface para algoritmos que resolvem o problema de fluxo de custo mínimo.
 * <p>
 * Implementações desta interface recebem um grafo bipartido com clusters de recursos
 * (oferta) e incidentes (demanda), e encontram a alocação de recursos que minimiza
 * o custo total respeitando as restrições de capacidade e demanda.
 * </p>
 *
 * <ul>
 *   <li>O grafo deve ter supply/demand configurados antes de chamar solve()</li>
 *   <li>A solução retornada é imutável</li>
 *   <li>O grafo vai ser modificado durante a execução (fluxos nos arcos)</li>
 *   <li>Métricas de execução são sempre coletadas e incluídas na solução</li>
 * </ul>
 *
 * @see FlowSolution
 */
public interface MinCostFlowSolver {

    /**
     * Resolve o problema de fluxo de custo mínimo no grafo fornecido.
     * <p>
     * O algoritmo encontra a alocação de recursos (fluxo) dos nós de oferta
     * para os nós de demanda que minimiza o custo total, respeitando:
     * <ul>
     *   <li>Capacidade máxima de cada arco</li>
     *   <li>Oferta disponível em cada cluster</li>
     *   <li>Demanda mínima de cada incidente</li>
     * </ul>
     * </p>
     *
     * @param graph grafo bipartido com clusters e incidentes
     * @return solução contendo alocações, custo total, viabilidade e métricas
     * @throws NullPointerException se graph for nulo
     */
    FlowSolution solve(Graph graph);

    /**
     * Retorna o tipo deste solver.
     *
     * @return tipo do algoritmo implementado
     */
    SolverType getType();
}
