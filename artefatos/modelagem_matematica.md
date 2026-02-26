# Modelagem Matemática

&ensp;Este documento descreve como modelamos matematicamente o problema de alocação de recursos para combate a incêndios florestais. A ideia central: quando um incêndio é reportado, o COI precisa decidir rapidamente quais recursos enviar. Caminhões, brigadas, aeronaves, cada um com posição, velocidade e disponibilidade diferentes. O modelo que desenvolvemos tenta responder a essa pergunta de forma consistente e sistemática.

## Sumário

- [1. Estrutura da Modelagem Matemática](#1-estrutura-da-modelagem-matemática)
  - [a) Contexto do Problema](#a-contexto-do-problema)
  - [b) Dados Disponíveis](#b-dados-disponíveis)
  - [c) Objetivo da Modelagem](#c-objetivo-da-modelagem)
  - [d) Tomada de Decisão](#d-tomada-de-decisão)
  - [e) Limitações do Problema](#e-limitações-do-problema)
  - [f) Por que duas abordagens diferentes?](#f-por-que-duas-abordagens-diferentes)
- [2. Representação do Problema em Grafo](#2-representação-do-problema-em-grafo)
  - [a) Representação do Problema Grafo](#a-representação-do-problema-grafo)
  - [b) Representação da Solução em Grafo](#b-representação-da-solução-em-grafo)

- [3. Escolha dos Algoritmos](#3-escolha-dos-algoritmos)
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
- posição geográfica atual do recurso (coordenadas cadastradas, sem rastreador)
- disponibilidade (está em uso ou não)
- capacidade de atuação

&ensp;Com esses dados, conseguimos calcular quanto tempo cada recurso levaria para chegar em cada ocorrência, e qual a combinação que faz mais sentido.

#### c) Objetivo da Modelagem

&ensp;O problema é dividido em duas etapas. Primeiro, calculamos o risco de cada ocorrência (modelo paramétrico). Depois, usamos esse risco junto com dados de tempo e distância para decidir quem vai para onde (modelo de otimização em grafo).

##### Representação em Grafo

&ensp;Modelamos a alocação como um grafo bipartido $G = (V, E)$. De um lado, os recursos. Do outro, as ocorrências. Cada aresta conecta um recurso a uma ocorrência que ele poderia atender.

Formalmente:

- $V = I \cup J$, onde $I = \{1, 2, \dots, n\}$ são os **recursos** (caminhões, brigadas, aeronaves) e $J = \{1, 2, \dots, m\}$ são as **ocorrências** de incêndio.
- $I_k \subseteq I$ é o subconjunto de recursos do tipo $k \in K$, i.e todo recurso tem um tipo e nenhum recurso tem mais de um tipo.
- $E \subseteq I \times J$ são as **arestas**, então cada aresta $(i, j)$ significa "o recurso $i$ pode atender a ocorrência $j$".
- Cada aresta tem um peso $C_{ij}$: o custo de fazer essa alocação. Quanto menor o custo, melhor.

##### Parâmetros (dados de entrada)

&ensp;Parâmetros são os valores que o modelo recebe como entrada, não são alterados pela otimização. São os "fatos" que o algoritmo usa para tomar decisões:

| Símbolo | O que significa |
|---------|------------------|
| $d_j$ | Quantos focos ativos a ocorrência $j$ tem |
| $R_j$ | Fator de risco da ocorrência $j$ (de $0$ a $5$) |
| $t_i$ | Tempo em horas que o recurso $i$ leva para sair da base e começar o deslocamento |
| $v_i$ | Velocidade média (km/h) do recurso |
| $dist_{ij}$ | Distância direta (km) entre o recurso $i$ e a ocorrência $j$ (linha reta, sem rastreador) |
| $\Delta h_{ij}$ | Diferença de altitude entre recurso e ocorrência |
| $w_h$ | Quanto a diferença de altitude impacta o tempo (peso a calibrar) |
| $a_i$ | Se o recurso $i$ está disponível ($1$) ou não ($0$) |
| $dem_{jk}$ | Quantos recursos e de qual tipo de recurso a ocorrência $j$ precisa, no mínimo |
| $w_m$ | Peso da $m$-ésima variável ambiental no cálculo de risco |
| $p_{jm}$ | Valor da $m$-ésima variável ambiental para a ocorrência $j$ (vento, umidade, etc.) |

##### Modelo de Risco (paramétrico)

&ensp;Cada ocorrência $j$ recebe uma nota de risco entre 0 e 5. Calculamos assim:

$$R_j = \frac{\sum_{m=1}^{M} w_m \cdot f_m(p_{jm})}{\sum_{m=1}^{M} w_m}$$

&ensp;Traduzindo: fazemos uma média ponderada pegando cada variável ambiental $p_m$ (vento, umidade, temperatura...), normalizando para uma escala de 0 a 5 usando $f_m$, e multiplicando pelo peso $w_m$ que é arbitrado estrategicamente, e dividimos pela soma dos pesos. Assim, obtemos um número de 0 a 5 que representa o nível de risco da ocorrência.

##### Tempo de deslocamento $T_{ij}$

&ensp;Quanto tempo o recurso $i$ leva para chegar na ocorrência $j$? Três partes:

$$T_{ij} = t_i + \frac{dist_{ij}}{v_i} + \Delta h_{ij} \cdot w_h$$

- $t_i$: tempo de mobilização em horas (sair da base, preparar equipamento)
- $\frac{dist_{ij}}{v_i}$: tempo de viagem em horas (distância dividida pela velocidade do recurso )
- $\Delta h_{ij} \cdot w_h$: penalidade por diferença de altitude entre a base e o local da ocorrência.

&ensp;Usamos a posição cadastrada do recurso, não GPS em tempo real. Simplifica a implementação e, na maioria dos casos, os recursos estão nas bases registradas.

##### Custo de alocação $C_{ij}$

&ensp;O custo de enviar o recurso $i$ para a ocorrência $j$:

$$C_{ij} = \alpha \cdot T_{ij} + \frac{\beta}{R_j}$$

&ensp;Combina tempo $T_{ij}$ e risco $R_{j}$ de maneira linear, e de modo que maior tempo implica em aumento do custo, e maior rico implica em diminuição do custo. Os parâmetros $\alpha$ e $\beta$ estão na equação para que o impacto do tempo no custo possa ser modelado arbitrariamente pelo parâmetro $\alpha$, assim como a influência do risco pode ser ajustada pelo parâmetro $\beta$, assim, a escolha dos valores trata-se de uma questão muito mais política do que matemática.

##### Função Objetivo

&ensp;O que o modelo tenta fazer? **Minimizar o custo total** de todas as alocações:

$$\min Z = \sum_{i \in I} \sum_{j \in J} C_{ij} \cdot x_{ij}$$

&ensp;Expandindo a fórmula do custo:

$$\min Z = \sum_{i \in I} \sum_{j \in J} (\alpha \cdot T_{ij} + \frac{\beta}{R_j}) \cdot x_{ij}$$

&ensp;Em termos de grafo: estamos escolhendo quais arestas ativar ($x_{ij} = 1$) de forma que a soma dos pesos seja a menor possível. Ao invés de simplesmente alocar o recurso mais próximo, o modelo considera a combinação global que dá o melhor resultado.

#### d) Tomada de Decisão

&ensp;Variáveis de decisão são as **saídas** do modelo, o que a otimização calcula.

| Variável | Tipo | O que representa |
|----------|------|------------------|
| $x_{ij}$ | Binária (0 ou 1) | O recurso $i$ vai atender a ocorrência $j$ naquele instante? Se $x_{ij} = 1$, sim. |
|          |                  |                                                              |

&ensp;No grafo, $x_{ij} = 1$ significa que a aresta entre o recurso $i$ e a ocorrência $j$ foi "ligada". A solução ótima é o conjunto de arestas que minimiza o custo total.

##### Restrições

&ensp;Evidentemente, o modelo deve se comportar seguindo regras. Seguem as restrições sobre as quais o modelo opera:

**1. Cada recurso atende no máximo uma ocorrência por vez:**

$$\sum_{j \in J} x_{ij} \leq a_i, \quad \forall i \in I$$

Se $a_i = 0$ (recurso indisponível), a soma tem que ser zero, ou seja, ele não é alocado a ninguém.

**2. Toda ocorrência deve ser atendida, e ela precisa receber o mínimo necessário:**

$$\sum_{i \in I_k} x_{ij} \geq dem_{jk}, \quad \forall j \in J, \; \forall k \in K$$

Se a ocorrência $j$ precisa de pelo menos 2 brigadas, então $\sum x_{ij} \geq 2$ para brigadas.

**3. Domínio das variáveis:**

$$x_{ij} \in \{0, 1\}$$

&ensp;$x_{ij}$ limitado de $0$ a $1$ restringe a solução a números inteiros, impedindo a alocação de um recurso não inteiro (meio caminhão, por exemplo).

#### e) Limitações do Problema

&ensp;O modelo tem suas limitações e obstáculos, e estes são os principais:

**1. Os dados atrasam**

&ensp;Dados como vento, umidade e temperatura, são coletados de API's externas. Quando o dado chega, já pode estar desatualizado. Se o vento mudou de direção entre o cálculo e a chegada do recurso, o risco real pode ser diferente do que calculamos. Matematicamente, é um problema de otimização sob incerteza: a solução ótima $x_{ij}^*$ pode não ser ótima de verdade.

**2. O mundo muda, o grafo não**

&ensp;O modelo assume que, no instante da decisão, tudo está fixo: os focos, os recursos, as distâncias. Mas na prática surgem novos focos, recursos quebram, estradas ficam bloqueadas. Precisa rodar o modelo de novo periodicamente. Uma versão futura poderia fazer isso automaticamente.

**3. Pesos arbitrados**

&ensp;Os pesos $w_m$ do modelo de risco e o peso $w_h$ da altitude começam como estimativas. Não temos evidência empírica de que estão certos. Conforme o sistema rodar no mundo real, podemos comparar previsões com resultados e ajustar. Mas por enquanto, são apenas estimativas.

#### f) Por que duas abordagens diferentes?

&ensp;Usamos dois tipos de modelo porque os problemas são diferentes:

- **Risco**: é um número que não existe diretamente nos dados. Precisamos calculá-lo a partir de variáveis ambientais. Por isso usamos um modelo paramétrico com pesos que combinam informações em uma métrica única. Como define a DataRobot: "o modelo captura as informações em um conjunto finito de parâmetros". Começamos com pesos baseados em conhecimento de domínio, e podemos ajustar depois com dados reais.
- **Alocação**: aqui temos entidades concretas (recursos, ocorrências) e relações entre elas (quem pode atender quem, a que custo). Grafo bipartido é a representação mais natural e a solução é escolher quais arestas ativar.

&ensp;Os dois modelos se conectam de forma bem natural: o primeiro calcula o risco $R_j$, que alimenta o segundo no cálculo do custo $C_{ij}$.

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

## Conclusão

&ensp;A modelagem desenvolvida demonstra como um problema operacional complexo pode ser modelado matematicamente utilizando grafos para apoiar decisões críticas em tempo real. Ao separar o cálculo do risco da etapa de alocação, o modelo organiza a informação em duas etapas: primeiro sintetiza variáveis ambientais em uma métrica comparável e, em seguida, utiliza essa métrica em um calculo de custo para definir a melhor estratégia de alocação dos recursos, o que faz com que essa abordagem traga mais consistência para a tomada de decisão.
&ensp;Embora o modelo dependa de parâmetros calibráveis e esteja sujeito a incertezas nos dados externos, ele estabelece uma base consistente, transparente e replicável para o planejamento de respostas a incêndios. Com ajustes futuros nos pesos e incorporação de dados históricos reais, a solução pode evoluir em precisão e robustez. Assim, evidenciando o potencial da nossa modelagem matemática do problema.

---
### 3. Escolha dos Algoritmos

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

## Fontes

- DATAROBOT. What are parametric models? Disponível em: https://www.datarobot.com/blog/what-are-parametric-models/. Acesso em: 03 fev. 2026.
