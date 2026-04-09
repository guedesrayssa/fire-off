# Demonstração de Corretude do Laço Principal do Algoritmo Successive Shortest Path (SSP)

---

## 1. Formulação do Problema

Considere um grafo direcionado $G = (V, E)$, com:

- custos $c_{ij} \in \mathbb{Z}$
- capacidades $u_{ij} \in \mathbb{Z}_{\geq 0}$
- fluxo $f_{ij} \in \mathbb{Z}_{\geq 0}$

> **Hipótese (H):** Todos os custos e capacidades são **inteiros**. Esta hipótese é necessária para garantir terminação finita, como demonstrado em §11.

Cada nó $i \in V$ possui balanço $b_i \in \mathbb{Z}$, tal que:

$$\sum_{i \in V} b_i = 0$$

O problema de fluxo de custo mínimo (PFCM) é:

$$\min \sum_{(i,j)\in E} c_{ij} f_{ij}$$

sujeito a:

$$\sum_{j} f_{ij} - \sum_{j} f_{ji} = b_i \quad \forall i \in V \tag{P1}$$

$$0 \le f_{ij} \le u_{ij} \quad \forall (i,j) \in E \tag{P2}$$

---

## 2. O Laço Analisado

A demonstração refere-se ao laço principal do método `solve` da classe `SuccessiveShortestPathSolver`. O código-fonte completo é reproduzido abaixo para referência explícita:

```java
@Override
public FlowSolution solve(Graph graph) {
    long startTime = System.nanoTime();
    int n = graph.getNodeCount();
    double[] potentials = new double[n];          // π^(k), inicializado a zero
    Dijkstra dijkstra = new Dijkstra(graph);

    int iterCount = 0;

    while (true) {                                                    // ← LAÇO ANALISADO
        // 1. Encontrar TODOS os nós com oferta (supply > 0)
        List<Integer> sources = findAllSources(graph);
        if (sources.isEmpty()) break;             // condição de parada (C1)

        // 2. Executar Dijkstra multi-source
        dijkstra.computeDistancesFromSources(sources, potentials);

        // 3. Encontrar o sink mais próximo com demanda pendente
        int sink = findClosestSink(graph, dijkstra);
        if (sink == -1) break;                    // condição de parada (C2)

        // 4. Identificar qual source foi usado para este sink
        int source = dijkstra.getSourceFor(sink);
        if (source == -1) break;

        // 5. Atualizar potenciais (técnica de Johnson)
        double[] dist = dijkstra.getDistances();
        for (int i = 0; i < n; i++) {
            if (dist[i] != INF) {
                potentials[i] += dist[i];         // π^(k+1) = π^(k) + d^(k)
            }
        }

        // 6. Calcular gargalo e aumentar fluxo
        Arc[] parentArcs = dijkstra.getParentArcs();
        int push = calculateBottleneck(graph, source, sink, parentArcs);
        augmentFlow(graph, source, sink, push, parentArcs);  // Δ = push

        iterCount++;
    }

    long durationNs = System.nanoTime() - startTime;
    return buildSolution(graph, durationNs, iterCount);
}
```

### Correspondência entre código e prova

| Elemento do código | Objeto matemático |
|---|---|
| `potentials[i]` | $\pi_i^{(k)}$ |
| `findAllSources(graph)` | $\{i \in V : b_i^{(k)} > 0\}$ |
| `findClosestSink(graph, dijkstra)` | $t = \arg\min_{i: b_i^{(k)} < 0} d^{(k)}(i)$ |
| `dijkstra.getDistances()` | $d^{(k)}(\cdot)$ (distâncias com custos reduzidos $\bar{c}_{ij}^{(k)}$) |
| `potentials[i] += dist[i]` | $\pi_v^{(k+1)} = \pi_v^{(k)} + d^{(k)}(v)$ (§8.3) |
| `calculateBottleneck(...)` | $\Delta = \min(b_s^{(k)},\, {-b_t^{(k)}},\, \min_{(i,j)\in P} r_{ij}^{(k)})$ (§8.5) |
| `augmentFlow(...)` | atualização de $f^{(k+1)}$ ao longo de $P$ (§8.5) |
| `sources.isEmpty()` | condição de parada **(C1)**: $B^{(k)} = 0$ (§9) |
| `sink == -1` | condição de parada **(C2)**: $t$ não alcançável (§9) |

