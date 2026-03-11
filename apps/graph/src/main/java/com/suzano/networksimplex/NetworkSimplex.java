package com.suzano.networksimplex;

import com.suzano.graph.flow.Arc;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.FlowSolution;
import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.SolverType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementação do algoritmo Network Simplex para o problema de Fluxo de Custo Mínimo.
 * <p>
 * O Network Simplex é uma especialização do método Simplex para redes, explorando
 * a estrutura de árvore geradora mínima para realizar pivots eficientes. A cada iteração:
 * <ul>
 *   <li>Um arco com custo reduzido negativo entra na árvore ({@code findEnteringArc})</li>
 *   <li>O ciclo gerado é identificado ({@code findCycle})</li>
 *   <li>Fluxo é enviado ao longo do ciclo ({@code augmentFlow})</li>
 *   <li>A árvore e os potenciais são atualizados ({@code updateTree}, {@code updatePotentials})</li>
 * </ul>
 * <p>
 * O algoritmo termina quando nenhum arco com custo reduzido negativo existe,
 * garantindo otimalidade pela teoria da dualidade.
 * <p>
 * Esta classe não modifica {@link Graph} nem {@link Arc} — todo estado algorítmico
 * (árvore, potenciais, arcos artificiais) é mantido internamente.
 *
 * @see Graph
 * @see Arc
 * @see TreeNodeData
 * @see Cycle
 * @see PivotResult
 * @see MinCostFlowSolver
 */
public class NetworkSimplex implements MinCostFlowSolver {

    // Custo artificial usado nos arcos big-M da spanning tree inicial.
    // Calculado dinamicamente como: max(custo real) * nodeCount * 1000.
    // Deve ser grande o suficiente para que qualquer solução que use um arco artificial
    // tenha custo maior que a solução ótima real — assim os artificiais são sempre
    // expulsos da base durante os pivots. Um valor fixo (ex: 1e9) falha quando os
    // custos reais também são grandes, causando perda de precisão numérica nos
    // cálculos de custo reduzido (c̄_ij = c_ij + π_i - π_j).
    private final double bigM;

    // Grafo de fluxo sobre o qual o algoritmo opera
    private final Graph graph;

    // Estrutura da árvore geradora mínima: tree[i] contém dados do nó i
    // Tamanho nodeCount + 1: índice nodeCount é reservado para a raiz artificial
    private final TreeNodeData[] tree;

    // Conjunto de arcos atualmente na árvore geradora mínima
    private final Set<Arc> treeArcs;

    // Arcos artificiais com custo BIG_M criados na inicialização
    // getAllArcs(), getTotalCost() e getSolutionArcs()
    private final List<Arc> artificialArcs;

    // Limite máximo de iterações como proteção contra ciclagem por degeneração
    private int maxIterations;

    // Contador total de operações de pivot realizadas — reportado em SolverMetrics.pivotOperations
    private int pivotOperations;

    /**
     * Constrói um {@code NetworkSimplex} associado ao grafo fornecido.
     * <p>
     * O array de árvore é alocado com tamanho {@code nodeCount + 1} para incluir
     * o nó raiz artificial usado na inicialização via big-M.
     *
     * @param graph grafo de fluxo sobre o qual o algoritmo será executado
     */
    public NetworkSimplex(Graph graph) {
        this.graph = graph;
        this.bigM = computeBigM(graph);
        this.tree = new TreeNodeData[graph.getNodeCount() + 1];
        this.treeArcs = new HashSet<>();
        this.artificialArcs = new ArrayList<>();
        this.maxIterations = 10 * graph.getNodeCount() * (graph.getArcCount() + 1);
        this.pivotOperations = 0;
    }

    /**
     * Calcula o custo big-M proporcional ao maior custo real do grafo.
     * <p>
     * O fator {@code nodeCount * 1000} garante que mesmo um caminho completo
     * passando por todos os nós com o maior custo possível ainda seja menor que big-M,
     * sem ser grande o suficiente para causar problemas de precisão numérica.
     *
     * @param graph grafo cujos arcos serão analisados
     * @return valor de big-M adequado para este grafo
     */
    private static double computeBigM(Graph graph) {
        double maxCost = graph.getAllArcs().stream()
            .mapToDouble(Arc::getCost)
            .max()
            .orElse(1.0);
        return maxCost * graph.getNodeCount() * 1000;
    }

