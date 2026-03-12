# Algoritmo 2: Successive Shortest Path (SSP) para Min-Cost Flow

> **Visualização Interativa**: Para uma experiência visual completa do algoritmo, abra o arquivo [`visualizacoes/ssp-visualizacao.html`](visualizacoes/ssp-visualizacao.html) no navegador. A visualização inclui:
> - Estrutura do grafo bipartido
> - Demonstração passo-a-passo animada
> - Grafo residual com arcos reversos
> - Potenciais de Johnson e custos reduzidos

## 1. Introdução

Este documento descreve a implementação do algoritmo **Successive Shortest Path (SSP)** para resolver o problema de alocação de recursos de combate a incêndios florestais. O SSP é um algoritmo primal-dual iterativo que encontra caminhos de custo mínimo sucessivos para enviar fluxo da oferta para a demanda.

### 1.1 Contexto

O **Successive Shortest Path** foi originalmente proposto por Jewell (1958) e posteriormente formalizado por Busacker e Gowen (1961). A versão com potenciais de Johnson, implementada neste projeto, é descrita em detalhes por Ahuja, Magnanti e Orlin (1993) no Capítulo 9, Seção 9.7.

**Classificação do Algoritmo**:
- **Tipo**: Primal-Dual
- **Estratégia**: Iterativamente encontra caminhos de custo mínimo no grafo residual
- **Invariante**: Após cada iteração, o fluxo parcial é ótimo para aquela quantidade de fluxo

**Por que SSP foi escolhido**:
1. Complexidade depende do fluxo total $U$ — ideal quando $U$ é pequeno
2. Produz soluções parciais válidas a cada iteração (interruptível)
3. Naturalmente integrado com Dijkstra (geração de rotas nativa)
4. Complementar ao Network Simplex (independente de $U$)

> Primal-dual é uma classe de algoritmos de otimização que mantém simultaneamente uma solução para o problema primal (original) e para o problema dual (associado). O SSP é um exemplo clássico de algoritmo primal-dual, onde a cada iteração ajustamos tanto o fluxo (primal) quanto os potenciais (dual) para garantir otimalidade e viabilidade.

### 1.2 O Algoritmo SSP

O SSP opera iterativamente:
1. Encontrar o caminho mais barato de **qualquer** nó com oferta até **qualquer** nó com demanda
2. Enviar o máximo de fluxo possível por esse caminho (gargalo)
3. Atualizar potenciais para manter custos reduzidos não-negativos
4. Repetir até que toda a demanda seja atendida

**Propriedade Fundamental**: O fluxo encontrado a cada iteração é o de menor custo possível para aquela quantidade de fluxo.

### 1.3 Localização do Código

```
apps/graph/src/main/java/com/suzano/graph/
├── flow/
│   ├── Graph.java                    # Estrutura do grafo bipartido
│   └── Arc.java                      # Estrutura do arco com grafo residual
└── solver/
    └── impl/ssp/
        ├── SuccessiveShortestPathSolver.java  # Algoritmo principal
        └── Dijkstra.java                      # Dijkstra multi-source
```

---

## 2. Estrutura de Dados do Grafo

### 2.1 Diagrama do Grafo Bipartido

> **Ver visualização interativa**: [Seção 1 do HTML](visualizacoes/ssp-visualizacao.html)

<div align="center">
<img src="visualizacoes/img/grafo-bipartido-estrutura.svg" alt="Estrutura do Grafo Bipartido" width="80%">
<p><em>Figura 1: Estrutura do grafo bipartido com rastreadores (oferta) e ocorrências (demanda)</em></p>
</div>

**Representação ASCII** (para referência):

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        GRAFO BIPARTIDO DE FLUXO                              │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  ┌─────────────────┐                           ┌─────────────────┐          │
│  │   RASTREADORES  │                           │   OCORRÊNCIAS   │          │
│  │    (Oferta)     │         arcos             │    (Demanda)    │          │
│  ├─────────────────┤    ══════════════════>    ├─────────────────┤          │
│  │                 │    custo = α·T̂ + β·(1-R̂)  │                 │          │
│  │  ┌───────────┐  │                           │  ┌───────────┐  │          │
│  │  │ Cluster 0 │──┼──────────────────────────>│──│ Incid. 2  │  │          │
│  │  │ supply=5  │  │╲                        ╱ │  │ demand=3  │  │          │
│  │  └───────────┘  │ ╲                      ╱  │  └───────────┘  │          │
│  │                 │  ╲                    ╱   │                 │          │
│  │  ┌───────────┐  │   ╲                  ╱    │  ┌───────────┐  │          │
│  │  │ Cluster 1 │──┼────╲────────────────╱────>│──│ Incid. 3  │  │          │
│  │  │ supply=4  │  │     ╲              ╱      │  │ demand=4  │  │          │
│  │  └───────────┘  │      ╲            ╱       │  └───────────┘  │          │
│  │                 │       ╲──────────╱        │                 │          │
│  │       ...       │                           │       ...       │          │
│  │                 │                           │                 │          │
│  │  Índices:       │                           │  Índices:       │          │
│  │  0 a C-1        │                           │  C a V-1        │          │
│  └─────────────────┘                           └─────────────────┘          │
│                                                                              │
│  V = C + I (nós)     E = C × I (arcos diretos) + C × I (arcos reversos)     │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 Definição Formal dos Componentes

