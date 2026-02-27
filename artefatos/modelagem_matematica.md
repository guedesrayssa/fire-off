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
  - [Algoritmo 1: Successive Shortest Path (SSP)](#algoritmo-1-successive-shortest-path-ssp)
    - [1. Definição e Conceito](#1-definição-e-conceito)
    - [2. Modelagem do Problema (Contexto Suzano)](#2-modelagem-do-problema-contexto-suzano)
    - [3. Funcionamento Passo a Passo](#3-funcionamento-passo-a-passo)
    - [4. Análise de Complexidade e Performance](#4-análise-de-complexidade-performance)
    - [5. Extração de Resultados (Outputs)](#5-extração-de-resultados-outputs)
    - [6. Vantagens e Desvantagens (Visão Operacional)](#6-vantagens-e-desvantagens-visão-operacional)
  - [Algoritmo 2: Network Simplex](#algoritmo-2-network-simplex)
    - [1. Definição e Conceito](#1-definição-e-conceito-1)
    - [2. Modelagem do Problema (Contexto Suzano)](#2-modelagem-do-problema-contexto-suzano-1)
    - [3. Funcionamento Passo a Passo](#3-funcionamento-passo-a-passo-1)
    - [4. Análise de Complexidade e Performance](#4-análise-de-complexidade-performance-1)
    - [5. Extração de Resultados (Outputs)](#5-extração-de-resultados-outputs-1)
    - [6. Vantagens e Desvantagens (Visão Operacional)](#6-vantagens-e-desvantagens-visão-operacional-1)
  - [Análise e Justificativa de Escolha: Network Simplex vs. SSP](#análise-e-justificativa-de-escolha-network-simplex-vs-ssp)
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
- histórico de incêndios da região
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

&ensp;Os nós à esquerda representam os recursos, e os nós à direita representam as ocorrências. As arestas verdes indicam as alocações efetivamente realizadas, ou seja, aquelas para as quais a variável de decisão $x_{ij} = 1$.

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

### 9.1. Estrutura Conceitual em Rede

&ensp;Conceitualmente, o problema pode ser visualizado como um grafo dirigido com os seguintes componentes:

**Nós**:
- Nós intermediários representando pares (rastreador $i$, tipo $t$)
- Nós representando ocorrências $j$

**Arestas**:
- De cada par $(i, t)$ para cada ocorrência $j$: capacidade ilimitada, custo unitário $c_{i,j,t}$, fluxo $x_{i,j,t}$

&ensp;A estrutura é caracterizada como um **Problema de Fluxo de Custo Mínimo** por:

- **Linearidade**: a função objetivo é linear nas variáveis de fluxo
- **Restrições de Capacidade**: em cada rastreador, $\sum_{j} x_{i,j,t} \leq S_{i,t}$
- **Restrições de Demanda**: em cada ocorrência, $\sum_{i} x_{i,j,t} \geq dem_{j,t}$
- **Não-negatividade**: $x_{i,j,t} \geq 0$

### 9.2. Conservação de Fluxo (Interpretação Implícita)

&ensp;Embora o modelo não inclua nós intermediários que explicitamente conservem fluxo, a estrutura é equivalente. Podemos interpretar implicitamente:

**Fluxo saindo de cada par (rastreador, tipo)**:
$$\sum_{j \in J} x_{i,j,t} \leq S_{i,t} \quad \forall i, t$$

**Fluxo chegando a cada ocorrência**:
$$\sum_{i \in I} x_{i,j,t} \geq dem_{j,t} \quad \forall j, t$$

&ensp;Essa estrutura garante que o fluxo está bem definido e balanceado dentro das restrições operacionais.

### 9.3. Propriedade de Integralidade

&ensp;Uma propriedade importante dos problemas de fluxo em redes com capacidades inteiras é a **integralidade**: se todas as capacidades e demandas forem valores inteiros, então existe uma solução ótima com fluxo inteiro.

&ensp;Em nosso contexto:
- $S_{i,t}$ (capacidade de recursos em cada rastreador) é inteira
- $dem_{j,t}$ (demanda de cada ocorrência) é inteira

&ensp;Portanto, **a solução ótima terá $x_{i,j,t}$ inteiros**, garantindo que a alocação não resulte em frações de recursos (exemplo: não enviar "1.7 caminhões"). Essa propriedade é garantida automaticamente pelo algoritmo de fluxo.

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

**Formulação Anterior (Binária)**:
- Variáveis: $x_{ij} \in \{0, 1\}$ para cada alocação possível
- Se há $n$ recursos individuais e $m$ ocorrências: até $n \times m$ variáveis binárias
- Exemplo: 100 recursos + 50 ocorrências = 5.000 variáveis binárias
- Complexidade: exponencial no pior caso

**Formulação Atual (Fluxo Contínuo com Integralidade Garantida)**:
- Variáveis: $x_{i,j,t} \geq 0$ contínuas para cada $(rastreador, ocorrência, tipo)$
- Se há $|I|$ rastreadores, $|J|$ ocorrências e $|T|$ tipos: $|I| \times |J| \times |T|$ variáveis
- Exemplo: 10 rastreadores + 50 ocorrências + 5 tipos = 2.500 variáveis
- Estrutura: Problema de Fluxo de Custo Mínimo
- Complexidade: polinomial, resolvível em tempo prático para instâncias grandes

### Ganhos de Eficiência Prática

**Escalabilidade**:

- Problemas anteriores com 100 recursos e 50 incêndios eram computacionalmente desafiadores
- Com modelagem de fluxo, é viável escalar para centenas de rastreadores, milhares de ocorrências
- Permite reavalição em tempo real: reotimizar a cada 5-10 minutos conforme novos dados chegam

---

## 12. Escolha dos Algoritmos

Para a modelagem deste problema, analisaremos os dois principais algoritmos tradicionais mapeados para a resolução do problema de **Fluxo de Custo Mínimo (MCNF)** aplicados ao cenário da Suzano. Serão avaliados o **Algoritmo Successive Shortest Path (SSP)** e o **Network Simplex**.

para enterdermos melhor sobre eles vamos passar pelos seguinte pontos:
1. Definição e Conceito.
2. Modelagem do Problema (Contexto Suzano).
3. Funcionamento Passo a Passo.
4. Análise de Complexidade e Performance.
5. Extração de Resultados (Outputs).
6. Prós e Contras (Visão Operacional).

> **Nota de Modelagem:** Os algoritmos não processa a demanda de um foco de incêndio como uma unidade volumétrica única. Caso um ou múltiplos focos exijam diferentes categorias de recursos (ex: 3 caminhões-pipa e 2 aeronaves), o algoritmo processa cada necessidade de forma distinta e sequencial dentro da lógica de fluxo. 
>
> Esta abordagem é necessária para evitar a "homogeneização de recursos": se todas as demandas fossem consolidadas em um único valor numérico, o algoritmo poderia, por critério de custo mínimo, alocar recursos incorretos (como enviar apenas caminhões para suprir uma cota que exigia suporte aéreo), comprometendo a eficácia tática do combate ao incêndio.

### Algoritmo 1: Successive Shortest Path (SSP)

### 1. Definição e Conceito
O **Successive Shortest Path (SSP)** é um algoritmo iterativo para resolver o problema de **Fluxo de Custo Mínimo (MCNF)**. Sua filosofia baseia-se na ideia de que a solução ótima global pode ser construída através de sucessivas otimizações locais. No contexto logístico da Suzano, ele atua como um "despachante inteligente": identifica o caminho mais curto disponível para uma unidade de recurso, envia essa unidade e repete o processo até que todas as demandas sejam supridas. Diferente de outros métodos, o SSP mantém a otimalidade do custo a cada passo através do uso de potenciais de nós.

### 2. Modelagem do Problema (Contexto Suzano)
* **Nós de Oferta (Grupos de Recursos):** Cada nó representa um conjunto de recursos homogêneos (ex: Nó `Caminhao_Pipa_Base_A`). O saldo deste nó é a quantidade física disponível.
* **Nós de Demanda (Requisitos de Foco):** Para garantir a fidelidade tática, os focos são desmembrados por necessidade. Se um incêndio exige tipos diferentes de combate, criam-se nós de destino específicos como `Fogo_Setor_Sul_Caminhao` e `Fogo_Setor_Sul_Aviao`.
* **Definição de Custos:** As arestas possuem custos ponderados como ja mostrado anteriormente.
$$C_{ij} = \alpha \cdot T_{ij} + \frac{\beta}{R_j}$$
 

### 3. Funcionamento Passo a Passo
1. **Inicialização:** Define-se o fluxo inicial em todas as arestas como zero e estabelecem-se os potenciais de nós iniciais.
2. **Busca de Caminho:** Utiliza-se o algoritmo de **Dijkstra** (com potenciais) para encontrar a rota mais barata entre qualquer nó com oferta (recurso) e qualquer nó com demanda (foco), respeitando as conexões permitidas entre tipos de recursos.
3. **Determinação do Fluxo:** O algoritmo identifica o "gargalo" entre a oferta do grupo de recursos e a demanda específica do sub-nó do foco. Ele aloca o valor máximo possível: $fluxo = \min(oferta, demanda)$.
4. **Atualização do Grafo Residual:** Reduz a capacidade das arestas utilizadas e cria arestas residuais (de "volta") com custo negativo. Esse mecanismo permite que o algoritmo "recalcula" e desfaça alocações prévias se encontrar uma combinação global mais econômica futuramente.
5. **Critério de Parada:** O ciclo encerra-se quando todas as demandas dos focos chegam a zero ou quando não há mais caminhos possíveis entre recursos e incêndios.

### 4. Análise de Complexidade e Performance
* **Complexidade Teórica:** $O(U \cdot (E + V \log V))$, onde $U$ é o valor do fluxo total (número de veículos/equipes), $E$ o número de estradas e $V$ o número de cruzamentos/nós.
* **Escalabilidade:** É extremamente eficiente para frotas de centenas a milhares de veículos. Sua performance é proporcional à quantidade de recursos a serem despachados.
* **Consumo de Memória:** Baixo, exigindo apenas o armazenamento da topologia do grafo e dos vetores de potencial.

### 5. Extração de Resultados (Outputs)
* **Fluxo Gerado:** Matriz de atribuição indicando qual grupo de recurso atendeu qual requisito de foco.
* **Cálculo da Rota:** **Nativa.** Como o trajeto é calculado via Dijkstra em cada iteração, o caminho geográfico exato (lista de coordenadas/vértices) é obtido sem necessidade de processamento extra.
* **Custo Total:** Soma acumulada do custo de todas as rotas utilizadas, garantindo o mínimo gasto operacional.

### 6.vantagens e desvantagens (Visão Operacional)
* **Vantagens:** Alta precisão na alocação de recursos heterogêneos.
    * Rastreabilidade total: é possível saber exatamente por onde cada caminhão passou.
    * Fácil adaptação para incluir pesos de segurança e prioridade.
* **Limitações:** Pode tornar-se lento se o número de unidades de fluxo ($U$) for excessivamente alto (ex: milhões de unidades).
    * Implementação requer cuidado matemático com os potenciais de nós para evitar ciclos negativos no Dijkstra .

---

### Algoritmo 2: Network Simplex 

### 1. Definição e Conceito
O **Network Simplex** é uma adaptação altamente otimizada do algoritmo Simplex de Programação Linear, desenhado especificamente para estruturas de grafos. Ele resolve o problema de **Fluxo de Custo Mínimo (MCNF)** tratando a rede como um sistema de equações lineares. Em vez de buscar caminhos individuais, o algoritmo trabalha com o conceito de **Árvores Geradoras Básicas**, movendo fluxos por toda a rede simultaneamente para encontrar o equilíbrio de custo mais baixo possível.

### 2. Modelagem do Problema (Contexto Suzano)
* **Nós de Oferta e Demanda:** Segue a mesma lógica de desmembramento por tipo de recurso. Cada categoria de recurso (Caminhão, Avião) e cada requisito específico do incêndio é um nó na rede.
* **Arcos (Arestas):** Representam as rotas possíveis. No Simplex, cada arco possui três propriedades fundamentais: custo unitário, capacidade (que definimos como $\infty$ para as estradas) e fluxo atual.
* **Visão Sistêmica:** Diferente do SSP, o Simplex não enxerga "viagens isoladas", mas sim uma matriz de transporte onde a soma de todos os fluxos deve minimizar o gasto total da Suzano.

### 3. Funcionamento Passo a Passo
1. **Construção da Árvore Inicial:** O algoritmo começa criando uma "solução básica viável", conectando todos os nós em uma estrutura de árvore que satisfaça as demandas, mesmo que o custo inicial seja alto.
2. **Cálculo dos Custos Reduzidos:** Para cada estrada (arco) que não está sendo usada na árvore atual, o algoritmo calcula: "Quanto o custo total cairia se eu passasse a usar esta estrada?".
3. **Pivoteamento (Entrada de Arco):** Se encontrar uma estrada que reduza o custo, o algoritmo a insere na árvore. Isso cria um ciclo temporário no grafo.
4. **Remoção de Arco (Saída de Arco):** Para quebrar o ciclo e manter a estrutura de árvore, o algoritmo remove a estrada mais cara ou ineficiente da configuração anterior.
5. **Critério de Parada (Otimalidade):** O processo de troca de arestas (pivoteamento) continua até que o custo reduzido de todas as estradas não utilizadas seja positivo, indicando que nenhuma outra troca pode baixar o custo total.



### 4. Análise de Complexidade e Performance
* **Complexidade Teórica:** No pior caso é exponencial, porém, na prática e em redes de logística real, ele se comporta de forma **quase linear**.
* **Escalabilidade:** É superior ao SSP em redes massivas. Ele consegue processar milhares de nós e tipos de recursos simultaneamente com uma eficiência matemática que não depende da quantidade total de unidades de fluxo.
* **Consumo de Memória:** Moderado, exigindo a manutenção da estrutura da árvore e dos multiplicadores de simplex para cada nó.

### 5. Extração de Resultados (Outputs)
* **Fluxo Gerado:** Uma matriz final de fluxos otimizados para cada aresta.
* **Cálculo da Rota:** **Não nativo.** O Simplex informa "quanto" deve passar por cada caminho, mas não gera automaticamente a lista de vértices da rota. Para obter o trajeto para o motorista, é necessário realizar uma busca (como DFS ou Dijkstra) sobre os arcos que receberam fluxo positivo no resultado final.
* **Custo Total:** Entrega o valor mínimo absoluto possível para a operação global.

### 6. vantagens e desvantagens (Visão Operacional)
* **Vantagens:** Velocidade extrema para otimização de grandes frotas.
    * Garante a solução ótima global de forma mais robusta em redes densas.
* **Limitações:** Implementação muito mais complexa que a do SSP.
    * Menos intuitivo para "rastrear" o despacho individual de cada veículo durante a execução, pois ele foca no resultado final do sistema.
    * Não retorna o melhor trajeto

### Análise e Justificativa de Escolha: Network Simplex vs. SSP

Ambos os algoritmos analisados são soluções robustas para o problema de Fluxo de Custo Mínimo (MCNF). Contudo, a escolha final é determinada pelas especificidades do escopo da Suzano. 

O problema em questão caracteriza-se como um grafo bipartido de transporte, onde o objetivo primordial é a distribuição eficiente de fluxos entre nós de oferta (agrupamentos de recursos) e nós de demanda (requisitos dos focos de incêndio).

Após a análise comparativa, o **Network Simplex** foi selecionado como o algoritmo ideal para o projeto, destacando-se nos seguintes critérios:

* **Eficiência Computacional:** Em problemas de transporte e grafos bipartidos, o Network Simplex apresenta um tempo de execução superior, resolvendo a matriz de custos de forma global em menos iterações.
* **Escalabilidade:** O algoritmo demonstra maior estabilidade e performance ao lidar com grandes volumes de dados e múltiplas categorias de recursos simultaneamente.
* **Otimização Global:** Enquanto o SSP foca no incremento por unidade, o Network Simplex otimiza o sistema como um todo, garantindo o custo mínimo absoluto para a operação de despacho.
* **Conformidade com o Output:** Como o requisito central é a definição de "origem-destino" do fluxo (quem sai de onde e para onde entra), o Simplex entrega a matriz de atribuição de forma direta e otimizada.

---


## Fontes

- DATAROBOT. What are parametric models? Disponível em: https://www.datarobot.com/blog/what-are-parametric-models/. Acesso em: 03 fev. 2026.
- AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. Network flows: theory, algorithms, and applications. Prentice Hall, 1993.
