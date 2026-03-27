# Alterações Visuais do Frontend

Este documento registra, de forma consolidada, as melhorias visuais implementadas no sistema FireOff em relação ao protótipo anterior. O foco está nas telas que evoluíram, nas novas páginas adicionadas e no impacto visual/funcional de cada mudança.

## 1. Resumo das Melhorias

As principais evoluções realizadas foram:

- Refinamento visual das telas já existentes: **Inicial (Home)**, **Recursos** e **Ocorrências**.
- Inclusão de páginas de **detalhe da ocorrência**, ampliando o fluxo operacional.
- Criação de novas telas de cadastro para **Bases** e **Unidades**.
- Inclusão da tela de **Benchmark** em Configurações (estática e informativa, comparando os dois algoritmos).
- Inclusão da tela de **Configuração de Conta** (edição de nome, e-mail e senha).
- Melhoria da **navbar**, com navegação mais clara e consistente entre módulos.

## 2. Comparativo Antes x Depois

### 2.1 Tela Inicial (Home)

<div align="center">
<sub>Figura 1: Tela Inicial Antiga</sub><br>
    <img src="../assets/home.jpeg" alt="Tela inicial antiga" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

<div align="center">
<sub>Figura 2: Tela Inicial Nova</sub><br>
    <img src="../assets/tela-inicial-nova.png" alt="Tela inicial nova" width="100%">
    <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**O que mudou visualmente:**

- Melhor organização da informação crítica para leitura rápida.
- Hierarquia visual mais forte entre indicadores, tabelas e mapa.
- Estilo mais consistente dos componentes (cards, botões, blocos de conteúdo).
- Navegação lateral superior em legibilidade e contraste.

### 2.2 Tela de Recursos

<div align="center">
    <sub>Figura 3: Tela de Recursos Antiga</sub><br>
<img src="../assets/recursos.jpeg" alt="Tela recursos antes" width="100%"> 
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

<div align="center">
    <sub>Figura 4: Tela de Recursos Nova</sub><br>
 <img src="../assets/tela-recursos-nova.png" alt="Tela recursos depois" width="100%">
 <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**O que mudou visualmente:**

- Tabela e filtros mais bem distribuídos, com foco em escaneabilidade.
- Melhor contraste para status de disponibilidade e uso.
- Padronização de espaçamentos e alinhamentos para reduzir ruído visual.
- Interação de cadastro e gestão de recursos mais clara no layout.

### 2.3 Tela de Ocorrências

<div align="center">
    <sub>Figura 5: Tela de Ocorrências Antiga</sub><br>
<img src="../assets/Ocorr_ncias%20_%20FireOff.jpeg" alt="Tela ocorrencias antes" width="100%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

<div align="center">
    <sub>Figura 6: Tela de Ocorrências Nova</sub><br>
<img src="../assets/tela-ocorrencias-nova.png" alt="Tela ocorrencias depois" width="100%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**O que mudou visualmente:**

- Melhor separação entre estados das ocorrências e prioridade visual.
- Cards e áreas de ação com leitura mais direta para operação.
- Ajustes de composição para facilitar identificação de severidade, localização e despacho.

## 3. Adição de Páginas de Detalhe da Ocorrência

Além da evolução da tela principal de ocorrências, foi incorporada uma tela de detalhes da ocorrência (a partir do botão "visualizar" no card da ocorrência), para apoiar o fluxo operacional de visualização.

Essa tela permite que o operador modifique a quantidade de recursos alocados para a ocorrência, sem depender obrigatoriamente da sugestão do algoritmo, viabilizando uma decisão humana baseada em fatores não computados.

<div align="center">
    <sub>Figura 7: Tela de Detalhe da Ocorrência (Nova)</sub><br>
	<img src="../assets/tela-detalhes-ocorrencia-nova.jpeg" alt="Detalhe de ocorrência - preenchimento" width="80%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

<div align="center">
    <sub>Figura 8: Tela de Detalhe da Ocorrência (Nova)</sub><br>
	<img src="../assets/tela-detalhes-ocorrencia-nova2.jpeg" alt="Detalhe de ocorrência - preenchimento" width="80%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>


<div align="center">
    <sub>Figura 9: Tela de Detalhe da Ocorrência (Nova)</sub><br>
	<img src="../assets/tela-detalhes-ocorrencia-nova3.jpeg" alt="Detalhe de ocorrência - preenchimento" width="80%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**Ganhos da adição de detalhe da ocorrência:**

