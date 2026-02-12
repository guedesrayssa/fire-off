# ARTEFATO DE NEGÓCIOS - Entendimento do Negócio

Este documento consolida o entendimento do contexto de negócio da Suzano S.A., do problema operacional de resposta a incêndios e da solução proposta, sempre ancorado no projeto.

## Sumário

1. [Contexto da Indústria + Análise das 5 Forças de Porter](#1-contexto-da-indústria--análise-das-5-forças-de-porter)
2. [Análise SWOT](#2-análise-swot)
3. [Descrição da Solução](#3-descrição-da-solução)
4. [Value Proposition Canvas](#4-value-proposition-canvas)
5. [Matriz de Riscos](#5-matriz-de-riscos)

## 1. Contexto da Indústria + Análise das 5 Forças de Porter

### **1.1 Contexto da Indústria Florestal**

&ensp;A indústria florestal e de celulose é caracterizada por um modelo de produção verticalizado de grande escala, com áreas de silvicultura com plantas de grande produtividade (Suzano: eucalipto), ciclos longos (eucalipto: são 7 anos do plantio à colheita) e CAPEX elevado. Esse conjunto torna a proteção dos ativos florestais um elemento central para a viabilidade econômica da operação ao longo do tempo.

&ensp;O Brasil está classificado em 7º lugar entre os maiores produtores de madeira do planeta. Essa commodity é a base para cadeias essenciais, garantindo a produção de papel, itens de higiene pessoal e embalagens sustentáveis que atualmente estão sendo impulsionados por medidas regulatórias no uso do plástico para produtos de uso único e por metas corporativas de redução de resíduos e emissões. Nesse cenário, a celulose passou a ser vista como uma alternativa mais alinhada a agendas de sustentabilidade.

&ensp;A Suzano se insere nesse contexto como a maior produtora mundial de celulose de mercado de fibra curta, o que lhe garante vantagens claras em escala, estrutura de custos e eficiência operacional em comparação aos principais concorrentes internacionais. A empresa também atua de forma relevante no segmento de celulose fluff, utilizada em fraldas e absorventes. Essa escala permite diluir custos florestais, industriais e logísticos ao longo da cadeia produtiva, ajudando a sustentar margens mesmo em períodos de baixa do preço da commodity.

&ensp;Essa escala se reflete na operação florestal da Suzano, que administra cerca de 1,6 milhão de hectares de florestas próprias e tem produção estimada em 13,5 milhões de toneladas de celulose em 2025, com exportações para mais de 100 países. Ao mesmo tempo, essa dimensão amplia a exposição a riscos ambientais operacionais, em especial incêndios florestais, que podem comprometer ativos formados ao longo de anos de investimento e afetar diretamente a continuidade da produção.

&ensp;No mercado global, a Suzano compete com grupos florestais e industriais de grande escala, entre os quais se destacam:

* **Arauco (Chile)**, principal rival internacional, que passou a operar em escala semelhante após a entrada em operação do projeto MAPA;
* **CMPC (Chile)**, com ativos florestais e industriais no sul do Brasil e capacidade próxima de 5 milhões de toneladas anuais;
* **UPM (Finlândia)**, com forte presença no Uruguai e concorrência direta nos mercados europeu e asiático;
* **International Paper (EUA)**, líder global em celulose fluff de fibra longa, cuja aquisição foi avaliada pela Suzano em 2024 como parte de uma estratégia de expansão internacional;
* **Klabin (Brasil)**, principal concorrente doméstica, com estratégia distinta ao focar em fluff de fibra longa a partir de pinus, enquanto a Suzano aposta no Eucafluff produzido a partir de eucalipto.

&ensp;O setor de celulose opera em um Red Ocean, típico de mercados de commodities, no qual a competição é definida por escala, eficiência operacional e cash cost. Como o preço da celulose de fibra curta (BHKP) é determinado pelo mercado, a capacidade de diferenciação é limitada, tornando a rentabilidade diretamente dependente da posição de custo na curva marginal da indústria. Em ciclos de baixa, apenas empresas com grande escala e operações eficientes conseguem preservar margens.

&ensp;Nesse contexto, o modelo predominante combina integração vertical, produção em larga escala e excelência operacional como base da liderança em custos. A sustentabilidade e a conformidade com critérios ESG deixaram de ser diferenciais competitivos e passaram a funcionar como requisitos mínimos para acesso a capital, manutenção de mercados e competitividade no longo prazo.

&ensp;Paralelamente, forças macroambientais vêm redefinindo a competitividade do setor. As mudanças climáticas têm aumentado a frequência de eventos extremos, como secas prolongadas e ondas de calor, elevando de forma estrutural o risco de incêndios florestais. Em operações extensas e de ciclos longos, como as florestas de eucalipto da Suzano, esses eventos podem comprometer ativos formados ao longo de anos de investimento.

&ensp;Além das perdas operacionais, incêndios impactam diretamente indicadores ambientais e sociais monitorados por reguladores, investidores e clientes, afetando emissões, biodiversidade e conformidade regulatória. Diante desse cenário, o setor tem intensificado investimentos em digitalização e uso de dados para aumentar a produtividade florestal, otimizar custos e apoiar a gestão de riscos críticos.

&ensp;Ainda assim, mesmo com avanços em prevenção e monitoramento, incêndios continuam a ocorrer. Assim, a eficiência da resposta operacional — especialmente o tempo de reação, a coordenação entre equipes e a priorização dos ativos em risco — torna-se um fator determinante para a redução de perdas e a continuidade da operação.

### **1.2 Análise das 5 Forças de Porter**

### 1.2.a Matriz-resumo

<div align="center">
  <sub>Figura 1: 5 Forças de Porter da Suzano</sub><br>
  <img src="../assets/forcasPorter.png" alt="5 Forças de Porter da Suzano" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### 1.2.b Análise detalhada

#### Rivalidade entre concorrentes (alta):

&ensp;O mercado é um “Red Ocean” e, como a celulose é uma commodity, a competição não é feita pela diferenciação de produto, mas por custo de produção e preço.

- **Principais concorrentes:** Arauco, CMPC, UPM e Klabin. A expansão da Arauco (Projeto MAPA) e da UPM (no Uruguai) aumenta a oferta no mercado global, pressionando a guerra de preços. Em um cenário de guerra de preços, reduzir perdas florestais por meio de decisões rápidas e baseadas em dados na alocação de caminhões, aeronaves e brigadas torna-se um fator direto de preservação de margem e competitividade.
- **Determinantes:** A disputa acontece no custo de caixa, para sobreviver aos períodos de baixa da commodity é preciso de um custo de produção baixo e assim ficar competitivo no mercado. A minimização do tempo de resposta a incêndios reduz destruição de madeira em pé e evita aumento do custo marginal da produção.
- **Barreira de saída:** Alta, por causa do enorme capital imobilizado, como as fábricas e florestas. A resposta eficiente a múltiplas ocorrências simultâneas protege ativos de longo ciclo e reduz risco de perda irreversível de capital investido.

#### Ameaça de novos entrantes (Baixa):

&ensp;É muito difícil um novo player entrar nesse mercado, principalmente pelo alto CAPEX e OPEX relacionados ao setor.

- **CAPEX elevado:** A principal barreira de custo do setor, são necessários bilhões de dólares para construir plantas que chegam perto da produção de celulose dos players atuais, além do custo de adquirir terras para o plantio da madeira e a tecnologia necessária para gerenciar e monitorar tudo isso. A incorporação de sistemas analíticos para otimizar resposta operacional aumenta a complexidade gerencial e reforça a vantagem competitiva baseada em eficiência logística e proteção de ativos.
- **Ciclo Longo:** O retorno sobre o investimento demora, tomando de exemplo a própria Suzano, o ciclo do eucalipto dura 7 anos desde o plantio até a colheita. Incêndios mal gerenciados comprometem anos de investimento; decisões estruturadas em tempo real reduzem esse risco.
- **Economia de escala:** A Suzano, com seus 13,5 milhões de toneladas, e os outros players, com números parecidos, conseguem diluir os custos fixos, isso é inalcançável para novatos. A coordenação eficiente de recursos distribuídos geograficamente exige sistemas capazes de priorizar focos e otimizar deslocamentos em larga escala.

#### Poder de negociação dos fornecedores (Baixo e Moderado):

&ensp;Esse mercado de celulose é também caracterizado pela verticalização, a grande maioria dos players, incluindo a Suzano, são verticalizados, logo, têm menos dependência de terceiros.

- **Autossuficiência:** com 1,6 milhão de hectares próprios de área de plantio de eucalipto, a Suzano controla sua principal matéria-prima. A proteção eficiente dessas áreas depende de decisões rápidas na mobilização de recursos próprios e terceirizados.
- **Tecnologia:** Ao investir em digitalização e em modelos preditivos, ela diminui a dependência de fornecedores de tecnologia externa. Um sistema interno de apoio à decisão reduz dependência de julgamentos empíricos e aumenta padronização operacional.
- **Insumos e logística:** O poder de negociação é moderado nesse ponto, mas o volume de compra dela lhe confere grande vantagem para a negociação de fretes e insumos químicos. Vale apontar que a distribuição do produto final dela é feita por terceiros e o monitoramento e o combate dos incêndios em terras próprias também, embora a Suzano possua infraestrutura para o controle próprio. A recomendação otimizada de quais recursos acionar reduz uso excessivo de aeronaves e equipes terceirizadas, aumentando eficiência contratual.

#### Poder de negociação dos clientes (Moderado a Alto):

&ensp;Os clientes da Suzano (indústrias produtoras de papel, embalagens, tecidos e higiene) compram em grandes volumes e têm acesso ao mercado global.

- **Commodity:** O produto é padronizado, o cliente pode trocar de fornecedor puramente com base no preço, dando mais poder a eles. A preservação da base florestal por meio de resposta eficiente a incêndios contribui para estabilidade de oferta e sustentação da competitividade em preço.
- **ESG como diferencial:** Ao oferecer green bonds e créditos de carbono, ela cria uma dependência positiva dos clientes europeus que precisam cumprir com regulamentações e metas rigorosas, tirando a sensibilidade somente do preço. A gestão estruturada de riscos de incêndio fortalece indicadores ambientais e reduz exposição reputacional perante clientes e investidores.

#### Ameaça de produtos substitutos (Baixa a Moderada):

- **Papel e embalagens:** na verdade, há uma oportunidade. A regulação global contra o plástico de uso único está levando o mercado em rumo ao papel, o que favorece a celulose. A continuidade dessa oportunidade depende da preservação dos ativos florestais frente ao aumento de eventos climáticos extremos.
- **Digitalização:** A substituição do papel de imprimir e escrever por meios digitais já ocorreu, sendo uma etapa já estabilizada que acaba sendo cancelada com a oportunidade da substituição do plástico.
- **Fibras alternativas:** Já existem no mercado fibras sintéticas e recicladas, mas no sentido de produtos de higiene que utilizam a celulose fluffy, a fibra virgem ainda é superior em custo e absorção. A redução de perdas por incêndios mantém a competitividade da fibra virgem frente a alternativas sintéticas ou recicladas.

#### Referências:

SUZANO S.A. *Atividades, cadeia de valor e outras relações de negócios*. Suzano: Suzano S.A., 2025. Disponível em: <https://centraldesustentabilidade.suzano.com.br/indicadores/?ind=atividades-cadeia-de-valor-e-outras-relacoes-de-negocios-6562072bb30dd>. Acesso em: 5 fev. 2026.

SUZANO S.A. *Cadeia de valor*. Suzano: Suzano S.A., 2025. Disponível em: <https://www.suzano.com.br/sustentabilidade/cadeia-de-valor>. Acesso em: 5 fev. 2026.

SUZANO S.A. *Resultados 2T24 – Release de resultados*. Suzano: Suzano S.A., 2024. Disponível em: <https://ri.suzano.com.br/Portuguese/home/default.aspx>. Acesso em: 6 fev. 2026.

BTG PACTUAL. *Setor de Papel & Celulose*. São Paulo: BTG Pactual, 2024. Disponível em: <https://content.btgpactual.com/research/home/acoes/setor/7/Papel-e-Celulose-Silvicultura>. Acesso em: 8 fev. 2026.

XP INVESTIMENTOS. *Suzano (SUZB3): análise fundamentalista*. São Paulo: XP Investimentos, 2024. Disponível em: <https://conteudos.xpi.com.br/relatorios/suzb3>. Acesso em: 8 fev. 2026.


## 2. Análise SWOT

&ensp;A análise SWOT é uma ferramenta estratégica essencial para compreender as Forças (Strengths), Fraquezas (Weaknesses), Oportunidades (Opportunities) e Ameaças (Threats) que influenciam o desempenho organizacional. No caso da Suzano, a matriz evidencia uma companhia com liderança mundial em celulose de eucalipto, integração vertical eficiente e forte foco em sustentabilidade, posicionando-a como player dominante no mercado global de hardwood pulp (pasta de celulose de fibra curta), mas sujeita a volatilidade de preços e pressões ambientais.

<div align="center">
  <sub>Figura 2: Matriz SWOT da Suzano</sub><br>
  <img src="./assets/analise-swot.png" alt="5 Forças de Porter da Suzano" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Forças

&ensp;Apesar da alta competitividade do setor de papel e celulose, a Suzano apresenta vantagens estruturais consolidadas que sustentam sua liderança global. A empresa é atualmente a maior produtora mundial de celulose de mercado, com capacidade produtiva superior a 12 milhões de toneladas anuais, o que garante escala, eficiência operacional e poder de barganha junto a clientes e fornecedores (SUZANO, Relatório Anual 2024; IBÁ, 2024).

&ensp;Sua integração vertical, que abrange desde o manejo florestal até a comercialização internacional, aliada à certificação de 100% de suas florestas, assegura controle rigoroso sobre ativos críticos, padronização de práticas operacionais e aderência a protocolos ambientais, reduzindo riscos estruturais e operacionais ao longo da cadeia produtiva (SUZANO, 2024; FSC, 2024). No contexto específico da prevenção e combate a incêndios florestais, essa integração se traduz em uma operação altamente estruturada, com uso de bases terceirizadas equipadas com aeronaves (aviões e helicópteros), brigadas especializadas, rastreadores operacionais estrategicamente posicionados e unidades produtivas mapeadas com alto nível de detalhamento geoespacial. Soma-se a isso o uso intensivo de tecnologia, que permite a geração de rotas otimizadas até os focos de incêndio e a coordenação do combate a partir de um processo omnichannel, no qual informações são recebidas simultaneamente via 0800, ligações diretas, satélites e câmeras de monitoramento e de detecção de fumaça, fortalecendo a rapidez, a precisão e a confiabilidade da resposta operacional.

&ensp;Além disso, a companhia mantém forte posicionamento em sustentabilidade, com compromissos públicos de longo prazo relacionados à redução de emissões e conservação ambiental, fortalecendo sua reputação institucional e ampliando o acesso a capital atrelado a critérios ESG (Environmental, Social and Governance - Ambiental, Social e Governança), que são padrões que avaliam a sustentabilidade e o impacto ético de uma empresa. (SUZANO, Relatório de Sustentabilidade 2024).

### Fraquezas

&ensp;Embora detenha robustez financeira e liderança técnica, a Suzano apresenta fragilidades estruturais associadas ao seu modelo de negócio intensivo em capital e recursos naturais. A empresa possui elevada exposição à volatilidade dos preços internacionais da celulose, commodity cujo valor é fortemente influenciado por ciclos econômicos globais, câmbio e capacidade instalada do setor (BTG Pactual, 2024).

&ensp;Além disso, projetos de expansão de grande porte, como novas plantas industriais, demandam investimentos bilionários, elevando o nível de endividamento e pressionando o fluxo de caixa no curto e médio prazo (XP Investimentos, 2024). Soma-se a isso a dependência do eucalipto como principal matéria-prima, cuja característica intrínseca de commodity impõe um ciclo produtivo longo, variando entre cinco e oito anos para colheita. Em casos de incêndios florestais ou outros danos severos, esse horizonte de investimento é diretamente comprometido, uma vez que a perda da madeira em pé representa a destruição de anos de capital imobilizado, exigindo novo ciclo de plantio e prolongando ainda mais o retorno econômico do ativo florestal (IBÁ, 2024; WWF, 2023).

### Oportunidades

&ensp;O avanço da transição para uma economia de baixo carbono cria um ambiente favorável para a expansão estratégica da Suzano. A substituição de plásticos e materiais fósseis por alternativas renováveis impulsiona a demanda por papéis, embalagens e produtos à base de fibras naturais, mercado que cresce de forma consistente em escala global (McKinsey & Company, 2023).

&ensp;A empresa também possui oportunidades relevantes na bioeconomia, explorando novos usos da celulose em segmentos como biomateriais, têxteis e químicos renováveis, o que pode reduzir a dependência da commodity tradicional e ampliar margens no longo prazo (SUZANO, 2024). Adicionalmente, o desenvolvimento de mercados regulados e voluntários de créditos de carbono tende a valorizar ativos florestais bem manejados, como os da companhia (World Bank, 2023).

### Ameaças

&ensp;Mesmo com posição consolidada, a Suzano opera em um ambiente externo marcado por incertezas econômicas, climáticas e regulatórias. A desaceleração da economia global pode reduzir a demanda por papel e embalagens, pressionando preços e volumes vendidos, especialmente em mercados internacionais (Bloomberg, 2024).

&ensp;A companhia também enfrenta concorrência crescente de produtores globais de celulose e papel, como empresas chilenas, europeias e asiáticas, que investem em expansão de capacidade e eficiência logística (IBÁ, 2024). Por fim, o aumento da frequência de eventos climáticos extremos, como secas e incêndios florestais, associado às mudanças climáticas representa uma ameaça direta à produtividade florestal, à preservação de ativos de longo ciclo e à continuidade operacional da empresa (IPCC, 2023).

#### Referências

&ensp;Estas referências foram utilizadas apenas na seção SWOT.

- BTG Pactual. Papel e celulose: panorama setorial 2024. São Paulo: BTG Pactual, 2024. Disponível em:
  https://www.btgpactual.com
  Acesso em: 4 fev. 2026.

- IBÁ (Indústria Brasileira de Árvores). Relatório anual 2024. São Paulo: IBÁ, 2024. Disponível em:
  https://iba.org/relatorio-anual
  Acesso em: 7 fev. 2026.

- IPCC (Intergovernmental Panel on Climate Change). Climate change 2023: synthesis report. Contribution of Working Groups I, II and III to the Sixth Assessment Report of the Intergovernmental Panel on Climate Change. Geneva: IPCC, 2023. 1 v.
- McKinsey & Company. The future of sustainable materials. [S. l.]: McKinsey & Company, 2023. Disponível em:
  https://www.mckinsey.com/capabilities/sustainability/our-insights/the-future-of-sustainable-materials
  Acesso em: 3 fev. 2026.
- SUZANO S.A. Relatório anual 2024. Suzano: Suzano S.A., 2025. Disponível em:
  https://www.suzano.com.br/relatorio-anual-2024
  Acesso em: 6 fev. 2026.
- SUZANO S.A. Relatório de sustentabilidade 2024. Suzano: Suzano S.A., 2025. Disponível em:
  https://www.suzano.com.br/relatorio-sustentabilidade-2024
  Acesso em: 2 fev. 2026.
- WORLD BANK. State and trends of carbon pricing 2023. Washington, DC: World Bank, 2023. Disponível em:
  https://openknowledge.worldbank.org/handle/10986/45943
  Acesso em: 5 fev. 2026.
- XP Investimentos. Suzano (SUZB3): análise fundamentalista. São Paulo: XP Investimentos, 2024. Disponível em:
  https://conteudos.xpi.com.br/relatorios/suzb3
  Acesso em: 8 fev. 2026.

## 3. Descrição da Solução

&ensp;A Suzano enfrenta um problema crítico na resposta a incêndios florestais relacionado à tomada de decisão operacional. Atualmente, a definição de quais recursos, como caminhões, aeronaves e equipes de brigadistas, devem ser direcionados a cada ocorrência é feita de forma manual, baseada na experiência do operador e em informações fragmentadas. Esse modelo torna a decisão subjetiva, pouco padronizada e difícil de escalar em cenários com múltiplas ocorrências simultâneas. Como consequência, há risco de atrasos no atendimento, uso subótimo de recursos de alto custo, maior área queimada e aumento da exposição operacional e ambiental.

&ensp;A solução proposta é um sistema de apoio à decisão que automatiza a alocação ótima de recursos para o combate a incêndios florestais, a partir de uma visão integrada de negócio. O sistema utiliza modelagem matemática orientada a grafos e algoritmos de otimização para avaliar simultaneamente a disponibilidade dos recursos, suas capacidades, localizações, custos e tempos de deslocamento, bem como as necessidades específicas de cada ocorrência. A partir desses dados, a solução recomenda a combinação de recursos que atende às ocorrências com o menor custo total ou, alternativamente, no menor tempo de resposta, conforme o critério de prioridade definido pela operação. A proposta não substitui a decisão humana, mas fornece uma recomendação objetiva, técnica e justificável, reduzindo a dependência de julgamentos empíricos.

&ensp;Na prática, a solução será utilizada pelos operadores da central de monitoramento no momento em que uma ocorrência de incêndio é confirmada e caracterizada após a primeira verificação. A partir do dimensionamento inicial dos recursos necessários para cada foco, o sistema processa os dados de entrada, incluindo múltiplas ocorrências simultâneas e diferentes tipos de recursos, e apresenta uma alocação recomendada. Essa alocação pode variar conforme o objetivo operacional definido, como minimizar custos ou reduzir o tempo de chegada ao local. A modelagem é generalizável, permitindo que o sistema funcione para qualquer número de ocorrências e recursos, acompanhando a complexidade real da operação.

&ensp;Os benefícios esperados estão diretamente ligados à eficiência e à segurança da operação. A solução tende a reduzir o tempo médio de resposta aos incêndios, diminuir a área queimada, melhorar o uso de recursos escassos e caros, como aeronaves, e aumentar a previsibilidade e padronização das decisões operacionais. Além disso, a central passa a contar com um processo decisório mais transparente, rastreável e orientado por dados, o que fortalece a gestão operacional e a comunicação com os níveis tático e estratégico da empresa.

&ensp; O sucesso da solução será avaliado por critérios 
objetivos e mensuráveis. Entre eles, destacam-se:

- Redução do tempo médio de deslocamento dos recursos até as ocorrências;
- Diminuição do custo médio por atendimento;
- Melhoria na taxa de aderência entre recursos recomendados pelo sistema e recursos efetivamente utilizados;
- Redução da área queimada em eventos comparáveis.

&ensp;Esses indicadores permitirão avaliar, de forma quantitativa, se a solução contribui efetivamente para uma resposta mais rápida, eficiente e segura aos incêndios florestais.

## 4. Value Proposition Canvas

O Value Proposition Canvas a seguir apresenta a proposta do sistema de apoio à decisão sob a perspectiva dos operadores da central de monitoramento e da gestão, estruturando de forma clara a relação entre as dores do processo atual, os ganhos esperados e os mecanismos pelos quais a solução gera valor. O modelo evidencia como a tomada de decisão operacional pode deixar de ser predominantemente empírica e passar a ser orientada por dados, critérios objetivos e otimização matemática, especialmente em cenários com múltiplas ocorrências simultâneas.

<div align="center">
  <sub>Figura 3: Value Proposition Canvas</sub><br>
  <img src="../assets/vpCanvas.png" alt="5 Forças de Porter da Suzano" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

Os operadores enfrentam dores como subjetividade na decisão, mobilização lenta, risco de uso ineficiente de aeronaves e dificuldade de integrar dados de satélite, câmeras e ligações. A gestão lida com falta de padronização, baixa rastreabilidade e exposição a perdas de ativos de alto CAPEX. Conforme representado no canvas, o sistema atua como analgésico ao remover a subjetividade, integrar dados e fornecer recomendação técnica justificável, e como criador de ganhos ao reduzir tempo de resposta, otimizar recursos escassos, melhorar indicadores ESG e elevar a eficiência, a transparência e o desempenho operacional.

## 5. Matriz de Riscos

As matrizes a seguir apresentam, de forma estruturada, os principais riscos e oportunidades associados ao desenvolvimento do sistema de apoio à decisão. Cada oportunidade foi construída como contraponto direto a um risco correspondente, refletindo o mesmo eixo temático (dados, técnica, integração, adoção ou estratégia). Enquanto a matriz de riscos identifica eventos incertos que podem comprometer prazo, desempenho ou adoção da solução, a matriz de oportunidades evidencia o potencial positivo caso esses mesmos fatores sejam bem gerenciados. Ambas utilizam a mesma escala de probabilidade (10%, 30%, 50%, 70%, 90%) e impacto (Muito Alto, Alto, Médio, Baixo, Muito Baixo), permitindo análise comparável e estruturada.

### Matriz de Riscos
| ID  | Risco                                            | Dimensão    | Prob. | Impacto    | Justificativa                                                                                         |
|-----|--------------------------------------------------|-------------|-------|------------|-------------------------------------------------------------------------------------------------------|
| R1  | Dados geoespaciais inconsistentes                | Dados       | 90%   | Muito Alto | Integração de múltiplas fontes (satélite, bases internas) quase sempre gera inconsistências iniciais. |
| R2  | Modelagem matemática inadequada                  | Técnica     | 50%   | Muito Alto | Traduzir todas as restrições operacionais em modelo matemático é complexo e sujeito a ajustes.        |
| R3  | Algoritmo não escalar para múltiplas ocorrências | Técnica     | 70%   | Alto       | Problemas combinatórios tendem a crescer rapidamente com aumento de variáveis.                        |
| R4  | Resistência dos operadores                       | Adoção      | 50%   | Médio      | Mudança de decisão empírica para decisão orientada por dados pode gerar adaptação gradual.            |
| R5  | Falha de integração com sistemas existentes      | Integração  | 90%   | Muito Alto | Projetos com sistemas legados apresentam alta probabilidade de incompatibilidade técnica.             |
| R6  | Atraso no cronograma                             | Gestão      | 50%   | Médio      | Projetos de otimização exigem múltiplas iterações de validação.                                       |
| R7  | Falta de validação com especialistas             | Operacional | 30%   | Alto       | Depende da disponibilidade da operação para validação contínua.                                       |
| R8  | Superestimação dos benefícios                    | Estratégico | 30%   | Médio      | Ganhos podem ser graduais e inferiores à expectativa inicial.                                         |
| R9  | Performance insuficiente em tempo real           | Técnica     | 70%   | Muito Alto | Processamento de otimização sob restrição temporal é tecnicamente exigente.                           |
| R10 | Dependência de dados externos                    | Dados       | 30%   | Médio      | APIs externas podem apresentar instabilidade eventual.                                                |
| R11 | Definição incorreta da função objetivo           | Técnica     | 50%   | Alto       | Escolha inadequada entre custo e tempo altera priorização.                                            |
| R12 | Falta de clareza nas métricas de sucesso         | Estratégico | 10%   | Médio      | Com governança adequada, é pouco provável que métricas não sejam definidas.                           |

<div align="center">
  <sub>Figura 4: Matriz de Riscos </sub><br>
  <img src="../assets/mRiscos.png" alt="Matriz de Riscos" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Matriz de Oportunidades
| ID  | Oportunidade                                        | Dimensão    | Prob. | Impacto    | Justificativa                                                                         |
|-----|-----------------------------------------------------|-------------|-------|------------|---------------------------------------------------------------------------------------|
| O1  | Estruturação e consolidação de dados confiáveis     | Dados       | 90%   | Muito Alto | Tratamento inicial tende a elevar significativamente a qualidade informacional.       |
| O2  | Desenvolvimento de modelo matemático robusto        | Técnica     | 50%   | Muito Alto | Iterações sucessivas podem gerar modelo aderente à realidade operacional.             |
| O3  | Algoritmo escalável para múltiplas ocorrências      | Técnica     | 70%   | Alto       | Arquitetura otimizada pode sustentar crescimento de complexidade.                     |
| O4  | Alta adesão e confiança dos operadores              | Adoção      | 50%   | Alto       | Participação ativa e treinamento aumentam aceitação do sistema.                       |
| O5  | Integração fluida com sistemas existentes           | Integração  | 30%   | Muito Alto | Embora difícil, integração bem-sucedida gera ganho estrutural relevante.              |
| O6  | Entrega dentro do cronograma previsto               | Gestão      | 50%   | Médio      | Planejamento estruturado pode mitigar atrasos.                                        |
| O7  | Validação técnica consistente com especialistas     | Operacional | 70%   | Alto       | Envolvimento contínuo da operação fortalece aderência prática.                        |
| O8  | Alinhamento realista de expectativas e resultados   | Estratégico | 70%   | Médio      | Comunicação clara reduz distorção de expectativas.                                    |
| O9  | Sistema responsivo em tempo real                    | Técnica     | 50%   | Muito Alto | Otimização de código pode garantir desempenho adequado.                               |
| O10 | Redução da dependência de dados externos            | Dados       | 30%   | Médio      | Consolidação interna reduz exposição a instabilidades externas.                       |
| O11 | Implementação eficiente de modelo multiobjetivo     | Técnica     | 50%   | Alto       | Permite ajuste estratégico entre tempo e custo conforme prioridade.                   |
| O12 | Definição clara e mensurável de métricas de sucesso | Estratégico | 90%   | Médio      | Estrutura acadêmica e governança do projeto favorecem definição objetiva de métricas. |

<div align="center">
  <sub>Figura 5: Matriz de Oportunidades </sub><br>
  <img src="../assets/mOportunidades.png" alt="Matriz de Oportunidades" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Observações

- Cada oportunidade corresponde diretamente ao risco de mesmo número, representando o cenário positivo caso o fator seja adequadamente gerenciado.
- Riscos representam eventos incertos com impacto negativo no projeto.
- Oportunidades representam eventos incertos com impacto positivo no projeto.
- Ambas utilizam a mesma escala e são analisadas separadamente.
