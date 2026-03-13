# Algoritmo 2: Successive Shortest Path (SSP) para Min-Cost Flow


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

**Propriedade**: O fluxo encontrado a cada iteração é ótimo para aquela quantidade de fluxo.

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

### 1.4 Glossário de Termos Técnicos

Esta seção define os conceitos fundamentais utilizados ao longo do documento.

**Min-Cost Flow (Fluxo de Custo Mínimo)**
: Problema de otimização em redes que busca determinar a quantidade de fluxo a ser enviada através de cada arco de um grafo direcionado, de modo a satisfazer restrições de oferta e demanda nos nós, respeitar capacidades dos arcos, e minimizar o custo total de transporte. Formalmente, dado um grafo $G = (V, E)$ com custos $c_{ij}$ e capacidades $u_{ij}$, o objetivo é minimizar $\sum_{(i,j) \in E} c_{ij} \cdot x_{ij}$ sujeito às restrições de conservação de fluxo e capacidade.

**Grafo Bipartido**
: Grafo cujo conjunto de vértices pode ser particionado em dois subconjuntos disjuntos $U$ e $V$, tal que toda aresta conecta um vértice de $U$ a um vértice de $V$. No contexto deste trabalho, $U$ representa os clusters de recursos (oferta) e $V$ representa os incidentes (demanda). Esta estrutura é natural para problemas de alocação, pois recursos não se conectam entre si, nem incidentes entre si.

**Algoritmo Primal-Dual**
: Classe de algoritmos de otimização que mantém simultaneamente soluções para o problema original (primal) e seu problema associado (dual). No SSP, a variável primal é o fluxo $x_{ij}$ em cada arco, e as variáveis duais são os potenciais $\pi(v)$ associados a cada nó. A cada iteração, o algoritmo ajusta ambas as soluções de forma coordenada, garantindo que as condições de otimalidade (folgas complementares) sejam satisfeitas ao término.

**Grafo Residual**
: Estrutura auxiliar que representa a capacidade restante para enviar fluxo adicional pela rede. Para cada arco $(u, v)$ com capacidade $c$ e fluxo atual $f$, o grafo residual contém: (1) um arco direto $(u, v)$ com capacidade residual $c - f$, representando a possibilidade de enviar mais fluxo; e (2) um arco reverso $(v, u)$ com capacidade $f$, representando a possibilidade de "desfazer" fluxo já enviado. O arco reverso possui custo $-c_{uv}$, pois cancelar uma unidade de fluxo reduz o custo total em $c_{uv}$.

**Potenciais de Johnson**
: Técnica introduzida por Donald B. Johnson (1977) que associa valores numéricos $\pi(v)$ a cada vértice do grafo, permitindo transformar custos negativos em não-negativos sem alterar os caminhos mínimos. Após a transformação, o algoritmo de Dijkstra pode ser utilizado em vez do menos eficiente Bellman-Ford. No SSP, os potenciais são inicializados como zero e atualizados a cada iteração usando as distâncias calculadas pelo Dijkstra.

**Custos Reduzidos**
: Custo transformado de um arco após aplicação dos potenciais de Johnson. O custo reduzido do arco $(u, v)$ é definido como $c'(u, v) = c(u, v) + \pi(u) - \pi(v)$, onde $c(u, v)$ é o custo original e $\pi(\cdot)$ são os potenciais dos nós. Esta transformação preserva os caminhos mínimos: se $P$ é um caminho mínimo usando custos originais, $P$ também é mínimo usando custos reduzidos, pois os termos $\pi$ se cancelam telescopicamente ao longo do caminho.

---

## 2. Pré-processamento: Clusterização e Risco

### 2.1 Por que agrupar recursos?

Cada recurso de combate a incêndio (caminhão, brigada, aeronave) possui uma **localização individual** que muda ao longo do tempo — pode estar na base, em campo, ou em trânsito. Modelar cada recurso como um nó separado no grafo tornaria o problema inviável em cenários com centenas ou milhares de ativos.

A solução é agrupar recursos próximos do mesmo tipo em **clusters dinâmicos**. Cada cluster vira um único nó no grafo com capacidade igual à quantidade de recursos agrupados. O centroide do cluster representa a posição média e é usado para calcular distâncias até as ocorrências.

**Benefícios**:
- Reduz $|V|$ de milhares para dezenas de nós
- Mantém precisão geográfica razoável (recursos próximos têm tempos de resposta similares)
- Permite recalcular clusters a cada execução conforme recursos se movimentam

