# Entendimento da experiência do usuário

## 1. Personas

Este projeto desenvolve um sistema de recomendação para otimizar a alocação de recursos (bases, caminhões e aeronaves) às ocorrências de incêndio florestal. A solução busca minimizar custo operacional e maximizar eficiência, considerando severidade do foco, disponibilidade de recursos, restrições operacionais e múltiplas ocorrências simultâneas.

As personas abaixo representam os principais perfis impactados pelo sistema: usuários diretos (operadores da central) e usuários indiretos (gestores e equipe de campo), alinhados ao escopo definido no TAPI.

### Persona: Dilailson Ramon

<img src="../assets/persona01.png" style="margin: auto;" width="1024px">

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

<img src="../assets/persona02.png" style="margin: auto;" width="1024px">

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
* **Recomendação de Modal e Base:** Sugestões automáticas de qual base está mais apta a responder e qual tipo de veículo (caminhão ou aeronave) é ideal para a severidade detectada.
* **Ranking de Prioridade Objetiva:** Critérios claros e automatizados para triagem de ocorrências, focando na redução da área queimada e proteção de ativos valiosos.

#### **Proposta de Valor: Como a Solução Transforma sua Realidade**
A inteligência de alocação funciona como o "copiloto" tático de William:
1.  **Redução da Fadiga Decisória:** O sistema apresenta a melhor opção de recurso, permitindo que William foque na coordenação e comunicação com a equipe.
2.  **Assertividade no Despacho:** Ao cruzar dados de severidade com a malha de recursos, o sistema garante que o suporte enviado seja proporcional à necessidade real do foco.
3.  **Inteligência de Alocação:** Através da análise de pesos operacionais, a solução otimiza a distribuição de recursos, garantindo que William despache os meios mais adequados para cada situação.
4.  **Padronização Operacional:** Garante que, independente do nível de estresse, a resposta tática siga os protocolos de segurança e eficiência da Suzano.


---

### Persona: Suzana Carvalho

<img src="../assets/persona03.png" style="margin: auto;" width="1024px">


*Figura 3: Suzana Carvalho, brigadista florestal, representando a linha de frente impactada pela solução.*

Suzana Carvalho representa o braço operacional e a linha de frente do combate aos incêndios florestais. Como **Brigadista de Campo**, sua rotina envolve exposição direta a condições extremas e a necessidade de mobilidade rápida em terrenos complexos. Suzana é classificada como uma **"Persona de Impacto"**: ela não interage diretamente com o sistema, mas é a principal beneficiária da precisão das decisões tomadas na central. O valor da solução é materializado através da melhoria na qualidade da alocação de recursos definida pela central. Para Suzana, a eficiência do sistema não é medida em códigos, mas na garantia de que ela terá o suporte necessário para enfrentar as chamas com segurança.

#### **Perfil e Comportamento Operacional**
Suzana possui um perfil técnico voltado à execução e sobrevivência. Ela opera sob ordens diretas da central e sua confiança no comando é o que permite que ela avance em áreas críticas. Ela busca, acima de tudo, **previsibilidade**: saber que o caminhão vai passar pela estrada indicada e que o avião-pipa chegará no momento em que o fogo atingir o pico de severidade.

#### **Análise de Pontos de Dor (Dores)**
As dores de Suzana são riscos físicos reais gerados por falhas de planejamento:
* **Vulnerabilidade Logística:** Frequentemente recebe orientações que não consideram adequadamente a severidade real do incêndio, resultando em envio de reforços insuficientes ou inadequados para a magnitude do evento.
* **Exposição por Subestimativa:** Enfrenta riscos elevados quando a severidade de um foco é subestimada, chegando ao local sem o apoio aéreo ou reforços terrestres adequados para a magnitude do incêndio.
* **Incerteza sobre Suporte Disponível:** A falta de clareza sobre quais recursos chegarão simultaneamente à sua partida dificulta sua tomada de decisão no local, forçando a equipe a escolher entre um ataque arriscado ou um recuo estratégico.

