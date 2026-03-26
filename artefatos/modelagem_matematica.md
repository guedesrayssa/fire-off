# Modelagem Matemática

&ensp;Este documento descreve como modelamos matematicamente o problema de alocação de recursos para combate a incêndios florestais. A ideia central: quando um incêndio é reportado, o COI precisa decidir rapidamente quais recursos enviar. Caminhões, brigadas, aeronaves, cada um com posição, velocidade e disponibilidade diferentes. O modelo que desenvolvemos tenta responder a essa pergunta de forma consistente e sistemática.

&ensp;A reformulação apresentada neste documento representa uma evolução significativa da abordagem anterior. Em vez de modelar recursos individualmente através de variáveis binárias, os recursos são agora agregados por tipo e localização, transformando o problema em um **Problema de Fluxo de Custo Mínimo**. Essa mudança simplifica o modelo, melhora a escalabilidade e elimina inconsistências da formulação anterior.

## Sumário

- [1. Estrutura da Modelagem Matemática](#1-estrutura-da-modelagem-matemática)
  - [a) Contexto do Problema](#a-contexto-do-problema)
  - [b) Dados Disponíveis](#b-dados-disponíveis)
  - [c) Objetivo da Modelagem](#c-objetivo-da-modelagem)
  - [d) Por que duas abordagens diferentes?](#d-por-que-duas-abordagens-diferentes)
  - [e) Limitações do Problema](#e-limitações-do-problema)
- [2. Definição Formal do Problema](#2-definição-formal-do-problema)
- [3. Conjuntos](#3-conjuntos)
- [4. Parâmetros](#4-parâmetros)
- [5. Normalização das Variáveis](#5-normalização-das-variáveis)
  - [5.1. Normalização do Tempo](#51-normalização-do-tempo)
  - [5.2. Normalização do Risco](#52-normalização-do-risco)
- [6. Variável de Decisão](#6-variável-de-decisão)
- [7. Função Objetivo](#7-função-objetivo)
- [8. Restrições](#8-restrições)
  - [8.1. Capacidade dos Rastreadores](#81-capacidade-dos-rastreadores)
  - [8.2. Atendimento Mínimo da Demanda](#82-atendimento-mínimo-da-demanda)
  - [8.3. Não Negatividade](#83-não-negatividade)
- [9. Representação como Problema de Fluxo](#9-representação-como-problema-de-fluxo)
- [10. Representação em Grafo](#10-representação-em-grafo)
- [11. Complexidade Computacional](#11-complexidade-computacional)
- [12. Escolha dos Algoritmos](#12-escolha-dos-algoritmos)
  - [12.1. Critérios de Seleção e Algoritmos Candidatos](#121-critérios-de-seleção-e-algoritmos-candidatos)
  - [12.2. Análise Detalhada dos Algoritmos Selecionados](#122-análise-detalhada-dos-algoritmos-selecionados)
    - [Algoritmo 1: Successive Shortest Path (SSP)](#algoritmo-1-successive-shortest-path-ssp)
    - [Algoritmo 2: Network Simplex](#algoritmo-2-network-simplex)
  - [12.3. Análise Comparativa e Justificativa de Escolha](#123-análise-comparativa-e-justificativa-de-escolha)
  - [12.4. Metodologia de Benchmarks Comparativos](#124-metodologia-de-benchmarks-comparativos)
- [Fontes](#fontes)


## 1. Estrutura da Modelagem Matemática

#### a) Contexto do Problema

&ensp;O COI (Centro de Operações em Incêndios) recebe alertas de focos de incêndio e precisa decidir o que fazer. Parece simples, mas não é. Uma ocorrência pode ter vários focos ativos. Os recursos disponíveis, brigadas, caminhões, aeronaves, estão espalhados em posições diferentes, com capacidades diferentes, e alguns podem já estar em uso.

&ensp;A pergunta que o operador precisa responder: quais recursos enviar, para qual foco, em que ordem? Fazer isso manualmente, sob pressão, com múltiplos incêndios simultâneos, é onde erros acontecem. O modelo matemático existe para transformar essa decisão em um problema estruturado com solução calculável.

&ensp;Diferentemente de uma abordagem que aloca cada recurso individualmente, reconhecemos que recursos do mesmo tipo, posicionados no mesmo rastreador, são funcionalmente equivalentes. Portanto, em vez de perguntar "Este caminhão específico vai para esse incêndio?", o que resulta em uma resposta binária e uma quantidade maior de nós, perguntamos "Quantos caminhões devem sair do rastreador A para ir para o incêndio B?". Essa agregação reduz significativamente a complexidade do modelo, reduzindo a quantidade de nós e alterando o problema para de fluxo.

#### b) Dados Disponíveis

&ensp;Começamos tentando alocar recursos diretamente a partir dos dados brutos, localização do foco, tipo de vegetação, condições climáticas. Não funcionou bem. Havia informação demais para processar de forma coerente, e comparar ocorrências diferentes ficava confuso.

&ensp;A solução foi criar uma métrica intermediária: o **fator de risco**. Em vez de jogar dez variáveis diferentes no modelo de alocação, primeiro condensamos tudo em um número só, que representa "quão grave é essa ocorrência". Isso simplifica a comparação e padroniza a avaliação.

&ensp;O fator de risco é calculado a partir de:

- velocidade do vento
- umidade do ar
- temperatura
- direção do vento
- altitude
- histórico de chuvas
- bioma
- topografia do terreno
- IMA (Incremento Médio Anual)

&ensp;Esses dados vêm de APIs externas, serviços meteorológicos, bases geográficas, registros históricos. Poderíamos usar os dados internos do COI, mas optamos por fontes externas para garantir padronização e atualização em tempo real. É uma dependência a mais, mas o ganho em qualidade dos dados justifica.

&ensp;Os pesos de cada variável ($w_m$) ainda precisam de calibração. Começamos com valores baseados no que a literatura e os especialistas da Suzano consideram relevante. Conforme o sistema acumular dados reais de ocorrências — o que funcionou, o que não funcionou, esses pesos podem ser ajustados. Não temos certeza de que os pesos iniciais estão corretos. Provavelmente não estão. Mas é um ponto de partida.

&ensp;Para a alocação em si, usamos também:

- tipo de recurso (brigada, caminhão, veículo 4x4, aeronave)
- posição geográfica atual do recurso (agregada por rastreador)
- disponibilidade por tipo em cada rastreador
- capacidade de atuação

&ensp;Com esses dados, conseguimos calcular quanto tempo cada tipo de recurso levaria para chegar em cada ocorrência, e qual a combinação que faz mais sentido.

#### c) Objetivo da Modelagem

&ensp;O problema continua dividido em duas etapas. Primeiro, calculamos o risco de cada ocorrência (modelo paramétrico). Depois, usamos esse risco junto com dados de tempo e distância para decidir quantos recursos de cada tipo devem sair de cada rastreador para cada ocorrência (modelo de otimização de fluxo).

&ensp;O modelo de alocação agora responde: para cada par (rastreador, tipo de recurso) e cada ocorrência, qual é a quantidade ótima de recursos a enviar? Isso transforma o problema em um problema de fluxo de custo mínimo em rede, onde os recursos "fluem" dos rastreadores (fontes dos recursos) através das ocorrências até uma demanda definida.

#### e) Limitações do Problema

&ensp;O modelo tem suas limitações e obstáculos, e estes são os principais:

**1. Os dados atrasam**

&ensp;Dados como vento, umidade e temperatura são coletados de APIs externas. Quando o dado chega, já pode estar desatualizado. Se o vento mudou de direção entre o cálculo e a chegada do recurso, o risco real pode ser diferente do que calculamos. Matematicamente, é um problema de otimização sob incerteza: a solução ótima pode não ser ótima de verdade.

**2. O mundo muda, o grafo não**

&ensp;O modelo assume que, no instante da decisão, tudo está fixo: as ocorrências, os recursos, as distâncias. Mas na prática surgem novos focos, recursos quebram, estradas ficam bloqueadas. Precisa rodar o modelo de novo periodicamente. Uma versão futura poderia fazer isso automaticamente.

**3. Pesos arbitrados**

&ensp;Os pesos $w_m$ do modelo de risco começam como estimativas. Não temos evidência empírica de que estão certos. Conforme o sistema rodar no mundo real, podemos comparar previsões com resultados e ajustar. Mas por enquanto, são apenas estimativas.

## 2. Definição Formal do Problema

&ensp;O problema consiste na alocação ótima de recursos operacionais disponíveis em rastreadores geolocalizados para ocorrências, considerando simultaneamente o tempo de deslocamento e o nível de risco associado a cada ocorrência.

&ensp;Diferentemente da modelagem anterior, os recursos não são mais representados individualmente por variáveis binárias. Nesta reformulação, os recursos são agregados por:

- Rastreador de origem (posição geográfica)
- Tipo de recurso (brigada, caminhão, aeronave, etc.)

&ensp;Cada nó do modelo representa um conjunto homogêneo de recursos do mesmo tipo e mesma localização. Dessa forma, em vez de perguntarmos "O caminhão 5 vai para o incêndio A?", perguntamos "Quantos caminhões do rastreador 1 devemos enviar para o incêndio A?".

&ensp;O objetivo é determinar quantos recursos de cada tipo devem ser enviados de cada rastreador para cada ocorrência, minimizando um custo composto por tempo de deslocamento (penalizando demora) e prioridade de risco (recompensando alocações para incêndios de maior risco).

&ensp;A formulação resultante caracteriza um **Problema de Fluxo de Custo Mínimo (Minimum Cost Flow)**. Esse tipo de problema possui estrutura especial que permite sua resolução eficiente através de algoritmos clássicos da teoria de redes.

#### d) Por que duas abordagens diferentes?

&ensp;Usamos dois tipos de modelo porque os problemas são diferentes:

- **Risco**: é um número que não existe diretamente nos dados. Precisamos calculá-lo a partir de variáveis ambientais. Por isso usamos um modelo paramétrico com pesos que combinam informações em uma métrica única. Como define a DataRobot: "o modelo captura as informações em um conjunto finito de parâmetros". Começamos com pesos baseados em conhecimento de domínio, e podemos ajustar depois com dados reais.
- **Alocação**: aqui temos entidades concretas (rastreadores, tipos de recursos, ocorrências) e relações entre elas (quem pode enviar a quem, a que custo). A formulação como problema de fluxo é a representação mais natural para essa estrutura.

&ensp;Os dois modelos se conectam de forma bem natural: o primeiro calcula o risco $R_j$, que alimenta o segundo no cálculo do custo $c_{i,j,t}$.

## 2. Representação do Problema em Grafo

### a) Representação do Problema Grafo

<div align="center">

<p>Figura X - Representação do problema em grafo </p>

<img src="../artefatos/visao_geral.png" width="80%">

<p>Fonte: material produzido pelos autores (2026).</p>

</div>

&ensp;A primeira imagem apresenta um grafo bipartido que modela o problema de alocação de recursos para combate a incêndios.

&ensp;No lado esquerdo, vemos a visão geral dos custos ($C_{ij}$). Os nós à esquerda representam os recursos disponíveis (brigadas, caminhões e aeronave) e os nós à direita representam as ocorrências de incêndio. Cada aresta conecta um recurso a uma ocorrência possível de atendimento.

As cores das arestas indicam o custo de alocação:

- Tons mais esverdeados indicam custos menores.
- Tons mais avermelhados indicam custos maiores.
- Os valores numéricos exibidos nas arestas correspondem ao custo $C_{ij}$ calculado para cada possível envio de recurso.

&ensp;O tamanho e a intensidade da cor dos nós das ocorrências variam conforme o nível de risco: quanto maior o risco, maior e mais intenso é o nó vermelho. Recursos indisponíveis aparecem em cinza, indicando que não podem ser utilizados na solução. E cada aresta mostra o custo calculado do deslocamento do recurso $i$ até a ocorrência $j$.

&ensp;Assim, a imagem representa tanto o espaço completo de decisões possíveis quanto a solução ótima escolhida pelo modelo matemático.

### b) Representação da Solução em Grafo

<div align="center">
  <p>Figura X - Representação da solução em grafo </p><br/>
  <img src="../artefatos/solucao.png" width="80%">
  <p>Fonte: material produzido pelos autores (2026).</p></br>
</div>

&ensp;A segunda imagem apresenta exclusivamente a solução otimizada encontrada pelo modelo. Apenas as arestas pertencentes à solução aparecem destacadas em verde.

&ensp;Os nós à esquerda representam os recursos, e os nós à direita representam as ocorrências. As arestas verdes indicam as alocações efetivamente realizadas, ou seja, aquelas para as quais a variável de decisão $x_{i,j,t} > 0$ (fluxo positivo).

Na solução exibida:

- A Brigada Alpha foi alocada ao Foco Industrial.
- O Caminhão 01 foi alocado ao Foco Serra.
- A Aeronave H1 foi alocada ao Foco Vale.

Cada aresta mostra:

- $T_{ij}$: tempo estimado de resposta em minutos.
- $C_{ij}$: custo associado à alocação.

O custo total da solução é 114.32, correspondente à soma dos custos individuais das alocações escolhidas.

A solução é factível porque:

- Nenhum recurso indisponível foi utilizado.
- Nenhum recurso atende mais de uma ocorrência.
- Todas as ocorrências recebem pelo menos um recurso.

Ela é ótima porque minimiza:

$$
\min Z = \sum_{i \in I} \sum_{j \in J} C_{ij} x_{ij}
$$

respeitando todas as restrições do modelo.

## 3. Conjuntos

&ensp;Define-se os seguintes conjuntos que compõem o modelo:

| Símbolo | Descrição |
|---------|-----------|
| $I$ | Conjunto de rastreadores (posições geográficas onde os recursos estão baseados) |
| $T$ | Conjunto de tipos de recurso (brigadas, caminhões, aeronaves, etc.) |
| $J$ | Conjunto de ocorrências de incêndio |

## 4. Parâmetros

&ensp;Parâmetros são os valores que o modelo recebe como entrada, não são alterados pela otimização. São os "fatos" que o algoritmo usa para tomar decisões:

| Símbolo | O que significa |
|---------|------------------|
| $S_{i,t}$ | Quantidade disponível do recurso tipo $t$ no rastreador $i$ |
| $dem_{j,t}$ | Demanda mínima do recurso tipo $t$ na ocorrência $j$ |
| $T_{i,j,t}$ | Tempo estimado de deslocamento (horas) do recurso tipo $t$ do rastreador $i$ até a ocorrência $j$ |
| $R_j$ | Nível de risco da ocorrência $j$ (escala 0 a 5) |

&ensp;O tempo de deslocamento é calculado de maneira similar à abordagem anterior, considerando tempo de mobilização, distância e velocidade média:

$$T_{i,j,t} = t_t + \frac{dist_{i,j}}{v_t} + \Delta h_{i,j} \cdot w_h$$

&ensp;O fator de risco $R_j$ é calculado através do modelo paramétrico de risco descrito na seção anterior, combinando variáveis ambientais através de uma média ponderada.

## 5. Normalização das Variáveis

&ensp;Como o tempo de deslocamento e o risco possuem escalas distintas (tempo em horas, risco em 0-5), ambos são normalizados para o intervalo $[0,1]$ antes de serem incorporados à função objetivo. Essa normalização garante comparabilidade entre as variáveis e estabilidade numérica na otimização.

### 5.1. Normalização do Tempo

&ensp;O tempo de deslocamento é normalizado para o intervalo [0,1] através de:

$$\hat{T}_{i,j,t} = \frac{T_{i,j,t} - T_{min}}{T_{max} - T_{min}}$$

&ensp;donde:

- $T_{min}$ = mínimo tempo de deslocamento observado em todas as combinações $(i,j,t)$
- $T_{max}$ = máximo tempo de deslocamento observado em todas as combinações $(i,j,t)$

&ensp;Dessa forma, o tempo mínimo recebe valor 0 e o tempo máximo recebe valor 1, permitindo comparação padronizada.

### 5.2. Normalização do Risco

&ensp;O risco é normalizado para o intervalo [0,1]. Caso o risco já esteja em escala fixa (por exemplo, 0 a 5), utiliza-se:

$$\hat{R}_j = \frac{R_j}{5}$$

&ensp;Se os dados de risco estiverem em escala arbitrária, utiliza-se normalização min-max:

$$\hat{R}_j = \frac{R_j - R_{min}}{R_{max} - R_{min}}$$

&ensp;A normalização garante que variáveis com diferentes unidades e escalas possam ser combinadas de forma equilibrada na função objetivo. Risco alto (próximo de 1) é desejável para alocação prioritária, enquanto tempo baixo (próximo de 0) é desejável para resposta rápida.

## 6. Variável de Decisão

&ensp;A variável de decisão do modelo é:

$$x_{i,j,t} \geq 0$$

&ensp;**Interpretação**: quantidade (número) do recurso tipo $t$ enviada do rastreador $i$ para a ocorrência $j$.

&ensp;Por ser contínua e não-negativa, $x_{i,j,t}$ pode assumir qualquer valor real não-negativo. Isso contrasta com a formulação anterior baseada em variáveis binárias. Essa mudança permite que o problema seja resolvido como um problema de fluxo de custo mínimo, muito mais eficiente do ponto de vista computacional.

## 7. Função Objetivo

&ensp;Define-se primeiro o custo unitário de alocação como:

$$c_{i,j,t} = \alpha \cdot \hat{T}_{i,j,t} + \beta \cdot (1 - \hat{R}_j)$$

&ensp;**Interpretação**:

- $\alpha \cdot \hat{T}_{i,j,t}$ : penalidade por tempo de deslocamento. Quanto maior o tempo normalizado, maior o custo. O peso $\alpha$ ajusta a importância relativa do tempo.
- $\beta \cdot (1 - \hat{R}_j)$ : penalidade por risco baixo. Como $\hat{R}_j$ varia de 0 a 1, o termo $(1 - \hat{R}_j)$ varia de 1 a 0. Ocorrências de alto risco (próximas a 1) recebem custo baixo, incentivando alocação prioritária.
- Os parâmetros $\alpha$ e $\beta$ são pesos de política operacional que ajustam a prioridade relativa entre tempo e risco.

&ensp;A função objetivo global minimiza o custo total de todas as alocações:

$$\min Z = \sum_{i \in I} \sum_{j \in J} \sum_{t \in T} c_{i,j,t} \cdot x_{i,j,t}$$

&ensp;**Interpretação**: escolher os valores de $x_{i,j,t}$ (quantos recursos de cada tipo enviar) de forma que a soma dos custos ponderados seja a menor possível, respeitando as restrições operacionais.

### Justificativa da Forma Linear da Função Objetivo

&ensp;A escolha de uma forma linear $\alpha \hat{T} + \beta(1 - \hat{R})$ ao invés da forma anterior $\alpha T + \beta/R$ traz múltiplas vantagens:

**1. Estabilidade Numérica**: A função $\beta/R$ pode gerar valores muito grandes quando o risco é pequeno ($R \to 0$), causando instabilidade na otimização. A forma linear evita esse problema.

**2. Interpretabilidade**: Os coeficientes $\alpha$ e $\beta$ têm interpretação direta como pesos de importância. Em $\alpha T + \beta/R$, a importância relativa muda conforme os valores de $R$, o que é não-intuitivo.

**3. Escalabilidade**: A linearidade mantém a estrutura do problema de fluxo, permitindo uso de algoritmos eficientes. A forma $\beta/R$ quebraria essa linearidade.

**4. Balanceamento entre Objetivos**: A normalização prévia garante que tempo e risco contribuem na mesma escala para o custo, evitando que um objetivo domine o outro arbitrariamente.

## 8. Restrições

&ensp;O modelo deve respeitar as seguintes restrições operacionais:

### 8.1. Capacidade dos Rastreadores

$$\sum_{j \in J} x_{i,j,t} \leq S_{i,t} \quad \forall i \in I, \forall t \in T$$

&ensp;**Interpretação**: a quantidade total de recursos tipo $t$ enviados do rastreador $i$ para todas as ocorrências não pode exceder a quantidade disponível $S_{i,t}$. Nenhum rastreador pode enviar mais recursos do que possui.

### 8.2. Atendimento Mínimo da Demanda

$$\sum_{i \in I} x_{i,j,t} \geq dem_{j,t} \quad \forall j \in J, \forall t \in T$$

&ensp;**Interpretação**: para cada ocorrência $j$ e cada tipo de recurso $t$, a quantidade total recebida de todos os rastreadores deve ser no mínimo igual à demanda mínima estabelecida. Toda ocorrência deve ser atendida adequadamente com os recursos necessários. Recursos excedentes podem permanecer ociosos ou serem direcionados a outras prioridades.

### 8.3. Não Negatividade

$$x_{i,j,t} \geq 0 \quad \forall i \in I, \forall j \in J, \forall t \in T$$

&ensp;**Explicação**: as variáveis de decisão não podem ser negativas. Uma quantidade negativa de recursos enviados não faz sentido do ponto de vista operacional.

## 9. Representação como Problema de Fluxo

&ensp;A formulação algébrica do modelo (restrições nas seções anteriores) é **estruturalmente equivalente** a um problema de fluxo de custo mínimo. Essa equivalência permite a aplicação de algoritmos especializados muito eficientes, mesmo sem uma representação explícita em rede.

### 9.1. Definição Formal como Rede de Fluxo

Para rigor matemático, o problema pode ser formalizado como uma rede de fluxo de custo mínimo definida por um grafo dirigido:

$$
G = (V, E)
$$

onde:

- $V$ é o conjunto de nós
- $E \subseteq V \times V$ é o conjunto de arestas dirigidas

#### Conjunto de nós

Define-se:

- Nós de oferta: $V_{\text{oferta}} = \{(i,t) \mid i \in I, t \in T\}$
- Nós de demanda: $V_{\text{demanda}} = J$

Logo:

$$
V = V_{\text{oferta}} \cup V_{\text{demanda}}
$$

#### Conjunto de arestas

Para cada $(i,t) \in V_{\text{oferta}}$ e $j \in V_{\text{demanda}}$, define-se uma aresta:

$$
((i,t), j) \in E
$$

#### Funções associadas

- **Fluxo:**
$$
x: E \to \mathbb{R}_+
$$

- **Custo:**
$$
c: E \to \mathbb{R}
$$

com:

$$
c((i,t), j) = c_{i,j,t}
$$

- Capacidade:

As arestas possuem capacidade superior não restritiva, sendo o fluxo limitado pelas restrições de oferta e demanda.

### 9.2. Estrutura Conceitual em Rede

&ensp;Conceitualmente, o problema pode ser visualizado como um grafo dirigido com os seguintes componentes:

Nós:
- Nós intermediários representando pares (cluster $i$, tipo $t$)
- Nós representando ocorrências $j$

Arestas:
- De cada par $(i, t)$ para cada ocorrência $j$: capacidade ilimitada, custo unitário $c_{i,j,t}$, fluxo $x_{i,j,t}$

&ensp;A estrutura é caracterizada como um Problema de Fluxo de Custo Mínimo por:

- Linearidade: a função objetivo é linear nas variáveis de fluxo
- Restrições de Capacidade: em cada cluster de recursos, $\sum_{j} x_{i,j,t} \leq S_{i,t}$
- Restrições de Demanda: em cada ocorrência, $\sum_{i} x_{i,j,t} \geq dem_{j,t}$
- Não-negatividade: $x_{i,j,t} \geq 0$

### 9.3. Conservação de Fluxo (Interpretação Implícita)

&ensp;Embora o modelo não inclua nós intermediários que explicitamente conservem fluxo, a estrutura é equivalente. Podemos interpretar implicitamente:

Fluxo saindo de cada par:
$$\sum_{j \in J} x_{i,j,t} \leq S_{i,t} \quad \forall i, t$$

Fluxo chegando a cada ocorrência:
$$\sum_{i \in I} x_{i,j,t} \geq dem_{j,t} \quad \forall j, t$$

&ensp;Essa estrutura garante que o fluxo está bem definido e balanceado dentro das restrições operacionais.

Para obter uma formulação rigorosa de fluxo em redes, definimos a função de balanço $b: V \to \mathbb{R}$:

$$
b(v) =
\begin{cases}
S_{i,t}, & \text{se } v = (i,t) \in V_{\text{oferta}} \\
-\,dem_{j,t}, & \text{se } v = j \in V_{\text{demanda}} \\
0, & \text{caso contrario}
\end{cases}
$$

A conservação de fluxo em cada nó é dada por:

$$
\sum_{u:(u,v)\in E} x_{u,v} - \sum_{w:(v,w)\in E} x_{v,w} = b(v), \quad \forall v \in V
$$

Essa formulação garante que:

- Nós de oferta injetam fluxo na rede
- Nós de demanda consomem fluxo
- Nós intermediários conservam fluxo

Essa representação é equivalente à formulação algébrica apresentada anteriormente, mas explicita a estrutura clássica de fluxo de custo mínimo.

### 9.4. Propriedade de Integralidade

Uma propriedade fundamental dos problemas de fluxo em redes é a integralidade: se todas as capacidades e balanços $b(v)$ são inteiros, então existe uma solução ótima inteira.

No modelo original, as restrições de demanda são expressas como desigualdades:

$$
\sum_{i \in I} x_{i,j,t} \geq dem_{j,t}
$$

Para aplicar diretamente o teorema de integralidade, o problema pode ser reformulado como um fluxo clássico com igualdade, através da introdução de:

- um super-sumidouro conectado aos nós de demanda
- arestas de folga absorvendo excesso de fluxo

Essa transformação permite reescrever o problema com conservação de fluxo estrita em todos os nós.

Como:

- $S_{i,t}$ são inteiros
- $dem_{j,t}$ são inteiros

segue que o vetor $b(v)$ é inteiro. Portanto, pela teoria de fluxos em redes, existe uma solução ótima inteira.

Na prática, isso garante que o modelo não produzirá soluções fracionárias inviáveis (como "1.7 caminhões"), mesmo sendo formulado com variáveis contínuas.

## 10. Representação em Grafo

&ensp;A representação em grafo do problema e da solução permanece intuitiva sob a nova formulação, porém com significado adaptado:

### Representação Conceitual do Problema

&ensp;O grafo bipartido agora possui:

- **Lado esquerdo**: nós agregados representando pares (rastreador, tipo). Por exemplo, "Brigadas do Rastreador A", "Caminhões do Rastreador B", etc.
- **Lado direito**: nós representando ocorrências de incêndio.
- **Arestas**: cada aresta conecta um par (rastreador, tipo) a uma ocorrência possível, com peso representando o custo unitário $c_{i,j,t}$.

&ensp;A solução do modelo ativa essas arestas com valores de fluxo $x_{i,j,t}$, indicando quantos recursos de cada tipo devem ser enviados. Arestas com fluxo zero não aparecem na solução ótima.

&ensp;As cores das arestas ainda indicam o custo:
- Tons mais esverdeados: custos menores
- Tons mais avermelhados: custos maiores

&ensp;Os nós das ocorrências variam em tamanho e intensidade conforme o nível de risco: quanto maior o risco, maior e mais intenso o nó.

## 11. Complexidade Computacional

&ensp;A reformulação do modelo de variáveis binárias para fluxo contínuo traz ganhos substanciais em eficiência computacional:

### Redução de Dimensionalidade e Natureza do Problema

&ensp;A mudança de formulação traz implicações importantes na estrutura do problema:

Formulação Anterior (Binária):
- Variáveis: $x_{ij} \in \{0, 1\}$ para cada alocação possível
- Se há $n$ recursos individuais e $m$ ocorrências: até $n \times m$ variáveis binárias
- Exemplo: 100 recursos + 50 ocorrências = 5.000 variáveis binárias
- Complexidade: exponencial no pior caso

Formulação Atual (Fluxo Contínuo):
- Variáveis: $x_{i,j,t} \geq 0$ contínuas para cada $(rastreador, ocorrência, tipo)$
- Se há $|I|$ rastreadores, $|J|$ ocorrências e $|T|$ tipos: $|I| \times |J| \times |T|$ variáveis
- Exemplo: 10 rastreadores + 50 ocorrências + 5 tipos = 2.500 variáveis
- Estrutura: Problema de Fluxo de Custo Mínimo
- Complexidade: polinomial, resolvível em tempo prático para instâncias grandes

### Ganhos de Eficiência Prática

Escalabilidade:

- Problemas anteriores com 100 recursos e 50 incêndios eram computacionalmente desafiadores
- Com modelagem de fluxo, é viável escalar para centenas de rastreadores, milhares de ocorrências
- Permite reavalição em tempo real: reotimizar a cada 5-10 minutos conforme novos dados chegam

---

## 12. Escolha dos Algoritmos

### 12.1. Critérios de Seleção e Algoritmos Candidatos

O problema de Fluxo de Custo Mínimo (MCNF) possui diversos algoritmos clássicos para sua resolução. Os principais candidatos identificados na literatura (Ahuja, Magnanti e Orlin, 1993) são:

| Algoritmo | Complexidade | Características |
|-----------|--------------|-----------------|
| **Cycle-Canceling** | $O(V \cdot E^2 \cdot C \cdot U)$ | Iterativamente elimina ciclos de custo negativo. Simples conceitualmente, mas ineficiente para instâncias grandes. |
| **Successive Shortest Path (SSP)** | $O(K \cdot (E + V \log V))$ | Envia fluxo pelo caminho mais curto iterativamente. $K$ = número de caminhos aumentantes. Eficiente quando $K$ é pequeno. |
| **Cost Scaling** | $O(V^2 \cdot E \cdot \log(V \cdot C))$ | Usa técnica de escalonamento. Bom para grafos densos com custos grandes. |
| **Network Simplex** | $O(V \cdot E \cdot \log V)$ prático | Especialização do Simplex para redes. Extremamente eficiente na prática. |

Justificativa da seleção de SSP e Network Simplex:

1. Adequação à estrutura do problema: nosso grafo bipartido de transporte possui estrutura esparsa ($E = O(|I| \cdot |J| \cdot |T|)$) e fluxo total moderado. Cycle-Canceling e Cost Scaling são mais adequados para grafos densos ou com custos de grande magnitude, características ausentes no problema da Suzano.

2. Abordagens complementares: SSP representa uma abordagem incremental (fluxo-a-fluxo), enquanto Network Simplex opera de forma global (otimização simultânea). Essa distinção permite avaliar trade-offs relevantes para o contexto operacional.

### 12.2. Análise Detalhada dos Algoritmos Selecionados

Para cada algoritmo, analisaremos:

1. Definição e Conceito.
2. Modelagem do Problema (Contexto Suzano).
3. Funcionamento Passo a Passo.
4. Análise de Complexidade e Performance.
5. Extração de Resultados (Outputs).
6. Prós e Contras (Visão Operacional).

> **Nota de Modelagem:** Os algoritmos não processam a demanda de um foco de incêndio como uma unidade volumétrica única. Se um foco exige 3 caminhões-pipa e 2 aeronaves, o algoritmo trata cada tipo de recurso separadamente. Nosso grafo foi dividido em camadas, onde cada camada representa um tipo de recurso com suas próprias arestas e nós.
>
> Embora essa estrutura em camadas lembre um problema de *multi-commodity flow*, matematicamente nosso modelo equivale a $|T|$ problemas independentes de fluxo de custo mínimo, um para cada tipo de recurso. Não há restrições que acoplem os diferentes tipos de recursos, então cada tipo pode ser otimizado separadamente. Na prática, isso significa que podemos resolver $|T|$ problemas menores em vez de um único problema maior.
>
> Essa separação é necessária para evitar a "homogeneização de recursos": se todas as demandas fossem consolidadas em um único valor numérico, o algoritmo poderia, por critério de custo mínimo, alocar recursos incorretos (como enviar apenas caminhões para suprir uma cota que exigia suporte aéreo).

### Algoritmo 1: Successive Shortest Path (SSP)

### 1. Definição e Conceito

O Successive Shortest Path (SSP) é um algoritmo iterativo para resolver o problema de Fluxo de Custo Mínimo. A ideia é construir a solução ótima global através de otimizações locais sucessivas. No contexto da Suzano, ele funciona como um despachante: encontra o caminho de menor custo disponível na rede residual e envia o máximo de fluxo possível ao longo desse caminho (limitado pelo gargalo, ou seja, a aresta de menor capacidade residual). O processo se repete até que todas as demandas sejam supridas. Conforme descrito em Ahuja, Magnanti e Orlin (1993): "Encontrar um caminho mais curto da fonte ao sorvedouro na rede residual e enviar a quantidade máxima possível de fluxo ao longo desse caminho."

### 2. Modelagem do Problema (Contexto Suzano)

* **Nós de Oferta (Grupos de Recursos):** Cada nó representa um conjunto de recursos homogêneos (ex: Nó `Caminhao_Pipa_Base_A`). O saldo deste nó é a quantidade física disponível.
* **Nós de Demanda (Requisitos de Foco):** Para garantir a fidelidade tática, os focos são desmembrados por necessidade. Se um incêndio exige tipos diferentes de combate, criam-se nós de destino específicos como `Fogo_Setor_Sul_Caminhao` e `Fogo_Setor_Sul_Aviao`.
* **Definição de Custos:** As arestas possuem custos ponderados conforme definido na Seção 7:
$$c_{i,j,t} = \alpha \cdot \hat{T}_{i,j,t} + \beta \cdot (1 - \hat{R}_j)$$
Onde $\hat{T}_{i,j,t}$ é o tempo normalizado e $\hat{R}_j$ é o risco normalizado, ambos no intervalo $[0,1]$.
 

### 3. Funcionamento Passo a Passo

1. **Inicialização:** Define-se o fluxo inicial em todas as arestas como zero e estabelecem-se os potenciais de nós iniciais.
2. **Busca de Caminho:** Utiliza-se o algoritmo de **Dijkstra** (com potenciais) para encontrar a rota mais barata entre qualquer nó com oferta (recurso) e qualquer nó com demanda (foco), respeitando as conexões permitidas entre tipos de recursos.
3. **Determinação do Fluxo:** O algoritmo identifica o "gargalo" entre a oferta do grupo de recursos e a demanda específica do sub-nó do foco. Ele aloca o valor máximo possível: $fluxo = \min(oferta, demanda)$.
4. **Atualização do Grafo Residual:** Reduz a capacidade das arestas utilizadas e cria arestas residuais (de "volta") com custo negativo. Esse mecanismo permite que o algoritmo "recalcula" e desfaça alocações prévias se encontrar uma combinação global mais econômica futuramente.
5. **Critério de Parada:** O ciclo encerra-se quando todas as demandas dos focos chegam a zero ou quando não há mais caminhos possíveis entre recursos e incêndios.

### 4. Análise de Complexidade e Performance

* **Complexidade Teórica:** $O(K \cdot SP)$, onde $K$ é o número de caminhos aumentantes e $SP$ é o custo de uma execução do algoritmo de caminho mínimo. Com Dijkstra usando heap de Fibonacci, $SP = O(E + V \log V)$, resultando em complexidade total $O(K \cdot (E + V \log V))$.

  A literatura às vezes cita $O(U \cdot (E + V \log V))$, onde $U$ é a quantidade total de fluxo, mas isso só vale se cada iteração enviasse exatamente 1 unidade de fluxo. Na prática, cada iteração envia o gargalo $\Delta$ (máximo possível pelo caminho), então $K \leq U$ e tipicamente $K \ll U$. O número de iterações depende da estrutura do grafo e das capacidades, não diretamente do fluxo total.

* **Escalabilidade:** Eficiente quando o número de caminhos aumentantes é moderado. Em grafos com capacidades unitárias, $K = U$, mas em grafos com capacidades maiores, $K$ pode ser bem menor.
* **Consumo de Memória:** Baixo, exigindo apenas o armazenamento da topologia do grafo e dos vetores de potencial.

### 5. Extração de Resultados (Outputs)

* **Fluxo Gerado:** Matriz de atribuição indicando qual grupo de recurso atendeu qual requisito de foco.
* **Cálculo da Rota:** Nativo. Como o trajeto é calculado via Dijkstra em cada iteração, o caminho geográfico exato (lista de coordenadas/vértices) é obtido sem necessidade de processamento extra.
* **Custo Total:** Soma acumulada do custo de todas as rotas utilizadas, garantindo o mínimo gasto operacional.

### 6. Vantagens e Desvantagens (Visão Operacional)

| Aspecto | Vantagens | Desvantagens |
|---------|-----------|--------------|
| Rastreabilidade | Cada iteração gera o caminho completo via Dijkstra, permitindo rastrear exatamente a rota de cada recurso despachado. | — |
| Incrementalidade | Permite interrupção a qualquer momento com solução parcial válida. Útil para decisões urgentes no COI. | Solução parcial não garante otimalidade global. |
| Complexidade | Eficiente quando o número de caminhos aumentantes $K$ é pequeno. Em grafos com capacidades grandes, $K \ll U$. | Performance proporcional a $K$. Em grafos com capacidades unitárias, $K = U$, o que pode ser proibitivo para $U > 10.000$. |
| Implementação | Algoritmo conceitualmente simples, baseado em Dijkstra modificado. | Requer cuidado com potenciais de nós (técnica de Johnson) para evitar custos negativos no grafo residual. |
| Adaptabilidade | Fácil inclusão de restrições adicionais (prioridades, janelas de tempo). | Cada modificação pode exigir recálculo completo. |

Aplicabilidade ao cenário Suzano: adequado para operações onde o número de caminhos aumentantes é moderado (tipicamente grafos menores com ~100 ocorrências). Para cenários onde $K$ pode ser muito grande ou quando se deseja performance mais previsível, o Network Simplex é mais indicado.

---

### Algoritmo 2: Network Simplex

### 1. Definição e Conceito

O Network Simplex é uma adaptação do algoritmo Simplex de Programação Linear, desenhado especificamente para estruturas de grafos. Ele resolve o problema de Fluxo de Custo Mínimo tratando a rede como um sistema de equações lineares. Em vez de buscar caminhos individuais, o algoritmo trabalha com o conceito de Árvores Geradoras Básicas, movendo fluxos por toda a rede simultaneamente para encontrar o equilíbrio de custo mais baixo possível.

### 2. Modelagem do Problema (Contexto Suzano)

* **Nós de Oferta e Demanda:** Segue a mesma lógica de desmembramento por tipo de recurso. Cada categoria de recurso (Caminhão, Avião) e cada requisito específico do incêndio é um nó na rede.
* **Arcos (Arestas):** Representam as rotas possíveis. No Simplex, cada arco possui três propriedades fundamentais: custo unitário, capacidade (que definimos como $\infty$ para as estradas) e fluxo atual.
* **Visão Sistêmica:** Diferente do SSP, o Simplex não enxerga "viagens isoladas", mas sim uma matriz de transporte onde a soma de todos os fluxos deve minimizar o gasto total da Suzano.

### 3. Funcionamento Passo a Passo

1. **Construção da Árvore Inicial:** O algoritmo começa criando uma "solução básica viável", conectando todos os nós em uma estrutura de árvore que satisfaça as demandas, mesmo que o custo inicial seja alto.
2. **Cálculo dos Custos Reduzidos:** Para cada estrada (arco) que não está sendo usada na árvore atual, o algoritmo calcula: "Quanto o custo total cairia se eu passasse a usar esta estrada?".
3. **Pivoteamento (Entrada de Arco):** Se encontrar uma estrada que reduza o custo, o algoritmo a insere na árvore. Isso cria um ciclo temporário no grafo.
4. **Remoção de Arco (Saída de Arco):** Para quebrar o ciclo e manter a estrutura de árvore, o algoritmo remove o arco que primeiro atinge seu limite de capacidade (superior ou inferior) ao enviar fluxo ao longo do ciclo. Esse arco é chamado de arco de saída. Não é necessariamente o mais caro; é simplesmente o que esgota sua capacidade residual primeiro.
5. **Critério de Parada (Otimalidade):** O processo de troca de arestas (pivoteamento) continua até que o custo reduzido de todas as estradas não utilizadas seja positivo, indicando que nenhuma outra troca pode baixar o custo total.

### 4. Análise de Complexidade e Performance

* **Complexidade Teórica:** O Network Simplex clássico possui complexidade de pior caso exponencial $O(2^V)$ devido à possibilidade de ciclos degenerados (Cunningham, 1979). Regras de pivoteamento como a regra de Cunningham evitam ciclagem, mas não garantem tempo polinomial no pior caso.

  Sobre Orlin (1997): ele desenvolveu uma variante específica do primal network simplex com regra de pivoteamento especial e técnica de cost scaling, provando que essa variante é fortemente polinomial com complexidade $O(V \cdot E \cdot \log V \cdot \log(V \cdot C))$. Isso não implica que o Network Simplex clássico seja polinomial — apenas a variante de Orlin possui essa garantia teórica.

  Na prática, apesar da complexidade teórica exponencial, o Network Simplex clássico exibe comportamento polinomial em instâncias reais. Benchmarks empíricos (Kovács, 2015) mostram que o algoritmo resolve problemas com milhares de nós em tempo sub-segundo.

* **Escalabilidade:** Superior ao SSP em redes com alto volume de fluxo. A performance não depende de $U$ (quantidade total de fluxo), apenas da topologia do grafo. Isso o torna adequado para cenários com milhares de recursos.

* **Consumo de Memória:** $O(V + E)$ para armazenamento do grafo, mais $O(V)$ para a estrutura da árvore geradora e multiplicadores duais. Para o problema da Suzano com $|I| \cdot |T| + |J|$ nós, isso representa aproximadamente 1-10 MB para instâncias típicas.

* **Benchmarks de Referência:** Estudos comparativos demonstram que o Network Simplex resolve problemas com 10.000 nós e 100.000 arestas em menos de 1 segundo em hardware convencional (Kovács, 2015).

### 5. Extração de Resultados (Outputs)

* **Fluxo Gerado:** Uma matriz final de fluxos otimizados para cada aresta.
* **Cálculo da Rota:** Não nativo. O Simplex informa "quanto" deve passar por cada caminho, mas não gera automaticamente a lista de vértices da rota. Para obter o trajeto para o motorista, é necessário realizar uma busca (como DFS ou Dijkstra) sobre os arcos que receberam fluxo positivo no resultado final.
* **Custo Total:** Entrega o valor mínimo absoluto possível para a operação global.

### 6. Vantagens e Desvantagens (Visão Operacional)

| Aspecto | Vantagens | Desvantagens |
|---------|-----------|--------------|
| Otimalidade | Garante solução ótima global. Cada iteração melhora estritamente o custo total até convergência. | — |
| Independência do fluxo | Performance depende apenas da topologia do grafo, não do volume de fluxo. Adequado para cenários com muitos recursos a despachar. | — |
| Rastreabilidade | — | Não gera rotas automaticamente. Requer pós-processamento (DFS/BFS) sobre arestas com fluxo positivo para extrair caminhos. |
| Complexidade de implementação | Estrutura bem documentada na literatura (Ahuja et al., 1993). | Requer estruturas de dados especializadas (árvores dinâmicas, atualização de potenciais). |
| Interruptibilidade | — | Solução intermediária durante execução não é necessariamente viável. Deve-se aguardar convergência. |
| Robustez numérica | Menos sensível a erros de arredondamento que o Simplex tradicional devido à estrutura de rede. | Pode apresentar ciclagem em casos degenerados sem regras anti-ciclagem. |

Aplicabilidade ao cenário Suzano: recomendado como algoritmo principal para produção. Capaz de processar cenários com 50+ rastreadores, 200+ ocorrências e 10+ tipos de recursos em tempo real (< 1 segundo).

### 12.3. Análise Comparativa e Justificativa de Escolha

#### Quadro Comparativo

| Critério | SSP | Network Simplex | Relevância para Suzano |
|----------|-----|-----------------|------------------------|
| Complexidade temporal | $O(K \cdot (E + V \log V))$, $K$ = caminhos aumentantes | $O(V \cdot E \cdot \log V)$ prático (pior caso exponencial) | Alta: tempo de resposta crítico em emergências |
| Dependência do fluxo total | Proporcional ao número de iterações $K$ (tipicamente $K \leq U$) | Independente de $U$ | Alta: frota pode crescer |
| Geração de rotas | Nativa (Dijkstra) | Requer pós-processamento | Média: rotas podem ser calculadas separadamente |
| Interruptibilidade | Sim, com solução parcial válida | Não recomendado | Baixa: decisões completas são preferíveis |
| Robustez em escala | Degrada quando $K$ (caminhos aumentantes) é grande | Estável até $10^5$ nós | Alta: cenário pode escalar |

#### Estimativa de Performance para Cenário Típico da Suzano

Considerando uma instância típica do problema:
- $|I| = 30$ rastreadores
- $|T| = 5$ tipos de recurso
- $|J| = 50$ ocorrências simultâneas
- $U \approx 200$ recursos a despachar

Dimensões do grafo:
- Nós: $|I| \cdot |T| + |J| = 30 \cdot 5 + 50 = 200$ nós
- Arestas: $|I| \cdot |T| \cdot |J| = 30 \cdot 5 \cdot 50 = 7.500$ arestas

Tempo estimado de execução:
- SSP: $O(K \cdot (7.500 + 200 \cdot \log 200))$ operações, onde $K$ é o número de caminhos aumentantes. No pior caso $K = U = 200$, resultando em ~$1.8 \times 10^6$ operações → ~50-100ms. Na prática, $K$ tende a ser menor devido às capacidades dos rastreadores.
- Network Simplex: $O(200 \cdot 7.500 \cdot \log 200) \approx O(1.1 \times 10^7)$ operações (caso prático) → ~100-200ms

Para este cenário, ambos são viáveis. Contudo, em cenários de pico (múltiplos incêndios simultâneos em período de seca), os parâmetros podem dobrar ou triplicar, tornando o Network Simplex mais adequado pela independência do fluxo total.

#### Recomendação: Algoritmo Conforme Cenário

A análise mostra que ambos os algoritmos são adequados para o problema da Suzano, com trade-offs distintos. A escolha final depende do cenário operacional:

| Cenário | Algoritmo Recomendado | Justificativa |
|---------|----------------------|---------------|
| Operação típica (grafos menores, < 100 ocorrências) | SSP | Performance equivalente, com vantagem de gerar rotas nativamente e permitir interrupção com solução parcial. |
| Crise massiva (muitas ocorrências, mobilização em larga escala) | Network Simplex | Independência do fluxo total garante estabilidade mesmo com mobilização total da frota. |
| Reotimização frequente (a cada < 30 segundos) | Network Simplex | Menor variância no tempo de execução facilita planejamento de ciclos. |
| Necessidade de rotas geográficas imediatas | SSP | Dijkstra interno já produz o caminho; evita pós-processamento. |
| Sistema com recursos computacionais limitados | SSP | Menor consumo de memória e implementação mais simples. |

A análise de complexidade teórica e os benchmarks da literatura (Kovács, 2015) fornecem base para orientar a escolha do algoritmo. A seção seguinte descreve a metodologia para validação empírica.

### 12.4. Metodologia de Benchmarks Comparativos

Para validar as estimativas teóricas e fundamentar a escolha final do algoritmo, propõe-se a seguinte metodologia experimental:

#### Instâncias de Teste

As instâncias devem refletir cenários operacionais realistas da Suzano, variando sistematicamente os parâmetros do problema:

| Parâmetro | Símbolo | Valores de Teste | Justificativa |
|-----------|---------|------------------|---------------|
| Rastreadores | $\|I\|$ | 10, 30, 50, 100 | Cobre desde operação local até coordenação regional |
| Tipos de recurso | $\|T\|$ | 3, 5, 8 | Brigadas, caminhões, aeronaves e variantes |
| Ocorrências | $\|J\|$ | 20, 50, 100, 200 | Desde dia típico até crise severa em período de seca |
| Fluxo total | $U$ | 50, 200, 500, 1000 | Mobilização parcial até acionamento total da frota |

Geração dos dados: para cada combinação de parâmetros, gerar instâncias com:

- Posições geográficas dos rastreadores distribuídas uniformemente na área de atuação
- Ocorrências com distribuição espacial aleatória (simulando aleatoriedade dos focos)
- Níveis de risco $R_j$ seguindo distribuição baseada em dados históricos (se disponíveis) ou uniforme em $[1, 5]$
- Demandas $dem_{j,t}$ proporcionais ao risco: $dem_{j,t} = \lceil R_j / 2 \rceil$

#### Métricas de Comparação

| Métrica | Descrição | Relevância |
|---------|-----------|------------|
| Iterações | Número de iterações até convergência | Indica eficiência algorítmica independente de hardware |
| Operações de Dijkstra (SSP) | Chamadas ao algoritmo de caminho mínimo | Componente dominante da complexidade do SSP |
| Pivoteamentos (Network Simplex) | Trocas de arcos na árvore geradora | Componente dominante da complexidade do Simplex |
| Custo da solução | Valor de $Z^*$ na convergência | Deve ser idêntico para ambos (validação de corretude) |
| Variância entre execuções | Desvio padrão das métricas | Indica estabilidade do algoritmo |

#### Procedimento Experimental

1. Geração: para cada combinação de parâmetros, gerar 10 instâncias aleatórias
2. Execução: aplicar SSP e Network Simplex em cada instância
3. Registro: coletar todas as métricas definidas
4. Validação: verificar que $Z^*_{SSP} = Z^*_{Simplex}$ (tolerância $< 10^{-6}$)
5. Análise: calcular médias e desvios padrão por configuração

#### Hipóteses a Validar

Com base na análise teórica, espera-se observar:

| Hipótese | Predição Teórica | Critério de Validação |
|----------|------------------|----------------------|
| H1: SSP escala com número de caminhos aumentantes $K$ | Iterações $= K$, onde $K \leq U$ | Correlação $r > 0.9$ entre $K$ e tempo de execução |
| H2: Network Simplex independe do fluxo total | Iterações constantes para mesmo grafo | Variação $< 10\%$ ao variar demandas com $(I, J, T)$ fixos |
| H3: SSP superior para grafos pequenos | Menos operações que Simplex para grafos com $< 200$ nós | SSP com menos operações em $> 80\%$ dos casos |
| H4: Simplex superior para grafos grandes ou $K$ grande | Menos operações que SSP quando $K > 500$ | Simplex com menos operações em $> 80\%$ dos casos |

#### Resultados Esperados

A execução dos benchmarks permitirá:
1. Validar ou refutar as hipóteses derivadas da análise teórica
2. Identificar o ponto de crossover, ou seja, o valor de $U$ onde Network Simplex passa a superar SSP
3. Calibrar a recomendação para o cenário específico da Suzano com base em evidência empírica

---

## Fontes

- AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. **Network Flows: Theory, Algorithms, and Applications**. Prentice Hall, 1993. (Referência principal para algoritmos de fluxo em redes, incluindo SSP e Network Simplex)

- CUNNINGHAM, W. H. Theoretical improvements in algorithmic efficiency for network flow problems. **Journal of the ACM**, v. 23, n. 2, p. 248-264, 1976. (Regras de pivoteamento para evitar ciclagem no Network Simplex)

- ORLIN, J. B. A polynomial time primal network simplex algorithm for minimum cost flows. **Mathematical Programming**, v. 78, n. 2, p. 109-129, 1997. (Prova de complexidade polinomial do Network Simplex com regras adequadas)

- KOVÁCS, P. Minimum-cost flow algorithms: an experimental evaluation. **Optimization Methods and Software**, v. 30, n. 1, p. 94-127, 2015. (Benchmarks comparativos de algoritmos para MCNF)

- DATAROBOT. What are parametric models? Disponível em: https://www.datarobot.com/blog/what-are-parametric-models/. Acesso em: 03 fev. 2026.
