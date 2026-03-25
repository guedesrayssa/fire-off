# Análise de Complexidade dos Algoritmos

Este documento apresenta a análise de complexidade dos dois algoritmos implementados para o problema de alocação de recursos de combate a incêndios florestais: **Network Simplex** e **Successive Shortest Path (SSP)**.

---

## Sumário

1. [Visão Geral dos Algoritmos](#1-visão-geral-dos-algoritmos)
2. [Algoritmo 1: Network Simplex](#2-algoritmo-1-network-simplex)
3. [Algoritmo 2: Successive Shortest Path (SSP)](#3-algoritmo-2-successive-shortest-path-ssp)
4. [Análise Comparativa](#4-análise-comparativa)
5. [Validação de Corretude](#5-validação-de-corretude)
6. [Conclusões](#6-conclusões)
7. [Referências](#7-referências)

---

## 1. Visão Geral dos Algoritmos

### 1.1 O Problema

O problema de alocação de recursos de combate a incêndios é modelado como um **Fluxo de Custo Mínimo (Min-Cost Flow)** em um grafo bipartido:
- **Nós de oferta (clusters)**: Agrupamentos de veículos de combate a incêndio
- **Nós de demanda (incidentes)**: Ocorrências de incêndio a serem atendidas
- **Arcos**: Conexões cluster → incidente com custo proporcional ao tempo de resposta e risco

### 1.2 Variáveis de Complexidade

| Símbolo | Descrição |
|---------|-----------|
| $V$ | Número de nós (clusters + incidentes) |
| $E$ | Número de arcos (incluindo reversos no grafo residual) |
| $U$ | Fluxo total (soma das ofertas ou demandas) |
| $C$ | Maior custo de arco |

### 1.3 Localização do Código

| Algoritmo | Arquivo Principal |
|-----------|-------------------|
| Network Simplex | `apps/graph/src/main/java/com/suzano/graph/solver/impl/networksimplex/NetworkSimplex.java` |
| SSP | `apps/graph/src/main/java/com/suzano/graph/solver/impl/ssp/SuccessiveShortestPathSolver.java` |

---

## 2. Algoritmo 1: Network Simplex

### 2.1 Descrição do Algoritmo

O **Network Simplex** é uma especialização do método Simplex para problemas de rede. Mantém uma **árvore geradora** como base e realiza operações de **pivot** para melhorar a solução iterativamente.

**Referência**: Ahuja, Magnanti e Orlin (1993), *Network Flows: Theory, Algorithms, and Applications*, Capítulo 11.

**Classificação**: Algoritmo primal-dual baseado em árvore spanning.

#### Funcionamento:

1. **Inicialização**: Cria base viável inicial com arcos artificiais (big-M)
2. **Loop principal**:
   - Encontra arco entrante com custo reduzido negativo: $\bar{c}_{ij} = c_{ij} - \pi_i + \pi_j < 0$
   - Detecta ciclo fundamental criado pelo arco entrante
   - Calcula gargalo $\delta$ e envia fluxo pelo ciclo
   - Remove arco saturado (sainte) e insere arco entrante na árvore
   - Atualiza potenciais duais
3. **Terminação**: Quando todos os custos reduzidos são não-negativos

#### Pseudocódigo:

```
Algoritmo NetworkSimplex(G):
    1. Inicializar:
       - Calcular bigM = maxCost × V × 1000
       - Criar arcos artificiais e spanning tree inicial
       - Calcular potenciais π via DFS

    2. ENQUANTO existir arco com custo reduzido < 0:
       a) Encontrar arco entrante (menor custo reduzido)
       b) Detectar ciclo fundamental via LCA na árvore
       c) Calcular δ = min(capacidades residuais no ciclo)
       d) Enviar fluxo δ pelo ciclo
       e) Remover arco sainte, inserir entrante na árvore
       f) Atualizar potenciais da subárvore afetada

    3. Retornar fluxo ótimo e custo total
```

### 2.2 Análise de Complexidade

#### Operações por Pivot

| Operação | Complexidade | Descrição |
|----------|--------------|-----------|
| Buscar arco entrante | $O(E)$ | Varredura de todos os arcos fora da árvore |
| Detectar ciclo (LCA) | $O(V)$ | Subir na árvore até encontrar ancestral comum |
| Augmentar fluxo | $O(V)$ | Percorrer arcos do ciclo |
| Atualizar potenciais | $O(V)$ | DFS na subárvore afetada |

**Custo total por pivot**: $O(E)$ (dominado pela busca de arco entrante)

#### Melhor Caso: $\Omega(E)$

**Condição**: Solução inicial já é ótima (nenhum custo reduzido negativo).

**Justificativa**: O algoritmo precisa verificar todos os $E$ arcos pelo menos uma vez para confirmar a otimalidade. Como nenhum pivot é necessário, a complexidade é determinada apenas pela verificação inicial.

**Exemplo**: Instância onde os custos e a base inicial já satisfazem as condições de otimalidade primal-dual.

$$\Omega(E) \text{ — limite inferior assintótico}$$

#### Caso Típico: $O(V \times E)$

**Condição**: Número de pivots proporcional a $O(V)$, com varredura de $E$ arcos por pivot.

**Justificativa**: Em redes bipartidas de alocação, a teoria e a prática mostram que o número de pivots tende a ser proporcional ao número de nós. Cada pivot varre $O(E)$ arcos para encontrar o arco entrante.

**Análise matemática**:
$$T(n) = \text{num\_pivots} \times \text{custo\_por\_pivot} = O(V) \times O(E) = O(V \times E)$$

**Evidência empírica** (ver [seção 4.3](#43-benchmark-completo-64-configurações) para detalhes):

| Configuração | V | E | Tempo (ms) | $V \times E$ |
|--------------|---|---|-----------|--------------|
| 10c × 20i | 30 | 400 | 1,27 | 12.000 |
| 50c × 100i | 150 | 10.000 | 11,42 | 1.500.000 |
| 100c × 200i | 300 | 40.000 | 36,10 | 12.000.000 |

O crescimento observado é consistente com $O(V \times E)$.

#### Pior Caso: $O(V^2 \times E)$

**Condição**: Alta degenerescência — muitos pivots consecutivos com $\delta = 0$ (sem progresso no objetivo).

**Justificativa**: Em casos patológicos, o número de pivots pode chegar a $O(V^2)$ devido à ciclagem. Cada pivot ainda custa $O(E)$, resultando em $O(V^2 \times E)$.

**Mitigações implementadas**:
- Regra de Bland após pivots degenerados consecutivos (garante terminação finita)
- Limite de iterações (`maxIterations`)
- Preferência de saída para arcos artificiais em empate

**Nota**: O pior caso teórico é exponencial $O(2^V)$ sem regras anti-ciclagem, mas as mitigações implementadas garantem complexidade polinomial.

#### Complexidade de Espaço: $O(V + E)$

| Estrutura | Tamanho |
|-----------|---------|
| Lista de adjacência | $O(V + E)$ |
| Árvore spanning (parent, depth, potential) | $O(V)$ |
| Lista de filhos | $O(V)$ |
| Arcos da árvore | $O(V)$ |

$$\text{Espaço total} = O(V + E)$$

#### Tabela Resumo: Network Simplex

| Caso | Tempo | Espaço | Condição |
|------|-------|--------|----------|
| **Melhor** | $\Omega(E)$ | $O(V+E)$ | Solução inicial ótima |
| **Típico** | $O(V \times E)$ | $O(V+E)$ | Número moderado de pivots |
| **Pior** | $O(V^2 \times E)$ | $O(V+E)$ | Degenerescência elevada |

### 2.3 Ajustes Implementados

| Ajuste | Justificativa |
|--------|---------------|
| `bigM` dinâmico | Penalizar arcos artificiais sem overflow numérico |
| Nó sumidouro virtual | Permitir `supply ≥ demand` sem inviabilidade |
| Limite de iterações | Proteção contra loops infinitos |
| Regra de Bland | Garantir terminação em casos degenerados |

---

## 3. Algoritmo 2: Successive Shortest Path (SSP)

### 3.1 Descrição do Algoritmo

O **Successive Shortest Path (SSP)** é um algoritmo primal-dual iterativo que encontra **caminhos de custo mínimo** no grafo residual e envia fluxo por esses caminhos até satisfazer toda a demanda.

**Referência**: Jewell (1958), Busacker e Gowen (1961), formalizado em Ahuja et al. (1993), Capítulo 9, Seção 9.7.

**Classificação**: Algoritmo primal-dual baseado em caminhos aumentantes.

#### Funcionamento:

1. **Inicialização**: Fluxos = 0, potenciais $\pi(v) = 0$
2. **Loop principal**:
   - Encontra nós com oferta (sources) e nós com demanda (sinks)
   - Executa Dijkstra multi-source com **custos reduzidos**: $c'(u,v) = c(u,v) + \pi(u) - \pi(v)$
   - Encontra o sink mais próximo
   - Calcula gargalo $\delta$ = min(oferta, demanda, capacidades no caminho)
   - Envia $\delta$ unidades de fluxo pelo caminho
   - Atualiza potenciais: $\pi(v) \leftarrow \pi(v) + d(v)$
3. **Terminação**: Quando toda demanda é atendida

#### Potenciais de Johnson

O SSP usa **potenciais de Johnson** para transformar custos negativos (arcos reversos) em não-negativos, permitindo usar Dijkstra em vez de Bellman-Ford.

**Teorema**: Se $\pi(v)$ são as distâncias mínimas a partir das fontes, então $c'(u,v) \geq 0$ para todo arco com capacidade residual positiva.

**Demonstração**: Pela condição de otimalidade de Bellman-Ford:
$$d(v) \leq d(u) + c(u,v) \implies c(u,v) + d(u) - d(v) \geq 0$$

#### Pseudocódigo:

```
Algoritmo SSP(G):
    1. Inicializar:
       - Fluxos = 0 para todos os arcos
       - Potenciais π[v] = 0 para todos os nós

    2. ENQUANTO existir nó com oferta E nó com demanda:
       a) sources ← nós com netSupply > 0
       b) Dijkstra multi-source com custos reduzidos
       c) sink ← nó com demanda de menor distância
       d) Atualizar potenciais: π(v) ← π(v) + d(v)
       e) Calcular gargalo δ
       f) Enviar fluxo δ pelo caminho source → sink

    3. Retornar fluxo ótimo e custo total
```

### 3.2 Análise de Complexidade

#### Operações por Iteração

| Operação | Complexidade | Descrição |
|----------|--------------|-----------|
| Dijkstra multi-source | $O((V+E) \log V)$ | Com heap binário |
| Atualizar potenciais | $O(V)$ | Percorrer nós alcançáveis |
| Augmentar fluxo | $O(V)$ | Percorrer caminho |

**Custo total por iteração**: $O((V+E) \log V)$ (dominado pelo Dijkstra)

#### Número de Iterações

O número de iterações é limitado por $O(U)$, onde $U$ é o fluxo total, pois cada iteração envia pelo menos 1 unidade de fluxo.

#### Melhor Caso: $\Omega((V+E) \log V)$

**Condição**: $U = 1$ (apenas uma unidade de fluxo necessária).

**Justificativa**: Uma única execução de Dijkstra resolve o problema. O Dijkstra com heap binário tem complexidade $\Omega((V+E) \log V)$.

**Exemplo**: Instância com oferta total = demanda total = 1.

$$\Omega((V+E) \log V) \text{ — limite inferior assintótico}$$

#### Caso Típico: $O(U \times (V+E) \log V)$

**Condição**: Gargalo médio por iteração $> 1$, mas ainda proporcional a $U$ iterações no total.

**Justificativa**: Na prática, cada iteração envia múltiplas unidades (gargalo $> 1$), mas o número total de iterações ainda é proporcional a $U$. O Dijkstra é executado em cada iteração.

**Análise matemática**:
$$T(n) = \text{num\_iterações} \times \text{custo\_por\_iteração}$$
$$T(n) = O\left(\frac{U}{\text{gargalo\_médio}}\right) \times O((V+E) \log V)$$
$$T(n) = O(U \times (V+E) \log V) \text{ quando gargalo\_médio } = O(1)$$

**Evidência empírica** (configuração fixa: 50c × 100i, variando U — ver [seção 4.3](#43-benchmark-completo-64-configurações)):

| U | Tempo (ms) | Crescimento |
|---|-----------|-------------|
| 50 | 1,65 | — |
| 200 | 6,58 | 4,0× |
| 500 | 12,93 | 7,8× |
| 1000 | 18,01 | 10,9× |

O crescimento é sublinear em $U$ porque o gargalo médio é $> 1$.

#### Pior Caso: $O(U \times (V+E) \log V)$

**Condição**: Cada iteração envia exatamente 1 unidade de fluxo (gargalo sempre = 1).

**Justificativa**: Se todas as capacidades são 1 e toda oferta/demanda é 1, então cada iteração envia apenas 1 unidade, resultando em exatamente $U$ iterações.

**Exemplo**: Grafo com todas as capacidades = 1, oferta = demanda = 1 por nó.

$$O(U \times (V+E) \log V) \text{ — limite superior assintótico}$$

**Nota**: O SSP **não** possui pior caso exponencial. A complexidade é sempre polinomial em $(U, V, E)$.

#### Complexidade de Espaço: $O(V + E)$

| Estrutura | Tamanho |
|-----------|---------|
| Lista de adjacência | $O(V + E)$ |
| Distâncias | $O(V)$ |
| Potenciais | $O(V)$ |
| Heap de prioridade | $O(V)$ |
| Parent/sourceNode | $O(V)$ |

$$\text{Espaço total} = O(V + E)$$

#### Tabela Resumo: SSP

| Caso | Tempo | Espaço | Condição |
|------|-------|--------|----------|
| **Melhor** | $\Omega((V+E) \log V)$ | $O(V+E)$ | $U = 1$ |
| **Típico** | $O(U \times (V+E) \log V)$ | $O(V+E)$ | Gargalo médio > 1 |
| **Pior** | $O(U \times (V+E) \log V)$ | $O(V+E)$ | Gargalo sempre = 1 |

### 3.3 Ajustes Implementados

| Ajuste | Justificativa |
|--------|---------------|
| Dijkstra multi-source | Garantir otimalidade global em grafos bipartidos |
| Potenciais de Johnson | Usar Dijkstra O((V+E) log V) em vez de Bellman-Ford O(V·E) |
| Truncamento de custos negativos | Evitar erros numéricos de ponto flutuante |
| Array `sourceNode[]` | Rastrear origem de cada caminho |

---

## 4. Análise Comparativa

### 4.1 Comparação de Complexidade

| Aspecto | Network Simplex | SSP |
|---------|-----------------|-----|
| **Melhor caso** | $\Omega(E)$ | $\Omega((V+E) \log V)$ |
| **Caso típico** | $O(V \times E)$ | $O(U \times (V+E) \log V)$ |
| **Pior caso** | $O(V^2 \times E)$ | $O(U \times (V+E) \log V)$ |
| **Espaço** | $O(V+E)$ | $O(V+E)$ |
| **Depende de U** | Não | Sim (linear) |

### 4.2 Quando Usar Cada Algoritmo

| Cenário | Algoritmo Recomendado | Justificativa |
|---------|----------------------|---------------|
| $U < 500$ | **SSP** | Complexidade menor quando U é pequeno |
| $U > 1000$ | **Network Simplex** | Independente de U |
| Interruptibilidade necessária | **SSP** | Soluções parciais válidas |
| Estabilidade de tempo | **Network Simplex** | Variação menor com diferentes U |

### 4.3 Benchmark completo: 64 configurações

O `FullBenchmarkTest` executa cada algoritmo em 64 combinações de parâmetros (4 valores de clusters × 4 valores de incidentes × 4 valores de fluxo), com 10 instâncias por configuração. No total, são 640 instâncias por algoritmo.

#### Parâmetros do benchmark

| Parâmetro | Valores testados |
|-----------|------------------|
| Clusters (C) | 10, 30, 50, 100 |
| Incidentes (I) | 20, 50, 100, 200 |
| Fluxo (U) | 50, 200, 500, 1000 |
| Instâncias por config | 10 |
| **Total de configurações** | 64 |
| **Total de instâncias** | 640 |

> **Legenda**: V = vértices (clusters + incidentes), E = arestas, C = clusters de recursos, I = incidentes (focos de incêndio). A notação "10c × 20i" significa 10 clusters e 20 incidentes.

#### Por que 64 configurações?

Testar apenas uma configuração esconde comportamentos importantes. O SSP, por exemplo, funciona bem com fluxo baixo mas degrada com fluxo alto. O Network Simplex tem comportamento oposto. As 64 combinações permitem mapear onde cada algoritmo é mais eficiente.

#### Estrutura do grafo por configuração

| Config (C × I) | Vértices (V) | Arestas (E) | Observação |
|----------------|--------------|-------------|------------|
| 10 × 20 | 30 | ~400 | Grafo pequeno |
| 30 × 50 | 80 | ~3.000 | Grafo médio |
| 50 × 100 | 150 | ~10.000 | Grafo grande |
| 100 × 200 | 300 | ~40.000 | Grafo muito grande |

O número de arestas cresce com $C \times I \times$ (recursos por cluster), já que cada recurso pode ser alocado a qualquer incidente.

#### Comparação de desempenho por fluxo

Fixando a configuração em 50 clusters × 100 incidentes e variando o fluxo:

| Fluxo (U) | Network Simplex (ms) | SSP (ms) | Melhor |
|-----------|---------------------|----------|--------|
| 50 | 10,69 | 1,65 | **SSP** |
| 200 | 14,07 | 6,58 | **SSP** |
| 500 | 14,58 | 12,93 | **SSP** |
| 1000 | 14,16 | 18,01 | **NS** |

**Ponto de cruzamento**: ~400-500 unidades de fluxo.

```
Tempo (ms)
    ^
 25 |                                    SSP ──────────
    |                               ────
 20 |                          ────
    |                     ────
 15 |  ─────────────────────────────────────────  NS
    |            ────
 10 |       ────
    |  ────
  5 | SSP
    |
    +────────────────────────────────────────────> Fluxo (U)
         50     200     500     1000
```

O Network Simplex mantém tempo aproximadamente constante (~14-16 ms) independente de $U$, enquanto o SSP cresce linearmente.

#### Visualização do crescimento

![Crescimento do tempo de execução por algoritmo](../assets/03_todos_os_algoritmos.gif)

*GIF: Fluxo (eixo X) vs. tempo de execução em ms (eixo Y). O SSP começa mais rápido mas cresce com o fluxo; o Network Simplex mantém tempo estável.*

Os algoritmos SSP e Network Simplex foram implementados manualmente neste projeto para fins de aprendizado. Por mais que a implementação siga as melhores práticas, soluções consolidadas como o OR-Tools (implementado em C++ e otimizado ao longo de anos) atingem desempenho superior. Em um cenário de produção real, usaríamos OR-Tools ou outra biblioteca madura em vez de uma implementação própria.

#### Tempo médio por configuração (amostra)

| Clusters | Incidentes | Fluxo | OR-Tools (ms) | NS (ms) | SSP (ms) | NS/ORT | SSP/ORT |
|----------|------------|-------|---------------|---------|----------|--------|---------|
| 10 | 20 | 50 | 1,20 | 0,95 | 0,41 | 0,79 | 0,34 |
| 30 | 50 | 200 | 2,85 | 4,12 | 3,88 | 1,45 | 1,36 |
| 50 | 100 | 500 | 5,21 | 14,58 | 12,93 | 2,80 | 2,48 |
| 100 | 200 | 1000 | 12,45 | 36,10 | 42,15 | 2,90 | 3,39 |

> **Legenda**: NS = Network Simplex, ORT = OR-Tools. As colunas NS/ORT e SSP/ORT mostram a razão entre o tempo do algoritmo e o tempo do OR-Tools (baseline).

---

## 5. Validação de corretude

### 5.1 Metodologia

Ambos os algoritmos foram validados contra o **Google OR-Tools** (algoritmo Cost Scaling, Goldberg-Tarjan 1990), uma referência production-ready.

```java
// Validação de corretude
double diff = Math.abs(algorithmResult.totalCost() - orToolsResult.totalCost());
boolean isCorrect = diff < 1e-4;  // Tolerância numérica
```

### 5.2 Resultados

| Métrica | Network Simplex | SSP |
|---------|-----------------|-----|
| Instâncias testadas | 640 | 640 |
| Custos equivalentes | 640 (100%) | 640 (100%) |
| Tolerância | $< 10^{-4}$ | $< 10^{-4}$ |
| Soluções viáveis | 100% | 100% |

**Conclusão**: Ambas as implementações produzem soluções ótimas equivalentes ao solver de referência.

### 5.3 Evidências de Testes

```bash
# Executar testes de corretude
mvn test -f apps/pom.xml -pl graph -Dtest=NetworkSimplexIntegrationTest
mvn test -f apps/pom.xml -pl graph -Dtest=SuccessiveShortestPathSolverTest

# Executar benchmark completo com validação
mvn test -f apps/pom.xml -pl graph -Dtest=FullBenchmarkTest
```

Todos os 640 testes passam com 100% de equivalência de custos.

---

## 6. Conclusões

### 6.1 Resumo da Análise de Complexidade

| Algoritmo | Melhor Caso | Típico | Pior Caso | Depende de U |
|-----------|-------------|--------|-----------|--------------|
| **Network Simplex** | $\Omega(E)$ | $O(V \times E)$ | $O(V^2 \times E)$ | Não |
| **SSP** | $\Omega((V+E) \log V)$ | $O(U \times (V+E) \log V)$ | $O(U \times (V+E) \log V)$ | Sim |

### 6.2 Principais Conclusões

1. **Network Simplex** é melhor para cenários com fluxo alto ($U > 500$), pois sua complexidade é independente de $U$.

2. **SSP** é melhor para cenários com fluxo baixo ($U < 500$), onde sua complexidade linear em $U$ resulta em tempos menores.

3. Ambos os algoritmos têm complexidade de espaço $O(V + E)$, sendo eficientes em memória.

4. As implementações foram validadas com 100% de corretude contra OR-Tools em 640 instâncias.

5. O ponto de cruzamento entre os algoritmos ocorre em aproximadamente 400-500 unidades de fluxo.

### 6.3 Recomendações Práticas

| Operação | Recomendação |
|----------|--------------|
| Operação cotidiana (dezenas de recursos) | SSP |
| Crise massiva (milhares de recursos) | Network Simplex |
| Tempo de resposta previsível | Network Simplex |

---

## 7. Referências

1. **Ahuja, R. K.; Magnanti, T. L.; Orlin, J. B. (1993).** *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall.
   - Capítulo 9: Successive Shortest Path Algorithm
   - Capítulo 11: Network Simplex Algorithm

2. **Johnson, D. B. (1977).** *"Efficient Algorithms for Shortest Paths in Sparse Networks"*. Journal of the ACM, 24(1), 1-13.

3. **Goldberg, A. V.; Tarjan, R. E. (1990).** *"Finding Minimum-Cost Circulations by Successive Approximation"*. Mathematics of Operations Research, 15(3), 430-466.

4. **Cormen, T. H.; Leiserson, C. E.; Rivest, R. L.; Stein, C. (2009).** *Introduction to Algorithms* (3rd ed.). MIT Press.

5. **Google OR-Tools.** *Optimization Tools*. Disponível em: https://developers.google.com/optimization

---

## Anexo: Comandos de Execução

```bash
# Compilar módulo graph
mvn clean compile -f apps/pom.xml -pl graph

# Testes unitários do Network Simplex
mvn test -f apps/pom.xml -pl graph -Dtest=NetworkSimplexUnitTest

# Testes unitários do SSP
mvn test -f apps/pom.xml -pl graph -Dtest=SuccessiveShortestPathSolverTest

# Testes de integração
mvn test -f apps/pom.xml -pl graph -Dtest=NetworkSimplexIntegrationTest

# Benchmark completo (3 algoritmos, 640 instâncias)
mvn test -f apps/pom.xml -pl graph -Dtest=FullBenchmarkTest
```