#### **Necessidades e Objetivos de Campo**
Para que Suzana execute seu trabalho com segurança e eficiência, ela depende de:
* **Alocação Adequada de Recursos (Ref. US04):** Garantia de que o poder de combate enviado (terra/ar) seja proporcional à severidade do incêndio desde o primeiro momento.
* **Confiabilidade na Instrução:** Informações claras e baseadas em dados reais que mantenham a integridade da equipe durante todo o combate.
* **Suporte Coordenado:** Que os recursos alinhados pela central cheguem com timing coordenado para maximizar a eficácia do combate.

#### **Proposta de Valor: Como a Solução Transforma sua Realidade**
A solução funciona como um escudo tecnológico invisível para a linha de frente:
1.  **Alocação Otimizada:** O sistema recomenda a melhor combinação de recursos para cada foco, garantindo que o caminhão-pipa e suporte aéreo cheguem com timing coordenado e em quantidade adequada.
2.  **Proteção Preventiva:** Ao automatizar a recomendação de aeronaves para focos críticos, o sistema garante que Suzana nunca enfrente um incêndio de alta severidade desamparada.
3.  **Preservação da Equipe:** Melhor alocação de recursos resulta em operações mais eficientes e seguras, elevando o padrão de segurança operacional.
4.  **Feedback de Campo:** O feedback da equipe de Suzana sobre o sucesso da alocação de recursos é validado, criando um ciclo onde a experiência humana de campo ajuda a refinar os critérios de recomendação para futuras operações.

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
**Objetivo:** Agilidade tática, otimização de rotas e segurança operacional.

| ID | Descrição da História (User Story) | Critérios de Aceite | Indicador de Sucesso (KPI) |
| :--- | :--- | :--- | :--- |
| **US03** | **Como** gestor, **quero** que o algoritmo calcule a rota mais rápida no grafo, **para** fornecer um caminho preciso e seguro à equipe de campo. | • Processar pesos das vias (distância/qualidade).<br>• Contornar nós (vias) marcados como obstruídos. | **TMR:** Redução no Tempo Médio de Resposta ao foco de incêndio. |
| **US04** | **Como** gestor, **quero** recomendações de modais (avião/caminhão) baseadas na severidade, **para** garantir suporte adequado à brigada. | • Cruzar severidade do foco vs. raio de alcance.<br>• Indicar qual recurso deve ser priorizado. | **Assertividade:** Reduzir a necessidade de reforços extras após o início do combate. |
| **US05** | **Como** gestor, **quero** que o algoritmo classifique a ordem de atendimento em múltiplos focos, **para** proteger áreas críticas primeiro. | • Ranking por variáveis de vento, clima e bioma.<br>• Priorizar áreas de preservação ambiental. | **Área Preservada:** Menor perda de hectares em incidentes simultâneos. |
| **US06** | **Como** gestor, **quero** recomendações de alocação baseadas na demanda total, **para** não desfalcar regiões sensíveis. | • Analisar inventário de frota em tempo real.<br>• Validar distribuição geográfica dos recursos. | **Disponibilidade:** Manter reservas estratégicas para novas emergências. |

---

#### **Persona de Impacto: Suzana Carvalho**
Embora Suzana seja a usuária final da informação, ela é classificada como uma **Persona de Impacto**. Devido ao escopo do projeto estar concentrado na inteligência de *back-end* (processamento de grafos e lógica de decisão), ela não interage diretamente com a interface do software. 

No entanto, o valor do projeto é materializado através da segurança e eficácia do seu trabalho:

* **Segurança na Navegação (Ref. US03):** O algoritmo de grafos evita que Suzana e sua equipe entrem em vias sem saída ou estradas onde o caminhão-pipa não conseguiria manobrar, reduzindo o risco de ficarem encurralados pelo fogo.
* **Eficiência no Combate (Ref. US04):** Ao garantir que o suporte (aéreo ou terrestre) seja enviado simultaneamente à sua partida, o sistema evita que Suzana chegue a um foco de alta intensidade e tenha que recuar por falta de recursos, protegendo sua integridade física.
* **Confiança no Comando:** A precisão das recomendações geradas pelo sistema aumenta a confiança da equipe de campo nas instruções recebidas via rádio pela central de monitoramento.

> O sucesso das rotas e alocações calculadas pelo algoritmo é validado pelo feedback de campo da Suzana, criando um ciclo de melhoria contínua nos pesos das arestas (vias) do nosso grafo florestal.

---