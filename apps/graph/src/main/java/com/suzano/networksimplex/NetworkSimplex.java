package com.suzano.graph.solver.impl.networksimplex;

import com.suzano.graph.flow.Arc;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.model.FlowAssignment;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.SolverMetrics;
import com.suzano.graph.solver.model.SolverType;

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

    // Custo artificial usado nos arcos big-M da spanning tree inicial. Calculado dinamicamente como: max(custo real) * nodeCount * 1000.
    private double bigM;

    // Grafo de fluxo sobre o qual o algoritmo opera — atribuído a cada chamada de solve()
    private Graph graph;

    // Estrutura da árvore geradora mínima: tree[i] contém dados do nó i
    private TreeNodeData[] tree;
    // Lista de filhos na árvore geradora para permitir DFS em O(n)
    @SuppressWarnings("unchecked")
    private List<Integer>[] treeChildren;

    // Conjunto de arcos atualmente na árvore geradora mínima
    private Set<Arc> treeArcs;

    // Arcos artificiais com custo BIG_M criados na inicialização
    private List<Arc> artificialArcs;

    // Limite máximo de iterações como proteção contra ciclagem por degeneração
    private int maxIterations;

    // Contador total de operações de pivot realizadas — reportado em SolverMetrics.pivotOperations
    private int pivotOperations;

    // Excesso de oferta (Σ supply − Σ demand) absorvido por um nó sumidouro virtual. é igual a zero quando o grafo já estiver balanceado pelo chamador.
    private int slackDemand;

    // Arcos de custo 0 que ligam cada cluster ao nó sumidouro virtual. Presentes apenas quando slackDemand > 0.
    private List<Arc> slackArcs;

    /**
     * Constrói um {@code NetworkSimplex} sem grafo associado.
     * <p>
     * Todo o estado dependente do grafo ({@code tree[]}, {@code bigM}, {@code treeArcs}, etc.)
     * é inicializado a cada chamada de {@link #solve(Graph)}, permitindo que esta instância
     * seja reutilizada com grafos diferentes e criada via
     * {@link com.suzano.graph.solver.MinCostFlowSolverFactory} sem referência prévia a um grafo.
     */
    public NetworkSimplex() {
        // Estado dependente de grafo inicializado em solve()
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
     * A cada chamada o estado interno ({@code tree[]}, {@code bigM}, {@code treeArcs}, etc.)
     * é reinicializado para o grafo recebido, permitindo reutilização desta instância.
     * <p>
     * O loop principal de pivots executa as seguintes etapas até a otimalidade:
     * <ol>
     *   <li>Seleciona o arco entrante de menor custo reduzido ({@link #findEnteringArc}).
     *       Se nenhum existir, a solução é ótima.</li>
     *   <li>Identifica o ciclo formado ({@link #findCycle}).</li>
     *   <li>Envia fluxo pelo ciclo e obtém o arco sainte ({@link #augmentFlow}).</li>
     *   <li>Atualiza a topologia e os potenciais da árvore
     *       ({@link #updateTree}, {@link #updatePotentials}).</li>
     * </ol>
     * <p>
     * <b>Proteção contra ciclagem (edge case 20–21):</b> o loop é limitado a
     * {@code maxIterations} iterações. Pivots degenerados consecutivos (delta == 0)
     * são contados; ao ultrapassar {@code maxIterations / 10} degenerados seguidos,
     * a regra de seleção muda para a <em>Regra de Bland</em> (primeiro arco com custo
     * reduzido negativo, em vez do mínimo), garantindo terminação finita mesmo em
     * instâncias degeneradas.
     * <p>
     * <b>Grafos desconexos (edge case 19):</b> os arcos artificiais de {@link #addArtificialArcs}
     * conectam todo nó real à raiz artificial, tornando a spanning tree inicial sempre
     * uma estrela completa, independente da topologia do grafo original.
     *
     * @param graph grafo bipartido com clusters e incidentes
     * @return solução contendo alocações, custo total, viabilidade e métricas
     * @throws NullPointerException se {@code graph} for nulo
     */
    @Override
    public FlowSolution solve(Graph graph) {
        if (graph == null) {
            throw new NullPointerException("graph não pode ser nulo");
        }

        // Inicializar todo estado dependente do grafo — permite reutilização desta instância
        this.graph = graph;
        this.bigM = computeBigM(graph);
        this.treeArcs = new HashSet<>();
        this.artificialArcs = new ArrayList<>();
        this.pivotOperations = 0;

        // calcula excesso de oferta e cria nó sumidouro se necessário
        int totalNetSupply = 0;
        for (int i = 0; i < graph.getNodeCount(); i++) {
            totalNetSupply += graph.getNetSupply(i);
        }
        if (totalNetSupply < 0) {
            throw new IllegalStateException(
                "Grafo desbalanceado: Σ netSupply = " + totalNetSupply +
                ". A demanda total excede a oferta total — o problema não possui solução viável.");
        }
        // Se totalNetSupply > 0, um nó sumidouro virtual será criado internamente para absorver o excesso sem que o chamador precise balancear manualmente.
        this.slackDemand = totalNetSupply;
        this.slackArcs = new ArrayList<>();

        this.tree = new TreeNodeData[effectiveNodeCount() + 1];
        this.maxIterations = 10 * effectiveNodeCount() * (graph.getArcCount() + 1);

        long startTime = System.nanoTime();

        // --- Inicialização: spanning tree via big-M e potenciais ---
        buildInitialTree();

        // --- Loop principal de pivots ---
        int consecutiveDegeneratePivots = 0; // edge case 21: contagem de pivots degenerados seguidos
        boolean useBland = false;            // edge case 21: ativa regra de Bland após limiar

        for (int iter = 0; iter < maxIterations; iter++) { // edge case 20: limite máximo de iterações
            // Selecionar arco entrante
            Arc entering = useBland ? findEnteringArcBland() : findEnteringArc();
            if (entering == null) {
                break; // solução ótima encontrada
            }

            Cycle cycle = findCycle(entering);
            PivotResult pivot = augmentFlow(entering, cycle);
            updateTree(pivot);
            updatePotentials(pivot);
            pivotOperations++;

            // Rastrear degeneração consecutiva e ativar Bland se necessário
            if (pivot.isDegenerate()) {
                consecutiveDegeneratePivots++;
                if (!useBland && consecutiveDegeneratePivots > maxIterations / 10) {
                    useBland = true;
                }
            } else {
                consecutiveDegeneratePivots = 0;
                useBland = false;
            }
        }

        // --- Verificar viabilidade ---
        boolean feasible = true;
        try {
            checkFeasibility();
        } catch (IllegalStateException e) {
            feasible = false;
        }

        long elapsedNanos = System.nanoTime() - startTime;

        // --- Construir lista de alocações a partir dos arcos com fluxo positivo ---
        List<FlowAssignment> assignments = new ArrayList<>();
        for (Arc arc : this.graph.getSolutionArcs()) {
            // Ignorar arcos reversos/artificiais que não possuem cluster e incidente
            if (arc.getCluster() != null && arc.getIncident() != null) {
                assignments.add(new FlowAssignment(
                        arc.getCluster(),
                        arc.getIncident(),
                        arc.getFlow(),
                        arc.getCost() * arc.getFlow()
                ));
            }
        }

        SolverMetrics metrics = new SolverMetrics(
                SolverType.NETWORK_SIMPLEX,
                pivotOperations,   // iterations
                elapsedNanos,
                0,                 // dijkstraCalls — não aplicável ao Network Simplex
                pivotOperations,
                null               // extra — sem dados adicionais
        );

        return new FlowSolution(assignments, this.graph.getTotalCost(), feasible, metrics);
    }

    /**
     * Calcula o custo reduzido de um arco com base nos potenciais atuais da árvore.
     * <p>
     * Custo reduzido: {@code c̄_{ij} = c_{ij} − π_i + π_j}
     * <p>
     * A convenção adotada é consistente com {@link #computePotentials}: arcos na árvore
     * têm custo reduzido zero; arcos fora com {@code c̄ < 0} reduzem o custo total e
     * devem entrar na base.
     *
     * @param arc arco para o qual calcular o custo reduzido
     * @return custo reduzido do arco
     */
    private double reducedCost(Arc arc) {
        return arc.getCost() - tree[arc.getFrom()].potential + tree[arc.getTo()].potential;
    }

    /**
     * Retorna o número efetivo de nós do problema, incluindo o nó sumidouro virtual criado quando {@code slackDemand > 0}.
     * <p>
     * O nó raiz artificial sempre fica em {@code effectiveNodeCount()}, de forma que a {@code tree[]} tem tamanho {@code effectiveNodeCount() + 1}.
     */
    private int effectiveNodeCount() {
        return graph.getNodeCount() + (slackDemand > 0 ? 1 : 0);
    }

    /**
     * Reconstrói a lista de filhos de cada nó da árvore a partir dos ponteiros de pai.
     * <p>
     * Deve ser chamada após alterações estruturais de parent/parentArc em {@link #updateTree(PivotResult)}.
     */
    @SuppressWarnings("unchecked")
    private void rebuildTreeChildren() {
        int totalNodes = tree.length;
        treeChildren = (List<Integer>[]) new ArrayList[totalNodes];
        for (int i = 0; i < totalNodes; i++) {
            treeChildren[i] = new ArrayList<>();
        }

        for (int i = 0; i < totalNodes; i++) {
            TreeNodeData node = tree[i];
            if (node == null) {
                continue;
            }
            int parent = node.parent;
            if (parent >= 0 && parent < totalNodes) {
                treeChildren[parent].add(i);
            }
        }
    }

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
        int root = effectiveNodeCount(); // índice do nó raiz artificial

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

        // Nó sumidouro virtual: absorve o excesso de oferta com arcos de custo 0.
        // Cada cluster recebe um arco direto para o sumidouro, permitindo que recursos excedentes sejam descartados sem custo em vez de ficarem presos nos arcos artificiais (o que falsamente indicaria inviabilidade em checkFeasibility).
        if (slackDemand > 0) {
            int slackNode = graph.getNodeCount(); // índice do sumidouro virtual
            for (int i = 0; i < graph.getNumClusters(); i++) {
                slackArcs.add(new Arc(i, slackNode, 0.0, slackDemand));
            }
            // Arco artificial do sumidouro: root → slackNode (demanda = slackDemand)
            Arc slackArtificial = new Arc(root, slackNode, bigM, slackDemand);
            slackArtificial.addFlow(slackDemand);
            artificialArcs.add(slackArtificial);
            treeArcs.add(slackArtificial);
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
        int root = effectiveNodeCount();

        int totalNodes = root + 1;

        // Inicializar a raiz artificial
        tree[root] = new TreeNodeData(-1, null, 0, 0.0);

        // Inicializar lista de filhos para todos os nós
        treeChildren = (List<Integer>[]) new ArrayList[totalNodes];
        for (int i = 0; i < totalNodes; i++) {
            treeChildren[i] = new ArrayList<>();
        }

        // Cada nó real (e o sumidouro virtual, se existir) aponta para a raiz
        for (int i = 0; i < effectiveNodeCount(); i++) {
            Arc parentArc = artificialArcs.get(i);
            tree[i] = new TreeNodeData(root, parentArc, 1);
            treeChildren[root].add(i);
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
        int root = effectiveNodeCount();
        int totalNodes = root + 1;
        // DFS iterativo a partir da raiz usando lista de filhos (O(n))
        int[] stack = new int[totalNodes];
        int top = 0;
        stack[top++] = root;

        while (top > 0) {
            int node = stack[--top];
            for (int child : treeChildren[node]) {
                Arc arc = tree[child].parentArc;
                if (arc.getFrom() == node) {
                    tree[child].potential = tree[node].potential - arc.getCost();
                } else {
                    tree[child].potential = tree[node].potential + arc.getCost();
                }
                stack[top++] = child;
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
     *   <li>{@link #addArtificialArcs()} — cria spanning tree inicial via big-M
     *       (incluindo arco do sumidouro virtual quando {@code slackDemand > 0})</li>
     *   <li>{@link #buildSpanningTree()} — inicializa {@code tree[]} com parent/depth</li>
     *   <li>{@link #computePotentials()} — calcula π_i para todos os nós</li>
     * </ol>
     * O balanço de oferta/demanda é verificado em {@link #solve(Graph)} antes desta chamada.
     */
    private void buildInitialTree() {
        // Limpar estado de execuções anteriores
        treeArcs.clear();
        artificialArcs.clear();
        pivotOperations = 0;

        addArtificialArcs();
        buildSpanningTree();
        computePotentials();
    }

    /**
     * Seleciona o arco que entrará na base no próximo pivot (regra do menor custo reduzido).
     * <p>
     * Varre todos os arcos do grafo e os arcos artificiais, ignorando os que já estão
     * na árvore ({@code treeArcs}). Retorna o arco de menor custo reduzido se este for
     * negativo, sinalizando que a solução atual não é ótima.
     * <p>
     * Usa {@code 1e-9} como tolerância numérica para evitar pivots espúrios causados
     * por erros de ponto flutuante próximos de zero.
     *
     * @return o arco com custo reduzido mais negativo, ou {@code null} se a solução for ótima
     */
    private Arc findEnteringArc() {
        // Tolerância numérica para custo reduzido "negativo"
        final double EPSILON = 1e-9;

        Arc entering = null;
        double minReducedCost = -EPSILON;

        // Varrer arcos do grafo original
        for (Arc arc : graph.getAllArcs()) {
            if (treeArcs.contains(arc)) {
                continue;
            }
            if (arc.getResidualCapacity() <= 0) {
                continue; // arco sem capacidade residual não pode entrar na base
            }
            double rc = reducedCost(arc);
            if (rc < minReducedCost) {
                minReducedCost = rc;
                entering = arc;
            }
        }

        // Varrer arcos artificiais (podem ter custo reduzido negativo em infactibilidade)
        for (Arc arc : artificialArcs) {
            if (treeArcs.contains(arc)) {
                continue;
            }
            if (arc.getResidualCapacity() <= 0) {
                continue; // arco artificial saturado não pode entrar na base
            }
            double rc = reducedCost(arc);
            if (rc < minReducedCost) {
                minReducedCost = rc;
                entering = arc;
            }
        }

        // Varrer arcos de custo 0 para o sumidouro virtual
        for (Arc arc : slackArcs) {
            if (treeArcs.contains(arc) || arc.getResidualCapacity() <= 0) {
                continue;
            }
            double rc = reducedCost(arc);
            if (rc < minReducedCost) {
                minReducedCost = rc;
                entering = arc;
            }
        }

        return entering;
    }

    /**
     * Encontra o ciclo formado pela inserção de {@code entering} na árvore geradora.
     * <p>
     * O ciclo é: {@code entering} (de {@code u} a {@code v}) + caminho de {@code v}
     * até o LCA + caminho do LCA até {@code u}. A direção de travessia de cada arco
     * determina se o fluxo deve ser aumentado ({@code forward=true}) ou
     * diminuído ({@code forward=false}).
     * <p>
     * A busca do LCA percorre os níveis da árvore via {@code tree[node].parent},
     * igualando as profundidades antes de subir em paralelo.
     *
     * @param entering arco fora da árvore que está entrando na base
     * @return {@link Cycle} com os arcos e direções de fluxo do ciclo
     */
    private Cycle findCycle(Arc entering) {
        int u = entering.getFrom();
        int v = entering.getTo();

        // --- Encontrar o LCA dos extremos do arco entrante ---
        int nodeU = u;
        int nodeV = v;

        // Igualar profundidades subindo o nó mais profundo
        while (tree[nodeU].depth > tree[nodeV].depth) {
            nodeU = tree[nodeU].parent;
        }
        while (tree[nodeV].depth > tree[nodeU].depth) {
            nodeV = tree[nodeV].parent;
        }

        // Subir em paralelo até encontrar o ancestral comum
        while (nodeU != nodeV) {
            nodeU = tree[nodeU].parent;
            nodeV = tree[nodeV].parent;
        }
        int lca = nodeU;

        // --- Coletar caminho de u até o LCA (order: filho → pai) ---
        List<Arc> pathUArcs = new ArrayList<>();
        List<Boolean> pathUFwd = new ArrayList<>();
        int node = u;
        while (node != lca) {
            Arc arc = tree[node].parentArc;
            // Subindo: de node para tree[node].parent
            // Se arc.getFrom()==node, o arco vai de node→pai => percorremos no sentido normal (forward=true)
            // Se arc.getFrom()==pai,  o arco vai de pai→node => percorremos ao contrário (forward=false)
            pathUArcs.add(arc);
            pathUFwd.add(arc.getFrom() == node);
            node = tree[node].parent;
        }

        // --- Coletar caminho de v até o LCA (order: filho → pai) ---
        List<Arc> pathVArcs = new ArrayList<>();
        List<Boolean> pathVFwd = new ArrayList<>();
        node = v;
        while (node != lca) {
            Arc arc = tree[node].parentArc;
            pathVArcs.add(arc);
            pathVFwd.add(arc.getFrom() == node);
            node = tree[node].parent;
        }

        // --- Montar o ciclo ---
        // Ordem: entering (u→v) | caminho v→LCA | caminho LCA→u (reverso de u→LCA)
        List<Arc> cycleArcs = new ArrayList<>();
        List<Boolean> cycleForward = new ArrayList<>();

        // 1. Arco entrante: percorrido de u para v (sentido normal)
        cycleArcs.add(entering);
        cycleForward.add(true);

        // 2. Caminho de v até o LCA (subindo)
        for (int i = 0; i < pathVArcs.size(); i++) {
            cycleArcs.add(pathVArcs.get(i));
            cycleForward.add(pathVFwd.get(i));
        }

        // 3. Caminho do LCA até u (descendo = reverso do caminho u→LCA)
        // Ao descer (pai→filho), a direção de cada arco é oposta à subida (filho→pai)
        for (int i = pathUArcs.size() - 1; i >= 0; i--) {
            cycleArcs.add(pathUArcs.get(i));
            cycleForward.add(!pathUFwd.get(i));
        }

        return new Cycle(cycleArcs, cycleForward);
    }

    /**
     * Envia fluxo ao longo do ciclo e retorna o resultado do pivot.
     * <p>
     * O delta é a menor capacidade residual entre todos os arcos do ciclo
     * (excluindo o arco entrante, que nunca sai). Para arcos percorridos
     * no sentido normal ({@code forward=true}), a capacidade residual é
     * {@link Arc#getResidualCapacity()}; para arcos no sentido inverso
     * ({@code forward=false}), é o fluxo atual {@link Arc#getFlow()}.
     * <p>
     * O arco de menor capacidade residual que não seja o arco entrante
     * torna-se o arco sainte ({@code leaving}). Em caso de empate,
     * prefere-se arco artificial para acelerar sua saída da base.
     *
     * @param entering arco que está entrando na árvore
     * @param cycle    ciclo identificado por {@link #findCycle}
     * @return {@link PivotResult} com entering, leaving e delta
     */
    private PivotResult augmentFlow(Arc entering, Cycle cycle) {
        // Calcular delta = mínima capacidade residual no ciclo (exceto entering)
        int delta = Integer.MAX_VALUE;
        Arc leaving = null;

        for (int i = 0; i < cycle.size(); i++) {
            Arc arc = cycle.arcs.get(i);
            if (arc == entering) {
                continue; // arco entrante nunca sai
            }
            boolean fwd = cycle.forward.get(i);
            int residual = fwd ? arc.getResidualCapacity() : arc.getFlow();

            if (residual < delta) {
                delta = residual;
                leaving = arc;
            } else if (residual == delta && artificialArcs.contains(arc)) {
                // Preferir arco artificial como sainte para eliminá-lo da base mais cedo
                leaving = arc;
            }
        }

        // Enviar fluxo ao longo do ciclo
        for (int i = 0; i < cycle.size(); i++) {
            Arc arc = cycle.arcs.get(i);
            boolean fwd = cycle.forward.get(i);
            if (fwd) {
                arc.addFlow(delta);
            } else {
                arc.addFlow(-delta);
            }
        }

        return new PivotResult(entering, leaving, delta);
    }

    /**
     * Atualiza a estrutura da árvore geradora após um pivot: remove o arco sainte
     * e insere o arco entrante, revertendo os ponteiros de pai ao longo do caminho
     * afetado e atualizando as profundidades da subárvore realocada.
     * <p>
     * O processo em quatro etapas:
     * <ol>
     *   <li>Remove {@code pivot.leaving} de {@code treeArcs}, insere {@code pivot.entering}</li>
     *   <li>Identifica qual extremo de {@code leaving} era filho (nó mais profundo) —
     *       chamado {@code leavingChild} — e qual extremo de {@code entering} pertence
     *       à subárvore de {@code leavingChild} ({@code newAttach})</li>
     *   <li>Inverte os ponteiros de pai ao longo do caminho
     *       {@code newAttach → ... → leavingChild}, desconectando a subárvore do
     *       antigo ponto de ligação e preparando-a para receber o novo</li>
     *   <li>Liga {@code newAttach} a {@code otherAttach} via {@code entering} e
     *       propaga as novas profundidades por DFS</li>
     * </ol>
     *
     * @param pivot resultado do pivot contendo os arcos entrante e sainte
     */
    private void updateTree(PivotResult pivot) {
        Arc leaving = pivot.leaving;
        Arc entering = pivot.entering;

        // Atualizar conjunto de arcos na árvore
        treeArcs.remove(leaving);
        treeArcs.add(entering);

        // Identificar o filho do arco sainte (extremo mais profundo)
        int lFrom = leaving.getFrom();
        int lTo = leaving.getTo();
        int leavingChild = (tree[lFrom].depth > tree[lTo].depth) ? lFrom : lTo;

        // Identificar qual extremo de entering pertence à subárvore de leavingChild
        int eFrom = entering.getFrom();
        int eTo = entering.getTo();
        boolean eFromInSubtree = isDescendantOrSelf(eFrom, leavingChild);
        int newAttach = eFromInSubtree ? eFrom : eTo;
        int otherAttach = eFromInSubtree ? eTo : eFrom;

        // Coletar caminho de newAttach até leavingChild (inclusive)
        // pathNodes[j] e pathArcs[j] = arco entre pathNodes[j] e pathNodes[j+1]
        List<Integer> pathNodes = new ArrayList<>();
        List<Arc> pathArcs = new ArrayList<>();
        int node = newAttach;
        while (node != leavingChild) {
            pathNodes.add(node);
            pathArcs.add(tree[node].parentArc);
            node = tree[node].parent;
        }
        pathNodes.add(leavingChild);

        // Inverter ponteiros de pai: pathNodes[size-1] (= leavingChild) agora aponta
        // para pathNodes[size-2], que aponta para pathNodes[size-3], etc.
        for (int i = pathNodes.size() - 1; i > 0; i--) {
            int child = pathNodes.get(i - 1);
            int parent = pathNodes.get(i);
            tree[parent].parent = child;
            tree[parent].parentArc = pathArcs.get(i - 1);
        }

        // Ligar newAttach ao otherAttach via arco entrante
        tree[newAttach].parent = otherAttach;
        tree[newAttach].parentArc = entering;

        // Reconstruir listas de filhos e propagar novas profundidades por DFS a partir de newAttach. rebuildTreeChildren garante que treeChildren reflita os novos ponteiros de pai antes da DFS.
        rebuildTreeChildren();
        updateSubtreeDepths(newAttach);
    }

    /**
     * Verifica se {@code node} é descendente de {@code ancestor} (ou o próprio nó).
     * <p>
     * Percorre os ponteiros de pai de {@code node} até a raiz; retorna {@code true}
     * se {@code ancestor} for encontrado no caminho.
     *
     * @param node     nó que se deseja verificar
     * @param ancestor nó ancestral candidato
     * @return {@code true} se {@code node} pertence à subárvore de {@code ancestor}
     */
    private boolean isDescendantOrSelf(int node, int ancestor) {
        int current = node;
        while (current != -1) {
            if (current == ancestor) return true;
            current = tree[current].parent;
        }
        return false;
    }

    /**
     * Atualiza as profundidades de todos os nós na subárvore enraizada em {@code root}
     * por DFS iterativo, a partir da profundidade já correta de {@code root}.
     *
     * @param subtreeRoot nó raiz da subárvore a atualizar (já deve ter depth correto)
     */
    private void updateSubtreeDepths(int subtreeRoot) {
        int totalNodes = tree.length;
        tree[subtreeRoot].depth = tree[tree[subtreeRoot].parent].depth + 1;

        // DFS restringido à subárvore usando lista de filhos
        int[] stack = new int[totalNodes];
        int top = 0;
        stack[top++] = subtreeRoot;

        while (top > 0) {
            int node = stack[--top];
            for (int child : treeChildren[node]) {
                tree[child].depth = tree[node].depth + 1;
                stack[top++] = child;
            }
        }
    }

    /**
     * Recalcula os potenciais duais para a subárvore realocada após um pivot.
     * <p>
     * Após {@link #updateTree}, a topologia da árvore já está consistente.
     * O potencial de {@code newAttach} é derivado de {@code otherAttach} via o arco
     * entrante (mesma regra de {@link #computePotentials}), e propagado por DFS
     * para todos os descendentes de {@code newAttach}.
     * <p>
     * Apenas a subárvore que mudou de posição precisa de atualização; o restante
     * da árvore mantém seus potenciais intactos.
     *
     * @param pivot resultado do pivot (contém o arco entrante para determinar newAttach)
     */
    private void updatePotentials(PivotResult pivot) {
        Arc entering = pivot.entering;
        int eFrom = entering.getFrom();
        int eTo = entering.getTo();

        // Após updateTree, tree[newAttach].parent == otherAttach
        int newAttach, otherAttach;
        if (tree[eFrom].parent == eTo) {
            newAttach = eFrom;
            otherAttach = eTo;
        } else {
            newAttach = eTo;
            otherAttach = eFrom;
        }

        // Calcular potencial de newAttach a partir de otherAttach
        // (mesmo critério de computePotentials: pai→filho => π[filho] = π[pai] - c)
        if (entering.getFrom() == otherAttach) {
            tree[newAttach].potential = tree[otherAttach].potential - entering.getCost();
        } else {
            tree[newAttach].potential = tree[otherAttach].potential + entering.getCost();
        }

        // Propagar potenciais por DFS a partir de newAttach usando lista de filhos
        int totalNodes = tree.length;
        int[] stack = new int[totalNodes];
        int top = 0;
        stack[top++] = newAttach;

        while (top > 0) {
            int node = stack[--top];
            for (int child : treeChildren[node]) {
                Arc arc = tree[child].parentArc;
                if (arc.getFrom() == node) {
                    tree[child].potential = tree[node].potential - arc.getCost();
                } else {
                    tree[child].potential = tree[node].potential + arc.getCost();
                }
                stack[top++] = child;
            }
        }
    }

    /**
     * Variante de {@link #findEnteringArc()} que usa a <em>Regra de Bland</em> para
     * prevenção de ciclagem em instâncias com muitos pivots degenerados consecutivos.
     * <p>
     * Em vez de retornar o arco com o menor custo reduzido (mais negativo), retorna o
     * <em>primeiro</em> arco com custo reduzido estritamente negativo encontrado na
     * ordem de iteração de {@code graph.getAllArcs()} e {@code artificialArcs}.
     * <p>
     * A Regra de Bland garante terminação finita ao impedir a recorrência do mesmo
     * conjunto de bases degeneradas indefinidamente. O trade-off é um número maior de
     * pivots por não escolher o arco de máxima melhora.
     *
     * @return o primeiro arco com custo reduzido negativo, ou {@code null} se a solução for ótima
     */
    private Arc findEnteringArcBland() {
        final double EPSILON = 1e-9;

        for (Arc arc : graph.getAllArcs()) {
            if (!treeArcs.contains(arc)
                    && arc.getResidualCapacity() > 0
                    && reducedCost(arc) < -EPSILON) {
                return arc;
            }
        }
        for (Arc arc : artificialArcs) {
            if (!treeArcs.contains(arc)
                    && arc.getResidualCapacity() > 0
                    && reducedCost(arc) < -EPSILON) {
                return arc;
            }
        }
        for (Arc arc : slackArcs) {
            if (!treeArcs.contains(arc)
                    && arc.getResidualCapacity() > 0
                    && reducedCost(arc) < -EPSILON) {
                return arc;
            }
        }
        return null;
    }

    /**
     * Verifica se a solução encontrada é viável, ou seja, se nenhum arco artificial
     * carrega fluxo positivo após a convergência do algoritmo.
     * <p>
     * Um arco artificial com fluxo {@code > 0} ao final indica que o problema original
     * não possui solução viável: a demanda não pode ser completamente satisfeita.
     * <p>
     * Usa tolerância {@code 1e-6} para ignorar erros numéricos de ponto flutuante
     * que podem deixar um arco com fluxo residual ínfimo.
     *
     * @throws IllegalStateException se qualquer arco artificial tiver fluxo positivo
     */
    private void checkFeasibility() {
        final double TOLERANCE = 1e-6;
        for (Arc arc : artificialArcs) {
            if (arc.getFlow() > TOLERANCE) {
                throw new IllegalStateException(
                        "Problema inviável: arco artificial " + arc +
                                " possui fluxo = " + arc.getFlow() +
                                " > 0 após convergência. Não é possível satisfazer toda a demanda.");
            }
        }
    }

}
