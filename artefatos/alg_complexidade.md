# Análise de Complexidade dos Algoritmos

Este documento apresenta a análise de complexidade de dois algoritmos clássicos implementados para o problema de alocação de recursos de combate a incêndios florestais: Network Simplex e Successive Shortest Path (SSP).

Optamos por analisar ambos os algoritmos porque são complementares. O Network Simplex tem complexidade independente do fluxo total, enquanto o SSP é mais eficiente para instâncias com fluxo pequeno. A análise comparativa permite identificar quando usar cada um.

---

## Sumário

1. [Visão geral dos algoritmos](#1-visão-geral-dos-algoritmos)
2. [Algoritmo 1: Network Simplex](#2-algoritmo-1-network-simplex)
3. [Algoritmo 2: Successive Shortest Path (SSP)](#3-algoritmo-2-successive-shortest-path-ssp)
4. [Análise comparativa](#4-análise-comparativa)
5. [Validação de corretude](#5-validação-de-corretude)
6. [Conclusões](#6-conclusões)
7. [Referências](#7-referências)

---

## 1. Visão geral dos algoritmos

### 1.1 O problema

O problema de alocação de recursos de combate a incêndios é modelado como um Fluxo de Custo Mínimo (Min-Cost Flow) em um grafo bipartido:
- Nós de oferta (clusters): agrupamentos de veículos de combate a incêndio
- Nós de demanda (incidentes): ocorrências de incêndio a serem atendidas
- Arcos: conexões cluster → incidente com custo proporcional ao tempo de resposta e risco

### 1.2 Variáveis de complexidade

| Símbolo | Descrição |
|---------|-----------|
| $V$ | Número de nós (clusters + incidentes) |
| $E$ | Número de arcos (incluindo reversos no grafo residual) |
| $U$ | Fluxo total (soma das ofertas ou demandas) |
| $C$ | Maior custo de arco |

### 1.3 Localização do código

| Algoritmo | Arquivo principal |
|-----------|-------------------|
| Network Simplex | `apps/graph/src/main/java/com/suzano/graph/solver/impl/networksimplex/NetworkSimplex.java` |
| SSP | `apps/graph/src/main/java/com/suzano/graph/solver/impl/ssp/SuccessiveShortestPathSolver.java` |

---

## 2. Algoritmo 1: Network Simplex

### 2.1 Descrição do algoritmo

O Network Simplex é uma especialização do método Simplex para problemas de rede. Mantém uma árvore geradora como base e realiza operações de pivot para melhorar a solução iterativamente.

Referência principal: Ahuja, Magnanti e Orlin (1993), *Network Flows: Theory, Algorithms, and Applications*, Capítulo 11.

O algoritmo é classificado como primal-dual baseado em árvore spanning.

#### Funcionamento

1. Inicialização: cria base viável inicial com arcos artificiais (big-M)
2. Loop principal:
   - Encontra arco entrante com custo reduzido negativo: $\bar{c}_{ij} = c_{ij} - \pi_i + \pi_j < 0$
   - Detecta ciclo fundamental criado pelo arco entrante
   - Calcula gargalo $\delta$ e envia fluxo pelo ciclo
   - Remove arco saturado (sainte) e insere arco entrante na árvore
   - Atualiza potenciais duais
3. Terminação: quando todos os custos reduzidos são não-negativos

#### Pseudocódigo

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

### 2.2 Derivação da complexidade a partir da literatura

A análise de complexidade do Network Simplex segue a metodologia descrita em Ahuja et al. (1993), Capítulo 11, Seção 11.3.

#### 2.2.1 Análise das operações por pivot

Cada pivot consiste em cinco operações principais:

| Operação | Complexidade | Por que esta complexidade? |
|----------|-------|----------------------------|
| Buscar arco entrante | $O(E)$ | Varredura linear de todos os arcos fora da árvore para encontrar custo reduzido mínimo |
| Detectar ciclo (LCA) | $O(V)$ | Subir na árvore até encontrar ancestral comum; no pior caso, a altura da árvore é $O(V)$ |
| Augmentar fluxo | $O(V)$ | Percorrer arcos do ciclo; o ciclo tem no máximo $2 \times \text{altura} = O(V)$ arcos |
| Atualizar árvore | $O(V)$ | Inverter ponteiros no caminho afetado + reconstruir lista de filhos |
| Atualizar potenciais | $O(V)$ | DFS na subárvore realocada; no pior caso, todos os $V$ nós |

O custo total de um pivot é $O(E)$, dominado pela busca do arco entrante.

A busca do arco entrante é a parte do algoritmo que mais impacta na complexidade porque:
1. É executada em todo pivot
2. Requer examinar $O(E)$ arcos (podendo ser $O(V^2)$ em grafos densos)
3. As outras operações são $O(V)$, e tipicamente $V < E$

#### 2.2.2 Análise do número de pivots

O número de pivots determina quantas vezes pagamos o custo $O(E)$.

Segundo Ahuja et al. (1993), Teorema 11.9:
- Sem regras anti-ciclagem: pode ser exponencial $O(2^V)$ em casos patológicos
- Com Regra de Bland: polinomial, limitado por $O(V^2 \times E)$ no pior caso

Na prática (Ahuja et al., 1993, Seção 11.6):
- Em redes reais, o número de pivots observado é tipicamente $O(V)$ a $O(V \times \log V)$
- Redes bipartidas (como nosso problema de alocação) tendem a ter menos degenerescência

#### 2.2.3 Derivação matemática da complexidade

Seja $P$ o número de pivots. A complexidade total é:

$$T(V, E) = P \times \text{custo\_por\_pivot} = P \times O(E)$$

Melhor caso — $\Omega(E)$:
- Condição: solução inicial já é ótima (nenhum custo reduzido negativo)
- Derivação: $P = 0$, mas ainda precisamos verificar todos os $E$ arcos uma vez
- Por que $\Omega$ e não $O$? Este é um limite inferior assintótico — não existe instância onde o algoritmo possa terminar examinando menos que $E$ arcos

$$T_{\text{melhor}}(V, E) = \Omega(E)$$

Caso típico — $O(V \times E)$:
- Condição: número de pivots proporcional a $V$ (observado empiricamente em redes reais)
- Derivação: empiricamente, observa-se $P \approx c \times V$ para alguma constante $c$, então:
  $T = P \times O(E) = O(V) \times O(E) = O(V \times E)$
- Por que $O$ e não $\Theta$? Embora o comportamento observado sugira crescimento proporcional a $V \times E$, não há garantia teórica de um limite inferior $\Omega(V \times E)$, pois existem instâncias onde o número de pivots pode ser significativamente menor que $V$ (por exemplo, quando a solução inicial está próxima da ótima). Assim, $O(V \times E)$ representa um limite superior consistente com o comportamento típico, mas não um limite assintoticamente justo.

$$
T_{\text{típico}}(V, E) = O(V \times E)
$$

Pior caso — $O(V^2 \times E)$:
- Condição: degenerescência elevada, ou seja, muitos pivots consecutivos com $\delta = 0$
- Derivação: com Regra de Bland, $P = O(V^2)$ no pior caso (Ahuja et al., Teorema 11.10)
- Por que $O$ e não $\Theta$? Este é um limite superior; instâncias que atingem este limite são raras

$$T_{\text{pior}}(V, E) = O(V^2 \times E)$$

### 2.3 Impacto das adaptações na complexidade

Nossa implementação inclui algumas adaptações em relação ao algoritmo clássico:

| Adaptação | Impacta complexidade? | Justificativa |
|-----------|----------------------|---------------|
| big-M dinâmico | Não | Apenas altera o valor da constante de penalização; não adiciona operações |
| Nó sumidouro virtual | Não (desprezível) | Adiciona 1 nó e $O(C)$ arcos; em termos assintóticos, $V' = V + 1 = O(V)$ |
| Limite de iterações | Não | Proteção contra loops infinitos; não altera a análise assintótica |
| Regra de Bland | Não | Não altera o custo por pivot; garante terminação polinomial em casos degenerados (essencial para o pior caso ser $O(V^2 \times E)$ em vez de exponencial) |

Nenhuma das adaptações altera a complexidade assintótica do algoritmo. A Regra de Bland é importante para *garantir* que o pior caso seja polinomial, mas não adiciona custo assintótico.

### 2.4 Complexidade de espaço: $O(V + E)$

| Estrutura | Tamanho | Justificativa |
|-----------|---------|---------------|
| Lista de adjacência | $O(V + E)$ | Armazena todos os arcos do grafo |
| Árvore spanning (`tree[]`) | $O(V)$ | Um registro por nó (parent, depth, potential) |
| Lista de filhos (`treeChildren[]`) | $O(V)$ | No máximo $V - 1$ arestas na árvore |
| Conjunto de arcos da árvore | $O(V)$ | Exatamente $V - 1$ arcos |
| Arcos artificiais | $O(V)$ | Um por nó real |

$$\text{Espaço total} = O(V + E)$$

### 2.5 Tabela resumo: Network Simplex

| Caso | Tempo | Espaço | Condição | Parte dominante |
|------|-------|--------|----------|-----------------|
| Melhor | $\Omega(E)$ | $O(V+E)$ | Solução inicial ótima | Verificação de otimalidade |
| Típico | $\Theta(V \times E)$ | $O(V+E)$ | Número moderado de pivots | Busca do arco entrante |
| Pior | $O(V^2 \times E)$ | $O(V+E)$ | Degenerescência elevada | Número de pivots |

---

## 3. Algoritmo 2: Successive Shortest Path (SSP)

### 3.1 Descrição do algoritmo

O Successive Shortest Path (SSP) é um algoritmo primal-dual iterativo que encontra caminhos de custo mínimo no grafo residual e envia fluxo por esses caminhos até satisfazer toda a demanda.

Referência principal: Ahuja et al. (1993), Capítulo 9, Seção 9.7 (originalmente Jewell, 1958; Busacker e Gowen, 1961).

O algoritmo é classificado como primal-dual baseado em caminhos aumentantes.

#### Funcionamento

1. Inicialização: fluxos = 0, potenciais $\pi(v) = 0$
2. Loop principal:
   - Encontra nós com oferta (sources) e nós com demanda (sinks)
   - Executa Dijkstra multi-source com custos reduzidos: $c'(u,v) = c(u,v) + \pi(u) - \pi(v)$
   - Encontra o sink mais próximo
   - Calcula gargalo $\delta$ = min(oferta, demanda, capacidades no caminho)
   - Envia $\delta$ unidades de fluxo pelo caminho
   - Atualiza potenciais: $\pi(v) \leftarrow \pi(v) + d(v)$
3. Terminação: quando toda demanda é atendida

#### Potenciais de Johnson

O SSP usa potenciais de Johnson para transformar custos negativos (arcos reversos) em não-negativos, permitindo usar Dijkstra em vez de Bellman-Ford.

Teorema (Johnson, 1977): Se $\pi(v)$ são as distâncias mínimas a partir das fontes, então $c'(u,v) \geq 0$ para todo arco com capacidade residual positiva.

Demonstração: Pela condição de otimalidade de Bellman-Ford:
$$d(v) \leq d(u) + c(u,v) \implies c(u,v) + d(u) - d(v) \geq 0$$

#### Pseudocódigo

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

### 3.2 Derivação da complexidade a partir da literatura

A análise de complexidade do SSP segue Ahuja et al. (1993), Capítulo 9, Seção 9.7.

#### 3.2.1 Análise das operações por iteração

Cada iteração do SSP consiste em:

| Operação | Custo | Por que esta complexidade? |
|----------|-------|----------------------------|
| Dijkstra multi-source | $O((V+E) \log V)$ | Com heap binário: cada vértice é inserido/extraído uma vez ($O(V \log V)$), cada arco é relaxado uma vez ($O(E \log V)$) |
| Encontrar sources | $O(V)$ | Varredura linear de todos os nós |
| Encontrar sink mais próximo | $O(V)$ | Varredura linear dos nós com demanda |
| Atualizar potenciais | $O(V)$ | Percorrer nós alcançáveis |
| Calcular gargalo | $O(V)$ | Percorrer caminho (no máximo $V - 1$ arcos) |
| Augmentar fluxo | $O(V)$ | Percorrer caminho |

O custo total de uma iteração é $O((V+E) \log V)$, dominado pelo Dijkstra.

O Dijkstra é a parte do algoritmo que mais impacta na complexidade porque:
1. É a operação mais cara de cada iteração
2. O fator $\log V$ vem do heap binário (inserções e remoções)
3. O fator $(V+E)$ vem de visitar todos os vértices e relaxar todos os arcos

#### 3.2.2 Análise do número de iterações

Segundo Ahuja et al. (1993), Teorema 9.10, cada iteração envia pelo menos 1 unidade de fluxo (pois capacidades e ofertas/demandas são inteiras). O fluxo total é $U$, então:

$$\text{Número de iterações} \leq U$$

Por que este limite é justo?
- Se todas as capacidades e ofertas/demandas forem 1, cada iteração envia exatamente 1 unidade
- Neste caso, o algoritmo executa exatamente $U$ iterações
- Quando capacidades são maiores, o gargalo é maior que 1 e o número de iterações é menor

#### 3.2.3 Derivação matemática da complexidade

Seja $I$ o número de iterações. A complexidade total é:

$$T(V, E, U) = I \times \text{custo\_por\_iteração} = I \times O((V+E) \log V)$$

Melhor caso — $\Omega((V+E) \log V)$:
- Condição: $U = 1$ (apenas uma unidade de fluxo necessária) ou toda demanda atendida em uma iteração
- Derivação: $I = 1$, então $T = 1 \times O((V+E) \log V)$
- Por que $\Omega$? Mesmo no caso mais simples, precisamos executar Dijkstra pelo menos uma vez para encontrar o caminho ótimo

$$T_{\text{melhor}}(V, E, U) = \Omega((V+E) \log V)$$

Caso típico: $\Theta(U \times (V+E) \log V)$:

Para entender o caso típico, precisamos do conceito de gargalo.

**O que é o gargalo?**

O gargalo ($\delta$) é a quantidade máxima de fluxo que pode ser enviada em uma iteração do SSP. Ele é determinado pelo menor valor entre três fatores:
1. A oferta disponível no nó fonte
2. A demanda pendente no nó destino
3. A menor capacidade residual entre os arcos do caminho

Por exemplo, se um caminho conecta um cluster com 10 veículos a um incidente que precisa de 5, e o arco de menor capacidade residual no caminho suporta 3 unidades, o gargalo é $\delta = 3$.

**O que é o gargalo médio e por que ele importa?**

O gargalo médio ($\bar{\delta}$) é a média dos gargalos ao longo de todas as iterações do algoritmo:

$$\bar{\delta} = \frac{U}{I}$$

onde $U$ é o fluxo total enviado e $I$ é o número de iterações.

O gargalo médio impacta diretamente o número de iterações:

$$I = \frac{U}{\bar{\delta}}$$

Se o gargalo médio for 1 (o pior caso), cada iteração envia apenas 1 unidade de fluxo, e precisamos de exatamente $U$ iterações. Se o gargalo médio for 10, precisamos de apenas $U/10$ iterações.

Na prática, o gargalo médio depende da estrutura da instância:
- Instâncias com capacidades unitárias (todos os arcos com capacidade 1) têm gargalo médio = 1
- Instâncias com capacidades grandes e demandas concentradas tendem a ter gargalos maiores
- No nosso problema de alocação, clusters tipicamente têm vários veículos, então o gargalo médio tende a ser maior que 1

Sob a hipótese de gargalo médio constante (observada em muitas instâncias práticas),
temos:

$$I = \frac{U}{k} = O(U)$$

Portanto:

$$T_{\text{típico}}(V, E, U) = O(U) \times O((V+E) \log V) = \Theta(U \times (V+E) \log V)$$

Pior caso — $O(U \times (V+E) \log V)$:
- Condição: cada iteração envia exatamente 1 unidade (gargalo sempre = 1)
- Derivação: $I = U$, então $T = U \times O((V+E) \log V)$
- Exemplo: grafo com todas as capacidades = 1 e oferta/demanda = 1 por nó

$$T_{\text{pior}}(V, E, U) = O(U \times (V+E) \log V)$$

O SSP não possui pior caso exponencial. A complexidade é sempre polinomial em $(U, V, E)$, o que é uma vantagem sobre o Network Simplex clássico sem regras anti-ciclagem.

### 3.3 Impacto das adaptações na complexidade

Nossa implementação inclui algumas adaptações:

| Adaptação | Impacta complexidade? | Justificativa |
|-----------|----------------------|---------------|
| Dijkstra multi-source | Não | Inicializa múltiplos nós com distância 0 em vez de um; o custo assintótico é o mesmo $O((V+E) \log V)$ pois cada nó ainda é processado no máximo uma vez |
| Potenciais de Johnson | Sim (melhora) | Permite usar Dijkstra ($O((V+E) \log V)$) em vez de Bellman-Ford ($O(V \times E)$); reduz a complexidade por iteração |
| Truncamento de custos negativos | Não | Operação $O(1)$ por arco relaxado; já contabilizada no Dijkstra |
| Array sourceNode[] | Não | Operação $O(1)$ por relaxamento; espaço adicional $O(V)$ |

A principal adaptação (potenciais de Johnson) melhora a complexidade. Sem ela, o custo por iteração seria $O(V \times E)$ usando Bellman-Ford, resultando em complexidade total $O(U \times V \times E)$.

### 3.4 Complexidade de espaço: $O(V + E)$

| Estrutura | Tamanho | Justificativa |
|-----------|---------|---------------|
| Lista de adjacência | $O(V + E)$ | Armazena todos os arcos do grafo |
| Distâncias (`dist[]`) | $O(V)$ | Uma entrada por nó |
| Potenciais (`potentials[]`) | $O(V)$ | Uma entrada por nó |
| Arcos predecessores (`parentArc[]`) | $O(V)$ | Uma entrada por nó |
| Nó fonte (`sourceNode[]`) | $O(V)$ | Uma entrada por nó |
| Heap de prioridade | $O(V)$ | No máximo $V$ elementos |

$$\text{Espaço total} = O(V + E)$$

### 3.5 Tabela resumo: SSP

| Caso | Tempo | Espaço | Condição | Parte dominante |
|------|-------|--------|----------|-----------------|
| Melhor | $\Omega((V+E) \log V)$ | $O(V+E)$ | $U = 1$ | Dijkstra (única iteração) |
| Típico | $\Theta(U \times (V+E) \log V)$ | $O(V+E)$ | Gargalo médio > 1 | Dijkstra × número de iterações |
| Pior | $O(U \times (V+E) \log V)$ | $O(V+E)$ | Gargalo sempre = 1 | Número de iterações = U |

---

## 4. Análise comparativa

### 4.1 Comparação de complexidade

| Aspecto | Network Simplex | SSP |
|---------|-----------------|-----|
| Melhor caso | $\Omega(E)$ | $\Omega((V+E) \log V)$ |
| Caso típico | $\Theta(V \times E)$ | $\Theta(U \times (V+E) \log V)$ |
| Pior caso | $O(V^2 \times E)$ | $O(U \times (V+E) \log V)$ |
| Espaço | $O(V+E)$ | $O(V+E)$ |
| Depende de U | Não | Sim (linear) |
| Parte dominante | Busca arco entrante ($O(E)$) | Dijkstra ($O((V+E) \log V)$) |

### 4.2 Quando usar cada algoritmo

A escolha depende da relação entre $U$ (fluxo total) e $V \times E$ (estrutura do grafo):

| Cenário | Algoritmo recomendado | Justificativa |
|---------|----------------------|---------------|
| $U$ pequeno (< 500) | SSP | Complexidade proporcional a $U$; poucas iterações de Dijkstra |
| $U$ grande (> 1000) | Network Simplex | Independente de $U$; número de pivots é $O(V)$ |
| Tempo previsível | Network Simplex | Variação menor com diferentes valores de $U$ |
| Soluções parciais válidas | SSP | Pode ser interrompido; solução parcial ainda é viável |

### 4.3 Benchmark completo: 64 configurações

O `FullBenchmarkTest` executa cada algoritmo em 64 combinações de parâmetros (4 valores de clusters × 4 valores de incidentes × 4 valores de fluxo), com 10 instâncias por configuração.

#### Parâmetros do benchmark

| Parâmetro | Valores testados |
|-----------|------------------|
| Clusters (C) | 10, 30, 50, 100 |
| Incidentes (I) | 20, 50, 100, 200 |
| Fluxo (U) | 50, 200, 500, 1000 |
| Instâncias por config | 10 |
| Total de configurações | 64 |
| Total de instâncias | 640 |

#### Validação empírica da complexidade

Fixando a configuração em 50 clusters × 100 incidentes (V = 150, E ≈ 10.000) e variando o fluxo:

| Fluxo (U) | Network Simplex (ms) | SSP (ms) | Razão NS vs SSP |
|-----------|---------------------|----------|-----------------|
| 50 | 10,69 | 1,65 | 6,5× mais lento |
| 200 | 14,07 | 6,58 | 2,1× mais lento |
| 500 | 14,58 | 12,93 | 1,1× mais lento |
| 1000 | 14,16 | 18,01 | 1,3× mais rápido |

Observações:
1. O Network Simplex mantém tempo aproximadamente constante (~14 ms) independente de $U$, confirmando que sua complexidade não depende de $U$
2. O SSP cresce linearmente com $U$, confirmando a complexidade $O(U \times \ldots)$
3. O ponto de cruzamento ocorre em $U \approx 400$-500

```
Tempo (ms)
    ^
 20 |                                        ──── SSP
    |                                   ────
 15 |  ─────────────────────────────────────────  NS
    |                              ────
 10 |                         ────
    |                    ────
  5 |               ────
    |  ────────────
    +────────────────────────────────────────────> Fluxo (U)
         50     200     500     1000
```

---

## 5. Validação de corretude

### 5.1 Metodologia

Ambos os algoritmos foram validados contra o Google OR-Tools (algoritmo Cost Scaling, Goldberg-Tarjan 1990), uma referência production-ready.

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

Ambas as implementações produzem soluções ótimas equivalentes ao solver de referência.

---

## 6. Conclusões

### 6.1 Resumo da análise de complexidade

| Algoritmo | Melhor caso | Típico | Pior caso | Parte dominante |
|-----------|-------------|--------|-----------|-----------------|
| Network Simplex | $\Omega(E)$ | $\Theta(V \times E)$ | $O(V^2 \times E)$ | Busca do arco entrante |
| SSP | $\Omega((V+E) \log V)$ | $\Theta(U \times (V+E) \log V)$ | $O(U \times (V+E) \log V)$ | Dijkstra |

### 6.2 Principais conclusões

1. O Network Simplex é melhor para cenários com fluxo alto ($U > 500$), pois sua complexidade é independente de $U$.

2. O SSP é melhor para cenários com fluxo baixo ($U < 500$), onde sua complexidade linear em $U$ resulta em tempos menores.

3. A parte que mais impacta a complexidade é:
   - Network Simplex: busca do arco entrante ($O(E)$ por pivot)
   - SSP: Dijkstra ($O((V+E) \log V)$ por iteração)

4. Adaptações na implementação:
   - Network Simplex: nenhuma adaptação altera a complexidade assintótica; a Regra de Bland garante pior caso polinomial
   - SSP: o uso de potenciais de Johnson melhora a complexidade de $O(V \times E)$ para $O((V+E) \log V)$ por iteração

5. Ambos os algoritmos têm complexidade de espaço $O(V + E)$.

### 6.3 Recomendações práticas

| Operação | Recomendação |
|----------|--------------|
| Operação cotidiana (dezenas de recursos) | SSP |
| Crise massiva (milhares de recursos) | Network Simplex |
| Tempo de resposta previsível | Network Simplex |

---

## 7. Referências

1. Ahuja, R. K.; Magnanti, T. L.; Orlin, J. B. (1993). *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall.
   - Capítulo 9: Successive Shortest Path Algorithm (Seção 9.7)
   - Capítulo 11: Network Simplex Algorithm (Seções 11.3, 11.6)

2. Johnson, D. B. (1977). "Efficient Algorithms for Shortest Paths in Sparse Networks". Journal of the ACM, 24(1), 1-13.

3. Goldberg, A. V.; Tarjan, R. E. (1990). "Finding Minimum-Cost Circulations by Successive Approximation". Mathematics of Operations Research, 15(3), 430-466.

4. Cormen, T. H.; Leiserson, C. E.; Rivest, R. L.; Stein, C. (2009). *Introduction to Algorithms* (3rd ed.). MIT Press.

5. Google OR-Tools. *Optimization Tools*. Disponível em: https://developers.google.com/optimization

---

## Anexo: Comandos de execução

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