**Nós de Oferta (Clusters)**: Representam agrupamentos geográficos de recursos
- Índices: `0` a `numClusters - 1`
- Atributo `supply`: quantidade de recursos disponíveis para envio
- Representa: rastreadores com brigadas, caminhões, aeronaves, etc.

**Nós de Demanda (Incidentes)**: Representam ocorrências de incêndio a serem atendidas
- Índices: `numClusters` a `nodeCount - 1`
- Atributo `demand`: quantidade mínima de recursos necessários
- Representa: focos de incêndio com diferentes níveis de risco

**Arcos**: Conexões direcionadas entre clusters e incidentes
- `cost`: custo unitário de fluxo = $\alpha \cdot \hat{T}_{i,j,t} + \beta \cdot (1 - \hat{R}_j)$
- `capacity`: quantidade máxima de recursos pelo arco
- `flow`: fluxo atual (variável de decisão)

### 2.3 Fórmulas de Dimensionamento

**Número de nós**:
$$V = |C| + |I|$$

Onde:
- $|C|$ = número de clusters (rastreadores × tipos de recurso)
- $|I|$ = número de incidentes

**Número de arcos**:
$$E = 2 \times |C| \times |I|$$

O fator 2 contabiliza arcos diretos e reversos (grafo residual).

**Exemplo**: Para 30 rastreadores, 4 tipos e 50 incidentes:
- $V = 30 \times 4 + 50 = 170$ nós
- $E = 2 \times 120 \times 50 = 12.000$ arcos (incluindo reversos)

### 2.4 Código Java das Classes Principais

```java
/**
 * Grafo bipartido para o problema de Fluxo de Custo Mínimo (Min-Cost Flow).
 * Estrutura do grafo:
 *   - Lado esquerdo (nós de oferta): Clusters de recursos (índices 0 a numClusters-1)
 *   - Lado direito (nós de demanda): Incidentes (índices numClusters a nodeCount-1)
 */
public class Graph {
    private final int nodeCount;
    private final int numClusters;
    private final List<List<Arc>> adjacencyList;  // Lista de adjacência
    private final int[] supply;                    // Oferta por nó
    private final int[] demand;                    // Demanda por nó

    /**
     * Retorna o net supply de um nó (supply - demand).
     * Positivo para nós de oferta, negativo para nós de demanda.
     */
    public int getNetSupply(int nodeIndex) {
        return supply[nodeIndex] - demand[nodeIndex];
    }

    /**
     * Ajusta a oferta de um nó após enviar fluxo.
     */
    public void adjustSupply(int nodeIndex, int delta) {
        supply[nodeIndex] += delta;
    }

    /**
     * Ajusta a demanda de um nó após receber fluxo.
     */
    public void adjustDemand(int nodeIndex, int delta) {
        demand[nodeIndex] += delta;
    }
}
```

```java
/**
 * Representa um arco no grafo de fluxo.
 * Cada arco direto possui um arco reverso associado para o grafo residual.
 */
public class Arc {
    private final int from;           // Índice do nó origem
    private final int to;             // Índice do nó destino
    private final double cost;        // Custo unitário
    private final int capacity;       // Capacidade máxima
    private int flow;                 // Fluxo atual
    private Arc reverse;              // Referência ao arco reverso

    /**
     * Retorna a capacidade residual disponível.
     * Para arcos diretos: capacity - flow
     * Para arcos reversos: flow do arco direto (permite "desfazer")
     */
    public int getResidualCapacity() {
        return capacity - flow;
    }

    /**
     * Adiciona fluxo a este arco e subtrai do arco reverso.
     */
    public void addFlow(int delta) {
        this.flow += delta;
        if (this.reverse != null) {
            this.reverse.flow -= delta;
        }
    }
}
```

### 2.5 Grafo Residual

O **grafo residual** é fundamental para o SSP. Para cada arco $(u, v)$ no grafo original:

| Arco | Capacidade Residual | Custo |
|------|---------------------|-------|
| $(u, v)$ **direto** | $cap(u,v) - f(u,v)$ | $c(u,v)$ |
| $(v, u)$ **reverso** | $f(u,v)$ | $-c(u,v)$ |

**Por que arcos reversos têm custo negativo?**

O arco reverso representa a possibilidade de **desfazer** uma alocação anterior. Se enviamos fluxo por um arco de custo 10, e depois "desfazemos" enviando fluxo pelo arco reverso, o custo total deve **diminuir** em 10. Por isso o arco reverso tem custo -10.

<div align="center">
<img src="visualizacoes/img/grafo-residual.svg" alt="Grafo Residual" width="90%">
<p><em>Figura 4: Grafo residual após iteração 1 - Arco R2→O2 saturado, arco reverso O2→R2 criado</em></p>
</div>

### 2.6 Leitura de Dados de Entrada

O grafo é construído a partir de:

