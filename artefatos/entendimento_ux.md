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
A realidade atual de Dilailson é marcada por riscos estratégicos que dificultam sua liderança:
* **Insegurança na Justificativa de Decisões:** Insegurança ao justificar decisões estratégicas baseadas apenas na experiência operacional.
* **Baixa Evidência Objetiva:** Dificuldade em demonstrar, com dados objetivos, que os recursos foram alocados da melhor forma possível.
* **Risco de Uso Ineficiente de Ativos:** Risco de uso ineficiente de ativos de alto custo (aeronaves, frota pesada).
* **Ausência de Critérios Padronizados:** Falta de critérios claros e padronizados para comparar decisões entre diferentes regiões.
* **Vulnerabilidade em Auditorias:** Vulnerabilidade em auditorias e prestação de contas à alta gestão.

#### **Necessidades e Objetivos Estratégicos**
Para que Dilailson desempenhe seu papel com excelência, a solução deve atender aos seguintes requisitos:
* **Visão Macro e Confiável:** Ter um panorama macro da situação dos incêndios.
* **Agilidade Visual:** Visualizar rapidamente o status das ocorrências, recursos alocados e quantidade de focos.
* **Análise Temporal:** Conseguir avaliar a eficiência operacional ao longo do tempo.
* **Sustentação de Decisões:** Ter dados sólidos que sustentem decisões estratégicas e prestação de contas.

#### **Proposta de Valor: Como a Solução Transforma sua Realidade**
O sistema baseado em algoritmos de recomendação de alocação impacta diretamente o cotidiano do gestor ao oferecer:
1.  **Acompanhamento via Dashboard:** Visão consolidada em tempo real por região, base e criticidade.
2.  **Distribuição de Recursos:** Visualização transparente de como os recursos estão distribuídos entre as bases e ocorrências.
3.  **Indicadores-Chave (KPIs):** Acesso a métricas de desempenho como tempo de resposta e uso de recursos terrestres e aéreos.
4.  **Padronização e Objetividade:** Garantia de que as decisões operacionais seguem critérios objetivos e padronizados por critérios claros.
5.  **Avaliação de Impacto:** Capacidade de avaliar impactos operacionais e estratégicos sem interferir no fluxo de trabalho da central.


---

### Persona: William do Santos

<img src="../assets/persona02.png" style="margin: auto;" width="1024px">

*Figura 2: William dos Santos — O estrategista operacional responsável pela detecção e despacho de recursos.*

William dos Santos é o elo vital entre a inteligência de dados e a ação tática imediata. Como **Operador da Central de Monitoramento**, ele atua no "olho do furacão", onde o tempo é a variável mais escassa. Sua responsabilidade é monitorar as ocorrências na área florestal da Suzano, detectar anomalias e coordenar a resposta inicial aos focos de incêndio. William não apenas observa telas; ele toma decisões que definem a agilidade do combate e a segurança das equipes de campo.


#### **Perfil e Comportamento Operacional**
William opera em um ambiente de alta carga cognitiva e estresse. Ele possui um profundo conhecimento técnico da geografia local, mas entende que, em situações de múltiplos focos, a intuição humana precisa de suporte tecnológico para não falhar. Ele busca precisão e, acima de tudo, **confiabilidade** nas ferramentas que utiliza, pois qualquer erro de cálculo na central pode resultar em atrasos fatais no deslocamento das brigadas.

#### **Análise de Pontos de Dor (Dores)**
A rotina de William é desafiada por obstáculos que comprometem o Tempo Médio de Resposta (TMR):
* **Alta Pressão:** Alta pressão para decidir rapidamente em cenários críticos.
* **Dificuldade de Avaliar Severidade e Disponibilidade:** Dificuldade de avaliar, ao mesmo tempo, a severidade do foco e a disponibilidade de recursos.
* **Risco de Sub/Superdimensionamento:** Risco de subdimensionar ou superdimensionar o envio de recursos.
* **Sobrecarga Cognitiva:** Sobrecarga cognitiva ao processar muitas variáveis simultâneas.
* **Dependência da Experiência Individual:** Dependência excessiva da experiência individual para decidir.