- Mais contexto da ocorrência em um único fluxo.
- Melhor suporte à tomada de decisão durante criação/validação.
- Menos fricção para atualização de dados operacionais.

## 4. Novas Telas Criadas

Essas telas foram criadas para atender a possíveis criações de novas bases e unidades, além de oferecer transparência sobre o benchmark dos algoritmos e facilitar a gestão de conta do usuário.

### 4.1 Tela Landing Page

Tela de boas-vindas e introdução ao sistema, com informações sobre o propósito do FireOff, seus principais recursos e um guia rápido para os novos usuários. Essa tela tem a função de apresentar o sistema de forma clara e acolhedora, facilitando a navegação inicial e incentivando o engajamento dos usuários.

<div align="center">
    <sub>Figura 10: Tela Landing Page</sub><br>
	<img src="../assets/tela-lading-page-nova.png" alt="Tela landing page nova" width="85%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>


### 4.2 Tela de Bases

<div align="center">
    <sub>Figura 11: Tela de Bases</sub><br>
	<img src="../assets/tela-bases-nova.png" alt="Tela de bases nova" width="85%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**Objetivo:** permitir o cadastro e manutenção de novas bases operacionais que surgirem.

### 4.3 Tela de Unidades

<div align="center">
    <sub>Figura 12: Tela de Unidades</sub><br>
	<img src="../assets/tela-unidades-nova.png" alt="Tela de unidades nova" width="85%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**Objetivo:** permitir o cadastro de novas unidades produtivas, mantendo a estrutura operacional atualizada no sistema.

### 4.4 Tela de Benchmark

Tela estática e informativa para comparação dos dois algoritmos utilizados pelo sistema.

<div align="center">
    <sub>Figura 13: Tela de Benchmark</sub><br>
	<img src="../assets/tela-bench1-nova.png" alt="Benchmark algoritmo 1" width="85%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

<div align="center">
    <sub>Figura 14: Tela de Benchmark</sub><br>
	<img src="../assets/tela-bench2-nova.png" alt="Benchmark algoritmo 2" width="85%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**Objetivo da tela:**

- Dar transparência sobre critérios comparativos dos algoritmos.
- Facilitar entendimento executivo/técnico sem exigir navegação complexa.

### 4.5 Tela Configuração do Algoritmo

Tela dedicada para o usuário configurar o algoritmo, podendo escolher entre os dois algoritmos disponíveis, além de configurar o peso de cada critério utilizado pelo algoritmo para a alocação de recursos.

<div align="center">
    <sub>Figura 15: Tela de Configuração do Algoritmo</sub><br>
	<img src="../assets/tela-opcoes-algoritmo.jpeg" alt="Tela configuração do algoritmo" width="80%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**Objetivo da tela:**

- Dar autonomia ao usuário para escolher o algoritmo mais adequado ao cenário.
- Permitir ajustes finos nos critérios de alocação, alinhando o sistema às necessidades operacionais específicas.

### 4.6 Tela Configuração de Conta

Tela dedicada para atualização dos dados do usuário, permitindo edição de nome, e-mail e senha.

<div align="center">
    <sub>Figura 16: Tela de Configuração de Conta</sub><br>
	<img src="../assets/config%20de%20conta.jpeg" alt="Tela configuração de conta" width="80%">
<br><sup>Fonte: Autoria própria (2025).</sup>
</div>

**Objetivo da tela:**

- Centralizar a gestão de dados pessoais e credenciais do usuário.
- Reforçar segurança e autonomia no gerenciamento da conta.

## 5. Melhoria da Navbar

A navbar foi revisada para oferecer maior clareza de navegação entre os módulos do sistema, com ganhos em:

- Consistência visual entre telas antigas e novas.
- Destaque do contexto atual de navegação.
- Acesso mais rápido a seções operacionais e administrativas.
- Melhor legibilidade em diferentes resoluções.

## 6. Impacto Geral das Alterações

As alterações visuais realizadas melhoram a experiência de uso no cenário operacional, com benefícios diretos:

- Redução de esforço cognitivo para identificar informação crítica.
- Navegação mais previsível e fluida.
- Melhor suporte a tarefas de cadastro, monitoramento e tomada de decisão.
- Interface mais madura e alinhada ao uso real do sistema.