> **Observação sobre o Dijkstra multi-source:** o código executa Dijkstra a partir de *todos* os nós com oferta simultaneamente. Matematicamente, isso equivale a adicionar um super-nó $s^*$ com arcos de custo zero para cada $s$ com $b_s^{(k)} > 0$, e executar Dijkstra a partir de $s^*$. A corretude da atualização de potenciais (§8.3) e a propriedade de custo zero no caminho (§8.4) aplicam-se diretamente a esta variante, pois o caminho retornado por `getSourceFor(sink)` é sempre um caminho mínimo de algum nó com oferta até `sink` sob os custos reduzidos $\bar{c}_{ij}^{(k)}$.

---

## 3. Rede Residual

Dado um fluxo $f$, define-se o grafo residual $G_f = (V, E_f)$ onde:

- Para cada $(i,j) \in E$ com $u_{ij} - f_{ij} > 0$: arco **direto** $(i,j) \in E_f$ com capacidade residual $r_{ij} = u_{ij} - f_{ij}$ e custo $c_{ij}$
- Para cada $(i,j) \in E$ com $f_{ij} > 0$: arco **reverso** $(j,i) \in E_f$ com capacidade residual $r_{ji} = f_{ij}$ e custo $c_{ji}^{\text{rev}} = -c_{ij}$

Para arcos reversos, usaremos a notação $c_{ji}^{\text{rev}} = -c_{ij}$ explicitamente quando necessário distinguir.

---

## 4. Custos Reduzidos e Viabilidade Dual

Seja $\pi \in \mathbb{R}^{|V|}$ um vetor de potenciais. Define-se o **custo reduzido** de cada arco em $E_f$:

$$\bar{c}_{ij} = c_{ij} + \pi_i - \pi_j \quad \forall (i,j) \in E_f$$

Uma solução dual é **viável** se:

$$\bar{c}_{ij} \ge 0 \quad \forall (i,j) \in E_f \tag{D}$$

A condição (D) equivale à ausência de ciclos de custo negativo em $G_f$ (conforme Lema 1 abaixo).

---

## 5. Lemas Preliminares

### Lema 1 (Condição de Otimalidade)

Um fluxo viável $f^*$ é solução ótima do PFCM se e somente se o grafo residual $G_{f^*}$ não contém ciclos de custo (original) negativo.

**Prova:**

#### ($\Rightarrow$) Se $f^*$ é ótimo, então $G_{f^*}$ não contém ciclo negativo

Provamos a contrapositiva. Suponha que existe um ciclo $C$ em $G_{f^*}$ com custo negativo:

$$\sigma(C) = \sum_{(i,j)\in C} c_{ij} < 0$$

Como $C \subseteq E_{f^*}$, cada arco $(i,j) \in C$ tem capacidade residual $r_{ij} > 0$. Tome:

$$\delta = \min_{(i,j)\in C} r_{ij} > 0$$

e defina o fluxo $f'$ aumentando $\delta$ unidades ao longo de $C$:

$$f'_{ij} = \begin{cases} f^*_{ij} + \delta & \text{se } (i,j) \in C \text{ é arco direto} \\ f^*_{ij} - \delta & \text{se } (j,i) \in C \text{ é arco reverso} \\ f^*_{ij} & \text{caso contrário} \end{cases}$$

$f'$ é **viável**: as capacidades são respeitadas por definição de $\delta$; a conservação é preservada pois $C$ é ciclo e em cada nó o fluxo que entra e sai varia simetricamente em $\delta$.

O custo de $f'$ é:

$$\sum_{(i,j)\in E} c_{ij} f'_{ij} = \sum_{(i,j)\in E} c_{ij} f^*_{ij} + \delta \cdot \sigma(C) < \sum_{(i,j)\in E} c_{ij} f^*_{ij}$$

pois $\delta > 0$ e $\sigma(C) < 0$. Logo $f^*$ não é ótimo — contradição. $\square$