```java
// Criação do grafo a partir de entidades de domínio
var graph = new Graph(
    List.of(cluster1, cluster2, ...),  // Clusters com localização
    List.of(incident1, incident2, ...) // Incidentes com localização e risco
);

// Adicionar arcos com custo calculado via Haversine × risco
graph.addArc(cluster, incident,
    GeoUtils.haversineDistance(cluster.getLocation(),
                               incident.getCenterLocation())
    * incident.getLevel().getCostMultiplier(),
    cluster.getCapacity()
);

// Definir oferta e demanda
graph.setSupply(cluster, cluster.getResourceCount());
graph.setDemand(incident, incident.getDemandedResources());
```

---

## 3. Algoritmo SSP

### 3.1 Visão Geral

O Successive Shortest Path (SSP) é um algoritmo iterativo que encontra **caminhos de custo mínimo** no grafo residual para enviar fluxo de nós com excesso (oferta) para nós com déficit (demanda). A cada iteração, o algoritmo:

1. Identifica **todas** as fontes com oferta disponível
2. Executa **Dijkstra multi-source** para encontrar o sink mais próximo
3. Envia o máximo de fluxo pelo caminho encontrado
4. Atualiza **potenciais** para manter custos reduzidos não-negativos

### 3.2 O Problema dos Custos Negativos

O algoritmo de Dijkstra assume custos **não-negativos**. Com custos negativos (arcos reversos), Dijkstra pode:
- Retornar caminhos incorretos
- Entrar em loop infinito (se houver ciclos negativos)

**Alternativa ingênua**: Usar Bellman-Ford em vez de Dijkstra.
- **Problema**: Bellman-Ford tem complexidade $O(V \cdot E)$, muito mais lento que Dijkstra $O((V+E) \log V)$.

**Solução elegante**: Usar **potenciais de Johnson** para transformar custos negativos em não-negativos.

### 3.3 Potenciais de Johnson

Um **potencial** $\pi(v)$ é um valor numérico associado a cada nó $v$. Os potenciais são usados para recalcular os custos dos arcos de forma que:

1. Todos os custos transformados sejam **não-negativos**
2. Os **caminhos mínimos sejam preservados**

**Origem**: Donald B. Johnson (1977), *"Efficient Algorithms for Shortest Paths in Sparse Networks"*, Journal of the ACM.

### 3.4 Custos Reduzidos

O **custo reduzido** de um arco $(u, v)$ é definido como:

$$c'(u, v) = c(u, v) + \pi(u) - \pi(v)$$

Onde:
- $c(u, v)$ é o custo original do arco
- $\pi(u)$ é o potencial do nó de origem
- $\pi(v)$ é o potencial do nó de destino

**Teorema** (Ahuja et al., 1993, Teorema 9.3): Se $\pi(v)$ são as distâncias mínimas a partir das fontes, então para todo arco $(u, v)$ com capacidade residual positiva:

$$c'(u, v) \geq 0$$

**Demonstração**: Pela condição de otimalidade de Bellman-Ford, para qualquer arco $(u, v)$:
$$d(v) \leq d(u) + c(u, v)$$

Reorganizando: $c(u, v) + d(u) - d(v) \geq 0$

Se usarmos $\pi = d$ (potenciais = distâncias), então $c'(u, v) \geq 0$.

### 3.5 Dijkstra Multi-Source

A implementação usa **Dijkstra multi-source** para considerar **todas** as fontes simultaneamente:

```java
/**
 * Algoritmo de Dijkstra customizado para Redes de Fluxo.
 * Suporta multi-source: inicia de múltiplos nós fonte simultaneamente.
 */
public class Dijkstra {
    private final double[] dist;      // Distâncias mínimas
    private final Arc[] parentArc;    // Arcos predecessores
    private final int[] sourceNode;   // Qual source originou cada caminho

    /**
     * Calcula distâncias mínimas a partir de MÚLTIPLOS nós fonte.
     */
    public void computeDistancesFromSources(List<Integer> sources, double[] potentials) {
        Arrays.fill(dist, INF);
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(
            Comparator.comparingDouble(nd -> nd.distance));

        // Inicializar TODOS os sources com distância 0
        for (int source : sources) {
            dist[source] = 0;
            sourceNode[source] = source;
            pq.add(new NodeDistance(source, 0));
        }

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            if (current.distance > dist[current.node]) continue;

            for (Arc arc : graph.getOutgoingArcs(current.node)) {
                if (arc.hasResidualCapacity()) {
                    int v = arc.getTo();
                    // Custo reduzido: c'(u,v) = c(u,v) + π(u) - π(v)
                    double reducedCost = arc.getCost()
                                       + potentials[current.node]
                                       - potentials[v];

                    if (dist[v] > dist[current.node] + reducedCost) {
                        dist[v] = dist[current.node] + reducedCost;
                        parentArc[v] = arc;
                        sourceNode[v] = sourceNode[current.node];
                        pq.add(new NodeDistance(v, dist[v]));
                    }
                }
            }
        }
    }
}
```

**Por que multi-source é necessário?**

Em grafos bipartidos onde clusters não estão conectados entre si, um Dijkstra single-source a partir de um único cluster não consegue "ver" os outros clusters. O multi-source garante que encontramos o caminho **globalmente ótimo** considerando todas as fontes disponíveis.

