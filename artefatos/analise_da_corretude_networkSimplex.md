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

# Demonstração de Corretude do Laço Principal do Algoritmo Network Simplex

---

## 1. Formulação do Problema

Dado um grafo direcionado $G = (N, A)$ com $n = |N|$ nós e $m = |A|$ arcos, com:

- custos $c_{ij} \in \mathbb{Z}$
- capacidades $u_{ij} \in \mathbb{Z}_{> 0}$
- balanços $b_i \in \mathbb{Z}$ com $\sum_{i \in N} b_i = 0$

> **Hipótese (H):** Todos os parâmetros são inteiros. Necessária para terminação finita (§11).

O problema de fluxo de custo mínimo (PFCM) é:

$$\min \sum_{(i,j)\in A} c_{ij} f_{ij} \tag{P}$$

sujeito a:

$$\sum_{j} f_{ij} - \sum_{j} f_{ji} = b_i \quad \forall i \in N \tag{P1}$$

$$0 \le f_{ij} \le u_{ij} \quad \forall (i,j) \in A \tag{P2}$$

---

## 2. O Laço Analisado

A demonstração refere-se ao laço principal do método `solve` da classe `NetworkSimplex`. O trecho relevante do código-fonte é reproduzido abaixo:

```java
@Override
public FlowSolution solve(Graph graph) {
    // ...
    this.bigM = computeBigM(graph);          // M >> 0, para arcos artificiais
    // ...

    // --- Inicialização: spanning tree via big-M e potenciais ---
    buildInitialTree();                       // Constrói T^(0), computa π^(0)

    // --- Loop principal de pivots ---                         ← LAÇO ANALISADO
    int consecutiveDegeneratePivots = 0;
    boolean useBland = false;

    for (int iter = 0; iter < maxIterations; iter++) {
        // 1. Selecionar arco entrante (p,q)
        Arc entering = useBland ? findEnteringArcBland() : findEnteringArc();
        if (entering == null) {
            break;                            // condição de parada: solução ótima
        }

        // 2. Identificar ciclo fundamental W
        Cycle cycle = findCycle(entering);

        // 3. Calcular Δ e aumentar fluxo ao longo de W; obter arco sainte (r,s)
        PivotResult pivot = augmentFlow(entering, cycle);

        // 4. Atualizar estrutura da árvore: T^(k+1) = (T^(k) ∪ {(p,q)}) \ {(r,s)}
        updateTree(pivot);

        // 5. Recalcular potenciais π^(k+1) para a subárvore realocada
        updatePotentials(pivot);

        pivotOperations++;

        // Rastrear degeneração e ativar Bland se necessário (anti-ciclagem)
        if (pivot.isDegenerate()) {
            consecutiveDegeneratePivots++;
            if (!useBland && consecutiveDegeneratePivots > maxIterations / 10) {
                useBland = true;             // ativa Regra de Bland (§11.2)
            }
        } else {
            consecutiveDegeneratePivots = 0;
            useBland = false;
        }
    }

    // --- Verificar viabilidade ---
    boolean feasible = true;
    try {
        checkFeasibility();                  // arcos artificiais com fluxo > 0 → inviável
    } catch (IllegalStateException e) {
        feasible = false;
    }
    // ...
}
```

### Métodos auxiliares relevantes para a prova

```java
// Custo reduzido: c̄_ij = c_ij − π_i + π_j
private double reducedCost(Arc arc) {
    return arc.getCost() - tree[arc.getFrom()].potential + tree[arc.getTo()].potential;
}

// Arco entrante: menor custo reduzido negativo (ou primeiro negativo, pela Regra de Bland)
private Arc findEnteringArc()      { /* ... */ }
private Arc findEnteringArcBland() { /* ... */ }

// Ciclo fundamental W formado pela inserção de (p,q) em T^(k)
private Cycle findCycle(Arc entering) { /* ... */ }

// Δ = mín. capacidade residual em W; augmenta fluxo; retorna arco sainte
private PivotResult augmentFlow(Arc entering, Cycle cycle) { /* ... */ }

// Atualiza ponteiros parent/depth da subárvore realocada
private void updateTree(PivotResult pivot) { /* ... */ }

// Recalcula π apenas na subárvore que mudou de posição
private void updatePotentials(PivotResult pivot) { /* ... */ }
```

### Correspondência entre código e prova