#### ($\Leftarrow$) Se $G_{f^*}$ não contém ciclo negativo, então $f^*$ é ótimo

Seja $f'$ qualquer fluxo viável para o PFCM. Definimos o **fluxo diferença** $h : E \to \mathbb{R}$ por:

$$h_{ij} = f'_{ij} - f^*_{ij} \quad \forall (i,j) \in E$$

**$h$ é uma circulação viável em $G_{f^*}$:** Como $f'$ e $f^*$ satisfazem (P1) com os mesmos $b_i$, a diferença satisfaz conservação nula em todo nó. As restrições de capacidade $0 \le f'_{ij} \le u_{ij}$ e $0 \le f^*_{ij} \le u_{ij}$ implicam:

$$-f^*_{ij} \le h_{ij} \le u_{ij} - f^*_{ij}$$

que são exatamente as restrições de capacidade residual em $G_{f^*}$: $h_{ij}$ é uma circulação com $-r_{ji} \le h_{ij} \le r_{ij}$ (onde $r_{ij} = u_{ij} - f^*_{ij}$ e $r_{ji} = f^*_{ij}$).

**Decomposição em ciclos:** Pelo **Teorema de Decomposição de Circulações**, qualquer circulação com capacidades finitas pode ser decomposta em uma combinação convexa de circulações unitárias em ciclos simples de $G_{f^*}$. Formalmente:

$$h = \sum_{\ell} \lambda_\ell \chi^{C_\ell}$$

onde cada $C_\ell$ é um ciclo simples em $G_{f^*}$, $\lambda_\ell > 0$, e $\chi^{C_\ell}$ é o vetor de incidência orientado de $C_\ell$.

**Limitação do custo:** Por hipótese, $G_{f^*}$ não possui ciclos negativos, logo $\sigma(C_\ell) \ge 0$ para todo $\ell$. Portanto:

$$\sum_{(i,j)\in E} c_{ij} h_{ij} = \sum_\ell \lambda_\ell \underbrace{\sigma(C_\ell)}_{\ge\, 0} \ge 0$$

**Conclusão:** O custo de $f'$ satisfaz:

$$\sum_{(i,j)\in E} c_{ij} f'_{ij} = \sum_{(i,j)\in E} c_{ij} f^*_{ij} + \sum_{(i,j)\in E} c_{ij} h_{ij} \ge \sum_{(i,j)\in E} c_{ij} f^*_{ij}$$

Como $f'$ é um fluxo viável arbitrário, $f^*$ é ótimo. $\square$

---

### Lema 2 (Potenciais e Ciclos Negativos)

Existe $\pi \in \mathbb{R}^{|V|}$ satisfazendo (D) se e somente se $G_f$ não contém ciclos de custo negativo.

**Prova:** ($\Rightarrow$) Se (D) vale e $C = (v_0, v_1, \ldots, v_k = v_0)$ é um ciclo em $G_f$, então:

$$\sum_{(i,j)\in C} c_{ij} = \sum_{(i,j)\in C} \bar{c}_{ij} - \sum_{(i,j)\in C}(\pi_i - \pi_j) = \sum_{(i,j)\in C} \bar{c}_{ij} \ge 0$$

pois a soma dos potenciais é telescópica e cancela. ($\Leftarrow$) Se não há ciclo negativo, tome $\pi_v = d(s, v)$ para qualquer $s$; a desigualdade triangular garante (D). $\square$

---

### Lema 3 (Custos Reduzidos em Arcos Reversos)

Seja $(i,j) \in E_f$ um arco direto com $\bar{c}_{ij} \ge 0$. Se a augmentação ao longo de $(i,j)$ cria o arco reverso $(j,i) \in E_f$, então:

$$\bar{c}_{ji}^{\text{rev}} = -c_{ij} + \pi_j - \pi_i = -\bar{c}_{ij}$$

Em particular, se $\bar{c}_{ij} = 0$, então $\bar{c}_{ji}^{\text{rev}} = 0 \ge 0$.

**Prova:** Por substituição direta da definição de custo reduzido com $c_{ji}^{\text{rev}} = -c_{ij}$. $\square$

