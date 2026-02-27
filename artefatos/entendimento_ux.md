# Entendimento da experiência do usuário

## 1. Personas

As personas representam perfis típicos dos usuários e atores impactados pela solução. Elas ajudam a orientar as decisões do projeto ao explicitar objetivos, dores e necessidades que devem ser atendidos. Nesta entrega, consideramos tanto perfis que interagem com o sistema quanto perfis impactados pelas decisões da operação.

### Persona: Dilailson Ramon



<img src="../assets/persona01.jpg" style="margin: auto;" width="1024px">

*Figura 1: Representação visual do perfil e visão estratégica do Gestor Executivo Dilailson Ramon.*

Dilailson Ramon, 38 anos, natural de Mato Grosso do Sul, ocupa a posição de **Gestor Executivo** na Suzano. Seu papel é fundamental para a governança da empresa: ele é o responsável final por acompanhar a performance operacional e garantir que os ativos (frotas, aeronaves e equipes) sejam utilizados de forma eficiente para proteger o patrimônio florestal. Dilailson não participa do combate direto ao fogo, mas é quem responde estrategicamente pelos resultados da operação perante os níveis mais altos da organização.
#### **Perfil e Comportamento Operacional**
Dilailson atua em um nível de alta gestão, o que significa que ele precisa de informações de forma pontual e, frequentemente, em situações de mobilidade. Sua frase guia, **"Eu não preciso decidir como combater o incêndio, mas preciso saber que a decisão foi a melhor possível"**, resume sua necessidade de confiança no sistema. Ele busca compreender rapidamente a situação geral para validar ações já executadas e garantir que os recursos da companhia não estejam sendo desperdiçados.

#### **Análise de Pontos de Dor (Dores)**
A realidade atual de Dilailson é marcada por obstáculos informacionais que dificultam sua liderança estratégica:
* **Baixa Visibilidade Consolidada:** Sofre com a falta de uma visão clara e consolidada da operação em tempo real.
* **Dependência de Fragmentos:** Sua tomada de decisão é prejudicada por informações fragmentadas que chegam via rádio, mensagens ou relatórios manuais.
* **Dificuldade de Avaliação de Ativos:** É um desafio constante avaliar se os recursos estão sendo usados da melhor forma possível.
* **Falta de Padronização:** Identifica pouca padronização nos critérios de decisão entre diferentes operadores e regiões.
* **Ausência de Indicadores Claros:** Carece de métricas objetivas para justificar decisões estratégicas, investimentos e prestar contas.

#### **Necessidades e Objetivos Estratégicos**
Para que Dilailson desempenhe seu papel com excelência, a solução deve atender aos seguintes requisitos:
* **Visão Macro e Confiável:** Ter um panorama macro da situação dos incêndios.
* **Agilidade Visual:** Visualizar rapidamente o status das ocorrências, recursos alocados e quantidade de focos.
* **Análise Temporal:** Conseguir avaliar a eficiência operacional ao longo do tempo.
* **Sustentação de Decisões:** Ter dados sólidos que sustentem decisões estratégicas e prestação de contas.

#### **Proposta de Valor: Como a Solução Transforma sua Realidade**
O sistema baseado em algoritmos de monitoramento centralizado impacta diretamente o cotidiano do gestor ao oferecer:
1.  **Acompanhamento via Dashboard:** Visão consolidada em tempo real por região, base e criticidade.
2.  **Distribuição de Recursos:** Visualização transparente de como os recursos estão distribuídos entre as bases e ocorrências.
3.  **Indicadores-Chave (KPIs):** Acesso a métricas de desempenho como tempo de resposta e uso de recursos terrestres e aéreos.
4.  **Padronização e Objetividade:** Garantia de que as decisões operacionais seguem critérios objetivos e padronizados por regras e pesos claros.
5.  **Avaliação de Impacto:** Capacidade de avaliar impactos operacionais e estratégicos sem interferir no fluxo de trabalho da central.


---

### Persona: William do Santos

<img src="../assets/persona02.jpg" style="margin: auto;" width="1024px">

*Figura 2: William dos Santos — O estrategista operacional responsável pela detecção e despacho de recursos.*