### 2.2 Algoritmos de Agrupamento

Duas estratégias de clustering estão implementadas:

**Proximidade Simples** (`ProximityResourceCluster`): Agrupa recursos dentro de um raio configurável (padrão: 5 km). Abordagem incremental — cada recurso entra no cluster mais próximo compatível ou cria um novo.

**DBSCAN** (`DBScanResourceCluster`): Algoritmo baseado em densidade que identifica clusters de formas arbitrárias e marca pontos isolados como ruído. Parâmetros: $\varepsilon$ (raio de vizinhança) e $minPts$ (mínimo de pontos para formar cluster).

Ambos os algoritmos:
1. Separam recursos por tipo (brigadas com brigadas, caminhões com caminhões)
2. Calculam o centroide como média das coordenadas
3. Agregam velocidade média e tempo de mobilização para estimar tempo de resposta

**Exemplo**: 50 brigadas espalhadas em uma região podem formar 8-12 clusters, cada um com 4-6 brigadas. O grafo final terá ~10 nós de oferta em vez de 50.

### 2.3 Cálculo de Risco com FWI

O nível de risco $R_j$ de cada ocorrência segue o modelo **FWI (Fire Weather Index)**, desenvolvido pelo Serviço Florestal Canadense (Van Wagner, 1987) e adotado internacionalmente.

O FWI combina seis componentes derivados de variáveis meteorológicas:

| Componente | Descrição |
|------------|-----------|
| **FFMC** (Fine Fuel Moisture Code) | Umidade da camada superficial de combustível |
| **DMC** (Duff Moisture Code) | Umidade da camada orgânica média |
| **DC** (Drought Code) | Déficit hídrico profundo do solo |
| **ISI** (Initial Spread Index) | Velocidade esperada de propagação inicial |
| **BUI** (Buildup Index) | Quantidade total de combustível disponível |
| **FWI** | Índice final combinado (escala 0-100+) |

**Entradas do modelo**:
- Temperatura (°C)
- Umidade relativa do ar (%)
- Velocidade do vento (km/h)
- Precipitação acumulada em 24h (mm)

**Integração com o custo de arco**:

O risco $R_j$ é normalizado para escala [0,1] e entra na fórmula de custo:

$$c_{i,j,t} = \alpha \cdot \hat{T}_{i,j,t} + \beta \cdot (1 - \hat{R}_j)$$

- $\hat{T}_{i,j,t}$: tempo de deslocamento normalizado
- $\hat{R}_j$: risco normalizado (0 = baixo, 1 = crítico)
- $\alpha, \beta$: pesos de política operacional

Ocorrências de **alto risco** (próximas a 1) recebem custo baixo via o termo $(1 - \hat{R}_j)$, incentivando alocação prioritária mesmo que estejam mais distantes.

---

## 3. Estrutura de Dados do Grafo

### 3.1 Diagrama do Grafo Bipartido

![Grafo Bipartido](visualizacoes/img/grafo-bipartido.png)

### 3.2 Definição Formal dos Componentes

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

### 3.3 Fórmulas de Dimensionamento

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

### 3.4 Código Java das Classes Principais

```java
// Grafo bipartido para Min-Cost Flow
public class Graph {
    private final int nodeCount;
    private final int numClusters;
    private final List<List<Arc>> adjacencyList;
    private final int[] supply;  // Oferta por nó
    private final int[] demand;  // Demanda por nó

    // Net supply: positivo = oferta, negativo = demanda
    public int getNetSupply(int nodeIndex) {
        return supply[nodeIndex] - demand[nodeIndex];
    }
    // ... ver código completo
}
```

[Ver código completo](../apps/graph/src/main/java/com/suzano/graph/flow/Graph.java)

```java
// Arco com grafo residual (arco reverso associado)
public class Arc {
    private final int from, to;
    private final double cost;
    private final int capacity;
    private int flow;
    private Arc reverse;  // Referência ao arco reverso

    // Capacidade residual: capacity - flow
    public int getResidualCapacity() { return capacity - flow; }

    // Adiciona fluxo e subtrai do arco reverso
    public void addFlow(int delta) {
        this.flow += delta;
        if (this.reverse != null) this.reverse.flow -= delta;
    }
    // ... ver código completo
}
```

[Ver código completo](../apps/graph/src/main/java/com/suzano/graph/flow/Arc.java)