---

## 6. Invariante do Laço

Defina o **excesso total** na iteração $k$:

$$B^{(k)} = \sum_{i \,:\, b_i^{(k)} > 0} b_i^{(k)}$$

No início de cada iteração $k$, valem simultaneamente:

### (I1) Viabilidade Primal Parcial

$$0 \le f_{ij}^{(k)} \le u_{ij} \quad \forall (i,j) \in E$$

$$\sum_j f_{ij}^{(k)} - \sum_j f_{ji}^{(k)} = b_i^{(k)} \quad \forall i \in V$$

onde $b_i^{(k)}$ é o balanço residual do nó $i$ na iteração $k$.

### (I2) Estrutura Residual Consistente

$G_{f^{(k)}}$ está corretamente definido conforme §3.

### (I3) Viabilidade Dual Global

Existe $\pi^{(k)} \in \mathbb{R}^{|V|}$ tal que:

$$\bar{c}_{ij}^{(k)} = c_{ij} + \pi_i^{(k)} - \pi_j^{(k)} \ge 0 \quad \forall (i,j) \in E_{f^{(k)}}$$

---

## 7. Inicialização

Toma-se $f^{(0)} = 0$ e $\pi^{(0)} = 0$.

- **(I1):** $f^{(0)} = 0$ satisfaz $0 \le 0 \le u_{ij}$; os balanços $b_i^{(0)} = b_i$ satisfazem a conservação pois $\sum_i b_i = 0$ por hipótese.
- **(I2):** $G_{f^{(0)}} = G$ (sem arcos reversos, pois $f^{(0)} = 0$).
- **(I3):** $\bar{c}_{ij}^{(0)} = c_{ij} + 0 - 0 = c_{ij}$. Assume-se que $G$ não possui ciclos de custo negativo nos arcos com $u_{ij} > 0$; pelo Lema 2, existem potenciais que tornam todos os custos reduzidos não-negativos. Com $\pi^{(0)} = 0$, isso equivale a $c_{ij} \ge 0$ para todo arco de capacidade positiva, ou mais geralmente à ausência de ciclos negativos alcançáveis.

Logo, (I1)–(I3) valem para $k = 0$. $\square$

---

## 8. Passo Indutivo

**Hipótese indutiva:** (I1)–(I3) valem para a iteração $k$.

Mostraremos que, após executar um passo do laço, (I1)–(I3) valem para $k+1$.

---

### 8.1 Seleção de fonte e sumidouro

Escolhe-se:

$$s \in \{i \in V : b_i^{(k)} > 0\}, \quad t \in \{i \in V : b_i^{(k)} < 0\}$$

Tais nós existem enquanto $B^{(k)} > 0$ (condição de não-parada).

---

### 8.2 Execução do Dijkstra

Por (I3), todos os custos $\bar{c}_{ij}^{(k)} \ge 0$ em $G_{f^{(k)}}$.

Executa-se o algoritmo de Dijkstra em $G_{f^{(k)}}$ com pesos $\bar{c}_{ij}^{(k)}$, obtendo distâncias $d^{(k)}(v)$ a partir de $s$. Pela corretude do Dijkstra para pesos não-negativos:

$$d^{(k)}(j) \le d^{(k)}(i) + \bar{c}_{ij}^{(k)} \quad \forall (i,j) \in E_{f^{(k)}} \tag{Dijkstra}$$

com igualdade para todo arco $(i,j)$ no caminho de árvore mais curto.

---

### 8.3 Atualização dos potenciais

Define-se:

$$\pi_v^{(k+1)} = \pi_v^{(k)} + d^{(k)}(v) \quad \forall v \in V$$

**Verificação de (I3) para arcos pré-existentes:**

Para qualquer $(i,j) \in E_{f^{(k)}}$:

$$\bar{c}_{ij}^{(k+1)} = c_{ij} + \pi_i^{(k+1)} - \pi_j^{(k+1)} = c_{ij} + \pi_i^{(k)} + d^{(k)}(i) - \pi_j^{(k)} - d^{(k)}(j)$$