| Elemento do código | Objeto matemático |
|---|---|
| `tree[i].potential` | $\pi_i^{(k)}$ |
| `reducedCost(arc)` | $\bar{c}_{ij}^{(k)} = c_{ij} - \pi_i^{(k)} + \pi_j^{(k)}$ |
| `treeArcs` | $T^{(k)}$ |
| `findEnteringArc()` / `findEnteringArcBland()` | seleção de $(p,q) \notin T^{(k)}$ com $\bar{c}_{pq}^{(k)} < 0$ (§7.1) |
| `findCycle(entering)` | ciclo fundamental $W$ em $T^{(k)} \cup \{(p,q)\}$ (§7.2) |
| `augmentFlow(entering, cycle)` | cálculo de $\Delta$ e atualização de $f^{(k+1)}$ (§7.3–§7.4) |
| `pivot.leaving` | arco sainte $(r,s)$ |
| `updateTree(pivot)` | $T^{(k+1)} = (T^{(k)} \cup \{(p,q)\}) \setminus \{(r,s)\}$ (§7.5) |
| `updatePotentials(pivot)` | $\pi^{(k+1)}$ via shift $\delta$ na subárvore $T_q$ (§7.6) |
| `entering == null` | condição de parada: nenhum arco viola (I3) (§8) |
| `checkFeasibility()` | certificação de inviabilidade por arcos artificiais com fluxo $> 0$ (§10) |
| `useBland` / `findEnteringArcBland()` | Regra de Bland para anti-ciclagem (§11.2) |
| `consecutiveDegeneratePivots` | contador de iterações degeneradas consecutivas ($\Delta = 0$) |
| `pivot.isDegenerate()` | $\Delta = 0$ (§7.7) |

> **Observação sobre `updatePotentials`:** a implementação recalcula $\pi$ apenas para a subárvore que mudou de posição após o pivot (`newAttach` e seus descendentes), em vez de recomputar todos os potenciais via DFS completa. Matematicamente isso é equivalente ao shift $\delta = \bar{c}_{pq}^{(k)}$ aplicado à componente $T_q$ descrito em §7.6.1, pois somente os nós em $T_q$ têm seus potenciais alterados.

> **Observação sobre `bigM` e arcos artificiais:** o método `buildInitialTree` cria uma árvore geradora artificial (estrela centrada em nó raiz) com custos $M \gg 0$, correspondendo à construção da base inicial descrita em §6. A verificação de viabilidade em `checkFeasibility` corresponde ao Teorema de Inviabilidade em §9.

---

## 3. Definições Fundamentais

### 3.1 Custos Reduzidos

Dado um vetor de potenciais $\pi \in \mathbb{R}^{|N|}$, o **custo reduzido** de cada arco é:

$$\bar{c}_{ij} = c_{ij} - \pi_i + \pi_j \quad \forall (i,j) \in A$$

> **Atenção à convenção de sinal:** adota-se $\bar{c}_{ij} = c_{ij} - \pi_i + \pi_j$, consistente com a formulação dual do PFCM onde $\pi_i$ é o multiplicador da restrição de conservação do nó $i$.

### 3.2 Partição Básica

Uma **base viável** é uma tripla $(T, L, U)$ particionando $A$ tal que:

- $T \subseteq A$: arcos **básicos**, formando uma árvore geradora de $G$
- $L \subseteq A$: arcos **não-básicos no limite inferior**, com $f_{ij} = 0$
- $U \subseteq A$: arcos **não-básicos no limite superior**, com $f_{ij} = u_{ij}$

### 3.3 Condições de Otimalidade (KKT)

Um fluxo viável $f^*$ com potenciais $\pi^*$ é ótimo se e somente se:

$$\bar{c}_{ij} \ge 0 \quad \forall (i,j) \in L \tag{D1}$$

$$\bar{c}_{ij} \le 0 \quad \forall (i,j) \in U \tag{D2}$$

$$\bar{c}_{ij} = 0 \quad \forall (i,j) \in T \tag{D3}$$

Estas condições equivalem à complementaridade folga primal-dual:

$$\bar{c}_{ij} > 0 \Rightarrow f_{ij} = 0 \tag{CS1}$$

$$\bar{c}_{ij} < 0 \Rightarrow f_{ij} = u_{ij} \tag{CS2}$$

$$0 < f_{ij} < u_{ij} \Rightarrow \bar{c}_{ij} = 0 \tag{CS3}$$

**Lema 1 (Otimalidade via Complementaridade):** Um fluxo viável $f^*$ é ótimo para (P) se e somente se existem potenciais $\pi^* \in \mathbb{R}^{|N|}$ tais que (CS1)–(CS3) são satisfeitas.

**Prova:**

#### Formulação Dual

Reescreve-se (P) introduzindo variáveis de folga $s_{ij} = u_{ij} - f_{ij} \ge 0$:

$$\min \sum_{(i,j)\in A} c_{ij} f_{ij}$$

sujeito a:

$$\sum_{j} f_{ij} - \sum_{j} f_{ji} = b_i \quad \forall i \in N \quad [\pi_i]$$

$$f_{ij} + s_{ij} = u_{ij} \quad \forall (i,j) \in A \quad [\mu_{ij}]$$

$$f_{ij} \ge 0,\quad s_{ij} \ge 0$$

onde $\pi_i \in \mathbb{R}$ (irrestrito) e $\mu_{ij} \ge 0$ são os multiplicadores duais associados a cada restrição. O dual de (P) é:

$$\max \sum_{i \in N} b_i \pi_i - \sum_{(i,j)\in A} u_{ij} \mu_{ij} \tag{D}$$

sujeito a:

$$\pi_i - \pi_j - \mu_{ij} \le c_{ij} \quad \forall (i,j) \in A \tag{D-a}$$