### 3.6 Atualização de Potenciais

Após cada Dijkstra, os potenciais são atualizados:

$$\pi(v) \leftarrow \pi(v) + d(v)$$

Onde $d(v)$ é a distância mínima encontrada. Esta atualização mantém a invariante de custos reduzidos não-negativos para a próxima iteração.

### 3.7 Pseudocódigo

```
Algoritmo SSP(G):
    Entrada: Grafo G com oferta, demanda, custos e capacidades
    Saída: Fluxo de custo mínimo

    1. Inicializar:
       - Fluxos = 0 para todos os arcos
       - Potenciais π[v] = 0 para todos os nós
       - Criar arcos reversos com custo negado

    2. ENQUANTO existir nó com oferta E nó com demanda:

       a. sources ← encontrar TODOS os nós com netSupply > 0

       b. Dijkstra multi-source a partir de sources:
          - Calcular custos reduzidos: c'(u,v) = c(u,v) + π(u) - π(v)
          - Encontrar distâncias mínimas para todos os nós

       c. sink ← encontrar nó com netSupply < 0 de menor distância
          SE sink não encontrado: PARAR (demanda não alcançável)

       d. source ← identificar qual source originou o caminho até sink

       e. Atualizar potenciais:
          PARA cada nó v alcançável:
              π(v) ← π(v) + d(v)

       f. Calcular gargalo δ:
          δ ← min(netSupply[source], -netSupply[sink])
          PARA cada arco no caminho source→sink:
              δ ← min(δ, capacidade_residual[arco])

       g. Enviar fluxo δ pelo caminho:
          PARA cada arco no caminho source→sink:
              arco.flow ← arco.flow + δ
              arco_reverso.flow ← arco_reverso.flow - δ
          netSupply[source] ← netSupply[source] - δ
          netSupply[sink] ← netSupply[sink] + δ

    3. Retornar fluxo ótimo e custo total
```

### 3.8 Tabela de Ajustes Realizados

| Ajuste | Justificativa |
|--------|---------------|
| **Potenciais de Johnson** | Permite usar Dijkstra O((V+E) log V) em vez de Bellman-Ford O(V·E) |
| **Dijkstra Multi-Source** | Garante otimalidade global considerando todas as fontes simultaneamente |
| **Heap Binário** | Otimiza Dijkstra para complexidade O((V+E) log V) |
| **Tolerância numérica** | Custos reduzidos < 0 são tratados como 0 para evitar erros de ponto flutuante |
| **Tracking de source** | Array `sourceNode[]` rastreia qual fonte originou cada caminho |

---

## 4. Demonstração Passo-a-Passo

> **Visualização Interativa Recomendada**: A demonstração abaixo pode ser visualizada de forma animada no arquivo [`visualizacoes/ssp-visualizacao.html`](visualizacoes/ssp-visualizacao.html) - Seção 2. Use os botões "Próximo" e "Auto Play" para ver cada iteração do algoritmo com destaque visual dos caminhos e atualizações de fluxo.

<div align="center">
<img src="visualizacoes/img/ssp-demo-inicial.svg" alt="Estado Inicial da Demonstração" width="90%">
<p><em>Figura 2: Estado inicial do caso de teste 2×2 com custos e capacidades</em></p>
</div>

### 4.1 Caso de Teste: 2 Rastreadores × 2 Ocorrências

**Configuração do problema**:

```
Rastreadores (Oferta):          Ocorrências (Demanda):
┌────────────────────┐          ┌────────────────────┐
│ R1 (nó 0): supply=5│          │ O1 (nó 2): demand=3│
│ R2 (nó 1): supply=4│          │ O2 (nó 3): demand=4│
└────────────────────┘          └────────────────────┘

Arcos (origem → destino: custo, capacidade):
  R1 → O1: custo=10, cap=5
  R1 → O2: custo=20, cap=5
  R2 → O1: custo=15, cap=4
  R2 → O2: custo=8,  cap=4
```

**Grafo visual**:

```
              custo=10, cap=5
         ┌─────────────────────────────┐
         │                             ▼
    ┌────┴────┐                   ┌─────────┐
    │   R1    │ ─────────────────►│   O1    │
    │ sup=5   │   custo=20        │ dem=3   │
    └─────────┘        ╲          └─────────┘
                        ╲
                         ╲ custo=15
                          ╲
    ┌─────────┐            ╲      ┌─────────┐
    │   R2    │ ────────────╲────►│   O2    │
    │ sup=4   │   custo=8        │ dem=4   │
    └─────────┘                   └─────────┘
```

### 4.2 Solução Ótima (calculada manualmente)

**Demanda total**: 3 + 4 = 7 recursos
**Oferta total**: 5 + 4 = 9 recursos (suficiente)

**Análise de custos unitários**:
- Para atender O1: R1→O1 (custo 10) é mais barato que R2→O1 (custo 15)
- Para atender O2: R2→O2 (custo 8) é mais barato que R1→O2 (custo 20)