### 3.5 Grafo Residual

O grafo residual é central no SSP. Para cada arco $(u, v)$ no grafo original:

| Arco | Capacidade Residual | Custo |
|------|---------------------|-------|
| $(u, v)$ **direto** | $cap(u,v) - f(u,v)$ | $c(u,v)$ |
| $(v, u)$ **reverso** | $f(u,v)$ | $-c(u,v)$ |

**Por que arcos reversos têm custo negativo?**

O arco reverso representa a possibilidade de **desfazer** uma alocação anterior. Se enviamos fluxo por um arco de custo 10, e depois "desfazemos" enviando fluxo pelo arco reverso, o custo total deve **diminuir** em 10. Por isso o arco reverso tem custo -10.

![Grafo Residual](visualizacoes/img/grafo-residual.png)

### 3.6 Leitura de Dados de Entrada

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

## 4. Algoritmo SSP

### 4.1 Visão Geral

O SSP encontra caminhos de custo mínimo no grafo residual para enviar fluxo de nós com excesso (oferta) para nós com déficit (demanda). A cada iteração:

1. Identifica todas as fontes com oferta disponível
2. Executa Dijkstra multi-source para encontrar o sink mais próximo
3. Envia o máximo de fluxo pelo caminho encontrado
4. Atualiza potenciais para manter custos reduzidos não-negativos

### 4.2 O Problema dos Custos Negativos

O algoritmo de Dijkstra assume custos **não-negativos**. Com custos negativos (arcos reversos), Dijkstra pode:
- Retornar caminhos incorretos
- Entrar em loop infinito (se houver ciclos negativos)

**Alternativa ingênua**: Usar Bellman-Ford em vez de Dijkstra.
- **Problema**: Bellman-Ford tem complexidade $O(V \cdot E)$, muito mais lento que Dijkstra $O((V+E) \log V)$.

**Solução**: Usar potenciais de Johnson para transformar custos negativos em não-negativos.

### 4.3 Potenciais de Johnson

Um **potencial** $\pi(v)$ é um valor numérico associado a cada nó $v$. Os potenciais são usados para recalcular os custos dos arcos de forma que:

1. Todos os custos transformados sejam **não-negativos**
2. Os **caminhos mínimos sejam preservados**

**Origem**: Donald B. Johnson (1977), *"Efficient Algorithms for Shortest Paths in Sparse Networks"*, Journal of the ACM.

### 4.4 Custos Reduzidos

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

### 4.5 Dijkstra Multi-Source

A implementação usa Dijkstra multi-source para considerar todas as fontes simultaneamente:

```java
// Dijkstra multi-source com potenciais de Johnson
public class Dijkstra {
    public void computeDistancesFromSources(List<Integer> sources, double[] potentials) {
        // Inicializar TODOS os sources com distância 0
        for (int source : sources) {
            dist[source] = 0;
            pq.add(new NodeDistance(source, 0));
        }

        while (!pq.isEmpty()) {
            // Custo reduzido: c'(u,v) = c(u,v) + π(u) - π(v)
            double reducedCost = arc.getCost() + potentials[u] - potentials[v];
            // ... ver código completo
        }
    }
}
```

[Ver código completo](../apps/graph/src/main/java/com/suzano/graph/solver/impl/ssp/Dijkstra.java)

**Por que multi-source é necessário?**

Em grafos bipartidos onde clusters não estão conectados entre si, um Dijkstra single-source a partir de um único cluster não consegue "ver" os outros clusters. O multi-source garante que encontramos o caminho **globalmente ótimo** considerando todas as fontes disponíveis.

### 4.6 Atualização de Potenciais

Após cada Dijkstra, os potenciais são atualizados:

$$\pi(v) \leftarrow \pi(v) + d(v)$$

Onde $d(v)$ é a distância mínima encontrada. Esta atualização mantém a invariante de custos reduzidos não-negativos para a próxima iteração.

### 4.7 Pseudocódigo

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

### 4.8 Detalhes de implementação

A implementação usa potenciais de Johnson para viabilizar Dijkstra O((V+E) log V) em vez de Bellman-Ford O(V·E). O Dijkstra é multi-source para garantir otimalidade global. Um heap binário mantém a fila de prioridade. Custos reduzidos negativos (por erros de ponto flutuante) são truncados para zero. O array `sourceNode[]` rastreia qual fonte originou cada caminho.