    /**
     * Retorna o tipo deste solver.
     *
     * @return {@link SolverType#NETWORK_SIMPLEX}
     */
    @Override
    public SolverType getType() {
        return SolverType.NETWORK_SIMPLEX;
    }

    /**
     * Resolve o problema de fluxo de custo mínimo no grafo fornecido.
     * <p>
     * Implementação pendente — será desenvolvida nos to-dos 6–17.
     *
     * @param graph grafo bipartido com clusters e incidentes
     * @return solução contendo alocações, custo total, viabilidade e métricas
     */
    @Override
    public FlowSolution solve(Graph graph) {
        throw new UnsupportedOperationException("Network Simplex: solve() ainda não implementado (to-dos 6–17).");
    }

    /**
     * Calcula o custo reduzido de um arco com base nos potenciais atuais da árvore.
     * <p>
     * Custo reduzido: {@code c̄_{ij} = c_{ij} + π_i - π_j}
     * <p>
     * Um arco fora da árvore com custo reduzido negativo indica que inserí-lo
     * na base reduz o custo total da solução.
     *
     * @param arc arco para o qual calcular o custo reduzido
     * @return custo reduzido do arco
     */
    private double reducedCost(Arc arc) {
        return arc.getCost() + tree[arc.getFrom()].potential - tree[arc.getTo()].potential;
    }

    /**
     * Verifica que o grafo está balanceado, ou seja, que a soma de todos os net supplies é zero.
     * <p>
     * O Network Simplex (e qualquer algoritmo de fluxo de custo mínimo) exige que
     * {@code Σ getNetSupply(i) == 0} para que exista solução viável. Um desequilíbrio
     * indica que a quantidade total de oferta não cobre a demanda total (ou vice-versa),
     * tornando o problema insolúvel independentemente do algoritmo usado.
     *
     * @throws IllegalStateException se a soma dos net supplies não for zero
     */
    private void validateBalance() {
        int totalNetSupply = 0;
        for (int i = 0; i < graph.getNodeCount(); i++) {
            totalNetSupply += graph.getNetSupply(i);
        }
        if (totalNetSupply != 0) {
            throw new IllegalStateException(
                "Grafo desbalanceado: Σ netSupply = " + totalNetSupply +
                ". O problema não possui solução viável.");
        }
    }

    /**
     * Cria os arcos artificiais com custo {@code bigM} que formam a spanning tree inicial.
     * <p>
     * Para cada nó real {@code i}, cria um arco artificial conectando-o ao nó raiz
     * artificial (índice {@code nodeCount}). A direção e o fluxo inicial dependem do
     * net supply do nó:
     * <ul>
     *   <li>Se {@code netSupply > 0} (oferta): arco de {@code i} → raiz, fluxo = netSupply</li>
     *   <li>Se {@code netSupply < 0} (demanda): arco de raiz → {@code i}, fluxo = |netSupply|</li>
     *   <li>Se {@code netSupply == 0}: arco de {@code i} → raiz, capacidade 1, fluxo = 0
     *       (necessário para manter a spanning tree completa com {@code nodeCount} arcos)</li>
     * </ul>
     * <p>
     * A direção importa: determina o sinal do potencial calculado em
     * {@link #computePotentials()}. Direção invertida produz potenciais incorretos
     * silenciosamente, corrompendo todos os cálculos de custo reduzido.
     * <p>
     * Os arcos artificiais são armazenados em {@code artificialArcs} e nunca adicionados
     * ao {@link Graph}, preservando {@code getAllArcs()}, {@code getTotalCost()} e
     * {@code getSolutionArcs()}.
     */
    private void addArtificialArcs() {
        int root = graph.getNodeCount(); // índice do nó raiz artificial

        for (int i = 0; i < graph.getNodeCount(); i++) {
            int netSupply = graph.getNetSupply(i);
            Arc artificial;

            if (netSupply >= 0) {
                // Nó de oferta (ou neutro): fluxo sai de i para a raiz
                int capacity = Math.max(netSupply, 1);
                artificial = new Arc(i, root, bigM, capacity);
                if (netSupply > 0) {
                    artificial.addFlow(netSupply);
                }
            } else {
                // Nó de demanda: fluxo entra em i vindo da raiz
                int capacity = -netSupply;
                artificial = new Arc(root, i, bigM, capacity);
                artificial.addFlow(capacity);
            }

            artificialArcs.add(artificial);
            treeArcs.add(artificial);
        }
    }