William dos Santos é o elo vital entre a inteligência de dados e a ação tática imediata. Como **Operador da Central de Monitoramento**, ele atua no "olho do furacão", onde o tempo é a variável mais escassa. Sua responsabilidade é monitorar a malha florestal da Suzano, detectar anomalias e coordenar a resposta inicial aos focos de incêndio. William não apenas observa telas; ele toma decisões que definem a agilidade do combate e a segurança das equipes de campo.


#### **Perfil e Comportamento Operacional**
William opera em um ambiente de alta carga cognitiva e estresse. Ele possui um profundo conhecimento técnico da geografia local, mas entende que, em situações de múltiplos focos, a intuição humana precisa de suporte tecnológico para não falhar. Ele busca precisão e, acima de tudo, **confiabilidade** nas ferramentas que utiliza, pois qualquer erro de cálculo na central pode resultar em atrasos fatais no deslocamento das brigadas.

#### **Análise de Pontos de Dor (Dores)**
A rotina de William é desafiada por obstáculos que comprometem o Tempo Médio de Resposta (TMR):
* **Sobrecarga em Situações Críticas:** Em momentos de crise, a necessidade de processar dezenas de variáveis simultâneas (vento, umidade, proximidade de ativos) gera o risco de paralisia por análise ou decisões subjetivas.
* **Incerteza na Alocação de Recursos:** Frequentemente enfrenta o dilema de decidir entre o envio de uma equipe terrestre ou o acionamento de suporte aéreo sem ter dados concretos sobre a severidade real do foco.
* **Pontos Cegos Logísticos:** A dependência de atualizações manuais sobre o status das estradas e o deslocamento das equipes gera incerteza sobre qual recurso realmente chegará primeiro ao local.
* **Complexidade na Priorização:** Quando surgem focos simultâneos, a pressão para decidir qual incêndio "combater primeiro" é imensa, especialmente quando há risco de atingir áreas de preservação ambiental.

#### **Necessidades e Objetivos Táticos**
Para que William gerencie a central com maestria, ele precisa de:
* **Alocação Otimizada (Grafos):** Um sistema que processe o grafo de recursos e ocorrências, recomendando qual recurso enviar para cada foco com base em tempo estimado e custo.
* **Recomendação de Modal e Base:** Sugestões automáticas de qual base está mais apta a responder e qual tipo de veículo (caminhão ou aeronave) é ideal para a severidade detectada.
* **Ranking de Prioridade Objetiva:** Critérios claros e automatizados para triagem de ocorrências, focando na redução da área queimada e proteção de ativos valiosos.

#### **Proposta de Valor: Como a Solução Transforma sua Realidade**
O algoritmo de grafos e a inteligência de alocação funcionam como o "copiloto" tático de William:
1.  **Redução da Fadiga Decisória:** O sistema apresenta a melhor opção de alocação de recursos, permitindo que William foque na coordenação e comunicação com a equipe.
2.  **Assertividade no Despacho:** Ao cruzar dados de severidade com a malha de recursos, o sistema garante que o suporte enviado seja proporcional à necessidade real do foco.
3.  **Inteligência Geográfica:** Através do processamento de pesos e arestas no grafo, a solução evita que William envie equipes para caminhos obstruídos ou ineficientes.
4.  **Padronização Operacional:** Garante que, independente do nível de estresse, a resposta tática siga os protocolos de segurança e eficiência da Suzano.


---

### Persona: Suzana Carvalho

<img src="../assets/persona03.jpg" style="margin: auto;" width="1024px">


*Figura 3: Suzana Carvalho, brigadista florestal, representando a linha de frente impactada pela solução.*

Suzana Carvalho representa o braço operacional e a linha de frente do combate aos incêndios florestais. Como **Brigadista de Campo**, sua rotina envolve exposição direta a condições extremas e a necessidade de mobilidade rápida em terrenos complexos. Suzana é classificada como uma **"Persona de Impacto"**: embora ela não manipule os parâmetros do algoritmo, ela é a principal beneficiária da precisão das decisões tomadas na central. Para Suzana, a eficiência do sistema não é medida em códigos, mas na garantia de que ela terá o suporte adequado e proporcional à gravidade do foco para enfrentar as chamas.

