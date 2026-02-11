# Modelagem Matemática

&ensp;Este documento apresenta a modelagem matemática para o problema de otimização no atendimento a ocorrências de incêndio pelo COI. São detalhados o contexto operacional, os dados considerados na construção dos modelos, os objetivos da abordagem matemática e as principais variáveis e limitações do problema, fornecendo uma visão geral dos critérios e métodos utilizados na definição do processo de alocação de recursos.

## Sumário

- [1. Estrutura da Modelagem Matemática](#1-estrutura-da-modelagem-matemática)
  - [a) Contexto do Problema](#a-contexto-do-problema)
  - [b) Dados Disponíveis](#b-dados-disponíveis)
  - [c) Objetivo da Modelagem](#c-objetivo-da-modelagem)
  - [d) Tomada de Decisão](#d-tomada-de-decisão)
  - [e) Limitações do Problema](#e-limitações-do-problema)
  - [f) Observações sobre a Abordagem](#f-observações-sobre-a-abordagem)
- [Fontes](#fontes)

## 1. Estrutura da Modelagem Matemática

#### a) Contexto do Problema

&ensp;O problema de otimização do projeto está no processo de atendimento a ocorrências de incêndio recebidas pelo COI (Centro de Operações em Incêndios). Uma ocorrência pode envolver múltiplos focos ativos e exige decisões rápidas sobre como empregar os recursos disponíveis. O principal desafio é decidir quais recursos alocar, em que quantidade e para qual ocorrência, considerando que esses recursos são limitados e que diferentes cenários de incêndio demandam respostas diferentes.

#### b) Dados Disponíveis

&ensp;Após a análise da problemática, o grupo concluiu que a alocação direta de recursos a partir dos dados brutos da ocorrência não seria suficiente para representar adequadamente a complexidade do problema. Dessa forma, optou-se por introduzir um fator de risco como variável intermediária da modelagem.
&ensp;O fator de risco tem como função sintetizar informações ambientais, históricas e geográficas em uma única métrica, capaz de representar a gravidade da ocorrência. Essa abordagem traz ganhos importantes, pois permite padronizar a avaliação das situações, facilitar comparações entre ocorrências distintas e orientar decisões operacionais de forma mais consistente.
&ensp;Para o cálculo desse fator de risco, são utilizados os seguintes dados, que influenciam diretamente o comportamento e a severidade do incêndio:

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

&ensp;É importante ressaltar que, embora o COI disponha de parte dessas informações, optou-se por obtê-las via APIs externas no momento da análise. Essa abordagem garante que os dados utilizados estejam sempre atualizados e padronizados, além de permitir a integração com fontes especializadas, ampliando a capacidade analítica do sistema e proporcionando uma avaliação de risco mais precisa e fundamentada.

&ensp;Em relação à influência de cada variável no modelo, o grupo prevê um processo de análise de impacto e calibração dos pesos. Inicialmente, os pesos serão definidos com base em conhecimento de domínio e em análises exploratórias dos dados históricos disponíveis. À medida que o sistema acumular registros de ocorrências e resultados operacionais, esses pesos poderão ser ajustados, permitindo avaliar empiricamente o quanto cada variável contribui para o risco calculado.
&ensp;Essa abordagem possibilita que o fator de risco evolua ao longo do tempo, tornando-se mais representativo da realidade operacional da Suzano. Além de apoiar a tomada de decisão em tempo real, o fator de risco passa a atuar como um instrumento de análise histórica, permitindo a identificação de faixas críticas de risco e a melhoria contínua do modelo.
&ensp;Para o modelo de alocação de recursos, são considerados adicionalmente os seguintes dados:

- tipo de recurso (brigada, caminhão, veículo 4x4, aeronave, etc.)
- posição geográfica atual do recurso
- disponibilidade
- capacidade de atuação

&ensp;Esses dados, combinados com o fator de risco calculado, permitem avaliar quais recursos são mais adequados para cada situação.

#### c) Objetivo da Modelagem

&ensp;O objetivo da modelagem matemática é estruturar o problema por meio de dois modelos encadeados. O primeiro modelo calcula um fator de risco a partir de variáveis ambientais e históricas, utilizando pesos que representam o impacto relativo de cada variável. O segundo modelo utiliza esse fator de risco, juntamente com os dados dos recursos disponíveis, para otimizar a alocação de recursos, buscando reduzir o tempo de resposta, o custo operacional e a possibilidade de erro humano (seja por fadiga, troca de turno, entre outros), melhorando a efetividade do atendimento.

#### d) Tomada de Decisão

&ensp;As variáveis de decisão estão concentradas no modelo de alocação de recursos e representam as escolhas operacionais do problema. Entre elas estão:
- a quantidade de recursos de cada tipo a ser alocada para uma ocorrência;
- a seleção dos recursos específicos a serem utilizados;
- a priorização da alocação em cenários com múltiplas ocorrências simultâneas.

&ensp;Essas variáveis determinam como os recursos disponíveis serão distribuídos e influenciam diretamente a solução otimizada, impactando o tempo de resposta, o custo operacional e a efetividade do combate ao incêndio.

#### e) Limitações do Problema

&ensp;Uma limitação relevante da modelagem matemática está associada à qualidade e à atualização dos dados utilizados. Informações como a posição dos recursos, as condições ambientais e a intensidade do incêndio podem apresentar incertezas ou defasagens temporais. Além disso, o modelo adota simplificações necessárias para viabilizar o cálculo, não sendo capaz de representar com total precisão eventos imprevisíveis, como mudanças climáticas abruptas ou restrições operacionais em campo.

#### f) Observações sobre a Abordagem

&ensp;No projeto adotamos duas abordagens matemáticas distintas, escolhidas de acordo com a natureza de cada subproblema:

- O modelo de cálculo de risco é formulado como um modelo paramétrico, no qual as variáveis ambientais e históricas são combinadas por meio de pesos para gerar uma métrica sintética de risco. Em modelos paramétricos, “o modelo captura todas as informações sobre suas previsões dentro de um conjunto finito de parâmetros” e, em alguns casos, “os parâmetros são selecionados por meio de um processo de treinamento” ou podem ser escolhidos manualmente antes da análise dos dados (DataRobot). Essa definição reforça que a escolha dos pesos não é arbitrária, mas sim uma etapa metodológica do modelo: inicialmente eles são definidos com base em conhecimento de domínio e análise exploratória, e podem ser ajustados empiricamente à medida que mais dados de ocorrências são coletados.
- O modelo de alocação de recursos é representado por um grafo, porque envolve relações explícitas entre ocorrências, recursos e espaço geográfico. A estrutura em grafo permite modelar proximidade, disponibilidade e viabilidade de atendimento, além de tornar possível a aplicação de algoritmos de otimização baseados em grafos.

&ensp;Assim, a diferença entre as abordagens reflete a própria natureza dos problemas: o risco é uma variável latente que exige uma combinação ponderada de fatores, enquanto a alocação operacional lida com relações explícitas entre entidades e caminhos, que grafos representam de forma mais adequada. Ambos os modelos são matemáticos e se complementam dentro da solução proposta.

## Fontes

- DATAROBOT. What are parametric models? Disponível em: https://www.datarobot.com/blog/what-are-parametric-models/. Acesso em: 03 fev. 2026.