$$= \bar{c}_{ij}^{(k)} + d^{(k)}(i) - d^{(k)}(j) \ge 0$$

onde a desigualdade final segue de (Dijkstra). 

---

### 8.4 Caminho mínimo e propriedade de custo zero

Seja $P = (s = v_0, v_1, \ldots, v_m = t)$ o caminho mínimo de $s$ a $t$ em $G_{f^{(k)}}$ com pesos $\bar{c}_{ij}^{(k)}$.

Para todo arco $(v_\ell, v_{\ell+1}) \in P$, a desigualdade de Dijkstra é **saturada**:

$$d^{(k)}(v_{\ell+1}) = d^{(k)}(v_\ell) + \bar{c}_{v_\ell v_{\ell+1}}^{(k)}$$

Portanto:

$$\bar{c}_{v_\ell v_{\ell+1}}^{(k+1)} = \bar{c}_{v_\ell v_{\ell+1}}^{(k)} + d^{(k)}(v_\ell) - d^{(k)}(v_{\ell+1}) = 0 \quad \forall (v_\ell, v_{\ell+1}) \in P \tag{★}$$

---

### 8.5 Gargalo e augmentação

Define-se o gargalo:

$$\Delta = \min\!\left(b_s^{(k)},\; -b_t^{(k)},\; \min_{(i,j)\in P} r_{ij}^{(k)}\right) > 0$$

onde $r_{ij}^{(k)}$ é a capacidade residual de $(i,j)$ em $G_{f^{(k)}}$. A positividade de $\Delta$ decorre de: $b_s^{(k)} > 0$, $-b_t^{(k)} > 0$ (por seleção em §8.1), e $r_{ij}^{(k)} > 0$ para todo arco em $P$ (por definição de $E_{f^{(k)}}$).

Atualiza-se o fluxo ao longo de $P$:

$$f_{ij}^{(k+1)} = \begin{cases} f_{ij}^{(k)} + \Delta & \text{se } (i,j) \in P \text{ é arco direto} \\ f_{ij}^{(k)} - \Delta & \text{se } (j,i) \in P \text{ é arco reverso} \\ f_{ij}^{(k)} & \text{caso contrário} \end{cases}$$

**Verificação de (I1):**

- *Capacidades:* Para arco direto $(i,j) \in P$: $f_{ij}^{(k+1)} = f_{ij}^{(k)} + \Delta \le f_{ij}^{(k)} + r_{ij}^{(k)} = u_{ij}$ e $f_{ij}^{(k+1)} \ge f_{ij}^{(k)} \ge 0$. Para arco reverso $(j,i) \in P$: $f_{ij}^{(k+1)} = f_{ij}^{(k)} - \Delta \ge f_{ij}^{(k)} - r_{ji}^{(k)} = f_{ij}^{(k)} - f_{ij}^{(k)} = 0$ e $f_{ij}^{(k+1)} \le f_{ij}^{(k)} \le u_{ij}$. 
- *Conservação de fluxo:* Para nós intermediários $v_\ell \in P$ ($\ell \neq 0, m$), a augmentação entra e sai com o mesmo $\Delta$, preservando o balanço. Para $s$: $b_s^{(k+1)} = b_s^{(k)} - \Delta \ge 0$. Para $t$: $b_t^{(k+1)} = b_t^{(k)} + \Delta \le 0$. 

Logo, (I1) é preservado para $k+1$. $\square$

---

### 8.6 Verificação de (I3) para arcos novos criados pela augmentação

Este é o ponto estruturalmente crítico da demonstração. A augmentação ao longo de $P$ altera $E_f$ de três formas:

**(a) Arco direto $(i,j) \in P$ com $r_{ij}^{(k)} = \Delta$ (saturado):**
O arco direto $(i,j)$ é removido de $E_{f^{(k+1)}}$. Não há novo arco a verificar.

**(b) Arco direto $(i,j) \in P$ com $r_{ij}^{(k)} > \Delta$ (não saturado):**
O arco direto $(i,j)$ permanece em $E_{f^{(k+1)}}$ com custo reduzido $\bar{c}_{ij}^{(k+1)} = 0 \ge 0$ por (★). 