    /**
     * Inicializa a estrutura {@code tree[]} de todos os nós usando os arcos artificiais.
     * <p>
     * Após a criação dos arcos artificiais em {@link #addArtificialArcs()}, todos os nós
     * reais são filhos diretos da raiz artificial na spanning tree inicial. Isso resulta
     * em uma árvore estrela com profundidade 1 para todos os nós reais.
     * <p>
     * A raiz artificial (índice {@code nodeCount}) é inicializada com {@code parent = -1},
     * {@code parentArc = null} e {@code depth = 0}.
     */
    private void buildSpanningTree() {
        int root = graph.getNodeCount();

        // Inicializar a raiz artificial
        tree[root] = new TreeNodeData(-1, null, 0, 0.0);

        // Cada nó real aponta para a raiz via seu arco artificial
        for (int i = 0; i < graph.getNodeCount(); i++) {
            Arc parentArc = artificialArcs.get(i);
            tree[i] = new TreeNodeData(root, parentArc, 1);
        }
    }

    /**
     * Calcula os potenciais duais π_i de todos os nós via DFS a partir da raiz.
     * <p>
     * Para cada arco {@code (pai → filho)} na árvore, o potencial do filho é determinado
     * pela condição de complementaridade da árvore: o custo reduzido de todo arco na
     * árvore deve ser zero. Isso implica:
     * <pre>
     *   c̄_ij = c_ij + π_i - π_j = 0  →  π_j = π_i + c_ij  (se arco pai→filho)
     *                                      π_i = π_j - c_ij  (se arco filho→pai, i.e. reverso)
     * </pre>
     * <p>
     * A propagação usa {@link Arc#other(int)} para navegar na árvore independentemente
     * da direção do arco, verificando qual extremo é o filho pelo índice do nó atual.
     */
    private void computePotentials() {
        int root = graph.getNodeCount();
        int totalNodes = root + 1;
        boolean[] visited = new boolean[totalNodes];

        // DFS iterativo a partir da raiz
        int[] stack = new int[totalNodes];
        int top = 0;
        stack[top++] = root;
        visited[root] = true;

        while (top > 0) {
            int node = stack[--top];

            // Iterar sobre todos os nós para encontrar filhos na árvore
            for (int i = 0; i < totalNodes; i++) {
                if (!visited[i] && tree[i] != null && tree[i].parent == node) {
                    Arc arc = tree[i].parentArc;
                    // Propagar potencial: π_filho = π_pai - c_ij se arco vai de pai→filho
                    //                               π_filho = π_pai + c_ij se arco vai de filho→pai
                    if (arc.getFrom() == node) {
                        tree[i].potential = tree[node].potential - arc.getCost();
                    } else {
                        tree[i].potential = tree[node].potential + arc.getCost();
                    }
                    visited[i] = true;
                    stack[top++] = i;
                }
            }
        }
    }

    /**
     * Constrói a spanning tree inicial e calcula os potenciais, preparando o algoritmo
     * para iniciar o loop de pivots.
     * <p>
     * Limpa o estado de execuções anteriores antes de inicializar, garantindo que
     * {@code solve()} possa ser chamado múltiplas vezes no mesmo objeto.
     * <p>
     * Orquestra os quatro passos de inicialização em sequência:
     * <ol>
     *   <li>{@link #validateBalance()} — verifica viabilidade do problema</li>
     *   <li>{@link #addArtificialArcs()} — cria spanning tree inicial via big-M</li>
     *   <li>{@link #buildSpanningTree()} — inicializa {@code tree[]} com parent/depth</li>
     *   <li>{@link #computePotentials()} — calcula π_i para todos os nós</li>
     * </ol>
     *
     * @throws IllegalStateException se o grafo não estiver balanceado
     */
    private void buildInitialTree() {
        // Limpar estado de execuções anteriores
        treeArcs.clear();
        artificialArcs.clear();
        pivotOperations = 0;

        validateBalance();
        addArtificialArcs();
        buildSpanningTree();
        computePotentials();
    }

}