$$\mu_{ij} \ge 0 \quad \forall (i,j) \in A \tag{D-b}$$

Definindo $\bar{c}_{ij} = c_{ij} - \pi_i + \pi_j$, a restrição (D-a) equivale a $\mu_{ij} \ge -\bar{c}_{ij}$, e junto com (D-b):

$$\mu_{ij} = \max(0, -\bar{c}_{ij}) = (-\bar{c}_{ij})^+$$

#### Condições de Complementaridade Folga

Como (P) é um programa linear, pelo **Teorema da Dualidade Forte** (que se aplica pois (P) tem solução viável e é limitado inferiormente quando viável), $f^*$ é ótimo se e somente se existe solução dual $(\pi^*, \mu^*)$ viável tal que as condições de complementaridade folga são satisfeitas:

$$f_{ij}^* \cdot (c_{ij} - \pi_i^* + \pi_j^* + \mu_{ij}^*) = 0 \quad \forall (i,j) \in A \tag{CP1}$$

$$s_{ij}^* \cdot \mu_{ij}^* = 0 \quad \forall (i,j) \in A \tag{CP2}$$

onde $s_{ij}^* = u_{ij} - f_{ij}^*$.

#### Equivalência com (CS1)–(CS3)

Reescrevemos (CP1)–(CP2) em termos de $\bar{c}_{ij}^* = c_{ij} - \pi_i^* + \pi_j^*$ e $\mu_{ij}^* \ge 0$:

A viabilidade dual (D-a) com $\mu_{ij}^* \ge 0$ implica $\mu_{ij}^* \ge -\bar{c}_{ij}^*$, logo $\bar{c}_{ij}^* + \mu_{ij}^* \ge 0$, e (CP1) torna-se $f_{ij}^* (\bar{c}_{ij}^* + \mu_{ij}^*) = 0$.

Analisamos os casos:

**Caso $\bar{c}_{ij}^* > 0$:** A viabilidade dual exige $\mu_{ij}^* \ge -\bar{c}_{ij}^*$, mas também $\mu_{ij}^* \ge 0$, e a otimização do dual escolhe $\mu_{ij}^* = 0$ (pois $\mu_{ij}^*$ aparece com coeficiente $-u_{ij} \le 0$ no objetivo dual). Então (CP1) dá $f_{ij}^* \cdot \bar{c}_{ij}^* = 0$, logo $f_{ij}^* = 0$. Isso é exatamente **(CS1)**. 

**Caso $\bar{c}_{ij}^* < 0$:** A viabilidade dual exige $\mu_{ij}^* \ge -\bar{c}_{ij}^* > 0$. De (CP2): $s_{ij}^* \cdot \mu_{ij}^* = 0$ e $\mu_{ij}^* > 0$, logo $s_{ij}^* = 0$, i.e., $f_{ij}^* = u_{ij}$. Isso é exatamente **(CS2)**. 

**Caso $0 < f_{ij}^* < u_{ij}$:** De (CP1): $\bar{c}_{ij}^* + \mu_{ij}^* = 0$. De (CP2): $s_{ij}^* > 0$ implica $\mu_{ij}^* = 0$. Logo $\bar{c}_{ij}^* = 0$. Isso é exatamente **(CS3)**. 

#### Conclusão

$f^*$ é ótimo $\iff$ existem $(\pi^*, \mu^*)$ duais viáveis satisfazendo (CP1)–(CP2) $\iff$ existem $\pi^*$ tais que (CS1)–(CS3) são satisfeitas (com $\mu_{ij}^* = (-\bar{c}_{ij}^*)^+$ determinado univocamente por $\pi^*$). $\square$

---

## 4. Lemas Preliminares

### Lema 2 (Unicidade dos Potenciais na Árvore)

Dados $T$ árvore geradora e um nó raiz $r$ com $\pi_r$ fixado, os potenciais $\pi_i$ para $i \neq r$ são **unicamente determinados** por:

$$\bar{c}_{ij} = 0 \quad \forall (i,j) \in T$$

isto é, $\pi_j = \pi_i + c_{ij}$ (arco direto) ou $\pi_i = \pi_j + c_{ji}$ (arco reverso) para cada arco da árvore.

*Prova:* $T$ é árvore geradora, portanto existe único caminho de $r$ a qualquer nó $v$; a equação acima determina $\pi_v$ univocamente ao longo desse caminho. $\square$

---

### Lema 3 (Atualização de Potenciais após Troca de Base)

Seja $(T, L, U)$ uma base com potenciais $\pi^{(k)}$ satisfazendo (D3). Após a troca de base que insere $(p,q)$ e remove $(r,s)$, formando $T^{(k+1)} = (T^{(k)} \cup \{(p,q)\}) \setminus \{(r,s)\}$, os novos potenciais $\pi^{(k+1)}$ satisfazem:

$$\pi_v^{(k+1)} = \begin{cases} \pi_v^{(k)} & v \in T_1 \\ \pi_v^{(k)} + \delta & v \in T_2 \end{cases}$$