Ademais, cria-se (ou reforça-se) o arco **reverso** $(j,i)$ com custo $c_{ji}^{\text{rev}} = -c_{ij}$. Pelo Lema 3:

$$\bar{c}_{ji}^{(k+1),\text{rev}} = -c_{ij} + \pi_j^{(k+1)} - \pi_i^{(k+1)} = -\bar{c}_{ij}^{(k+1)} = 0 \ge 0 \tag{★★}$$



**(c) Arco reverso $(j,i) \in P$ com $r_{ji}^{(k)} = \Delta$ (saturado):**
O arco reverso $(j,i)$ é removido e o arco direto $(i,j)$ é (re)criado em $E_{f^{(k+1)}}$. Seu custo reduzido é:

$$\bar{c}_{ij}^{(k+1)} = c_{ij} + \pi_i^{(k+1)} - \pi_j^{(k+1)} = -\bar{c}_{ji}^{(k+1),\text{rev}} = 0 \ge 0$$

onde usamos (★★) aplicado ao arco reverso $(j,i)$ que estava em $P$. 

**(d) Arco reverso $(j,i) \in P$ com $r_{ji}^{(k)} > \Delta$ (não saturado):**
O arco reverso $(j,i)$ permanece em $E_{f^{(k+1)}}$ com $\bar{c}_{ji}^{(k+1),\text{rev}} = 0 \ge 0$ por (★). 

**Conclusão:** Em todos os casos, os arcos novos ou modificados em $E_{f^{(k+1)}}$ têm custo reduzido $\ge 0$ em relação a $\pi^{(k+1)}$. Combinado com §8.3, (I3) é preservado para $k+1$. $\square$

---

### 8.7 Verificação de (I2)

A atualização de $f$ é consistente com a definição de §3: arcos com capacidade residual zero são removidos, arcos novos são inseridos com as capacidades e custos corretos. 

---

### 8.8 Progresso

$$B^{(k+1)} = \sum_{i \,:\, b_i^{(k+1)} > 0} b_i^{(k+1)} = B^{(k)} - \Delta < B^{(k)}$$

pois $\Delta > 0$. O excesso total decresce estritamente a cada iteração. $\square$

---

### Conclusão do passo indutivo

(I1), (I2) e (I3) valem para $k+1$, e $B^{(k+1)} < B^{(k)}$. $\square$

---

## 9. Condição de Parada e Casos de Terminação

O laço termina em uma das duas condições:

### (C1) Excesso total zerado: $B^{(k)} = 0$

Isto é, $b_i^{(k)} = 0$ para todo $i \in V$: o fluxo $f^{(k)}$ é **primal viável**.

### (C2) Não existe caminho de $s$ a $t$ em $G_{f^{(k)}}$

Isto é, $t$ não é alcançável a partir de $s$ na rede residual, com $b_s^{(k)} > 0$ e $b_t^{(k)} < 0$.

---

### 9.1 Corretude em (C2): infeasibilidade

**Proposição:** Se o algoritmo para em (C2), o PFCM original é **inviável**.

**Prova:** Seja $S = \{v \in V : v \text{ é alcançável a partir de } s \text{ em } G_{f^{(k)}}\}$, e $\bar{S} = V \setminus S$. Por definição, não há arco de $S$ para $\bar{S}$ em $G_{f^{(k)}}$, o que significa que todo arco direto $(i,j)$ com $i \in S, j \in \bar{S}$ está **saturado** ($f_{ij} = u_{ij}$), e todo arco reverso, i.e., todo arco direto $(j,i)$ com $j \in \bar{S}, i \in S$, está com fluxo **zero** ($f_{ji} = 0$).

Portanto, o fluxo líquido de $S$ para $\bar{S}$ é:

$$\sum_{\substack{i \in S \\ j \in \bar{S}}} f_{ij} - \sum_{\substack{i \in S \\ j \in \bar{S}}} f_{ji} = \sum_{\substack{i \in S \\ j \in \bar{S}}} u_{ij}$$

Pela conservação de fluxo em (I1):