**Solução ótima**:
- R1→O1: **3 unidades** (custo = 3 × 10 = 30)
- R2→O2: **4 unidades** (custo = 4 × 8 = 32)
- **Custo total: 62**

### 4.3 Execução do SSP

---

#### Iteração 1

**Estado inicial**:
```
Potenciais: π[R1]=0, π[R2]=0, π[O1]=0, π[O2]=0
Fluxos: todos = 0
Net supply: R1=+5, R2=+4, O1=-3, O2=-4
Custo acumulado: 0
```

**Passo 1: Encontrar sources**
```
Sources = {R1, R2}  (todos os nós com netSupply > 0)
```

**Passo 2: Dijkstra multi-source**

Inicialização:
```
dist[R1] = 0, dist[R2] = 0
dist[O1] = ∞, dist[O2] = ∞
sourceNode[R1] = R1, sourceNode[R2] = R2
```

Relaxações (custos reduzidos = custos originais pois π=0):
```
Processar R1 (dist=0):
  R1→O1: dist[O1] = min(∞, 0+10) = 10, parent[O1]=R1→O1, sourceNode[O1]=R1
  R1→O2: dist[O2] = min(∞, 0+20) = 20, parent[O2]=R1→O2, sourceNode[O2]=R1

Processar R2 (dist=0):
  R2→O1: dist[O1] = min(10, 0+15) = 10 (não atualiza)
  R2→O2: dist[O2] = min(20, 0+8) = 8, parent[O2]=R2→O2, sourceNode[O2]=R2
```

Resultado:
```
dist[R1]=0, dist[R2]=0, dist[O1]=10, dist[O2]=8
```

**Passo 3: Encontrar sink mais próximo**
```
Sinks com demanda: O1 (dist=10), O2 (dist=8)
Sink escolhido: O2 (menor distância = 8)
```

**Passo 4: Identificar source**
```
sourceNode[O2] = R2
Caminho: R2 → O2
```

**Passo 5: Atualizar potenciais**
```
π[R1] = 0 + 0 = 0
π[R2] = 0 + 0 = 0
π[O1] = 0 + 10 = 10
π[O2] = 0 + 8 = 8
```

**Passo 6: Calcular gargalo**
```
δ = min(netSupply[R2], -netSupply[O2], cap_residual[R2→O2])
δ = min(4, 4, 4) = 4
```

**Passo 7: Enviar fluxo**
```
flow[R2→O2] = 0 + 4 = 4
netSupply[R2] = 4 - 4 = 0
netSupply[O2] = -4 + 4 = 0
```

**Estado após Iteração 1**:
```
Potenciais: π[R1]=0, π[R2]=0, π[O1]=10, π[O2]=8
Fluxos: R2→O2 = 4
Net supply: R1=+5, R2=0, O1=-3, O2=0
Custo acumulado: 4 × 8 = 32
```

---

#### Iteração 2

**Estado inicial da iteração**:
```
Potenciais: π[R1]=0, π[R2]=0, π[O1]=10, π[O2]=8
Net supply: R1=+5, R2=0, O1=-3, O2=0
```

**Passo 1: Encontrar sources**
```
Sources = {R1}  (apenas R1 tem netSupply > 0)
```

**Passo 2: Dijkstra a partir de R1**

Custos reduzidos:
```
R1→O1: c' = 10 + π[R1] - π[O1] = 10 + 0 - 10 = 0
R1→O2: c' = 20 + π[R1] - π[O2] = 20 + 0 - 8 = 12
```

Relaxações:
```
dist[R1] = 0
dist[O1] = 0 + 0 = 0
dist[O2] = 0 + 12 = 12
```

**Passo 3: Encontrar sink mais próximo**
```
Sinks com demanda: O1 (dist=0)  [O2 já atendida]
Sink escolhido: O1 (distância = 0)
```

**Passo 4: Identificar source**
```
sourceNode[O1] = R1
Caminho: R1 → O1
```

**Passo 5: Atualizar potenciais**
```
π[R1] = 0 + 0 = 0
π[O1] = 10 + 0 = 10
π[O2] = 8 + 12 = 20
```

**Passo 6: Calcular gargalo**
```
δ = min(netSupply[R1], -netSupply[O1], cap_residual[R1→O1])
δ = min(5, 3, 5) = 3
```

**Passo 7: Enviar fluxo**
```
flow[R1→O1] = 0 + 3 = 3
netSupply[R1] = 5 - 3 = 2
netSupply[O1] = -3 + 3 = 0
```

**Estado após Iteração 2**:
```
Potenciais: π[R1]=0, π[R2]=0, π[O1]=10, π[O2]=20
Fluxos: R1→O1 = 3, R2→O2 = 4
Net supply: R1=+2, R2=0, O1=0, O2=0
Custo acumulado: 32 + 3×10 = 62
```

---

#### Iteração 3: Terminação

**Estado**:
```
Net supply: R1=+2, R2=0, O1=0, O2=0
```

**Verificação**:
- Sinks com demanda pendente: NENHUM (O1=0, O2=0)
- **Condição de parada**: Toda demanda foi atendida

**Algoritmo TERMINA.**