#### **Perfil e Comportamento Operacional**
Suzana possui um perfil técnico voltado à execução e sobrevivência. Ela opera sob ordens diretas da central e sua confiança no comando é o que permite que ela avance em áreas críticas. Ela busca, acima de tudo, **previsibilidade**: saber que o caminhão vai passar pela estrada indicada e que o avião-pipa chegará no momento em que o fogo atingir o pico de severidade.

#### **Análise de Pontos de Dor (Dores)**
As dores de Suzana são riscos físicos reais gerados por falhas de planejamento:
* **Vulnerabilidade Logística:** Frequentemente recebe orientações de trajetos que não consideram as limitações de veículos pesados, resultando em atoleiros ou necessidade de manobras arriscadas em vias estreitas.
* **Exposição por Subestimativa:** Enfrenta riscos elevados quando a severidade de um foco é subestimada, chegando ao local sem o apoio aéreo ou reforços terrestres adequados para a magnitude do incêndio.
* **Incerteza Tática:** A falta de uma estimativa precisa de chegada (ETA) de recursos adicionais dificulta sua tomada de decisão no local, forçando a equipe a escolher entre um ataque arriscado ou um recuo estratégico.

#### **Necessidades e Objetivos de Campo**
Para que Suzana execute seu trabalho com segurança e eficiência, ela depende de:
* **Tempo de Resposta Otimizado (Ref. US03):** Alocação baseada em tempo estimado de chegada, garantindo que os recursos mais rápidos sejam priorizados.
* **Suporte Dimensionado (Ref. US04):** Garantia de que o poder de combate enviado (terra/ar) seja proporcional à severidade do incêndio desde o primeiro momento.
* **Confiabilidade na Instrução:** Informações claras e baseadas em dados reais que mantenham a integridade da equipe durante todo o combate.

#### **Proposta de Valor: Como a Solução Transforma sua Realidade**
A solução funciona como um escudo tecnológico invisível para a linha de frente:
1.  **Alocação Inteligente:** O algoritmo de otimização recomenda os recursos mais adequados para cada ocorrência, considerando tempo de chegada e gravidade do foco.
2.  **Proteção Preventiva:** Ao automatizar a recomendação de aeronaves para focos críticos, o sistema garante que Suzana nunca enfrente um incêndio de alta severidade desamparada.
3.  **Dimensionamento Adequado:** O suporte enviado é proporcional à gravidade do foco, evitando que a equipe chegue sem recursos suficientes.
4.  **Feedback de Campo:** O sucesso das alocações recomendadas é validado por ela, criando um ciclo onde a experiência humana de campo ajuda a ajustar os parâmetros do modelo para futuras operações.



---

## 2. User Stories

As **User Stories** (Histórias de Usuário) são recursos fundamentais do UX Design (*User Experience Design*) que permitem analisar as interações entre o usuário e o produto. O objetivo é garantir que o desenvolvimento seja inteiramente focado na experiência do usuário final, simulando suas necessidades reais e as do cotidiano operacional da Suzano.

Para garantir a qualidade e a viabilidade técnica dessas necessidades, todas as **User Stories** foram validadas através do método **INVEST**. Esse processo de filtragem assegurou que cada requisito fosse escrito de forma independente, com valor de negócio claro e critérios que permitissem testes objetivos no algoritmo de grafos, evitando redundâncias e garantindo entregas ágeis.

Abaixo, apresentamos as User Stories divididas por nossas personas estratégicas e operacionais.

#### **Persona: Dilailson Ramon**
**Papel:** Gestor Executivo  
**Objetivo:** Visibilidade estratégica, eficiência financeira e prestação de contas.

| ID | Descrição da História (User Story) | Critérios de Aceite | Indicador de Sucesso (KPI) |
| :--- | :--- | :--- | :--- |
| **US01** | **Como** gestor executivo, **quero** visualizar a alocação de todos os recursos em tempo real, **para** avaliar a eficiência do uso da frota e ativos. | • Listar recursos vinculados a IDs de ocorrência.<br>• Identificar status (em combate/em base).<br>• Exibir percentual de uso da frota total. | **Taxa de Ociosidade:** Reduzir o tempo de recursos de alto custo parados sem justificativa. |
| **US02** | **Como** gestor executivo, **quero** consultar dados históricos e decisões do algoritmo, **para** justificar investimentos e auditar resultados estratégicos. | • Gerar logs de recomendações do algoritmo.<br>• Exportar relatórios por período (mensal/anual).<br>• Comparar sugestão do sistema vs. decisão real. | **ROI de Prevenção:** Comprovar a redução de custos operacionais via inteligência de dados. |

