## 2. User Stories

As **User Stories** (Histórias de Usuário) são recursos fundamentais do UX Design (*User Experience Design*) que permitem analisar as interações entre o usuário e o produto. O objetivo é garantir que o desenvolvimento seja inteiramente focado na experiência do usuário final, simulando suas necessidades reais e as do cotidiano operacional da Suzano.

Para garantir a qualidade e a viabilidade técnica dessas necessidades, todas as **User Stories** foram validadas através do método **INVEST**. Esse processo de filtragem assegurou que cada requisito fosse escrito de forma independente, com valor de negócio claro e critérios que permitissem testes objetivos no algoritmo de grafos, evitando redundâncias e garantindo entregas ágeis.

Abaixo, apresentamos as User Stories divididas por nossas personas estratégicas e operacionais.

---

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