<div align="center">
<img src="visualizacoes/img/ssp-solucao-final.svg" alt="Solução Final SSP" width="90%">
<p><em>Figura 3: Solução ótima encontrada pelo SSP - Custo total: 62, Fluxo total: 7</em></p>
</div>

### 4.4 Tabela de Verificação

| Restrição | Valor | Verificação |
|-----------|-------|-------------|
| Oferta R1 ≤ 5 | 3 enviados | ✓ |
| Oferta R2 ≤ 4 | 4 enviados | ✓ |
| Demanda O1 = 3 | 3 recebidos | ✓ |
| Demanda O2 = 4 | 4 recebidos | ✓ |
| Viabilidade | Toda demanda atendida | ✓ |

---

## 5. Validação com OR-Tools

### 5.1 O que é OR-Tools

O **Google OR-Tools** é uma biblioteca production-ready para otimização combinatória. Para o problema de Min-Cost Flow, utiliza o algoritmo **Cost Scaling** (Goldberg-Tarjan), reconhecido como um dos mais eficientes na prática.

**Características**:
- Desenvolvido pelo Google Research
- Usado em produção por empresas como Google, Amazon
- Algoritmo: Cost Scaling com complexidade $O(V^2 \cdot E \cdot \log(V \cdot C))$

### 5.2 Metodologia de Validação

```java
// Validação: custo SSP == custo OR-Tools (dentro da tolerância)
var sspResult = sspSolver.solve(graph);
var ortResult = orToolsSolver.solve(graph);

// Tolerância de 10⁻⁴ para erros de ponto flutuante
boolean costMatch = Math.abs(sspResult.totalCost() - ortResult.totalCost()) < 1e-4;
assertTrue(costMatch, "Custos devem ser equivalentes");
```

### 5.3 Código da Validação

```java
// Trecho do BenchmarkRunner.java
for (var instance : instances) {
    graph.fullReset();  // Reset completo do grafo

    var sspSolution = sspSolver.solve(graph);
    graph.fullReset();

    var ortSolution = orToolsSolver.solve(graph);

    double diff = Math.abs(sspSolution.totalCost() - ortSolution.totalCost());
    boolean match = diff < TOLERANCE;  // TOLERANCE = 1e-4

    results.add(new BenchmarkResult(instance, sspSolution, ortSolution, match));
}
```

### 5.4 Resultados da Validação

Após a execução de 640 instâncias, **todos os casos** apresentaram custos equivalentes entre SSP e OR-Tools dentro da tolerância estabelecida. Isso confirma que a nossa implementação do SSP é correta e produz soluções de custo mínimo equivalentes às do algoritmo de Cost Scaling da OR-Tools.

---

## 6. Resultados do Benchmark

### 6.1 Ambiente de Execução

**Configuração**:
- Java 21 (LTS)
- JVM: HotSpot 64-bit Server VM
- Maven Surefire Plugin 3.2.3
- Sistema: macOS Darwin 25.3.0

### 6.2 Metodologia de Geração de Instâncias

**Região geográfica**: Vale do Paraíba (SP)
- Bounding box: lat [-23.8, -22.5], lon [-46.5, -44.5]

**Seed**: Fixa para reprodutibilidade (cada configuração)

**Fórmula de custo**:
$$c_{i,j,t} = \alpha \cdot \hat{T}_{i,j,t} + \beta \cdot (1 - \hat{R}_j)$$

### 6.3 Configurações Testadas

| Parâmetro | Valores |
|-----------|---------|
| Clusters | 10, 30, 50, 100 |
| Incidentes | 20, 50, 100, 200 |
| Fluxo | 50, 200, 500, 1000 |
| Instâncias/config | 10 |
| **Total** | 4 × 4 × 4 × 10 = **640 execuções** por algoritmo |

### 6.4 Tabela: Tempo Médio por Número de Clusters

| Clusters | Network Simplex (ms) | SSP (ms) | OR-Tools (ms) | NS/ORT | SSP/ORT |
|----------|---------------------|----------|---------------|--------|---------|
| 10 | 1,27 | 3,07 | 0,41 | 3,14 | 7,58 |
| 30 | 4,71 | 8,61 | 1,19 | 3,96 | 7,23 |
| 50 | 11,42 | 11,27 | 1,70 | 6,73 | 6,65 |
| 100 | 36,10 | 16,22 | 2,92 | 12,35 | 5,55 |

### 6.5 Tabela: Tempo Médio por Número de Incidentes

| Incidentes | Network Simplex (ms) | SSP (ms) | OR-Tools (ms) | NS/ORT | SSP/ORT |
|------------|---------------------|----------|---------------|--------|---------|
| 20 | 1,15 | 0,99 | 0,39 | 2,97 | 2,57 |
| 50 | 4,21 | 3,15 | 0,91 | 4,61 | 3,45 |
| 100 | 11,68 | 9,48 | 1,91 | 6,11 | 4,96 |
| 200 | 36,45 | 25,56 | 3,00 | 12,13 | 8,51 |

### 6.6 Tabela: Tempo Médio por Fluxo