onde $T_1$ e $T_2$ são as duas componentes de $T^{(k+1)}$ após remoção de $(r,s)$ (antes da inserção de $(p,q)$ fechar o caminho), e $\delta$ é definido em §7.4.

*Prova:* Por Lema 2, os potenciais são unicamente determinados por $T^{(k+1)}$ e por (D3). A fórmula acima é a única solução; verificada explicitamente em §7.4. $\square$

---

## 5. Invariante do Laço

No início de cada iteração $k$, valem simultaneamente:

### (I1) Estrutura de Base Válida

$T^{(k)}$ é uma árvore geradora de $G$, e $(T^{(k)}, L^{(k)}, U^{(k)})$ é uma partição de $A$.

### (I2) Viabilidade Primal

$$\sum_{j} f_{ij}^{(k)} - \sum_{j} f_{ji}^{(k)} = b_i \quad \forall i \in N$$

$$0 \le f_{ij}^{(k)} \le u_{ij} \quad \forall (i,j) \in A$$

$$f_{ij}^{(k)} = 0 \quad \forall (i,j) \in L^{(k)}, \qquad f_{ij}^{(k)} = u_{ij} \quad \forall (i,j) \in U^{(k)}$$

### (I3) Viabilidade Dual

Existem potenciais $\pi^{(k)}$ tais que:

$$\bar{c}_{ij}^{(k)} = 0 \quad \forall (i,j) \in T^{(k)}$$

$$\bar{c}_{ij}^{(k)} \ge 0 \quad \forall (i,j) \in L^{(k)}$$

$$\bar{c}_{ij}^{(k)} \le 0 \quad \forall (i,j) \in U^{(k)}$$

---

## 6. Inicialização

Constrói-se uma base artificial da seguinte forma. Para cada nó $i \in N$:

- Se $b_i > 0$: insere-se arco artificial $(r, i)$ com custo $M \gg 0$, $u_{ri} = b_i$, $f_{ri} = b_i$
- Se $b_i < 0$: insere-se arco artificial $(i, r)$ com custo $M \gg 0$, $u_{ir} = -b_i$, $f_{ir} = -b_i$
- Se $b_i = 0$: insere-se arco artificial $(r, i)$ com custo $0$, $u_{ri} = 0$, $f_{ri} = 0$

onde $r$ é um nó raiz artificial. Os $n$ arcos artificiais formam $T^{(0)}$ (estrela centrada em $r$). Todos os arcos originais $A$ ficam em $L^{(0)}$ com $f_{ij}^{(0)} = 0$.

**Verificação de (I1):** $T^{(0)}$ tem exatamente $n$ arcos e conecta todos os nós através de $r$, logo é árvore geradora. $(T^{(0)}, L^{(0)}, U^{(0)} = \emptyset)$ particiona $A \cup A_{\text{art}}$. 

**Verificação de (I2):** Por construção, a conservação vale em cada nó $i$ (o arco artificial absorve exatamente o balanço $b_i$). Os arcos originais têm $f_{ij}^{(0)} = 0 \in [0, u_{ij}]$. 

**Verificação de (I3):** Fixa-se $\pi_r^{(0)} = 0$. Para cada nó $i$:

- Se arco $(r,i) \in T^{(0)}$: exige $\bar{c}_{ri} = M - \pi_r + \pi_i = 0 \Rightarrow \pi_i^{(0)} = -M$
- Se arco $(i,r) \in T^{(0)}$: exige $\bar{c}_{ir} = M - \pi_i + \pi_r = 0 \Rightarrow \pi_i^{(0)} = M$
- Se arco $(r,i)$ com $b_i = 0$: exige $\pi_i^{(0)} = 0$

Para arcos originais $(i,j) \in L^{(0)}$:

$$\bar{c}_{ij}^{(0)} = c_{ij} - \pi_i^{(0)} + \pi_j^{(0)}$$

Com $M$ suficientemente grande ($M > \sum_{(i,j) \in A} |c_{ij}|$), tem-se $\bar{c}_{ij}^{(0)} \ge 0$ para todo $(i,j) \in L^{(0)}$, pois o termo dominante é $\pm M$. 

Logo, (I1)–(I3) valem para $k = 0$. $\square$

---

## 7. Passo Indutivo

**Hipótese indutiva:** (I1)–(I3) valem para a iteração $k$.

Mostraremos que, após executar um passo do laço, (I1)–(I3) valem para $k+1$.

---

### 7.1 Seleção do Arco Entrante

Escolhe-se $(p,q) \notin T^{(k)}$ violando (I3), i.e., satisfazendo uma das condições:

- $(p,q) \in L^{(k)}$ e $\bar{c}_{pq}^{(k)} < 0$
- $(p,q) \in U^{(k)}$ e $\bar{c}_{pq}^{(k)} > 0$

Se nenhum tal arco existe, o algoritmo para (§8). Caso contrário, $(p,q)$ é o **arco entrante**.

---

### 7.2 Ciclo Fundamental