---

#### **Persona: William Santos**
**Papel:** Gestor de Monitoramento  
**Objetivo:** Agilidade tática, otimização de alocação e eficiência operacional.

| ID | Descrição da História (User Story) | Critérios de Aceite | Indicador de Sucesso (KPI) |
| :--- | :--- | :--- | :--- |
| **US03** | **Como** gestor de monitoramento, **quero** visualizar a lista de ocorrências não atendidas ordenadas por prioridade, **para** identificar rapidamente quais focos precisam de atenção imediata. | • Exibir lista com: ID, localização (estado/fazenda), nível de severidade e tempo de atividade.<br>• Ordenar por nível de severidade (maior primeiro).<br>• Destacar visualmente ocorrências críticas (nível 4 e 5). | **TMR:** Redução no Tempo Médio de Resposta ao foco de incêndio. |
| **US04** | **Como** gestor de monitoramento, **quero** ver os recursos sugeridos pelo sistema para cada ocorrência, **para** agilizar o despacho com a combinação adequada de equipamentos. | • Exibir sugestão no formato: "Nx Tipo" (ex: "1x Aeronave, 2x Caminhões, 1x 4x4").<br>• Mostrar bases sugeridas para cada recurso.<br>• Permitir aceitar ou ajustar a sugestão antes de confirmar. | **Assertividade:** Reduzir necessidade de reforços extras após início do combate. |
| **US05** | **Como** gestor de monitoramento, **quero** visualizar o nível de severidade de cada ocorrência em uma escala visual de 1 a 5, **para** priorizar o atendimento das mais críticas. | • Exibir nível de severidade com indicador visual (cores: verde → amarelo → laranja → vermelho → vermelho escuro).<br>• Calcular severidade com base em variáveis ambientais (vento, umidade, temperatura, bioma).<br>• Atualizar automaticamente quando condições mudarem. | **Área Preservada:** Menor perda de hectares em incidentes simultâneos. |
| **US06** | **Como** gestor de monitoramento, **quero** visualizar no mapa os focos ativos e os recursos disponíveis, **para** ter uma visão geográfica da situação operacional. | • Exibir focos no mapa com ícones coloridos por nível de severidade.<br>• Mostrar bases com recursos disponíveis (aviões, helicópteros, caminhões, 4x4).<br>• Permitir filtrar por camadas: focos, recursos disponíveis, recursos em uso. | **Disponibilidade:** Garantir visibilidade do inventário para decisões rápidas. |
| **US07** | **Como** gestor de monitoramento, **quero** acompanhar o status das ocorrências em um quadro Kanban, **para** ter visão clara do fluxo de atendimento. | • Organizar ocorrências em colunas: Pendentes, Em andamento, Finalizadas.<br>• Exibir cards com: nível, ID, localização e recursos sugeridos.<br>• Permitir alternar entre visualização em quadro e lista. | **Fluxo Operacional:** Acompanhar progressão das ocorrências em tempo real. |

---

#### **Persona de Impacto: Suzana Carvalho**

Embora Suzana seja a usuária final da informação, ela é classificada como uma **Persona de Impacto**. Devido ao escopo do projeto estar concentrado na inteligência de *back-end* (otimização de alocação e lógica de decisão), ela não interage diretamente com a interface do software.

No entanto, o valor do projeto é materializado através da eficácia do seu trabalho:

* **Dimensionamento Adequado (Ref. US04):** O sistema sugere a combinação correta de recursos (aeronaves, caminhões, 4x4) para cada ocorrência, evitando que a equipe chegue a um incêndio de alta intensidade sem equipamento suficiente.
* **Priorização Objetiva (Ref. US03 e US05):** A lista de ocorrências ordenada por severidade e o indicador visual de risco garantem que focos críticos recebam atenção primeiro, direcionando as brigadas para onde são mais necessárias.
* **Confiança no Comando:** A padronização das sugestões de alocação aumenta a confiabilidade das instruções recebidas via rádio pela central de monitoramento.

> O sucesso das alocações recomendadas pode ser validado pelo feedback de campo, criando um ciclo de melhoria contínua nos parâmetros do modelo.
---