| Fluxo | Network Simplex (ms) | SSP (ms) | OR-Tools (ms) | NS/ORT | SSP/ORT |
|-------|---------------------|----------|---------------|--------|---------|
| 50 | 10,69 | 1,65 | 0,65 | 16,33 | 2,53 |
| 200 | 14,07 | 6,58 | 1,20 | 11,69 | 5,47 |
| 500 | 14,58 | 12,93 | 1,90 | 7,68 | 6,82 |
| 1000 | 14,16 | 18,01 | 2,46 | 5,76 | 7,32 |

### 6.7 Análise dos Resultados

**Observação 1: SSP depende do fluxo U**

Os dados confirmam a teoria: SSP escala linearmente com o fluxo total $U$. Para $U=50$, SSP é ~10× mais rápido que para $U=1000$. Isso contrasta com Network Simplex, que mantém tempo ~constante independente de $U$.

**Observação 2: SSP é mais eficiente para U pequeno**

Para $U \leq 200$, SSP é mais rápido que Network Simplex:
- U=50: SSP 1,65ms vs NS 10,69ms (SSP 6,5× mais rápido)
- U=200: SSP 6,58ms vs NS 14,07ms (SSP 2,1× mais rápido)

**Observação 3: Crossover point**

O ponto de crossover onde Network Simplex passa a ser mais eficiente ocorre aproximadamente em $U \approx 500$:
- U=500: SSP 12,93ms vs NS 14,58ms (SSP levemente mais rápido)
- U=1000: SSP 18,01ms vs NS 14,16ms (NS mais rápido)

**Observação 4: SSP escala bem com clusters grandes**

Para 100 clusters, SSP (16,22ms) é mais rápido que NS (36,10ms). Isso ocorre porque mais clusters aumentam $V$ mas não necessariamente $U$.

### 6.8 Exemplos Específicos

**Instância pequena (c=10, i=20, f=50)**:
| Solver | Custo | Tempo (ms) |
|--------|-------|------------|
| SSP | 1.523,45 | 0,42 |
| Network Simplex | 1.523,45 | 0,89 |
| OR-Tools | 1.523,45 | 0,31 |

**Instância grande (c=100, i=200, f=1000)**:
| Solver | Custo | Tempo (ms) |
|--------|-------|------------|
| SSP | 30.506,41 | 45,23 |
| Network Simplex | 30.506,41 | 199,79 |
| OR-Tools | 30.506,41 | 14,91 |

---

## 7. Análise de Complexidade

### 7.1 Definição das Variáveis

| Símbolo | Descrição |
|---------|-----------|
| V | Número de nós (clusters + incidentes) |
| E | Número de arcos (incluindo reversos) |
| U | Fluxo total (soma das ofertas ou demandas) |

### 7.2 Tabela de Operações

| Operação | Complexidade | Frequência |
|----------|--------------|------------|
| Dijkstra com heap binário | O((V + E) × log V) | Uma por iteração |
| Atualização de potenciais | O(V) | Uma por iteração |
| Augmentação de fluxo | O(V) | Uma por iteração |
| **Total por iteração** | O((V + E) × log V) | - |

### 7.3 Melhor Caso Ω((V + E) × log V)

**Quando ocorre**:
- Fluxo total $U = 1$ (apenas uma unidade de fluxo)
- Apenas uma iteração necessária

**Exemplo**:
- 1 cluster com supply=1
- 1 incidente com demand=1
- Uma única execução de Dijkstra resolve o problema

**Justificativa**:
O algoritmo deve executar pelo menos um Dijkstra para encontrar o caminho mínimo, independentemente do tamanho do problema.

### 7.4 Caso Típico Θ(U × (V + E) × log V)

**Condições**:
- Cada iteração envia pelo menos 1 unidade de fluxo
- No máximo $U$ iterações necessárias

**Por que é o caso mais comum**:
- Em problemas de alocação de recursos, cada iteração geralmente envia múltiplas unidades (gargalo > 1)
- Na prática, o número de iterações é $O(U)$ no pior caso, mas frequentemente menor

**Justificativa**:
Cada iteração executa Dijkstra O((V+E) log V) e atualiza fluxo/potenciais O(V). O número de iterações é limitado por $U$ (cada iteração envia pelo menos 1 unidade).

### 7.5 Pior Caso O(U × (V + E) × log V)

**Quando ocorre**:
- Cada iteração envia exatamente 1 unidade de fluxo (gargalo sempre = 1)
- Todas as $U$ iterações são necessárias

**Exemplo de degenerescência**:
```
Sources: S1 (supply=1), S2 (supply=1), ..., Sₙ (supply=1)
Sinks: T1 (demand=1), T2 (demand=1), ..., Tₙ (demand=1)
U = n (cada par source-sink requer uma iteração separada)
```

**Mitigações implementadas**:
1. **Dijkstra multi-source**: Considera todas as fontes simultaneamente
2. **Escolha do sink mais próximo**: Minimiza número de iterações para atender demanda
3. **Gargalo máximo**: Sempre envia o máximo possível por caminho

### 7.6 Complexidade de Espaço

**O(V + E)** — linear no tamanho do grafo.