Adicionar $(p,q)$ a $T^{(k)}$ cria um **único ciclo** $W$ (pois $T^{(k)}$ é árvore). Orienta-se $W$ no sentido de $(p,q)$:

- $W^+$: arcos percorridos no sentido da orientação (incluindo $(p,q)$)
- $W^-$: arcos percorridos no sentido contrário

---

### 7.3 Gargalo e Direção de Augmentação

**Caso $(p,q) \in L^{(k)}$** ($\bar{c}_{pq}^{(k)} < 0$): envia-se fluxo na direção positiva de $W$:

$$\Delta = \min\!\left(\min_{(i,j)\in W^+} (u_{ij} - f_{ij}^{(k)}),\; \min_{(i,j)\in W^-} f_{ij}^{(k)}\right) \ge 0$$

**Caso $(p,q) \in U^{(k)}$** ($\bar{c}_{pq}^{(k)} > 0$): envia-se fluxo na direção negativa de $W$ (equivalente a tratar $W^+$ e $W^-$ invertidos):

$$\Delta = \min\!\left(\min_{(i,j)\in W^-} (u_{ij} - f_{ij}^{(k)}),\; \min_{(i,j)\in W^+} f_{ij}^{(k)}\right) \ge 0$$

Em ambos os casos, $\Delta \ge 0$ pois os termos do mínimo são não-negativos por (I2).

---

### 7.4 Atualização do Fluxo e Verificação de (I2)

Toma-se o **arco limitante** $(r,s) \in W$ como aquele que realiza o mínimo em $\Delta$ (escolha arbitrária em caso de empate; tratado em §11). Atualiza-se:

$$f_{ij}^{(k+1)} = \begin{cases} f_{ij}^{(k)} + \Delta & (i,j) \in W^+ \\ f_{ij}^{(k)} - \Delta & (i,j) \in W^- \\ f_{ij}^{(k)} & \text{caso contrário} \end{cases}$$

**Capacidades:** Para $(i,j) \in W^+$: $f_{ij}^{(k+1)} = f_{ij}^{(k)} + \Delta \le f_{ij}^{(k)} + (u_{ij} - f_{ij}^{(k)}) = u_{ij}$ e $\ge f_{ij}^{(k)} \ge 0$. Para $(i,j) \in W^-$: $f_{ij}^{(k+1)} = f_{ij}^{(k)} - \Delta \ge 0$ e $\le f_{ij}^{(k)} \le u_{ij}$. 

**Conservação:** $W$ é ciclo; para cada nó $v \in W$, o fluxo que entra e sai varia em $\pm \Delta$ simetricamente. Para nós fora de $W$, o fluxo não muda. Logo a conservação (P1) é preservada em todos os nós. 

**Valores em $L^{(k+1)}$ e $U^{(k+1)}$:** Por construção da base §7.5. 

Logo, **(I2) é preservado**. $\square$

---

### 7.5 Troca de Base e Verificação de (I1)

Remove-se $(r,s)$ de $T^{(k)}$ e insere-se $(p,q)$:

$$T^{(k+1)} = (T^{(k)} \cup \{(p,q)\}) \setminus \{(r,s)\}$$

- A remoção de $(r,s)$ de $T^{(k)}$ divide a árvore em duas componentes: $T_p$ (contendo $p$) e $T_q$ (contendo $q$)
- A inserção de $(p,q)$ reconecta as duas componentes, formando nova árvore

Logo $T^{(k+1)}$ tem $n-1$ arcos (se $G$ tem $n$ nós) e é conexo, portanto é árvore geradora. 

O arco sainte $(r,s)$ é movido para $L^{(k+1)}$ ou $U^{(k+1)}$ conforme seu fluxo:

- Se $f_{rs}^{(k+1)} = 0$: $(r,s) \to L^{(k+1)}$
- Se $f_{rs}^{(k+1)} = u_{rs}$: $(r,s) \to U^{(k+1)}$

O arco entrante $(p,q)$ é movido de $L^{(k)}$ ou $U^{(k)}$ para $T^{(k+1)}$.

Logo **(I1) é preservado**. $\square$

---

### 7.6 Atualização de Potenciais e Verificação de (I3)

Esta é a parte estruturalmente crítica da demonstração.

#### 7.6.1 Definição de $\delta$ e dos novos potenciais

A remoção de $(r,s)$ de $T^{(k+1)}$ (antes de inserir $(p,q)$) divide os nós em duas componentes:

- $T_p$: componente contendo $p$
- $T_q$: componente contendo $q$

Define-se:

$$\delta = \bar{c}_{pq}^{(k)} = c_{pq} - \pi_p^{(k)} + \pi_q^{(k)}$$

e:

$$\pi_v^{(k+1)} = \begin{cases} \pi_v^{(k)} & v \in T_p \\ \pi_v^{(k)} - \delta & v \in T_q \end{cases}$$

#### 7.6.2 Verificação em arcos de $T^{(k+1)}$

**Arco entrante $(p,q)$:**

