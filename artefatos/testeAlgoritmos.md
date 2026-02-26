
### Escolha dos Algoritmos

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

### 6. Prós e Contras (Visão Operacional)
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

### 6. Prós e Contras (Visão Operacional)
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