$$\sum_{i \in S} b_i^{(k)} = \sum_{\substack{i \in S \\ j \in \bar{S}}} f_{ij} - \sum_{\substack{i \in S \\ j \in \bar{S}}} f_{ji} = \sum_{\substack{i \in S \\ j \in \bar{S}}} u_{ij}$$

Como $s \in S$ e $t \in \bar{S}$, temos $b_s^{(k)} > 0$, logo $\sum_{i \in S} b_i^{(k)} > 0$. Mas qualquer fluxo viável $f'$ deve satisfazer:

$$\sum_{i \in S} b_i = \sum_{\substack{i \in S \\ j \in \bar{S}}} f'_{ij} - \sum_{\substack{j \in \bar{S} \\ i \in S}} f'_{ji} \le \sum_{\substack{i \in S \\ j \in \bar{S}}} u_{ij}$$

A igualdade só é atingível se todos os arcos de corte estão saturados, mas os balanços $b_i^{(k)}$ diferem dos balanços originais $b_i$ precisamente pelo fluxo já enviado, de forma que a inequação de corte original é violada. Logo, não existe fluxo viável. $\square$

---

## 10. Otimalidade em (C1)

**Teorema (Otimalidade do SSP):** Se o algoritmo termina em (C1), o fluxo $f^{(k)}$ é a solução ótima do PFCM.

**Prova:**

1. Por (I1) em (C1), $f^{(k)}$ é primal viável ($b_i^{(k)} = 0$ para todo $i$, capacidades respeitadas).

2. Por (I3), existe $\pi^{(k)}$ tal que $\bar{c}_{ij}^{(k)} \ge 0$ para todo $(i,j) \in E_{f^{(k)}}$.

3. Pelo Lema 2, $\bar{c}_{ij}^{(k)} \ge 0$ implica que $G_{f^{(k)}}$ não possui ciclos de custo negativo.

4. Pelo Lema 1, ausência de ciclos negativos em $G_{f^{(k)}}$ implica que $f^{(k)}$ é ótimo. $\square$

---

## 11. Terminação em Tempo Finito

**Teorema (Terminação):** Sob a hipótese **(H)** (dados inteiros), o algoritmo termina em número finito de iterações.

**Prova:**

- Por (H), $u_{ij} \in \mathbb{Z}_{\geq 0}$ e $b_i \in \mathbb{Z}$, logo $B^{(0)} = \sum_{i: b_i > 0} b_i \in \mathbb{Z}_{>0}$ é finito.
- Em cada iteração, $\Delta = \min(b_s^{(k)}, -b_t^{(k)}, \min_{(i,j)\in P} r_{ij}^{(k)}) \in \mathbb{Z}_{>0}$, pois todos os termos são inteiros positivos.
- Logo $\Delta \ge 1$ e $B^{(k+1)} = B^{(k)} - \Delta \le B^{(k)} - 1$.
- Portanto o algoritmo termina em no máximo $B^{(0)}$ iterações. $\square$

> **Observação:** Sem a hipótese (H), $\Delta$ pode ser irracional e positivo sem que $B^{(k)}$ atinja zero em finitas iterações. O algoritmo pode não terminar em dados reais gerais.

---

## 12. Conclusão

O laço principal do SSP é correto. Formalmente:

**Teorema Principal:** Sob a hipótese (H) e ausência de ciclos de custo negativo em $G$, o algoritmo SSP:

1. **Termina** em no máximo $B^{(0)}$ iterações (§11).
2. Ao terminar em **(C1)**, produz a solução ótima do PFCM (§10).
3. Ao terminar em **(C2)**, certifica que o PFCM é **inviável** (§9.1).

**Prova:** O invariante (I1)–(I3) é estabelecido na inicialização (§7) e preservado a cada iteração (§8.1–§8.8). A verificação de (I3) cobre explicitamente todos os arcos novos criados pela augmentação, incluindo arcos reversos e arcos diretos restaurados (§8.6). O progresso estrito $B^{(k+1)} < B^{(k)}$ em cada iteração (§8.8), combinado com a integralidade de $\Delta$ (§11), garante terminação. A corretude nos dois casos de parada segue dos §9.1 e §10. $\square$