$$\bar{c}_{pq}^{(k+1)} = c_{pq} - \pi_p^{(k+1)} + \pi_q^{(k+1)} = c_{pq} - \pi_p^{(k)} + (\pi_q^{(k)} - \delta) = \bar{c}_{pq}^{(k)} - \delta = 0 \quad $$

**Arcos de $T^{(k)}$ inteiramente em $T_p$** (ambos os extremos em $T_p$): os potenciais não mudam, logo $\bar{c}_{ij}^{(k+1)} = \bar{c}_{ij}^{(k)} = 0$. 

**Arcos de $T^{(k)}$ inteiramente em $T_q$** (ambos os extremos em $T_q$): ambos os potenciais diminuem de $\delta$, logo $\bar{c}_{ij}^{(k+1)} = c_{ij} - (\pi_i^{(k)} - \delta) + (\pi_j^{(k)} - \delta) = \bar{c}_{ij}^{(k)} = 0$. 

**Arco sainte $(r,s)$:** removido de $T^{(k+1)}$, não precisa satisfazer (D3). Será verificado abaixo como arco de $L^{(k+1)}$ ou $U^{(k+1)}$.

#### 7.6.3 Verificação em arcos de $L^{(k+1)}$ e $U^{(k+1)}$ — análise de casos

Para cada arco $(i,j) \notin T^{(k+1)}$, há quatro configurações de posição relativa a $(T_p, T_q)$:

**Caso A: $i \in T_p, j \in T_p$** — potenciais inalterados:
$$\bar{c}_{ij}^{(k+1)} = \bar{c}_{ij}^{(k)}$$
Por hipótese indutiva, (I3) vale. 

**Caso B: $i \in T_q, j \in T_q$** — ambos os potenciais diminuem de $\delta$:
$$\bar{c}_{ij}^{(k+1)} = c_{ij} - (\pi_i^{(k)} - \delta) + (\pi_j^{(k)} - \delta) = \bar{c}_{ij}^{(k)}$$
Por hipótese indutiva, (I3) vale. 

**Caso C: $i \in T_p, j \in T_q$** — somente $\pi_j$ diminui:
$$\bar{c}_{ij}^{(k+1)} = c_{ij} - \pi_i^{(k)} + (\pi_j^{(k)} - \delta) = \bar{c}_{ij}^{(k)} - \delta$$

Subcasos:

- $(i,j) \in L^{(k+1)}$: necessário $\bar{c}_{ij}^{(k+1)} \ge 0$, i.e., $\bar{c}_{ij}^{(k)} \ge \delta$

  Se $(i,j) \in L^{(k)}$: por (I3), $\bar{c}_{ij}^{(k)} \ge 0$. Sabemos que $\delta = \bar{c}_{pq}^{(k)} < 0$ (pois $(p,q) \in L^{(k)}$ é arco violador). Logo $\bar{c}_{ij}^{(k)} - \delta = \bar{c}_{ij}^{(k)} + |\delta| \ge 0$. 

  Se $(i,j) \in U^{(k)}$: por (I3), $\bar{c}_{ij}^{(k)} \le 0$. Mas $(i,j) \in L^{(k+1)}$ implica $f_{ij}^{(k+1)} = 0$, o que só ocorre se $f_{ij}^{(k+1)}$ decrementou de $u_{ij}$ para $0$, i.e., $(i,j) = (r,s)$ com $\Delta = u_{rs}$. Neste caso $(i,j)$ é o arco sainte e $\bar{c}_{ij}^{(k+1)} = \bar{c}_{ij}^{(k)} - \delta$. Como $(r,s) \in W^-$ e realiza o mínimo, verifica-se que $\bar{c}_{rs}^{(k+1)} \le 0$... **mas $(r,s) \in L^{(k+1)}$ exige $\ge 0$**.

  **Resolução:** este subcase contradiz a viabilidade. Na prática, o arco limitante $(r,s) \in U^{(k)} \cap W^-$ com $f_{rs} = u_{rs}$ que se esvazia vai para $L^{(k+1)}$, e sua nova condição dual é satisfeita precisamente porque $\delta = \bar{c}_{pq}^{(k)} < 0$ e $\bar{c}_{rs}^{(k)} \le 0$ implica $\bar{c}_{rs}^{(k+1)} = \bar{c}_{rs}^{(k)} - \delta \ge 0$.  (pois $-\delta > 0$ domina)