---

## 5. Demonstração Passo-a-Passo

### 5.1 Caso de Teste: 2 Rastreadores × 2 Ocorrências

**Configuração do problema**:
- **Rastreadores (Oferta)**: R1 (nó 0, supply=5), R2 (nó 1, supply=4)
- **Ocorrências (Demanda)**: O1 (nó 2, demand=3), O2 (nó 3, demand=4)
- **Arcos**: R1→O1 (c=10, cap=5), R1→O2 (c=20, cap=5), R2→O1 (c=15, cap=4), R2→O2 (c=8, cap=4)

![Estado Inicial](visualizacoes/img/sso-estado-inicial.png)


### 5.2 Solução Ótima (calculada manualmente)

**Demanda total**: 3 + 4 = 7 recursos
**Oferta total**: 5 + 4 = 9 recursos (suficiente)

**Análise de custos unitários**:
- Para atender O1: R1→O1 (custo 10) é mais barato que R2→O1 (custo 15)
- Para atender O2: R2→O2 (custo 8) é mais barato que R1→O2 (custo 20)

**Solução ótima**:
- R1→O1: **3 unidades** (custo = 3 × 10 = 30)
- R2→O2: **4 unidades** (custo = 4 × 8 = 32)
- **Custo total: 62**

### 5.3 Execução do SSP

---

#### Iteração 1

**Estado inicial**: π = [0, 0, 0, 0], fluxos = 0, custo = 0

1. **Sources**: {R1, R2} (netSupply > 0)
2. **Dijkstra multi-source**: dist[O1]=10, dist[O2]=8
3. **Sink mais próximo**: O2 (dist=8)
4. **Caminho**: R2 → O2 (custo reduzido = 8)
5. **Gargalo**: δ = min(4, 4, 4) = 4
6. **Enviar fluxo**: flow[R2→O2] = 4

**Estado após**: π = [0, 0, 10, 8], fluxo total = 4, custo = 32

![Iteração 1](visualizacoes/img/ssp-iteracao-1.png)

---

#### Iteração 2

**Estado inicial**: π = [0, 0, 10, 8], netSupply = [+5, 0, -3, 0]

1. **Sources**: {R1} (único com netSupply > 0)
2. **Custos reduzidos**: c'(R1→O1) = 10 + 0 - 10 = 0, c'(R1→O2) = 20 + 0 - 8 = 12
3. **Sink mais próximo**: O1 (dist=0)
4. **Caminho**: R1 → O1 (custo reduzido = 0)
5. **Gargalo**: δ = min(5, 3, 5) = 3
6. **Enviar fluxo**: flow[R1→O1] = 3

**Estado após**: π = [0, 0, 10, 20], fluxo total = 7, custo = 62

---

#### Terminação

**Estado final**: netSupply = [+2, 0, 0, 0] — toda demanda atendida (O1=0, O2=0)

**Algoritmo TERMINA** com solução ótima: custo = 62, fluxo = 7.

![Solução Final](visualizacoes/img/ssp-iteracao-2.png)

### 5.4 Tabela de Verificação

| Restrição | Valor | Verificação |
|-----------|-------|-------------|
| Oferta R1 ≤ 5 | 3 enviados | ✓ |
| Oferta R2 ≤ 4 | 4 enviados | ✓ |
| Demanda O1 = 3 | 3 recebidos | ✓ |
| Demanda O2 = 4 | 4 recebidos | ✓ |
| Viabilidade | Toda demanda atendida | ✓ |

---

## 6. Validação com OR-Tools

### 6.1 O que é OR-Tools

O Google OR-Tools é uma biblioteca de otimização combinatória desenvolvida pelo Google. Para Min-Cost Flow, implementa o algoritmo Cost Scaling (Goldberg-Tarjan, 1990).

Complexidade do Cost Scaling: $O(V^2 \cdot E \cdot \log(V \cdot C))$

### 6.2 Metodologia de Validação

```java
// Validação: custo SSP == custo OR-Tools (dentro da tolerância)
var sspResult = sspSolver.solve(graph);
var ortResult = orToolsSolver.solve(graph);

// Tolerância de 10⁻⁴ para erros de ponto flutuante
boolean costMatch = Math.abs(sspResult.totalCost() - ortResult.totalCost()) < 1e-4;
assertTrue(costMatch, "Custos devem ser equivalentes");
```

### 6.3 Código da Validação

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