Componentes:
- Grafo: O(V + E) para lista de adjacência
- Dijkstra: O(V) para distâncias, predecessores, sourceNode
- Potenciais: O(V)
- Heap: O(V) no pior caso

### 7.7 Tabela Resumo

| Caso | Tempo | Espaço | Condição |
|------|-------|--------|----------|
| Melhor | Ω((V+E) × log V) | O(V+E) | U = 1 |
| Típico | Θ(U × (V+E) × log V) | O(V+E) | Gargalo médio > 1 |
| Pior | O(U × (V+E) × log V) | O(V+E) | Gargalo sempre = 1 |

---

## 8. Comparação entre Algoritmos

### 8.1 Tabela Comparativa Detalhada

| Aspecto | Network Simplex | SSP |
|---------|-----------------|-----|
| **Complexidade temporal** | Θ(V × E) típico | O(U × (V+E) × log V) |
| **Depende de U** | ❌ Não | ✅ Sim (linear) |
| **Estrutura de dados** | Árvore spanning | Grafo residual + heap |
| **Geração de rotas** | Requer pós-processamento | ✅ Nativa (Dijkstra) |
| **Interruptibilidade** | ❌ Não recomendado | ✅ Solução parcial válida |
| **Ideal quando** | U grande (>500) | U pequeno (<500) |
| **Implementação** | Mais complexa (árvore, potenciais) | Mais simples (Dijkstra) |

### 8.2 Gráfico de Desempenho Comparativo (Tempo vs Fluxo)

```
Tempo (ms)
    ^
 20 |                                    ___--- SSP
    |                              ___---
    |                        ___---
 15 |                  ___---
    |    ___---------===========------------ Network Simplex
    |___-
 10 |
    |
  5 |
    |  ........................................ OR-Tools
  0 +----+----+----+----+----+----+----+-----> Fluxo (U)
       50   200   500  1000

Legenda:
- SSP: Cresce linearmente com U
- Network Simplex: Constante (independente de U)
- OR-Tools: Cresce logaritmicamente com U
```

### 8.3 Recomendação de Uso

| Cenário | Algoritmo Recomendado | Justificativa |
|---------|----------------------|---------------|
| Operação típica (U < 500) | **SSP** | Mais rápido, gera rotas nativamente |
| Crise massiva (U > 1000) | **Network Simplex** | Independente de U |
| Necessidade de interrupção | **SSP** | Solução parcial sempre válida |
| Reotimização frequente | **Network Simplex** | Tempo mais previsível |
| Rastreamento de rotas | **SSP** | Dijkstra já produz o caminho |

---

## 9. Conclusão

### 9.1 Principais Conclusões

- **SSP é ideal para U pequeno**: Para fluxos até ~500 unidades, SSP supera Network Simplex em velocidade
- **Implementação validada**: 100% de equivalência com OR-Tools garante corretude
- **Potenciais de Johnson**: Técnica essencial que permite usar Dijkstra eficiente
- **Multi-source Dijkstra**: Implementação crucial para otimalidade global em grafos bipartidos

### 9.2 Trabalhos Futuros

1. **Otimização de Dijkstra**: Considerar Fibonacci Heap para complexidade O(E + V log V) em vez de O((V+E) log V)
2. **Paralelização**: Explorar execução paralela de Dijkstra para múltiplos sinks
3. **Algoritmo híbrido**: Combinar SSP (início) com Network Simplex (refinamento) para cenários de escala variável

---

## Referências

1. **Johnson, D. B. (1977).** *"Efficient Algorithms for Shortest Paths in Sparse Networks"*. Journal of the ACM, 24(1), 1-13.
   - Introduz a técnica de re-pesagem com potenciais para grafos com arestas negativas.

2. **Ahuja, R. K.; Magnanti, T. L.; Orlin, J. B. (1993).** *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall.
   - Capítulo 9: Minimum Cost Flow Problem
   - Seção 9.7: Successive Shortest Path Algorithm
   - Referência definitiva para algoritmos de fluxo em redes.

3. **Cormen, T. H.; Leiserson, C. E.; Rivest, R. L.; Stein, C. (2009).** *Introduction to Algorithms* (3rd ed.). MIT Press.
   - Capítulo 25.3: Johnson's algorithm for sparse graphs
   - Explicação didática da técnica de potenciais.

4. **Goldberg, A. V.; Tarjan, R. E. (1990).** *"Finding Minimum-Cost Circulations by Successive Approximation"*. Mathematics of Operations Research, 15(3), 430-466.
   - Algoritmo Cost Scaling usado pelo OR-Tools.

5. **Google OR-Tools.** *Optimization Tools*. Disponível em: https://developers.google.com/optimization
   - Biblioteca de referência para validação.

---

## Comandos de Execução

```bash
# Compilar o módulo graph
mvn clean compile -f apps/pom.xml -pl graph

# Executar testes unitários do SSP
mvn test -f apps/pom.xml -pl graph -Dtest=SuccessiveShortestPathSolverTest

# Executar benchmark completo (3 algoritmos)
mvn test -f apps/pom.xml -pl graph -Dtest=FullBenchmarkTest

# Relatório gerado em:
# apps/graph/target/benchmark-results.md
```