# Sintese do Algoritmo Successive Shortest Path (SSP) para Fluxo de Custo Mínimo

Este documento detalha o algoritmo Successive Shortest Path para resolver o problema de Fluxo de Custo Mínimo, incluindo a técnica de potenciais para lidar com custos negativos no grafo residual.

> **Nota:** Este documento é uma síntese elaborada pelos autores, baseada em fontes acadêmicas e adaptada para o contexto da Suzano. Para detalhes técnicos completos, consultar as referências listadas no final.

## Sumário

- [1. Visão Geral](#1-visão-geral)
- [2. O Problema dos Custos Negativos](#2-o-problema-dos-custos-negativos)
- [3. Potenciais de Nó (Node Potentials)](#3-potenciais-de-nó-node-potentials)
- [4. Custos Reduzidos](#4-custos-reduzidos)
- [5. Algoritmo SSP Completo](#5-algoritmo-ssp-completo)
- [6. Exemplo Passo a Passo](#6-exemplo-passo-a-passo)
- [7. Análise de Complexidade](#7-análise-de-complexidade)
- [8. Considerações de Implementação](#8-considerações-de-implementação)
- [Referências](#referências)

---

## 1. Visão Geral

O Successive Shortest Path (SSP) é um algoritmo iterativo para resolver o problema de Fluxo de Custo Mínimo (Minimum Cost Flow). A ideia central é:

1. Encontrar o caminho mais barato de um nó com excesso de oferta até um nó com demanda
2. Enviar o máximo de fluxo possível por esse caminho
3. Repetir até que toda a demanda seja atendida (ou não haja mais caminhos)

O algoritmo mantém a **otimalidade a cada passo**: após cada iteração, o fluxo parcial é o de menor custo possível para aquela quantidade de fluxo.

---

## 2. O Problema dos Custos Negativos

### 2.1 Grafo Residual

Para cada arco $(u, v)$ no grafo original com:
- Custo unitário: $c(u,v)$
- Capacidade: $cap(u,v)$
- Fluxo atual: $f(u,v)$

O grafo residual contém:

| Arco | Capacidade Residual | Custo |
|------|---------------------|-------|
| $(u, v)$ direto | $cap(u,v) - f(u,v)$ | $c(u,v)$ |
| $(v, u)$ reverso | $f(u,v)$ | $-c(u,v)$ |

### 2.2 Por que arcos reversos têm custo negativo?

O arco reverso representa a possibilidade de "desfazer" uma alocação anterior. Se enviamos fluxo por um arco de custo 5, e depois "desfazemos" enviando fluxo pelo arco reverso, o custo total deve diminuir em 5. Por isso o arco reverso tem custo -5.

### 2.3 O problema com Dijkstra

O algoritmo de Dijkstra assume custos não-negativos. Com custos negativos, Dijkstra pode:
- Retornar caminhos incorretos
- Entrar em loop infinito (se houver ciclos negativos)

**Alternativa ingênua:** Usar Bellman-Ford em vez de Dijkstra.
- Problema: Bellman-Ford tem complexidade $O(V \cdot E)$, muito mais lento que Dijkstra $O(E + V \log V)$.

**Solução elegante:** Usar potenciais para transformar custos negativos em não-negativos.

---

## 3. Potenciais de Nó (Node Potentials)

### 3.1 Definição

Um **potencial** $\pi(v)$ é um valor numérico associado a cada nó $v$ do grafo. Os potenciais são usados para recalcular os custos dos arcos de forma que:

1. Todos os custos transformados sejam não-negativos
2. Os caminhos mínimos sejam preservados

### 3.2 Origem: Algoritmo de Johnson (1977)

Donald B. Johnson introduziu esta técnica no artigo *"Efficient Algorithms for Shortest Paths in Sparse Networks"* (Journal of the ACM, 1977) para resolver o problema de caminhos mínimos entre todos os pares de vértices em grafos com arestas negativas.

A ideia foi posteriormente adaptada para algoritmos de fluxo de custo mínimo, como documentado em Ahuja, Magnanti e Orlin (1993).

### 3.3 Intuição

Os potenciais podem ser interpretados como "ajustes de altitude" para cada nó:
- Se $\pi(u) = 10$ e $\pi(v) = 7$, ir de $u$ para $v$ "desce" 3 unidades
- Essa descida é subtraída do custo original do arco
- Se o custo original era 2, o custo ajustado é $2 + 10 - 7 = 5$

---

## 4. Custos Reduzidos

### 4.1 Definição

O **custo reduzido** de um arco $(u, v)$ é definido como:

$$c_\pi(u, v) = c(u, v) + \pi(u) - \pi(v)$$

Onde:
- $c(u, v)$ é o custo original do arco
- $\pi(u)$ é o potencial do nó de origem
- $\pi(v)$ é o potencial do nó de destino

### 4.2 Propriedade Fundamental

> **Fonte:** Teorema 9.3 em Ahuja et al. (1993), p. 320. A demonstração abaixo é uma paráfrase simplificada.

**Teorema:** Se $\pi(v)$ são as distâncias mínimas a partir de uma fonte $s$, então para todo arco $(u, v)$ com capacidade residual positiva:

$$c_\pi(u, v) \geq 0$$

**Demonstração:** Pela condição de otimalidade de Bellman-Ford, para qualquer arco $(u, v)$ no caminho mínimo:

$$d(v) \leq d(u) + c(u, v)$$

Onde $d(v)$ é a distância mínima de $s$ até $v$. Reorganizando:

$$c(u, v) + d(u) - d(v) \geq 0$$

Se usarmos $\pi = d$ (potenciais = distâncias), então $c_\pi(u, v) \geq 0$.

### 4.3 Preservação de Caminhos Mínimos

**Teorema:** O caminho mínimo usando custos reduzidos é o mesmo caminho mínimo usando custos originais.

**Demonstração:** Para qualquer caminho $P = v_0 \to v_1 \to ... \to v_k$:

$$\sum_{i=0}^{k-1} c_\pi(v_i, v_{i+1}) = \sum_{i=0}^{k-1} [c(v_i, v_{i+1}) + \pi(v_i) - \pi(v_{i+1})]$$

Os termos de potencial formam:

$$= \sum_{i=0}^{k-1} c(v_i, v_{i+1}) + \pi(v_0) - \pi(v_k)$$

Como $\pi(v_0)$ e $\pi(v_k)$ são constantes para todos os caminhos entre os mesmos endpoints, minimizar o custo reduzido equivale a minimizar o custo original.

---

## 5. Algoritmo SSP - Descrição

> **Fonte:** O algoritmo completo com pseudocódigo está em Ahuja et al. (1993), Seção 9.7, p. 321-326. Consultar a fonte original para detalhes de implementação.

### 5.1 Estrutura Geral

O algoritmo SSP opera sobre um grafo direcionado $G = (V, E)$ com custos unitários $c(u,v)$, capacidades $cap(u,v)$, e oferta/demanda $supply(v)$ em cada nó.

O estado interno mantém: fluxo atual em cada arco, potencial de cada nó, e referências aos arcos reversos.

### 5.2 Etapas do Algoritmo

1. **Inicialização:** Fluxos em zero, potenciais em zero, criar arcos reversos com custo negado
2. **Loop principal:** Enquanto houver oferta e demanda não atendidas:
   - Executar Dijkstra com custos reduzidos para encontrar caminho mínimo
   - Calcular fluxo máximo no caminho (gargalo)
   - Enviar fluxo pelo caminho, atualizando arcos diretos e reversos
   - Atualizar potenciais: $\pi(v) \leftarrow \pi(v) + d(v)$
3. **Término:** Quando toda demanda for atendida ou não houver mais caminhos

### 5.3 Invariantes do Algoritmo

O algoritmo mantém as seguintes invariantes a cada iteração:

1. **Invariante de Fluxo Viável:**
   - $0 \leq f(u,v) \leq cap(u,v)$ para todo arco

2. **Invariante de Otimalidade (Custos Reduzidos):**
   - Para todo arco $(u,v)$ com capacidade residual positiva: $c_\pi(u,v) \geq 0$
   - Para todo arco $(u,v)$ com fluxo positivo: $c_\pi(u,v) = 0$ (condição de complementaridade)

3. **Invariante de Potenciais:**
   - Após atualizar $\pi[v] \leftarrow \pi[v] + d[v]$, os custos reduzidos permanecem não-negativos

---

## 6. Exemplo Passo a Passo

> **Nota:** Este exemplo foi elaborado pelos autores deste documento para ilustrar o funcionamento do algoritmo. Não é uma reprodução de exemplo existente na literatura.

### 6.1 Grafo Inicial

```
Nós: A (supply=3), B (supply=0), C (demand=-3)

Arcos:
  A → B: custo=2, capacidade=2
  A → C: custo=5, capacidade=2
  B → C: custo=1, capacidade=3
```

### 6.2 Iteração 1

**Estado inicial:**
- Potenciais: π[A]=0, π[B]=0, π[C]=0
- Fluxos: todos 0
- Excesso: A=3, B=0, C=-3

**Dijkstra a partir de A (fonte):**
- Custos reduzidos = custos originais (π=0)
- d[A]=0, d[B]=2, d[C]=3 (via A→B→C, custo 2+1=3)
- Caminho: A → B → C

**Enviar fluxo:**
- δ = min(3, 3, 2, 3) = 2 (gargalo em A→B)
- f[A→B] = 2, f[B→C] = 2

**Atualizar potenciais:**
- π[A] = 0+0 = 0
- π[B] = 0+2 = 2
- π[C] = 0+3 = 3

**Excesso após:** A=1, B=0, C=-1

### 6.3 Iteração 2

**Grafo residual:**
- A→B: capacidade residual = 0 (saturado)
- A→C: capacidade residual = 2
- B→C: capacidade residual = 1
- B→A: capacidade residual = 2 (reverso), custo = -2
- C→B: capacidade residual = 2 (reverso), custo = -1

**Custos reduzidos:**
- A→C: 5 + 0 - 3 = 2
- B→A: -2 + 2 - 0 = 0
- C→B: -1 + 3 - 2 = 0

**Dijkstra a partir de A:**
- d[A]=0, d[C]=2 (via A→C)
- Caminho: A → C

**Enviar fluxo:**
- δ = min(1, 1, 2) = 1
- f[A→C] = 1

**Atualizar potenciais:**
- π[A] = 0+0 = 0
- π[C] = 3+2 = 5

**Excesso após:** A=0, B=0, C=0 ✓

### 6.4 Solução Final

```
Fluxo:
  A → B: 2 unidades (custo 2×2 = 4)
  A → C: 1 unidade  (custo 1×5 = 5)
  B → C: 2 unidades (custo 2×1 = 2)

Custo total: 4 + 5 + 2 = 11
```

---

## 7. Análise de Complexidade

> **Fonte:** A análise de complexidade segue Ahuja et al. (1993), p. 326-327.

### 7.1 Complexidade Temporal

- **Número de iterações:** No máximo $U$, onde $U$ é o fluxo total (soma das ofertas ou demandas)
- **Cada iteração:** Dijkstra com heap binário = $O(E + V \log V)$

**Complexidade total:** $O(U \cdot (E + V \log V))$

### 7.2 Quando SSP é Eficiente

SSP é ideal quando:
- $U$ é pequeno (dezenas a centenas)
- Grafo é esparso ($E = O(V)$)
- Precisamos de soluções parciais válidas (interruptibilidade)

### 7.3 Quando SSP não é Ideal

SSP degrada quando:
- $U$ é grande (milhares): cada unidade de fluxo requer um Dijkstra
- Alternativa: Network Simplex, cuja complexidade independe de $U$

---

## 8. Considerações de Implementação

### 8.1 Primeira Iteração

Na primeira iteração, todos os potenciais são zero e não há arcos reversos com fluxo. Portanto:
- Custos reduzidos = custos originais
- Todos os custos são não-negativos (assumindo grafo original sem custos negativos)
- Dijkstra funciona diretamente

**Nota:** Se o grafo original pudesse ter custos negativos, a primeira iteração deveria usar Bellman-Ford. No contexto da Suzano, custos são sempre não-negativos (tempo + risco).

### 8.2 Atualização de Potenciais

Após cada Dijkstra, os potenciais são atualizados somando as distâncias encontradas: $\pi(v) \leftarrow \pi(v) + d(v)$.

**Importante:** Apenas nós alcançáveis têm potencial atualizado. Nós inalcançáveis mantêm o potencial anterior.

### 8.3 Múltiplas Fontes

O algoritmo suporta múltiplas fontes naturalmente:
- Iniciar Dijkstra com d[s]=0 para toda fonte s com excesso
- Equivalente a adicionar um "super-fonte" conectada a todas as fontes com custo 0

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
   - Análise teórica de algoritmos de fluxo de custo mínimo.