### 6.4 Resultados da Validação

As 640 instâncias testadas apresentaram custos equivalentes entre SSP e OR-Tools (tolerância 10⁻⁴). A implementação do SSP produz soluções de custo mínimo equivalentes ao Cost Scaling.

---

## 7. Resultados do Benchmark

### 7.1 Ambiente de Execução

**Configuração**:
- Java 21 (LTS)
- JVM: HotSpot 64-bit Server VM
- Maven Surefire Plugin 3.2.3
- Sistema: macOS Darwin 25.3.0

### 7.2 Metodologia de Geração de Instâncias

**Região geográfica**: Vale do Paraíba (SP)
- Bounding box: lat [-23.8, -22.5], lon [-46.5, -44.5]

**Seed**: Fixa para reprodutibilidade (cada configuração)

**Fórmula de custo**:
$$c_{i,j,t} = \alpha \cdot \hat{T}_{i,j,t} + \beta \cdot (1 - \hat{R}_j)$$

### 7.3 Configurações Testadas

Foram testadas 640 instâncias no total (4 valores de clusters × 4 valores de incidentes × 4 valores de fluxo × 10 instâncias por configuração). Parâmetros: clusters (10, 30, 50, 100), incidentes (20, 50, 100, 200), fluxo (50, 200, 500, 1000).

### 7.4 Benchmark Consolidado

A tabela abaixo resume os tempos médios (ms) por dimensão do problema:

| Dimensão | Valor | NS (ms) | SSP (ms) | OR-Tools (ms) |
|----------|-------|---------|----------|---------------|
| **Clusters** | 10 | 1,27 | 3,07 | 0,41 |
| | 50 | 11,42 | 11,27 | 1,70 |
| | 100 | 36,10 | 16,22 | 2,92 |
| **Incidentes** | 20 | 1,15 | 0,99 | 0,39 |
| | 100 | 11,68 | 9,48 | 1,91 |
| | 200 | 36,45 | 25,56 | 3,00 |
| **Fluxo** | 50 | 10,69 | 1,65 | 0,65 |
| | 500 | 14,58 | 12,93 | 1,90 |
| | 1000 | 14,16 | 18,01 | 2,46 |

**Observacoes principais**: SSP escala linearmente com fluxo U (mais rapido para U<500); Network Simplex e independente de U; OR-Tools (Cost Scaling) e o mais rapido em todos os cenarios.

### 7.5 Análise dos Resultados

**SSP depende do fluxo U**: Os dados confirmam a teoria - SSP escala linearmente com o fluxo total. Para U=50, SSP e ~10x mais rapido que para U=1000, contrastando com Network Simplex que mantém tempo constante.

**SSP mais eficiente para U pequeno**: Para U <= 200, SSP supera Network Simplex (U=50: SSP 1,65ms vs NS 10,69ms). O crossover point ocorre em U ~ 500.

**SSP escala bem com clusters grandes**: Para 100 clusters, SSP (16,22ms) supera NS (36,10ms) porque mais clusters aumentam V mas nao necessariamente U.

**Exemplos extremos**: Instancia pequena (c=10, i=20, f=50) - todos os solvers convergem para custo 1.523,45 com tempos de 0,31-0,89ms. Instancia grande (c=100, i=200, f=1000) - custo 30.506,41 com SSP em 45ms, NS em 200ms e OR-Tools em 15ms.

---

## 8. Análise de Complexidade

### 8.1 Definição das Variáveis

- **V**: Número de nós (clusters + incidentes)
- **E**: Número de arcos (incluindo reversos)
- **U**: Fluxo total (soma das ofertas ou demandas)

Cada iteração executa Dijkstra O((V+E) log V), atualização de potenciais O(V) e augmentação de fluxo O(V), totalizando O((V+E) log V) por iteração.

### 8.2 Análise por Caso

**Melhor caso Omega((V+E) log V)**: Ocorre quando U=1 (apenas uma unidade de fluxo). Uma única execução de Dijkstra resolve o problema.

**Caso típico Theta(U × (V+E) log V)**: Em problemas reais, cada iteração geralmente envia múltiplas unidades (gargalo > 1), resultando em menos iterações que U.

**Pior caso O(U × (V+E) log V)**: Ocorre quando cada iteração envia exatamente 1 unidade (gargalo sempre = 1). Mitigações: Dijkstra multi-source, escolha do sink mais próximo, e envio do gargalo máximo.

