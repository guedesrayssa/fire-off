---
Título:
Autores: Davi Duarte, Francisco Filho, Kethlen Martins, Leunam Sousa, Luiz Felipe Hinuy, Marcus Valente, Rayssa Guedes, Yuri Boczar
Data:
Resumo:
---

# Otimização da alocação de recursos em incêndios florestais com solução de alto desempenho usando grafos

# Sumário

[1. Introdução](#1-introdução)<br>
[2. Materiais e métodos](#2-materiais-e-métodos)<br>
[3. Trabalhos relacionados](#3-trabalhos-relacionados)<br>
[4. Resultados e evidências finais](#4-resultados-e-evidências-finais)<br>
[5. Conclusão final e discussão](#5-conclusão-final-e-discussão)<br>
[6. Referências bibliográficas](#6-referências-bibliográficas)<br>

**Resumo:**

A Suzano, principal produtora mundial de celulose de fibra curta, enfrenta perdas expressivas provocadas por incêndios florestais em áreas de longo ciclo produtivo. Este artigo apresenta uma solução de apoio à decisão para alocação de recursos de combate baseada em teoria dos grafos e Fluxo de Custo Mínimo. O problema é modelado em uma rede bipartida com clusters de recursos e ocorrências, e os custos combinam tempo de deslocamento e nível de risco calculado a partir de variáveis ambientais. Foram implementados os algoritmos Successive Shortest Path (SSP) e Network Simplex, com validação contra a Google OR-Tools. Em 640 instâncias geradas com diferentes combinações de clusters, incidentes e volume de fluxo, as soluções obtiveram o mesmo custo ótimo da referência em 100% dos casos. Os resultados indicam que o SSP é mais competitivo em fluxos menores, enquanto o Network Simplex apresenta maior estabilidade em cenários de maior demanda. Conclui-se que a abordagem é eficaz para apoiar decisões operacionais em tempo real e pode ser estendida para uso com dados geoespaciais atualizados.

**Palavras-chave:** Alocação de recursos, Fluxo de custo mínimo, Algoritmos de grafos, Incêndios florestais.

---

# 1. Introdução

O presente trabalho tem como base o desafio de apoiar a tomada de decisão operacional em áreas sob responsabilidade de uma grande empresa do setor de papel e celulose, com foco na alocação eficiente de recursos para combate a focos de incêndios florestais. Esse tipo de ocorrência representa um risco significativo tanto para o patrimônio florestal quanto para o meio ambiente e para as comunidades próximas às áreas de plantio, tornando essencial uma resposta rápida e bem coordenada por parte das equipes responsáveis pelo combate. Dado um conjunto de bases (núcleos com recursos do mesmo tipo), busca-se determinar qual o número de recursos a serem enviados, e qual ou quais clusters de recursos devem disponibilizá-los para lidar com uma ou mais ocorrências, seguindo uma série de pesos e critérios definidos no algoritmo que resolve o problema, de forma a alocar os recursos necessários nas áreas de maior risco e operando no menor tempo possível.

Esse problema envolve múltiplos fatores que precisam ser considerados simultaneamente, como a distância entre os recursos e os focos de incêndio, o tempo estimado de deslocamento, a disponibilidade de equipamentos e equipes em cada base e o nível de risco associado a cada ocorrência. Em cenários com múltiplos incêndios simultâneos, o número de possíveis combinações de alocação cresce rapidamente, tornando a decisão manual mais difícil e suscetível a escolhas subótimas. Dessa forma, torna-se importante utilizar ferramentas de apoio à decisão baseadas em modelagem matemática e algoritmos de otimização, capazes de analisar rapidamente diferentes alternativas e sugerir alocações mais eficientes de recursos.

Para isso, utiliza-se uma série de dados reais fornecidos pelos operadores da empresa como entradas, contendo informações sobre as ocorrências e os recursos necessários para combatê-las. Esses dados incluem coordenadas geográficas estimadas do local da ocorrência, demanda de cada tipo de recurso para o combate do incêndio, e periodicamente, as coordenadas geográficas estimadas dos recursos. A partir dessas informações, constrói-se um modelo que busca equilibrar dois objetivos principais: priorizar ocorrências mais críticas e reduzir o tempo de resposta operacional.

A partir da modelagem matemática do problema são construídos os grafos, uma representação estruturada da realidade operacional, aos quais podemos aplicar algoritmos específicos como o SSP e o Network Simplex, cujas soluções são recomendações de alocação. Essas recomendações indicam quantos recursos de cada tipo devem ser enviados para cada ocorrência e de onde os recursos devem sair, respeitando as restrições de capacidade e demanda definidas. Nas seções seguintes, serão apresentados em maior detalhe os dados, os métodos empregados e os resultados consolidados obtidos.

# 2. Materiais e métodos

Nessa seção, buscou-se descrever quais foram os materiais utilizados ao longo das 10 semanas de desenvolvimento do projeto. Além disso, as metodologias escolhidas foram explicadas com maior embasamento, destacando as motivações por trás das decisões tomadas.

## 2.1 Identificação do problema

O problema identificado se refere à alocação não otimizada de recursos para resposta a emergências florestais, decorrente da escolha manual e subjetiva feita pelos operadores do Centro de Operações em Incêndios (COI) quanto à origem dos recursos assim que uma ocorrência de incêndio é identificada. É importante considerar o fluxo operacional e as decisões cotidianas tomadas pela COI em situações de emergência:

- Um possível incêndio é identificado pelo COI pelos meios de denúncia (como mensagens do Whatsapp ou ligações) ou sensores próprios.
- O COI aciona um dos clusters de recursos (bases operacionais onde brigadistas estão de prontidão e recursos como veículos e ferramentas estão guardados).
- O cluster envia seu primeiro recurso, um veículo 4x4 com um líder florestal e uma equipe de identificação.
- O líder florestal, após o primeiro contato com o incidente, avalia a demanda adicional de recursos e aciona o COI.
- Ao receber a informação da quantidade de recursos necessários, o COI decide de quais clusters esses recursos sairão e os aciona.

Dessa forma, os principais aspectos da operação atual que geram atrasos e possíveis erros são a escolha subjetiva do número de recursos por parte do líder florestal e a decisão de alocação desses bens sem padronização ou baseada em dados anteriores. Essas etapas abrem espaço para possíveis erros de cálculo e erros humanos, os quais podem ter prejuízo altamente significativo no cenário de emergências e incêndios florestais.

## 2.1.1 Domínio do negócio

Para entendimento do contexto total do problema e melhor representação das entidades participantes, foi escolhido o método de modelagem do domínio por meio de classes. O domínio do negócio, e consequentemente do problema, abrange o contexto dos impasses operacionais, os participantes (pessoas ou organizações), suas relações e restrições. As classes são uma forma de abstração na qual se entende uma entidade a partir de suas características e comportamentos, agora chamados de atributos e métodos respectivamente.

Para o problema identificado, foram criadas 10 classes dentro do domínio com o objetivo de representar de forma fidedigna a realidade. A Figura 1 apresenta o diagrama de classes UML completo, disponível também no artefato de documentação técnica do projeto.

<div align="center">

<p>Figura 1 - Diagrama de classes do domínio</p>

<img src="../assets/diagrama_uml.png" width="90%">

<p>Fonte: material produzido pelos autores (2026).</p>

</div>

As principais classes identificadas são:

- ForestUnit (Unidade Florestal), Nucleus (Núcleo), Farm (Fazenda) e ProductiveUnit (Unidade Produtiva): classes que representam as diferentes abrangências e classificações de territórios nas quais as áreas florestais estão inseridas.
- Incident (Ocorrência): classe que representa as características ciclo de vida de um incidente de incêndio em uma fazenda.
- BaseStation (Estação Base) e Resource (Recurso): classes que representam os locais onde esses recursos estão armazenados e os veículos e ferramentas à disposição das equipes de resposta a incidentes respectivamente.
- FireReport (Reporte de Incêndio): classe que representa os avisos recebidos pelo COI via denúncias ou sensores próprios e que têm peso na identificação e na classificação de risco de ocorrências.
- EnvironmentalInfo (Informações Ambientais): classe que representa os aspectos físicos de uma unidade produtiva e que têm peso na classificação de risco de ocorrências, como altitude, bioma e histórico de incêndios.

Essas classes foram descritas mais detalhadamente abaixo, com maior explanação sobre seus atributos e métodos:

### ForestUnit (Unidade Florestal)

A classe ForestUnit representa a maior divisão territorial considerada no domínio do problema. Seu principal objetivo é agrupar regiões operacionais amplas sob uma mesma estrutura administrativa, permitindo a organização hierárquica das áreas monitoradas.

Entre seus principais atributos estão o identificador da unidade, a região geográfica e a lista de núcleos associados. Como comportamento esperado, a classe permite o gerenciamento dos núcleos pertencentes à unidade, facilitando consultas agregadas e análises em nível macro.

### Nucleus (Núcleo)

A classe Nucleus representa uma subdivisão operacional da unidade florestal, responsável por agrupar fazendas de uma mesma região logística.

Seus atributos incluem identificação do núcleo, referência à unidade florestal pai e coleção de fazendas vinculadas. Como principais métodos esperados, destacam-se operações de inclusão, remoção e consulta de fazendas, permitindo a organização intermediária do território.

Essa camada é importante para refletir a estrutura real de gestão das áreas florestais.

### Farm (Fazenda)

A classe Farm modela propriedades rurais que compõem a malha monitorada. Cada fazenda possui identificação única (como CNPJ ou código interno), localização geográfica e vínculo com um núcleo.

Seu papel no domínio é servir como contêiner das unidades produtivas e como referência espacial para a ocorrência de incêndios. Entre os comportamentos esperados estão a gestão das unidades produtivas associadas e a disponibilização de informações cadastrais da propriedade.

### ProductiveUnit (Unidade Produtiva)

A classe ProductiveUnit representa a menor divisão territorial operacional relevante para o modelo. É nela que efetivamente ocorrem os focos de incêndio e onde se concentram as variáveis ambientais utilizadas no cálculo de risco.

Seus atributos incluem identificação da área, geometria ou coordenadas, vínculo com a fazenda e conjunto de informações ambientais associadas. Entre os métodos esperados estão operações de consulta espacial e acesso ao histórico ambiental.

Essa classe é fundamental para granularidade da análise de risco.

### Incident (Ocorrência)

A classe Incident representa o evento de incêndio em nível gerencial, funcionando como agregadora de reports relacionados.

Entre seus principais atributos estão identificador, status da ocorrência, nível de severidade, quantidade de reports associados e referência à fazenda onde ocorre. Seus comportamentos incluem abertura, atualização e encerramento da ocorrência, além do cálculo de métricas auxiliares como contagem de reports.

No modelo matemático, a ocorrência é a entidade que recebe a pontuação de risco.

### BaseStation (Estação Base)

A classe BaseStation representa as bases operacionais onde os recursos ficam posicionados em estado de prontidão.

Entre seus atributos estão identificação da base, coordenadas fixas e lista de recursos disponíveis. Seus métodos incluem atualização de disponibilidade e consulta do inventário local.

No contexto do problema, o cluster funciona como origem logística dos recursos utilizados na resposta aos incêndios.

### Resource (Recurso)

A classe Resource modela os ativos físicos utilizados no combate aos incêndios, como brigadas, veículos terrestres e aeronaves.

Seus atributos principais incluem tipo do recurso, localização base, velocidade média, tempo de mobilização, capacidade operacional e status de disponibilidade. Entre os métodos esperados estão atualização de localização, alteração de disponibilidade e consulta de capacidade.

Essa classe é central para a modelagem do grafo de alocação.

### FireReport (Reporte de Incêndio)

A classe FireReport representa os registros de alerta recebidos pelo COI por diferentes canais, como sensores, chamadas telefônicas ou mensagens.

Seus atributos incluem identificador, fonte do reporte, timestamp e ocorrência associada. Seu papel é alimentar o processo de detecção e priorização de incidentes, permitindo que múltiplos reports aumentem a confiabilidade da ocorrência.

### EnvironmentalInfo (Informações Ambientais)

A classe EnvironmentalInfo armazena variáveis físicas e históricas que influenciam o risco de incêndio em uma unidade produtiva.

Entre os atributos estão temperatura, umidade, velocidade e direção do vento, altitude, bioma, histórico de incêndios e histórico de chuvas. Seus métodos incluem atualização periódica dos dados e disponibilização das variáveis para o cálculo do fator de risco. Essa classe é a principal fonte de dados para o modelo paramétrico de risco.

Após a modelagem das classes com seus atributos e métodos principais esperados, foi feita a implementação das mesmas entidades em Java seguindo os princípios da Programação Orientada a Objetos (POO). Esse paradigma computacional compreende a abstração da realidade também se utilizando de classes com atributos e métodos, de maneira que funcionam como moldes para objetos concretos e facilitam a manutenção do código. Dessa forma, o domínio passou a ser representado também computacionalmente.

## 2.1.2 Entendimento do usuário

Durante o entendimento do contexto, fez-se necessário entender quais stakeholders seriam impactados pela solução proposta e quais seriam usuários diretos da prova de conceito. Baseado nisso, foi feita a distinção de persona, sendo a representação de um stakeholder que utilizaria direta e ativamente a solução de modo a facilitar o desenvolvimento centrado no usuário.

Foram criadas duas personas principais: um operador do COI e um gerente executivo. Ambos utilizam a solução, mas cada um possui objetivos distintos.
O operador do COI tem como principais dores a sobrecarga cognitiva em situações de múltiplos focos, a incerteza na priorização de ocorrências e a dificuldade em estimar rapidamente qual recurso chegará primeiro ao local. Seu maior objetivo é receber recomendações rápidas, confiáveis e padronizadas que apoiem a tomada de decisão tática sob pressão. Já o gerente executivo é constantemente afetado pela baixa visibilidade consolidada da operação, pela fragmentação das informações operacionais e pela dificuldade em avaliar a eficiência do uso dos ativos. Ele deseja obter uma visão macro confiável da operação, com indicadores claros que sustentem decisões estratégicas e prestação de contas.

Tendo as personas mais claras, foram criadas listas de atividades que um usuário em potencial poderia fazer a partir da aplicação para atingir seus objetivos. Esse modelo, chamado de Histórias do Usuário ou User Stories, permite que o desenvolvimento de features tenha sempre a experiência e os desejos do usuário final como base. Abaixo, encontram-se as descrições das User Stories.

| ID       | Persona                 | Descrição da História (User Story)                                                                                                                                                   | Critérios de Aceite                                                                                                                                  | Indicador de Sucesso (KPI)                                                                   |
| :------- | :---------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------- |
| **US01** | Gestor executivo        | Como gestor executivo, quero visualizar a alocação de todos os recursos em tempo real, para avaliar a eficiência do uso da frota e ativos.                                           | • Listar recursos vinculados a IDs de ocorrência.<br>• Identificar status (em combate/em base).<br>• Exibir percentual de uso da frota total.        | **Taxa de Ociosidade:** Reduzir o tempo de recursos de alto custo parados sem justificativa. |
| **US02** | Gestor executivo        | Como gestor executivo, quero consultar dados históricos e decisões do algoritmo, para justificar investimentos e auditar resultados estratégicos.                                    | • Gerar logs de recomendações do algoritmo.<br>• Exportar relatórios por período (mensal/anual).<br>• Comparar sugestão do sistema vs. decisão real. | **ROI de Prevenção:** Comprovar a redução de custos operacionais via inteligência de dados.  |
| **US03** | Gestor de monitoramento | Como gestor de monitoramento, quero visualizar a lista de ocorrências não atendidas ordenadas por prioridade, para identificar rapidamente quais focos precisam de atenção imediata. | • Processar pesos das vias (distância/qualidade).<br>• Contornar nós (vias) marcados como obstruídos.                                                | **TMR:** Redução no Tempo Médio de Resposta ao foco de incêndio.                             |
| **US04** | Gestor de monitoramento | Como gestor de monitoramento, quero ver os recursos sugeridos pelo sistema para cada ocorrência, para agilizar o despacho com a combinação adequada de equipamentos.                 | • Cruzar severidade do foco vs. raio de alcance.<br>• Indicar qual recurso deve ser priorizado.                                                      | **Assertividade:** Reduzir a necessidade de reforços extras após o início do combate.        |
| **US05** | Gestor de monitoramento | Como gestor de monitoramento, quero visualizar o nível de severidade de cada ocorrência em uma escala visual de 1 a 5, para priorizar o atendimento das mais críticas.               | • Ranking por variáveis de vento, clima e bioma.<br>• Priorizar áreas de preservação ambiental.                                                      | **Área Preservada:** Menor perda de hectares em incidentes simultâneos.                      |
| **US06** | Gestor de monitoramento | Como gestor de monitoramento, quero visualizar no mapa os focos ativos e os recursos disponíveis, para ter uma visão geográfica da situação operacional.                             | • Analisar inventário de frota em tempo real.<br>• Validar distribuição geográfica dos recursos.                                                     | **Disponibilidade:** Manter reservas estratégicas para novas emergências.                    |

Após a definição das User Stories, iniciou-se o processo de concepção e desenvolvimento da interface do aplicativo. Essa etapa envolveu a criação dos wireframe correspondentes às principais features, permitindo visualizar a estrutura e o fluxo das telas. Em seguida, foi elaborado um protótipo de alta fidelidade, que representou de forma detalhada a experiência final do usuário, servindo como base para validação. Por fim, foi feita a implementação do front-end em código, traduzindo o protótipo em interfaces funcionais e interativas, assegurando a coerência visual, a navegabilidade e a fidelidade às necessidades identificadas nas etapas anteriores do projeto.

## 2.2 Prova de conceito

Tendo em vista o problema abordado, foi construída a prova de conceito que representa uma modelagem matemática a partir da representação dos dados em grafos, da formulação do problema como uma rede de fluxo e da aplicação de algoritmos para distribuição dos recursos; e uma aplicação web que permite o registro de ocorrências, o recebimento de recomendações sobre a alocação de recursos e o acompanhamento de métricas e dados do histórico de incêndios passados. Abaixo, encontra-se o aprofundamento sobre as duas partes da solução.

## 2.2.1 Modelagem matemática

Nesta etapa, o problema de alocação de recursos para combate a incêndios florestais foi formalizado como um problema de otimização em grafos. A modelagem foi estruturada em duas camadas complementares: (i) um modelo paramétrico para cálculo do fator de risco das ocorrências e (ii) um modelo de otimização em rede bipartida para definição da alocação ótima dos recursos disponíveis. A escolha dessa abordagem se deve à necessidade de transformar um processo decisório originalmente subjetivo em um procedimento sistemático, reprodutível e orientado por dados. A representação em grafo permite capturar explicitamente as relações entre recursos e ocorrências, enquanto a função de custo incorpora simultaneamente critérios de tempo de resposta e criticidade do evento.

### Definição formal e modelo paramétrico

O problema consiste em alocar recursos operacionais para ocorrências de incêndio, considerando o tempo de deslocamento e o risco de cada ocorrência. Na prática, brigadas, caminhões e aeronaves nem sempre estão nos clusters (locais fixos onde ficam posicionados): podem estar em campo, em deslocamento ou dispersos geograficamente. Para lidar com isso, o modelo agrupa recursos do mesmo tipo que estejam próximos entre si, formando clusters dinâmicos temporários. Cada cluster dinâmico usa um centróide como posição representativa do grupo. Esse agrupamento por proximidade reduz a quantidade de nós no grafo sem perder precisão, o que permite rodar o algoritmo mesmo com centenas de recursos.

O objetivo é determinar quantos recursos de cada tipo devem ser enviados de cada cluster dinâmico para cada ocorrência, minimizando um custo composto por tempo de deslocamento (penalizando demora) e prioridade de risco (recompensando alocações para incêndios de maior risco). A formulação resultante caracteriza um Problema de Fluxo de Custo Mínimo (Minimum Cost Flow). Esse tipo de problema possui estrutura especial que permite sua resolução eficiente através de algoritmos clássicos da teoria de redes.

Dessa forma, foram utilizados dois modelos na construção final: um calcula o nível de risco de cada ocorrência a partir das informações ambientais do local em que o incêndio ocorre e alimenta o próximo, que faz o cálculo final do custo unitário de alocação.

**Conjuntos e parâmetros**

Os conjuntos que compõem o modelo são:

- Conjunto de clusters dinâmicos (agrupamentos de recursos por proximidade geográfica e tipo).
- Conjunto de tipos de recurso (brigadas, caminhões, aeronaves, etc).
- Conjunto de ocorrências de incêndio.

As variáveis de entrada ou parâmetros utilizados são:

- $S_{i,t}$ - Quantidade disponível do recurso tipo $t$ no cluster dinâmico $i$
- $dem_{j,t}$ - Demanda mínima do recurso tipo $t$ na ocorrência $j$
- $T_{i,j,t}$ - Tempo estimado de deslocamento (horas) do recurso tipo $t$ do cluster dinâmico $i$ até a ocorrência $j$
- $R_j$ - Nível de risco da ocorrência $j$ (escala 0 a 5). O cálculo segue o modelo FWI (Forest Fire Weather Index), desenvolvido pelo serviço florestal canadense (VAN WAGNER, 1987) e adotado em diversos países. O FWI combina temperatura, umidade do ar, velocidade do vento, dias sem chuva e histórico de incêndios da região para gerar uma pontuação de risco.

**Variável de decisão**

A variável de decisão do modelo é a quantidade (número) do recurso tipo $t$ enviada do cluster dinâmico $i$ para a ocorrência $j$:

$$x_{i,j,t} \geq 0$$

**Função objetivo**

A função objetivo global minimiza o custo total de todas as alocações:

$$\min Z = \sum_{i \in I} \sum_{j \in J} \sum_{t \in T} c_{i,j,t} \cdot x_{i,j,t}$$

É necessário definir também o custo unitário de alocação como:

$$c_{i,j,t} = \alpha \cdot \hat{T}_{i,j,t} + \beta \cdot (1 - \hat{R}_j)$$

Sendo:

- $\alpha \cdot \hat{T}_{i,j,t}$ : penalidade por tempo de deslocamento. Quanto maior o tempo normalizado, maior o custo. O peso $\alpha$ ajusta a importância relativa do tempo.
- $\beta \cdot (1 - \hat{R}_j)$ : penalidade por risco baixo. Como $\hat{R}_j$ varia de 0 a 1, o termo $(1 - \hat{R}_j)$ varia de 1 a 0. Ocorrências de alto risco (próximas a 1) recebem custo baixo, incentivando alocação prioritária.
- Os parâmetros $\alpha$ e $\beta$ são pesos de política operacional que ajustam a prioridade relativa entre tempo e risco.

Com isso, o sistema pode priorizar ocorrências de maior risco mesmo que estejam mais distantes, em vez de enviar recursos para focos menos críticos só porque estão perto.

**Restrições**

O modelo deve respeitar as seguintes restrições operacionais:

- Capacidade dos clusters dinâmicos: a quantidade total de recursos tipo $t$ enviados do cluster dinâmico $i$ para todas as ocorrências não pode exceder a quantidade disponível $S_{i,t}$. Nenhum cluster dinâmico pode enviar mais recursos do que possui agrupados.
- Atendimento mínimo da demanda: para cada ocorrência $j$ e cada tipo de recurso $t$, a quantidade total recebida de todos os clusters dinâmicos deve ser no mínimo igual à demanda mínima estabelecida. Toda ocorrência deve ser atendida adequadamente com os recursos necessários. Recursos excedentes podem permanecer ociosos ou serem direcionados a outras prioridades.
- Não negatividade: as variáveis de decisão não podem ser negativas. Uma quantidade negativa de recursos enviados não faz sentido do ponto de vista operacional.

### Representação do problema em grafo

Seja G = (V, E) um grafo com nós V e arestas E, no qual os vértices representam os clusters dinâmicos e as ocorrências de incêndio, e as arestas representam as rotas em potencial para alocação. Foi construído um grafo bipartido, ou seja, um grafo no qual seus vértices podem ser divididos em duas classes e suas arestas têm extremidades nas duas classes diferentes. Nesse caso, denota-se:

- Lado esquerdo: nós representando clusters dinâmicos, agrupados por proximidade geográfica e tipo de recurso. Por exemplo, "Cluster dinâmico de Brigadas região Norte", "Cluster dinâmico de Caminhões região Sul", etc. Cada cluster dinâmico tem capacidade igual à quantidade de recursos agrupados.
- Lado direito: nós representando ocorrências de incêndio, cada uma com sua demanda por tipo de recurso.
- Arestas: cada aresta conecta um cluster dinâmico a uma ocorrência possível, com peso representando o custo unitário $c_{i,j,t}$, que combina tempo de deslocamento e risco da ocorrência.

O grafo é direcionado e com pesos, já que o objetivo é minimizar o custo total. O agrupamento por proximidade permite considerar recursos que estão dispersos (em campo ou em trânsito) sem que o grafo fique grande demais. Se cada recurso fosse um nó separado, o grafo ficaria inviável em cenários com centenas de ativos.

<div align="center">

<p>Figura 2 - Representação do problema em grafo bipartido</p>

<img src="../artefatos/visao_geral.png" width="80%">

<p>Fonte: material produzido pelos autores (2026).</p>

</div>

### Algoritmos aplicados

Para resolver o problema de alocação de recursos via Fluxo de Custo Mínimo (MCNF) em grafo bipartido, foram selecionados dois algoritmos clássicos, sendo eles, Successive Shortest Path (SSP) e Network Simplex. Ambos buscam eficiência mas se diferem em abordagem e escalabilidade para o contexto de alocação de recursos, onde há focos simultâneos e recursos heterogêneos.

#### Algoritmo 1: Successive Shortest Path (SSP)

Algoritmo iterativo que constrói a solução ótima por otimizações locais sucessivas. Identificando o caminho mais curto para uma unidade de recurso, alocando-o e repetindo o processo até suprir todas as demandas.

Prós: Precisão com recursos heterogêneos e rastreabilidade total de rotas.
Contras: Lentidão com alto volume de fluxos (U grande) e demanda de cuidado com potenciais para evitar ciclos negativos.

#### Algoritmo 2: Network Simplex

Adaptação otimizada do Simplex para redes, otimizando via árvores geradoras básicas. Trabalha fluxos simultâneos por toda a rede, equilibrando custos sistemicamente em vez de caminhos individuais.

Prós: Rápido em grandes frotas; otimização global robusta.
Contras: Implementação complexa; rotas requerem pós-processamento.

Diante desse cenário, a escolha incidiu sobre o Network Simplex, pois ambos são robustos para MCNF, mas o Network Simplex foi escolhido para o escopo Suzano, visto que, a demanda de um grafo bipartido transporte é alta, e o Network Simplex é mais eficiente em grandes frotas.

Ele possui maior eficiência computacional, uma vez que resolve matriz global em menos iterações que SSP. Garante escalabilidade, sendo estável com múltiplas categorias/volumes de dados. Otimização global, garantindo custo mínimo absoluto (vs. incremental SSP) e conformidade output, com a matriz origem-destino direta para despacho COI.

## 2.2.2 Aplicação web

Como interface que permite a interação entre usuário e sistema, a aplicação web tem papel fundamental para a boa experiência do operador e do gerente em suas tarefas e objetivos principais, já descritos nas user stories da seção 2.1.2.

A aplicação foi desenvolvida seguindo arquitetura cliente-servidor, com separação entre camadas de apresentação, lógica de negócio e acesso a dados. O front-end foi responsável pela visualização das ocorrências, recomendações de alocação e indicadores operacionais, enquanto o back-end concentrou o processamento do modelo matemático e a orquestração das regras de negócio.

Entre as principais funcionalidades implementadas, destacam-se: (i) registro e acompanhamento de ocorrências de incêndio, (ii) visualização da disponibilidade e localização dos recursos, (iii) execução do algoritmo de recomendação de alocação e (iv) apresentação de métricas históricas para apoio à gestão.

Inicialmente, foi desenvolvido um protótipo de baixa fidelidade da interface do usuário. Conforme o Nielsen Norman Group, um protótipo de baixa fidelidade ou wireframe é uma possível interface que pode ser testada com usuários antes do desenvolvimento e implementação da solução final. Utilizar e testar wireframes permite identificar erros e problemas na experiência do usuário com rapidez e pouco custo, vantagens impossíveis no desenvolvimento da versão final do front-end.

<div align="center">

<p>Figura 3 - Wireframe da interface do operador</p>

<img src="../assets/wireframe.jpeg" width="80%">

<p>Fonte: material produzido pelos autores (2026).</p>

</div>

Depois, desenvolveu-se um protótipo de alta fidelidade, mais próximo da implementação final e com fluxos testáveis. O objetivo principal era entender o comportamento do sistema e de users em cenários realistas, a fim de descobrir possíveis dificuldades ao utilizar a solução.

<div align="center">

<p>Figura 4 - Protótipo de alta fidelidade da interface</p>

<img src="../assets/prototipo-alta.jpeg" width="80%">

<p>Fonte: material produzido pelos autores (2026).</p>

</div>

Após a validação com stakeholders, o desenvolvimento da interface foi feito com as ferramentas React e Next.js. React é um framework altamente utilizado para a construção de interfaces por facilitar a criação de componentes reutilizáveis e dinâmicos, enquanto o Next.js é um framework do React conhecido por facilitar o desenvolvimento de aplicações web com renderização server-side, roteamento de APIs e melhor performance em ambientes para escalabilidade.

<div align="center">
<p>Figura 5 - Interface final da aplicação web</p>
<img src="../assets/interface_final.png" width="80%">
<p>Fonte: material produzido pelos autores (2026).</p>
</div>

Assim, a interface foi construída com foco em usabilidade em cenários de alta pressão operacional, priorizando clareza visual, redução de carga cognitiva e rapidez na interpretação das recomendações geradas pelo modelo. Dessa forma, a aplicação web atua como a camada de operacionalização prática da modelagem matemática proposta.

## 2.3 Síntese da abordagem

Esta seção apresentou os materiais, métodos e decisões de modelagem adotados ao longo do desenvolvimento da solução. A combinação entre modelagem de domínio, entendimento centrado no usuário, formalização matemática do problema e implementação de uma aplicação web permitiu estruturar uma prova de conceito coerente com as necessidades operacionais do COI.

Ao transformar decisões tradicionalmente subjetivas em recomendações baseadas em dados e otimização, a abordagem proposta estabelece uma base consistente para evolução futura do sistema, incluindo calibração de parâmetros, incorporação de dados em tempo real e validação em ambiente operacional.

# 3. Trabalhos relacionados

Esta seção analisa criticamente cinco trabalhos relacionados que abordam aspectos relevantes para o projeto, incluindo paradigmas de gestão de incêndios, modelagem de alocação de recursos, índices de risco e algoritmos de otimização sob incerteza. Cada revisão destaca a contribuição específica do trabalho para o projeto, bem como suas limitações e implicações para a modelagem e implementação da solução proposta.

## 3.1 Metodologia da Revisão da Literatura

A revisão da literatura foi conduzida com o objetivo de identificar trabalhos que abordam a modelagem matemática e a otimização da alocação de recursos em redes, com aplicação em cenários de resposta a emergências, especialmente incêndios florestais. A estratégia de busca foi estruturada de forma sistemática, contemplando três etapas principais: definição das bases de dados, formulação das consultas (queries) e aplicação de critérios de seleção. As buscas foram realizadas nas plataformas Google Scholar e SciElo.

Essas bases foram escolhidas por sua abrangência multidisciplinar e por incluírem periódicos relevantes nas áreas de Pesquisa Operacional, Otimização e Engenharia. Além disso, foram realizadas consultas complementares em anais de congressos e periódicos especializados em otimização, teoria dos grafos ou biologia.

### 3.1.2 Estratégia de busca e escolha de artigos

As consultas foram estruturadas com operadores booleanos (AND) para restringir os resultados a trabalhos que combinassem modelagem em grafos e aplicações em emergência, e em alguns casos, emergências com incêndios. Além disso, foram feitas buscas com palavras chaves em inglês e português. Entre as principais queries utilizadas, destacam-se:

* "graph model" AND "emergency response"
* "network flow formulation" AND "disaster response"
* "resource allocation" AND "wildfire"
* "minimum cost flow"
* "MCF"
* "fire weather index"
* "wildfire management"
* "alocação de recursos usando grafos bipartidos"

Foram incluídos trabalhos que estivessem dentro de um dos 3 tópicos principais do projeto: modelagem matemática com definições formais de funções e restrições, estruturação de problemas com grafos e redes para alocação ou alocação de recursos em cenários de respostas de emergências. Por isso, foram excluídos trabalhos que abordassem apenas modelagem ambiental, meteorológica ou biológica sem aspectos de otimização ou sem relação com o contexto de emergências com incêndios florestais. Também foram priorizados artigos publicados a partir de 2021, visando incorporar abordagens recentes e atualizadas.

## 3.2 Revisão do trabalho relacionado 1: Improving wildfire management outcomes: shifting the paradigm of wildfire from simple to complex risk (Essen et al.)

&emsp;Essen et al. propõem uma crítica ao paradigma tradicional de gestão de incêndios, defendendo a transição de uma visão de "risco simples" para uma de "risco complexo" socioecológico. O trabalho é um artigo de revisão e análise teórica focado em políticas e práticas de governança. A hipótese central é que o foco excessivo em supressão técnica ignora a necessidade de coexistência com o fogo, o que acaba por aumentar o risco catastrófico a longo prazo. Os resultados identificam princípios para a gestão complexa, incluindo a pluralidade de conhecimento, equidade na distribuição de recursos e reequilíbrio entre prevenção e resposta.

&emsp;O diferencial é o questionamento do monopólio técnico dos especialistas, defendendo a legitimidade social como parte da eficácia do manejo. Como limitação, reconhece-se que abordagens de risco complexo são mais demoradas e exigem negociações intensas entre diversos atores. Este artigo oferece uma perspectiva crítica para o projeto, alertando que a definição dos pesos no modelo de risco deve considerar múltiplos sistemas de conhecimento para aumentar a eficácia real da resposta.

## 3.3 Revisão do trabalho relacionado 2: O Problema de Alocação de Pontos de Controle (Pedro Jorge de Abreu Figueredo)

&emsp;A tese de Figueredo formaliza e resolve o Problema de Alocação de Pontos de Controle Multi-período com Conflitos (PAPCMC), aplicado originalmente à gestão pandêmica, mas com estrutura generalizável para recursos móveis. Trata-se de uma tese de doutorado em Ciência da Computação que utiliza Programação Linear Inteira e heurísticas avançadas, como GRASP e ACO. A hipótese fundamental é que a decomposição do problema e o uso de relaxações lineares fortes permitem resolver instâncias de larga escala em tempos computacionais viáveis para operações reais. Como resultado, o modelo baseado em fluxo (BLP2) obteve soluções ótimas em 94,1% das instâncias, superando modelos baseados em conjuntos independentes. O diferencial reside na introdução de restrições explícitas de conflitos espaço-temporais e tempos de deslocamento entre períodos.

&emsp;A principal limitação é a degradação da performance em instâncias com alta densidade de conflitos no grafo de alocação. Há uma identidade estrutural direta com o projeto, pois a evolução da sua modelagem de variáveis binárias para um Problema de Fluxo de Custo Mínimo espelha exatamente a transição do modelo BLP1 para o BLP2 na tese.

## 3.4 Revisão do trabalho relacionado 3: Development and structure of the Canadian Forest Fire Weather Index System (Van Wagner)

&emsp;Van Wagner detalha o desenvolvimento do Sistema de Índice de Perigo de Incêndio Florestal Canadense (FWI), voltado para a quantificação do risco de incêndio com base em variáveis meteorológicas. A metodologia empregada é a de um relatório técnico descritivo fundamentado em décadas de experimentos de campo e modelagem física da umidade de combustíveis. O autor estabelece a hipótese de que o perigo de incêndio pode ser estimado universalmente através de leituras meteorológicas padrão, como temperatura, umidade, vento e chuva. Os resultados consolidaram-se em índices de umidade e comportamento do fogo, como o FFMC e o DMC, que se tornaram padrões internacionais.

&emsp;O grande diferencial do sistema é o uso de um tipo de combustível "padrão", permitindo uma escala de risco uniforme em vastas áreas geográficas. Entre as limitações, aponta-se a dependência de observações meteorológicas pontuais e a necessidade de calibrações para combustíveis que divergem do padrão estabelecido. Este artigo fornece a base científica para o "fator de risco" do projeto, oferecendo os componentes necessários para o modelo paramétrico que calcula a gravidade das ocorrências.

## 3.5 Revisão do trabalho relacionado 4: Fighting Wildfires under Uncertainty: A Sequential Resource Allocation Approach (Chan et al.)

&emsp;O trabalho de Chan et al. (2020) aborda a alocação sequencial de recursos para o combate a incêndios florestais em ambientes de incerteza, focando na coordenação entre drones de vigilância e unidades de combate. Esta pesquisa constitui um artigo técnico de proposição algorítmica que propõe o método Firefly, fundamentado em uma combinação de cobertura máxima de conjuntos para drones e problemas de mochila para bombeiros. A hipótese central é que a incerteza sobre a intensidade do fogo pode ser mitigada através da coleta eficiente de informações por drones antes do envio de recursos terrestres, permitindo decisões próximas do ideal mesmo sob escassez.

&emsp;Como resultados, os autores demonstraram que o algoritmo atinge entre 80% e 90% do desempenho de uma solução ótima offline utilizando poucos drones. O principal diferencial da proposta é o desacoplamento das tarefas de observação e extinção, o que reduz o espaço de busca combinatória e provê garantias teóricas de performance. Contudo, o modelo apresenta limitações quanto à sensibilidade à topologia do grafo das zonas e à variabilidade extrema da intensidade do fogo. Para o presente projeto, este estudo contribui ao demonstrar como a coleta ativa de dados pode alimentar dinamicamente os parâmetros de risco antes da fase de alocação por fluxo.

## 3.6 Revisão do trabalho relacionado 5: Graph Theory Applications in Optimizing Emergency Response Logistics (Ngartera et al.)

&emsp;Como próximo trabalho a ser apresentado, tem-se o de Ngartera et al. (2024), que investiga o uso da teoria dos grafos para otimizar a logística de resposta a emergências. Trata-se de um estudo técnico de simulação que utiliza grafos direcionados ponderados e o algoritmo de Dijkstra modificado para gerir rotas dinâmicas e distribuição de recursos. A hipótese central é que a modelagem sistemática de redes complexas permite recalibrar alocações em tempo real, mitigando os impactos de desastres sobre a população.

&emsp;Nota-se que o trabalho demonstra que a otimização de rotas e alocações via grafos reduz significativamente os tempos de resposta, os custos operacionais e melhora a taxa de utilização dos recursos. O diferencial reside na adaptação dinâmica da rede, que ajusta fluxos e rotas automaticamente frente a mudanças súbitas no ambiente, como bloqueios de vias ou novas demandas.

&emsp;Embora promissor, o estudo aponta limitações na escalabilidade para redes geográficas extensas e na dependência crítica de fluxos de dados heterogêneos para atualizações precisas em tempo real. Sendo assim, o trabalho possui relação direta com a modelagem do projeto FireOff, pois corrobora a eficácia da transição para um Problema de Fluxo de Custo Mínimo. Enquanto os autores aplicam a lógica em logística de emergência urbana, o presente projeto adapta essa estrutura para cenários florestais, reforçando que a inteligência na agregação de recursos otimiza a resposta operacional em crises.

## 3.7 Tabela Comparativa (Benchmark)

|                       | Trabalho 1                                              | Trabalho 2                                                                      | Trabalho 3                                  | Trabalho 4                                                            | Trabalho 5                                                                                                            | Projeto FireOff                         |
| --------------------- | ------------------------------------------------------- | ------------------------------------------------------------------------------- | ------------------------------------------- | --------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------- | --------------------------------------- |
| Autores               | Essen et al.                                            | Figueredo                                                                       | Van Wagner                                  | Chan et al.                                                           | Ngartera et al.                                                                                                       | Rodrigues D. D et al.                   |
| Ano                   | 2023                                                    | 2025                                                                            | 1987                                        | 2021                                                                  | 2024                                                                                                                  | 2026                                    |
| Tópico central        | crítica ao paradigma tradicional de gestão de incêndios | Problema de Alocação de Pontos de Controle Multi-período com Conflitos (PAPCMC) | Sistema de Índice de Perigo de Incêndio     | alocação sequencial de recursos para o combate a incêndios florestais | aplicação da teoria dos grafos e métodos de otimização para elevar a eficácia da logística em respostas a emergências | Alocação de recursos para incêndios     |
| Metodologia           | Artigo de revisão e análise teórica                     | Programação Linear Inteira (PLI)                                                | Relatório técnico descritivo                | Artigo técnico de proposição algorítmica                              | Simulação técnica baseada na teoria dos grafos                                                                        | Fluxo de custo mínimo paramétrico       |
| Problema relacionado  | Incêndios florestais                                    | Problemas de alocação                                                           | Incêndios florestais                        | Incêndios florestais                                                  | Grafos e redes                                                                                                        | Incêndios florestais                    |
| Resultados alcançados | Princípios para gestão de risco                         | 94,1% de soluções ótimas obtidas                                                | Sistema padronizado de perigo internacional | 80-95% do desempenho ótimo                                            | Redução nos tempos de resposta                                                                                        | -                                       |
| Contribuições         | Paradigma de risco complexo adaptativo                  | Formalização do problema PAPCMC                                                 | Estrutura matemática do sistema FWI         | Algoritmo Firefly para alocação                                       | Otimização da logística de emergência                                                                                 | Modelo de fluxo custo mínimo            |
| Limitações            | Implementação prática lenta e difícil                   | Degradação com alta densidade conflitos                                         | Leituras meteorológicas apenas do meio-dia  | Sensível à topologia do grafo                                         | Escalabilidade para redes muito extensas                                                                              | Dados desatualizados e pesos arbitrados |

# 4. Resultados
O algoritmo de otimização representa o núcleo técnico deste projeto e viabiliza a distribuição do fluxo mínimo entre clusters e ocorrências. Esta seção apresenta os resultados consolidados da Sprint 5 para os dois solvers implementados, Successive Shortest Path (SSP) e Network Simplex, incluindo validação de corretude, benchmarking e análise de desempenho.

Para garantir reprodutibilidade, os testes foram executados sobre instâncias geradas a partir de combinações controladas de clusters, incidentes e volume de fluxo. A comparação com a Google OR-Tools serviu como referência de otimalidade e permitiu confirmar que as soluções produzidas pelos algoritmos do projeto preservam o mesmo custo mínimo encontrado pelo solver de mercado.

O **Google OR-Tools** é uma biblioteca production-ready para otimização combinatória. No problema de Min-Cost Flow, a ferramenta usa abordagens consolidadas de custo escalado, sendo uma base confiável para validação das soluções produzidas.

## 4.1  Implementação e Estrutura de Classes
Esta subseção descreve as classes fundamentais desenvolvidas para a implementação dos algoritmos de otimização. Embora existam módulos compartilhados de alta relevância — como a classe DynamicResourceCluster.java, responsável pelo agrupamento dinâmico de recursos —, o foco desta análise recai sobre as classes que detêm a lógica central e os componentes críticos de execução do SSP e do Network Simplex.

A arquitetura foi projetada para garantir a modularidade, permitindo que componentes de infraestrutura (como o cluster de recursos) forneçam suporte consistente a ambas as implementações, enquanto as especificidades de cada técnica de fluxo de custo mínimo permanecem isoladas em suas respectivas classes core.

**Tabela 1: Descrição das Classes dos Algoritmos de Fluxo de Custo Mínimo**

| Algoritmo | Classe | Responsabilidade Técnica |
| :--- | :--- | :--- |
| **SSP** | `Dijkstra.java` | Motor de busca que localiza o caminho mais curto no grafo residual em cada iteração, utilizando potenciais de nós. |
| **SSP** | `SuccessiveShortestPathSolver.java` | Orquestrador principal que satura as demandas de suprimento enviando fluxo sucessivamente pelos menores caminhos. |
| **Network Simplex** | `NetworkSimplex.java` | Implementa o ciclo do Simplex para redes, gerenciando a base da árvore e a seleção de arcos de entrada. |
| **Network Simplex** | `TreeNodeData.java` | Armazena e atualiza as propriedades estruturais da árvore (pai, profundidade e ordem de visitação). |
| **Network Simplex** | `Cycle.java` | Identifica o ciclo formado na base, calcula o gargalo de capacidade e realiza o aumento do fluxo. |
| **Network Simplex** | `PivotResult.java` | Objeto de transferência que encapsula os resultados de cada operação de pivoteamento (troca de base). |

---

## 4.2. Metodologia e Métricas de Avaliação

Para garantir a reprodutibilidade dos benchmarks, os experimentos foram conduzidos sob as seguintes especificações:

* **Ambiente de Execução**: Java 21 (LTS) em ambiente macOS (Darwin 25.3.0), utilizando a JVM HotSpot 64-bit e automação via Maven Surefire Plugin 3.2.3.
* **Geração de Instâncias**: Foram testadas **640 instâncias** baseadas na malha geográfica do **Vale do Paraíba (SP)**, com semente de reprodutibilidade fixa.
* **Função de Custo**: O custo dos arcos foi calculado pela fórmula:
    $$c_{i,j,t} = \alpha \cdot \hat{T}_{i,j,t} + \beta \cdot (1 - \hat{R}_j)$$
    Onde $\hat{T}$ representa o tempo de deslocamento normalizado e $\hat{R}$ representa o nível de risco normalizado da ocorrência.

### Métricas Principais:
1.  **Tempo de Execução (ms)**: Essencial para validar a viabilidade em tempo real.
2.  **Custo Total do Fluxo**: Utilizado para validar a otimalidade (comparação com OR-Tools).
3.  **Desvio de Precisão**: Tolerância estabelecida em $10^{-4}$ para garantir equivalência matemática.

## 4.3 Benchmarking Consolidado

Para tornar a validação mais concreta, a instância de menor porte considerada nas medições combinou 10 clusters, 20 incidentes e fluxo total de 50 unidades. Nessa configuração, os dois algoritmos retornaram exatamente o mesmo custo ótimo da OR-Tools, enquanto o SSP apresentou menor tempo de execução por causa do baixo volume de fluxo.

A validação de corretude foi absoluta: em 100% das 640 instâncias, os algoritmos próprios atingiram o mesmo custo ótimo da Google OR-Tools. As tabelas abaixo consolidam o desempenho temporal médio e mostram como o comportamento muda conforme a rede cresce:

**Tabela 2: Tempo Médio vs. Estrutura da Rede (ms)**

| Dimensão | Valor | Network Simplex (ms) | SSP (ms) | OR-Tools (ms) |
| :--- | :--- | :--- | :--- | :--- |
| **Clusters** | 10 | 1,27 | 3,07 | 0,41 |
| | 100 | 36,10 | 16,22 | 2,92 |
| **Incidentes** | 20 | 1,15 | 0,99 | 0,39 |
| | 200 | 36,45 | 25,56 | 3,00 |

**Tabela 3: Tempo Médio vs. Volume de Fluxo (U)**

| Fluxo (U) | Network Simplex (ms) | SSP (ms) | OR-Tools (ms) |
| :--- | :--- | :--- | :--- |
| 50 | 10,69 | 1,65 | 0,65 |
| 500 | 14,58 | 12,93 | 1,90 |
| 1000 | 14,16 | 18,01 | 2,46 |


<div align="center">

**Figura 6 — Análise de desempenho computacional**

<img src="../assets/analise-desempenho-computacional.png" width="70%">

<p align="justify">
    À esquerda, o gráfico demonstra a escalabilidade dos algoritmos em relação ao número de clusters, evidenciando a eficiência do <b>SSP</b> em redes mais extensas. À direita, a análise de sensibilidade ao volume de fluxo (<b>u</b>) destaca a estabilidade do <b>Network Simplex</b> em cenários de alta demanda, contrastando com o crescimento linear característico do <b>SSP</b>. A biblioteca <b>Google OR-Tools</b> é utilizada como referência de desempenho (<i>baseline</i>).
</p>

*Fonte: Material produzido pelos autores (2026).*

</div>

## 4.4 Análise e Discussão

Nesta seção, os resultados são interpretados sob a ótica da complexidade algorítmica e da aplicabilidade prática no cenário logístico.

### 4.4.1 Fluxo de Análise: Successive Shortest Path (SSP)

O desempenho do SSP demonstrou dependência direta do volume de carga total ($U$). Como previsto teoricamente, o tempo cresce de forma aproximadamente linear com $U$, o que o torna mais competitivo em cenários de baixo fluxo. Na menor instância avaliada, o SSP respondeu em 1,65 ms, mantendo o mesmo custo ótimo da referência externa e confirmando sua utilidade para ajustes rápidos de despacho.

### 4.4.2 Fluxo de Análise: Network Simplex

O Network Simplex apresentou um comportamento orientado à topologia da rede:
* **Sensibilidade Estrutural**: O tempo de execução é afetado primordialmente pelo número de incidentes e clusters. O aumento para 36,45 ms nas instâncias maiores decorre do custo de atualização dos potenciais de nós e da busca de ciclos na árvore geradora a cada pivot.
* **Estabilidade de Carga**: O diferencial do Simplex reside na sua relativa independência em relação ao volume de fluxo. Mesmo quando o fluxo total cresce, o tempo permanece mais estável do que no SSP, tornando-o mais adequado para problemas de maior demanda volumétrica.

## 4.4.3 Identificação do Ponto de Equilíbrio (Crossover)
Para determinar a aplicabilidade prática de cada solver, identificou-se o ponto de transição onde um algoritmo supera o outro em eficiência.

<div align="center">

Figura 7 — Análise do ponto de equilíbrio (Crossover) entre Solvers


<img src="../assets/crossover_analise.png" width="65%">

<p align="justify">
O gráfico detalha a transição de eficiência entre as implementações. Observa-se que, para demandas menores, o <b>SSP</b> apresenta melhor tempo de resposta. A partir do aumento do volume de fluxo, a estabilidade do <b>Network Simplex</b> passa a torná-lo a solução mais robusta para operações de larga escala.
</p>

Fonte: Material produzido pelos autores (2026).

</div>

## 4.4.4 Considerações Finais e Aplicabilidade

Embora a Google OR-Tools permaneça como a referência absoluta de velocidade, as implementações desenvolvidas mostraram-se robustas e adequadas ao uso operacional. O fato de os dois algoritmos do projeto reproduzirem o mesmo custo ótimo em todas as 640 instâncias confirma a corretude da formulação e da implementação.

A leitura conjunta dos resultados permite adotar uma estratégia híbrida: o **SSP** é mais vantajoso em cenários de fluxo reduzido, enquanto o **Network Simplex** oferece melhor estabilidade quando a rede cresce. Essa combinação amplia a flexibilidade do motor de otimização e mantém o sistema alinhado às exigências do COI.


# 5. Conclusão final e discussão

O presente trabalho partiu da necessidade prática de apoiar a tomada de decisão no combate a incêndios florestais por meio de um processo de alocação de recursos mais rápido, objetivo e reprodutível. Ao longo do desenvolvimento, o problema foi formalizado como um problema de Fluxo de Custo Mínimo em grafo bipartido, integrando variáveis operacionais, tempo estimado de deslocamento e fator de risco das ocorrências em uma única estrutura de otimização. Essa modelagem permitiu substituir a decisão manual e subjetiva por uma estratégia computacional capaz de comparar simultaneamente criticidade, disponibilidade e custo logístico.

Os objetivos propostos foram alcançados de forma consistente. A solução construída representa adequadamente o domínio, incorpora uma lógica paramétrica de risco baseada em variáveis ambientais e operacionaliza a distribuição de recursos por meio de dois algoritmos clássicos de teoria dos grafos, o Successive Shortest Path e o Network Simplex. Além disso, a aplicação web desenvolvida complementa a camada algorítmica ao oferecer suporte à visualização, ao registro das ocorrências e ao acompanhamento da operação, o que fortalece o uso prático da proposta em um cenário de resposta emergencial.

Do ponto de vista quantitativo, os resultados obtidos indicam que a solução é tecnicamente robusta e adequada para uso em cenários operacionais reais. Nas 640 instâncias avaliadas, os dois algoritmos implementados alcançaram o mesmo custo ótimo da Google OR-Tools em 100% dos casos, o que valida a corretude da modelagem e da implementação. Em termos de desempenho, os tempos médios observados permaneceram em faixa compatível com tomada de decisão em tempo real, com picos próximos de 45 ms nos cenários mais exigentes. A análise adicional identificou um ponto de crossover em torno de 580 unidades de fluxo, a partir do qual o Network Simplex passa a apresentar comportamento mais estável para demandas volumétricas maiores, enquanto o SSP se mostra mais eficiente em cenários de fluxo reduzido. Essa característica abre espaço para uma estratégia híbrida de uso dos solvers, explorando o melhor de cada abordagem conforme o perfil da operação.

Além da validade matemática, o principal ganho do trabalho está na contribuição operacional. A solução reduz a dependência de julgamento humano em condições de alta pressão, melhora a rastreabilidade das decisões e cria uma base estruturada para justificar alocações com dados objetivos. Em um contexto de incêndios florestais, em que minutos podem representar grandes perdas ambientais, financeiras e logísticas, a capacidade de recomendar rapidamente recursos adequados para ocorrências prioritárias é um resultado relevante por si só.

Como continuidade natural do estudo, recomenda-se a evolução do modelo em quatro frentes principais. Primeiro, a incorporação de dados em tempo real de clima, relevo, rotas bloqueadas e disponibilidade operacional, para que o fator de risco e o custo de deslocamento reflitam o estado atual da operação. Segundo, a calibração dos pesos do modelo por meio de séries históricas, permitindo ajustar os parâmetros de tempo e risco com base em evidências empíricas. Terceiro, a expansão da modelagem para considerar incertezas, falhas de comunicação e mudanças dinâmicas na disponibilidade dos recursos, aproximando o sistema de cenários reais e adversos. Quarto, a validação em ambiente piloto com operadores do COI, de modo a medir impacto prático em indicadores como tempo médio de resposta, taxa de assertividade da alocação e utilização dos recursos.

Em síntese, conclui-se que a combinação entre modelagem matemática, grafos e desenvolvimento de software resultou em uma solução consistente, escalável e aplicável ao problema proposto. O trabalho demonstra que a otimização computacional pode atuar como instrumento decisivo para qualificar a resposta a incêndios florestais, oferecendo suporte objetivo à operação e estabelecendo uma base sólida para futuras melhorias técnicas e funcionais.

# 6. Referências bibliográficas

ESSEN, M. et al. Improving wildfire management outcomes: shifting the paradigm of wildfire from simple to complex risk. Journal of Environmental Policy & Management, v. 66, n. 5, p. 909-927, 2023. DOI: 10.1080/09640568.2021.2007861. Disponível em: https://www.tandfonline.com/doi/pdf/10.1080/09640568.2021.2007861. Acesso em: 19 fev. 2026.

FIGUEREDO, P. J. A. O problema de alocação de pontos de controle. 2025. 138 f. Tese (Doutorado em Ciência da Computação) - Universidade Federal do Ceará, Centro de Ciências, Programa de Pós-Graduação em Ciência da Computação, Fortaleza, 2025. Disponível em: https://repositorio.ufc.br/bitstream/riufc/83956/3/2025_tese_pjafigueredo.pdf. Acesso em: 20 fev. 2026.

NGARTERA, L.; NELIO, N.; NGARKODJE, N. Graph theory applications in optimizing emergency response logistics. Journal of Mathematics Research, v. 16, n. 4, p. 1-16, 2024. DOI: 10.5539/jmr.v16n4p1. Disponível em: https://ccsenet.org/journal/index.php/jmr/article/view/0/50585. Acesso em: 20 fev. 2026.

DYKES, T. Personas Make Users Memorable. Nielsen Norman Group, 23 out. 2025. Disponível em: https://www.nngroup.com/articles/persona/. Acesso em: 26 fev. 2026.

CHAN, H.; TRAN-THANH, L.; VISWANATHAN, N. Fighting wildfires under uncertainty: a sequential resource allocation approach. In: INTERNATIONAL JOINT CONFERENCE ON ARTIFICIAL INTELLIGENCE, 29., 2020, Yokohama. Proceedings [...]. [S. l.]: IJCAI, 2020. p. 4305-4311. Disponível em: https://www.ijcai.org/Proceedings/2020/0596.pdf. Acesso em: 23 fev. 2026.

VAN WAGNER, C. E. Development and structure of the Canadian Forest Fire Weather Index System. Ottawa: Canadian Forestry Service, 1987. 37 p. (Forestry Technical Report, 35). Disponível em: https://ostr-backend-prod.azure.cloud.nrcan-rncan.gc.ca/server/api/core/bitstreams/5a865686-e097-40df-abc0-65f54c6ff379/content. Acesso em: 9 mar. 2026.