#### **Necessidades e Objetivos Táticos**
Para que William gerencie a central com maestria, ele precisa de:
* **Alocação Otimizada (Grafos):** Um sistema que processe o grafo de recursos e ocorrências, recomendando qual recurso enviar para cada foco com base em tempo estimado e custo.
* **Recomendação de Modal e Base:** Sugestões automáticas de qual base está mais apta a responder e qual tipo de veículo (caminhão ou aeronave) é ideal para a severidade detectada.
* **Ranking de Prioridade Objetiva:** Critérios claros e automatizados para triagem de ocorrências, focando na redução da área queimada e proteção de ativos valiosos.

#### **Proposta de Valor: Como a Solução Transforma sua Realidade**
A inteligência de alocação funciona como o "copiloto" tático de William:
1.  **Redução da Fadiga Decisória:** O sistema apresenta a alocação otimizada de recursos, permitindo que William foque na coordenação e comunicação com a equipe.
2.  **Assertividade no Despacho:** Ao cruzar dados de severidade com a disponibilidade de recursos, o sistema garante que o suporte enviado seja proporcional à necessidade real do foco.
3.  **Inteligência de Alocação:** Através da análise de critérios operacionais, a solução otimiza a distribuição de recursos, garantindo que William despache os meios mais adequados para cada situação.
4.  **Padronização Operacional:** Garante que, independente do nível de estresse, a resposta tática siga os protocolos de segurança e eficiência da Suzano.


---

### Persona: Suzana Carvalho

<img src="../assets/persona03.png" style="margin: auto;" width="1024px">


*Figura 3: Suzana Carvalho, brigadista florestal, representando a linha de frente impactada pela solução.*

Suzana Carvalho representa o braço operacional e a linha de frente do combate aos incêndios florestais. Como **Brigadista de Campo**, sua rotina envolve exposição direta a condições extremas e a necessidade de mobilidade rápida em terrenos complexos. Suzana é classificada como uma **"Persona de Impacto"**: ela não interage diretamente com o sistema, mas é a principal beneficiária da precisão das decisões tomadas na central. O valor da solução é materializado através da melhoria na qualidade da alocação de recursos definida pela central. Para Suzana, a eficiência do sistema não é medida em códigos, mas na garantia de que ela terá o suporte necessário para enfrentar as chamas com segurança.

#### **Perfil e Comportamento Operacional**
Suzana possui um perfil técnico voltado à execução e sobrevivência. Ela opera sob ordens diretas da central e sua confiança no comando é o que permite que ela avance em áreas críticas. Ela busca, acima de tudo, ter segurança de que a decisão de alocação feita pela central considerou corretamente a severidade do foco e o suporte necessário.

#### **Análise de Pontos de Dor (Dores)**
As dores de Suzana são riscos físicos reais gerados por falhas de planejamento:
* **Vulnerabilidade Logística:** Frequentemente recebe orientações que não consideram adequadamente a severidade real do incêndio, resultando em envio de reforços insuficientes ou inadequados para a magnitude do evento.
* **Exposição por Subestimativa:** Enfrenta riscos elevados quando a severidade de um foco é subestimada, chegando ao local sem o apoio aéreo ou reforços terrestres adequados para a magnitude do incêndio.
* **Incerteza sobre Suporte Disponível:** A falta de clareza sobre quais recursos chegarão simultaneamente à sua partida dificulta sua tomada de decisão no local, forçando a equipe a escolher entre um ataque arriscado ou um recuo estratégico.

#### **Necessidades e Objetivos de Campo**

Para que Suzana execute seu trabalho com segurança e eficiência, ela depende de:

* **Tempo de Resposta Otimizado (Ref. US03):** Alocação baseada em tempo estimado de chegada, garantindo que os recursos mais rápidos sejam priorizados.
* **Alocação Adequada de Recursos:** Garantia de que o poder de combate enviado (terra/ar) seja proporcional à severidade do incêndio desde o primeiro momento.
* **Confiabilidade na Instrução:** Informações claras e baseadas em dados reais que mantenham a integridade da equipe durante todo o combate.
* **Suporte Coordenado:** Que os recursos alinhados pela central cheguem para maximizar a eficácia do combate.

#### **Proposta de Valor: Como a Solução Transforma sua Realidade**
A solução funciona como um escudo tecnológico invisível para a linha de frente:
1.  **Alocação Otimizada:** O sistema recomenda a melhor combinação de recursos para cada foco, garantindo que o caminhão-pipa e suporte aéreo cheguem em quantidade adequada.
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