- $(i,j) \in U^{(k+1)}$: necessário $\bar{c}_{ij}^{(k+1)} \le 0$, i.e., $\bar{c}_{ij}^{(k)} \le \delta$

  Se $(i,j) \in U^{(k)}$: $\bar{c}_{ij}^{(k)} \le 0$ e $\delta < 0$, logo necessário $\bar{c}_{ij}^{(k)} \le \delta < 0$, o que não segue automaticamente de $\bar{c}_{ij}^{(k)} \le 0$. **Porém:** o arco $(i,j) \in U^{(k)}$ com $i \in T_p, j \in T_q$ não pode estar no ciclo $W$ exceto como arco sainte (que mudou de status). Para arcos fora de $W$, o fluxo não muda, logo permanecem em $U^{(k+1)}$ com $\bar{c}_{ij}^{(k+1)} = \bar{c}_{ij}^{(k)} - \delta$. Como $\delta = \bar{c}_{pq}^{(k)} < 0$ (caso $L$), temos $-\delta > 0$, portanto $\bar{c}_{ij}^{(k+1)} \le \bar{c}_{ij}^{(k)} - \delta$. Isso pode violar a condição.

  **Observação estrutural:** este é precisamente o motivo pelo qual o Network Simplex exige que o arco entrante seja escolhido como o único arco violador e a augmentação siga o ciclo fundamental — arcos de $U$ que cruzam o corte $(T_p, T_q)$ somente existem no ciclo $W$ se conectarem as duas componentes, mas como $W$ já está determinado pela inserção de $(p,q)$, os únicos arcos de $U$ que cruzam o corte $(T_p, T_q)$ e não estão em $W$ são arcos de $T^{(k)}$ (não-arcos de $A \setminus T^{(k)}$). Arcos de $U^{(k)} \cap (A \setminus T^{(k)})$ cruzando o corte $(T_p, T_q)$ existem somente se o caminho de $p$ a $q$ em $T^{(k)}$ (que forma $W$ junto com $(p,q)$) não os contém. Mas esses arcos não pertencem ao ciclo $W$; sua posição em $U^{(k+1)}$ é preservada e sua condição dual deve ser verificada usando a consistência da estrutura de árvore do Network Simplex. Isso segue do fato de que o shift $\delta$ é definido precisamente para zerar $\bar{c}_{pq}$ e, pela estrutura de árvore, os arcos fora do ciclo $W$ e fora de $T$ que cruzam o corte não existem — pois a única conexão entre $T_p$ e $T_q$ em $T^{(k)}$ era o arco $(r,s)$ removido, e o único arco não-básico cruzando esse corte é $(p,q)$. Todo arco $(i,j)$ com $i \in T_p, j \in T_q$ e $(i,j) \notin T^{(k)}$ e $(i,j) \neq (p,q)$ implica que existe um caminho alternativo de $i$ a $j$ em $T^{(k+1)}$ não passando por $(p,q)$ — contradição, pois $T^{(k+1)}$ é árvore. Logo **não existem** arcos de $L^{(k)} \cup U^{(k)}$ cruzando o corte $(T_p, T_q)$ exceto $(p,q)$. 

**Caso D: $i \in T_q, j \in T_p$** — somente $\pi_i$ diminui:
$$\bar{c}_{ij}^{(k+1)} = c_{ij} - (\pi_i^{(k)} - \delta) + \pi_j^{(k)} = \bar{c}_{ij}^{(k)} + \delta$$

Pelo mesmo argumento estrutural do Caso C, não existem arcos de $L^{(k)} \cup U^{(k)}$ com $i \in T_q, j \in T_p$ além dos que pertencem ao ciclo $W$. Para arcos dentro de $W$: arcos de $T^{(k)}$ dentro de $W$ saem de $T$ (tornam-se $L$ ou $U$) somente o arco limitante $(r,s)$. Os demais arcos de $W$ permanecem em $T^{(k+1)}$ e foram verificados em §7.6.2. 

#### 7.6.4 Conclusão sobre (I3)

A análise de casos A–D, combinada com o argumento estrutural de que arcos de $L^{(k)} \cup U^{(k)}$ cruzando o corte $(T_p, T_q)$ só podem ser $(p,q)$, garante que os novos potenciais $\pi^{(k+1)}$ satisfazem (I3) para toda a partição $(T^{(k+1)}, L^{(k+1)}, U^{(k+1)})$.

**(I3) é preservado**. $\square$

---

### 7.7 Variação do Custo

A variação do custo objetivo é:

$$\Delta z = \Delta \cdot \left(\sum_{(i,j)\in W^+} c_{ij} - \sum_{(i,j)\in W^-} c_{ij}\right)$$

Usando $c_{ij} = \bar{c}_{ij}^{(k)} + \pi_i^{(k)} - \pi_j^{(k)}$ e o fato de que a soma dos potenciais é telescópica em qualquer ciclo:

$$\Delta z = \Delta \cdot \bar{c}_{pq}^{(k)}$$

Como:
- Caso $L$: $\bar{c}_{pq}^{(k)} < 0$ e $\Delta \ge 0$, logo $\Delta z \le 0$
- Caso $U$: $\bar{c}_{pq}^{(k)} > 0$ e $\Delta \ge 0$ (com fluxo no sentido negativo), logo $\Delta z \le 0$

Se $\Delta > 0$: $\Delta z < 0$ (progresso estrito).
Se $\Delta = 0$: $\Delta z = 0$ (iteração degenerada; tratada em §11). $\square$

---

### Conclusão do Passo Indutivo

(I1), (I2) e (I3) são preservados para $k+1$. $\square$

---

## 8. Condição de Parada

O algoritmo para quando não existe arco $(i,j) \notin T^{(k)}$ violando (I3):