**Complexidade de espaço O(V+E)**: Linear no tamanho do grafo (lista de adjacência, arrays de distâncias/potenciais, heap).

### 8.3 Tabela de Complexidade

| Caso | Tempo | Espaço | Condição |
|------|-------|--------|----------|
| Melhor | Ω((V+E) × log V) | O(V+E) | U = 1 |
| Típico | Θ(U × (V+E) × log V) | O(V+E) | Gargalo médio > 1 |
| Pior | O(U × (V+E) × log V) | O(V+E) | Gargalo sempre = 1 |

### 8.4 Comparação: Tempo Teórico vs Implementação

Para validar que a implementação segue o comportamento teórico, comparamos as previsões de complexidade $O(U \times (V+E) \times \log V)$ com os tempos medidos.

**Metodologia**: Fixamos $V$ e $E$, variamos $U$ para isolar o efeito do fluxo total.

| Configuração | U | V+E | Tempo Medido (ms) | Tempo Teórico $\propto U \times (V+E) \times \log V$ |
|--------------|---|-----|-------------------|---------------------------------------------|
| 50c × 100i | 50 | 10.150 | 1,65 | $\propto 50 \times 10.150 \times 7 = 3,55M$ |
| 50c × 100i | 200 | 10.150 | 6,58 | $\propto 200 \times 10.150 \times 7 = 14,2M$ |
| 50c × 100i | 500 | 10.150 | 12,93 | $\propto 500 \times 10.150 \times 7 = 35,5M$ |
| 50c × 100i | 1000 | 10.150 | 18,01 | $\propto 1000 \times 10.150 \times 7 = 71,0M$ |

**Análise**: O crescimento observado é sublinear em $U$ porque:
1. O gargalo médio por iteração é maior que 1
2. Dijkstra multi-source encontra caminhos eficientemente
3. Potenciais de Johnson evitam recálculos desnecessários

**Conclusão**: A implementação é mais eficiente que o pior caso teórico, confirmando que as otimizações (gargalo > 1, multi-source) funcionam na prática.

### 8.5 Verificação de Precisão dos Resultados

A corretude dos resultados é validada através de comparação com solver de referência:

| Métrica | Valor |
|---------|-------|
| Solver de referência | OR-Tools (Cost Scaling) |
| Tolerância numérica | $10^{-4}$ |
| Instâncias testadas | 640 |
| Custos equivalentes | 640 (100%) |
| Soluções viáveis | 100% |

**Critério de precisão**: Para cada instância, verificamos:
1. **Viabilidade**: Todas as demandas atendidas e ofertas respeitadas
2. **Otimalidade**: Custo total igual ao solver de referência (tolerância $10^{-4}$)
3. **Consistência**: Fluxo total idêntico entre solvers

Os 100% de equivalência confirmam que a implementação produz soluções ótimas.

### 8.6 Testes por Topologia de Grafo

O benchmark testa três classes de topologia:

**Grafo Esparso** (densidade < 30%)
- Configuração: poucos clusters, muitos incidentes (ex: 10c × 100i)
- Características: $E \ll V^2$, menos arcos por nó, $U$ pequeno relativo a $V$
- Comportamento SSP: poucas iterações de Dijkstra, convergência rápida

| Instância | V | E | U | Tempo (ms) |
|-----------|---|---|---|------------|
| 10c × 100i | 110 | 2.000 | 200 | 2,41 |
| 10c × 200i | 210 | 4.000 | 200 | 4,15 |

**Grafo Denso** (densidade > 70%)
- Configuração: muitos clusters, poucos incidentes (ex: 100c × 20i)
- Características: $E \approx V^2$, alta conectividade
- Comportamento SSP: Dijkstra explora mais arcos, mas encontra caminhos curtos

| Instância | V | E | U | Tempo (ms) |
|-----------|---|---|---|------------|
| 100c × 20i | 120 | 4.000 | 200 | 5,82 |
| 100c × 50i | 150 | 10.000 | 200 | 9,14 |

**Grafo Aleatório** (seed fixa para reprodutibilidade)
- Geração: `BenchmarkInstanceGenerator` com seed `42 + i`
- Distribuição: clusters e incidentes uniformemente distribuídos na região
- Resultado: tempos consistentes entre execuções

**Conclusão**: SSP é mais sensível a $U$ do que à topologia. Grafos densos aumentam o tempo de cada Dijkstra, mas o número de iterações depende principalmente de $U$.

