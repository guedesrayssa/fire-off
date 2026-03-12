package com.suzano.graph.solver.impl.ortools.networksimplex;

import com.suzano.graph.flow.Arc;

/**
 * Armazena os dados estruturais de um nó na árvore geradora básica do Network Simplex.
 * <p>
 * Cada instância representa um nó do grafo e mantém as informações necessárias
 * para navegar pela árvore, calcular custos reduzidos e atualizar potenciais
 * após cada pivot.
 * <p>
 * O array de {@code TreeNodeData} em {@link NetworkSimplex} tem tamanho {@code nodeCount + 1},
 * onde o índice extra {@code nodeCount} é reservado para o nó raiz artificial.
 *
 * @see NetworkSimplex
 * @see Arc
 */
public class TreeNodeData {

    // Índice do nó pai na árvore geradora (-1 se este nó é a raiz)
    public int parent;

    // Arco que conecta este nó ao seu pai (null se este nó é a raiz)
    public Arc parentArc;

    // Profundidade do nó na árvore (0 para a raiz, 1 para filhos diretos, etc.)
    public int depth;

    // Potencial π_i — variável dual associada ao nó i na formulação do problema de fluxo de custo mínimo
    public double potential;

    /**
     * Constrói um {@code TreeNodeData} com todos os campos explicitamente definidos.
     *
     * @param parent    índice do nó pai (-1 para a raiz)
     * @param parentArc arco que liga este nó ao pai (null para a raiz)
     * @param depth     profundidade na árvore
     * @param potential potencial dual π_i do nó
     */
    public TreeNodeData(int parent, Arc parentArc, int depth, double potential) {
        this.parent = parent;
        this.parentArc = parentArc;
        this.depth = depth;
        this.potential = potential;
    }

    /**
     * Constrói um {@code TreeNodeData} com potencial inicial zero.
     * Útil durante a inicialização da árvore antes de {@code computePotentials()}.
     *
     * @param parent    índice do nó pai (-1 para a raiz)
     * @param parentArc arco que liga este nó ao pai (null para a raiz)
     * @param depth     profundidade na árvore
     */
    public TreeNodeData(int parent, Arc parentArc, int depth) {
        this(parent, parentArc, depth, 0.0);
    }

    @Override
    public String toString() {
        return String.format("TreeNodeData[parent=%d, depth=%d, potential=%.4f, parentArc=%s]",
            parent, depth, potential, parentArc);
    }
}