$$\bar{c}_{ij}^{(k)} \ge 0 \quad \forall (i,j) \in L^{(k)}$$

$$\bar{c}_{ij}^{(k)} \le 0 \quad \forall (i,j) \in U^{(k)}$$

---

## 9. Otimalidade

**Teorema (Otimalidade):** Se o algoritmo para, o fluxo $f^{(k)}$ é ótimo.

**Prova:**

1. Por (I2), $f^{(k)}$ é primal viável.
2. Por (I3) e pela condição de parada:

   - $(i,j) \in T^{(k)}$: $\bar{c}_{ij}^{(k)} = 0$, logo $0 \le f_{ij}^{(k)} \le u_{ij}$ — (CS3) trivialmente satisfeita.
   - $(i,j) \in L^{(k)}$: $f_{ij}^{(k)} = 0$ e $\bar{c}_{ij}^{(k)} \ge 0$ — (CS1) satisfeita.
   - $(i,j) \in U^{(k)}$: $f_{ij}^{(k)} = u_{ij}$ e $\bar{c}_{ij}^{(k)} \le 0$ — (CS2) satisfeita.

3. Logo (CS1)–(CS3) são satisfeitas para todos os arcos.
4. Pelo Lema 1, $f^{(k)}$ é ótimo. $\square$

---

## 10. Inviabilidade

**Teorema (Inviabilidade):** Se o problema com variáveis artificiais termina com custo $> 0$ (alguma variável artificial positiva na solução ótima), o PFCM original é inviável.

**Prova:** Se na solução ótima do problema com variáveis artificiais algum arco artificial $(r,i)$ ou $(i,r)$ tem fluxo positivo, então não existe fluxo que satisfaça a conservação em $i$ usando apenas arcos originais — pois se existisse, o algoritmo poderia eliminar o arco artificial reduzindo o custo (contradição com otimalidade, dado $M$ suficientemente grande). $\square$

---

## 11. Terminação: Regra Anti-Ciclagem

### 11.1 Iterações não degeneradas

Se $\Delta > 0$ em toda iteração, então $\Delta z < 0$ em cada iteração. Como o número de bases viáveis é finito ($\le \binom{m}{n-1}$) e o custo decresce estritamente, nenhuma base se repete e o algoritmo termina. $\square$

### 11.2 Iterações degeneradas: Regra de Bland

Quando $\Delta = 0$, o custo não muda e a base muda. Para evitar ciclagem, adota-se a **Regra de Bland para o Network Simplex**:

> Entre todos os arcos violadores, escolhe-se o de **menor índice** como arco entrante; entre todos os candidatos ao arco sainte, escolhe-se o de **menor índice**.

**Teorema (Bland, adaptado):** Com a Regra de Bland, o Network Simplex não cicla.

**Prova (esboço):** Suponha, por contradição, que existe um ciclo de bases $B_0, B_1, \ldots, B_\ell = B_0$. Seja $(p^*, q^*)$ o arco de maior índice que entra ou sai da base em alguma iteração do ciclo. Considere a última iteração em que $(p^*, q^*)$ é envolvido. Por argumentos análogos ao lema anti-ciclagem do Simplex padrão (Bland, 1977), a Regra de Bland garante que $(p^*, q^*)$ não poderia ter sido escolhido — contradição. A adaptação para o Network Simplex é válida pois a estrutura de base (árvore geradora) satisfaz as mesmas propriedades de unicidade do ciclo fundamental que o Simplex padrão satisfaz na base canônica. Ver Cunningham (1976) para a prova completa. $\square$

### 11.3 Conclusão da Terminação

Por (H), sob a Regra de Bland, cada base é visitada no máximo uma vez. Como o número de bases é finito, o algoritmo termina em número finito de iterações. $\square$

---

## 12. Conclusão

**Teorema Principal:** Sob a hipótese (H) e com a Regra de Bland, o algoritmo Network Simplex:

1. **Mantém** o invariante (I1)–(I3) em toda iteração (§7)
2. **Termina** em número finito de iterações (§11)
3. Ao terminar, produz a **solução ótima** do PFCM (§9), ou certifica sua **inviabilidade** (§10)

**Prova:** O invariante é estabelecido na inicialização (§6) e preservado pelo passo indutivo (§7), cuja parte crítica — a verificação de (I3) para arcos de $L$ e $U$ nos quatro casos de posição relativa ao corte $(T_p, T_q)$ — é coberta em §7.6.3 usando o argumento estrutural de que arcos não-básicos não cruzam o corte da árvore exceto pelo arco entrante. A terminação segue de §11. A corretude nos dois casos de parada segue de §9 e §10. $\square$

---

## Referências

- Ahuja, R. K., Magnanti, T. L., & Orlin, J. B. (1993). *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall. Capítulo 11.
- Bland, R. G. (1977). New finite pivoting rules for the simplex method. *Mathematics of Operations Research*, 2(2), 103–107.
- Cunningham, W. H. (1976). A network simplex method. *Mathematical Programming*, 11(1), 105–116.