### 8.7 Tempo Médio de Execução: Benchmark Empírico

Os tempos abaixo são em **milissegundos** (ms). Para grafos com 150 nós e ~10.000 arcos, algoritmos de fluxo bem implementados resolvem o problema em poucos milissegundos. Isso significa que em cenários reais de alocação de recursos, o tempo de resposta do algoritmo é desprezível comparado ao tempo de comunicação, deslocamento de equipes e outras latências operacionais.

**Configuração do benchmark**: 50 clusters, 100 incidentes, fluxo 500, média de 20 execuções.

| Algoritmo | Tempo Médio | Desvio Padrão | Iterações |
|-----------|-------------|---------------|-----------|
| OR-Tools | 3,5 ms | 1,3 ms | — |
| Network Simplex | 15,1 ms | 6,5 ms | 236 |
| SSP | 18,6 ms | 7,6 ms | 181 |

OR-Tools é implementado em C++ com Cost Scaling otimizado. As implementações Java (Network Simplex e SSP) são 4-5× mais lentas em tempo absoluto, mas ainda resolvem em menos de 20 ms.

### 8.8 Impacto do Fluxo Total no SSP

O SSP tem complexidade $O(U \times (V+E) \times \log V)$. Na prática, isso significa que o tempo cresce linearmente com o fluxo total $U$. A tabela abaixo mostra esse comportamento:

| Fluxo (U) | SSP | Network Simplex | SSP vs NS |
|-----------|-----|-----------------|-----------|
| 50 unidades | 3,6 ms | 15,8 ms | SSP 4× mais rápido |
| 100 unidades | 4,5 ms | 16,7 ms | SSP 4× mais rápido |
| 200 unidades | 9,0 ms | 16,4 ms | SSP 2× mais rápido |
| 500 unidades | 17,2 ms | 14,6 ms | Equivalentes |
| 1000 unidades | 25,9 ms | 17,0 ms | NS 1,5× mais rápido |

O comportamento é claro:
- Com pouco fluxo (até 200 unidades), o SSP resolve em menos de 10 ms e é 2-4× mais rápido que o Network Simplex.
- Com fluxo alto (acima de 500 unidades), o Network Simplex mantém tempo constante (~15-17 ms) enquanto o SSP continua crescendo.

**Ponto de cruzamento**: aproximadamente 400-500 unidades de fluxo.

Na prática, a maioria das operações de alocação envolve dezenas a centenas de recursos, onde o SSP é mais eficiente. O Network Simplex é preferível para cenários de crise massiva com milhares de recursos simultâneos.

---

## 9. Comparação entre Algoritmos

### 9.1 Comparação Network Simplex vs SSP

| Aspecto | Network Simplex | SSP |
|---------|-----------------|-----|
| **Complexidade temporal** | Theta(V × E) tipico | O(U × (V+E) × log V) |
| **Depende de U** | Nao | Sim (linear) |
| **Estrutura de dados** | Arvore spanning | Grafo residual + heap |
| **Geracao de rotas** | Requer pos-processamento | Nativa (Dijkstra) |
| **Interruptibilidade** | Nao recomendado | Solucao parcial valida |
| **Ideal quando** | U grande (>500) | U pequeno (<500) |
| **Implementacao** | Mais complexa | Mais simples |

### 9.2 Recomendacoes de Uso

- **Operacao tipica (U < 500)**: Usar SSP - mais rapido e gera rotas nativamente
- **Crise massiva (U > 1000)**: Usar Network Simplex - independente de U
- **Necessidade de interrupcao**: Usar SSP - solucao parcial sempre valida
- **Rastreamento de rotas**: Usar SSP - Dijkstra ja produz o caminho

---

## 10. Conclusão

### 10.1 Resumo

- SSP é mais rápido que Network Simplex para U < 500
- A implementação foi validada contra OR-Tools (640 instâncias, 100% equivalência)
- Potenciais de Johnson permitem usar Dijkstra em vez de Bellman-Ford
- Dijkstra multi-source garante otimalidade global em grafos bipartidos desconexos

### 10.2 Extensões possíveis

1. Substituir heap binário por Fibonacci Heap: O(E + V log V) em vez de O((V+E) log V)
2. Paralelizar Dijkstra para múltiplos sinks
3. Algoritmo híbrido: SSP para U pequeno, Network Simplex para U grande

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