# Protótipo de Frontend

&ensp;Este documento consolida o protótipo de interface do usuário (UI) e a experiência do usuário (UX) para a solução de resposta a incêndios florestais da Suzano S.A., incluindo wireframes, guia de estilo e protótipos de alta fidelidade para desktop e mobile.

&ensp;Todo o conteúdo desse documento pode ser encontrado no Figma, onde estão disponíveis os arquivos de design, protótipos interativos e recursos visuais utilizados na construção da interface.

[[Link para o Figma]](https://www.figma.com/design/JFjZjkl2iFuyBXWV0LsmBg/FireOff?node-id=164-296&t=ql9XuVXBzzMNgn5v-1)

## Sumário

1. [Wireframes](#1-wireframes)
2. [Guia de Estilo](#2-guia-de-estilo)
   - 2.1 [Paleta de Cores e Tipografia](#21-paleta-de-cores-e-tipografia)
3. [Protótipo de Alta Fidelidade](#3-protótipo-de-alta-fidelidade)
   - [Tela de Login](#tela-de-login)
   - [Tela Inicial](#tela-inicial)
     - [Visualização do Operador de Monitoramento](#visualização-do-operador-de-monitoramento)
     - [Visualização do Gestor Executivo](#visualização-do-gestor-executivo)
   - [Tela de Ocorrências](#tela-de-ocorrências)
   - [Tela de Recursos](#tela-de-recursos)
   - [Tela de Mapa](#tela-de-mapa)

4. [Fluxos de Usabilidade Interativos](#4-fluxos-de-usabilidade-interativos)
   - [Fluxo 1: Gestão de Ocorrências](#fluxo-1-gestão-de-ocorrências)
   - [Fluxo 2: Visualização no Mapa](#fluxo-2-visualização-no-mapa)
   - [Fluxo 3: Criação de Ocorrência](#fluxo-3-criação-de-ocorrência)

## 1. Wireframes

&ensp;Os wireframes apresentam a estrutura básica e o fluxo das principais telas da aplicação, sem detalhes visuais, focando na disposição dos elementos e na navegação.

&ensp;Os wireframes de desktop foram desenvolvidos para resolução padrão de 1440x1024 pixels, considerando o uso em ambientes de trabalho de escritório dos operadores. Além de um grid de 12 colunas.

### Tela de Login

<div align="center">
  <sub>Figura 1: Tela Login - Wireframe</sub><br>
  <img src="../assets/tela-login-wr.png" alt="Wireframe da Tela de Login" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela Inicial

<div align="center">
  <sub>Figura 2: Tela Inicial - Wireframe</sub><br>
  <img src="../assets/tela-inicial-wr.png" alt="Wireframe da Tela Inicial" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela de Recursos

<div align="center">
  <sub>Figura 3: Tela Recursos - Wireframe</sub><br>
  <img src="../assets/tela-recursos-wr.png" alt="Wireframe da Tela de Recursos" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela de Mapa

<div align="center">
  <sub>Figura 4: Tela Mapa A - Wireframe</sub><br>
  <img src="../assets/tela-mapa-a-wr.png" alt="Wireframe da Tela de Recursos" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

<div align="center">
  <sub>Figura 5: Tela Mapa B - Wireframe</sub><br>
  <img src="../assets/tela-mapa-b-wr.png" alt="Wireframe da Tela de Recursos" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela de Configurações

<div align="center">
  <sub>Figura 6: Tela Configurações - Wireframe</sub><br>
  <img src="../assets/tela-config-wr.png" alt="Wireframe da Tela de Recursos" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela de Ocorrências

<div align="center">
  <sub>Figura 7: Tela Ocorrências A - Wireframe</sub><br>
  <img src="../assets/tela-ocorrencias-a-wr.png" alt="Wireframe da Tela de Recursos" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

<div align="center">
  <sub>Figura 8: Tela Ocorrências B - Wireframe</sub><br>
  <img src="../assets/tela-ocorrencias-b-wr.png" alt="Wireframe da Tela de Recursos" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

## 2. Guia de Estilo

O guia de estilo define os padrões visuais e comportamentais que garantem consistência e usabilidade em toda a aplicação.

### 2.1 Paleta de Cores e Tipografia

&ensp;A paleta de cores foi escolhida com base em princípios de acessibilidade e na identidade visual da Suzano, considerando o contexto crítico de resposta a incêndios.

&ensp;Foram utilizadas as seguintes cores:

- **Azul Escuro Principal (#1B2431)**: Cor primária usada em fundos e elementos de navegação, proporcionando uma base sólida e profissional.
- **Azul Escuro Secundário (#202C3F)**: Variação da cor primária, utilizada para criar contraste e hierarquia visual.
- **Verde Azulado (#007F74)**: Cor de destaque para elementos interativos e widgets importantes, alinhada com a identidade Suzano.
- **Verde Claro (#3AFF8F)**: Cor de ênfase (Call to Action - CTA) para alertas, botões de ação e notificações críticas, garantindo alta visibilidade.
- **Cinza Claro (#F7F7F7)**: Cor de texto para áreas escuras, proporcionando contraste adequado e legibilidade.
- **Cinza Médio (#4D5358)**: Cor complementar utilizada em elementos secundários e bordas.

<div align="center">
  <sub>Figura 9: Paleta de Cores</sub><br>
  <img src="../assets/paleta-cores.png" alt="Paleta de Cores" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

&ensp;A tipografia foi selecionada para garantir legibilidade em diferentes tamanhos e contextos de uso. A fonte escolhida é a **"Poppins"**, que oferece uma boa legibilidade e um estilo moderno, alinhado com a identidade visual da Suzano.

- **Poppins Regular**: Utilizada para textos corpo e conteúdo geral.
- **Poppins Medium**: Aplicada em subtítulos e elementos de navegação.
- **Poppins SemiBold**: Reservada para títulos, cabeçalhos e botões de ação.

## 3. Protótipo de Alta Fidelidade

&ensp;Os protótipos de alta fidelidade apresentam a interface finalizada, incluindo cores, tipografia, elementos visuais e comportamentos interativos.

### Tela de Login

<div align="center">
  <sub>Figura 10: Tela de Login - Protótipo de Alta Fidelidade</sub><br>
  <img src="../assets/tela-login-pr.png" alt="tela-login-pr" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela Inicial

&ensp;A tela inicial foi dividida em duas visualizações diferentes, uma mais técnica destinada ao operador de monitoramento e outra mais simplificada para o gestor executivo, cada uma com seus respectivos elementos e funcionalidades adaptados às necessidades de cada perfil de usuário.

#### Visualização do Operador de Monitoramento

A visualização do operador de monitoramento apresenta um dashboard detalhado com informações sobre as ocorrências, recursos e status operacional. O layout é projetado para facilitar a rápida identificação de incidentes críticos e a tomada de decisões informadas.

<div align="center">
  <sub>Figura 11: Tela Inicial - Operador de Monitoramento</sub><br>
  <img src="../assets/tela-inicial-operador.png" alt="Tela Inicial - Operador de Monitoramento" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

#### Visualização do Gestor Executivo

&ensp;A visualização do gestor executivo é mais simplificada, focada em fornecer uma visão geral da situação operacional, com indicadores-chave de desempenho (KPIs) e gráficos que destacam as ocorrências mais críticas e a alocação de recursos. Essa interface é projetada para facilitar a compreensão rápida da situação e apoiar a tomada de decisões estratégicas.

<div align="center">
  <sub>Figura 12: Tela Inicial - Gestor Executivo</sub><br>
  <img src="../assets/tela-inicial-executivo.png" alt="Tela Inicial - Gestor Executivo" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela de Ocorrências

&ensp;A tela de ocorrências apresenta uma lista expandida (ou quadro, podendo ser trocado o modo de vizualização) detalhada dos incidentes registrados, com informações como localização, status, recursos alocados e tempo de resposta. A interface é projetada para facilitar a rápida identificação e priorização das ocorrências, utilizando cores para indicar a gravidade e o status de cada incidente.

<div align="center">
  <sub>Figura 13: Tela de Ocorrências</sub><br>
  <img src="../assets/tela-ocorrencias-pr.png" alt="Tela de Ocorrências" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela de Recursos

&ensp;A tela de recursos apresenta um inventário detalhado dos ativos disponíveis para combate aos incêndios, incluindo aeronaves, caminhões, veículos 4x4 e outros equipamentos. Cada recurso é listado com informações sobre sua localização, status (disponível ou em uso) e tempo de atividade, permitindo ao operador tomar decisões informadas sobre alocação e despacho.

<div align="center">
  <sub>Figura 14: Tela de Recursos</sub><br>
  <img src="../assets/tela-recursos-pr.png" alt="Tela de Recursos" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela de Mapa

&ensp;A tela de mapa oferece uma visualização geográfica interativa (com zoom maior do que na tela inicial) dos focos de incêndio, recursos disponíveis e bases operacionais. O mapa é projetado para fornecer uma visão clara e em tempo real da situação, permitindo ao operador identificar rapidamente áreas críticas e tomar decisões estratégicas sobre o posicionamento dos recursos.

<div align="center">
  <sub>Figura 15: Tela de Mapa</sub><br>
  <img src="../assets/tela-mapa-pr.png" alt="Tela de Mapa" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

## 4. Fluxos de Usabilidade Interativos

&ensp;Esta seção apresenta 3 fluxos de usabilidade que representam as principais User Stories mapeadas no documento de **Entendimento de UX**. Cada fluxo detalha a jornada do usuário desde o início da interação até a conclusão da tarefa, demonstrando como o sistema atende às necessidades operacionais e estratégicas da Suzano.

### 4.1 Fluxo 1: Gestão de Ocorrências

&ensp;Este fluxo representa o ciclo principal de trabalho do operador, desde a visualização das ocorrências até a aceitação da sugestão de alocação.

#### User Stories Relacionadas

- **US03:** Visualizar lista de ocorrências não atendidas ordenadas por prioridade
- **US04:** Ver os recursos sugeridos pelo sistema para cada ocorrência
- **US07:** Acompanhar o status das ocorrências em quadro Kanban

#### 4.1.1 Tela Inicial - Visão do Operador

<div align="center">
  <img src="../assets/tela-inicial-operador.png" alt="Tela Inicial Operador" width="80%">
  <p><em>Figura 16: Tela inicial do operador com dashboard de ocorrências.</em></p>
</div>

**Descrição da Tela:**

A tela inicial apresenta uma visão consolidada da situação operacional:

| Elemento                                | Descrição                                                                                                             |
| --------------------------------------- | --------------------------------------------------------------------------------------------------------------------- |
| **Cards de Resumo**                     | Exibem contadores: Ocorrências não atendidas (13), Em andamento (09), Recursos em uso (22), Recursos disponíveis (64) |
| **Botão "Nova Ocorrência"**             | Permite registrar uma nova ocorrência manualmente                                                                     |
| **Tabela de Ocorrências Não Atendidas** | Lista com ID, Estado, Grau de severidade (indicador visual), Recursos sugeridos e Tempo de atividade                  |
| **Tabela de Ocorrências Em Andamento**  | Mesma estrutura, para ocorrências já em atendimento                                                                   |
| **Mapa em Tempo Real**                  | Visualização geográfica dos focos ativos                                                                              |

**Interações Disponíveis:**

1. Clicar em uma ocorrência para ver detalhes
2. Usar filtros para refinar a visualização
3. Clicar em "Nova ocorrência" para registrar novo foco

#### 4.1.2 Tela de Ocorrências - Visualização Kanban

<div align="center">
  <img src="../assets/tela-ocorrencias-pr.png" alt="Kanban de Ocorrências" width="80%">
  <p><em>Figura 17: Visualização Kanban das ocorrências por status.</em></p>
</div>

**Descrição da Tela:**

O Kanban organiza as ocorrências em três colunas de status:

| Coluna           | Descrição                                       |
| ---------------- | ----------------------------------------------- |
| **Pendentes**    | Ocorrências aguardando despacho de recursos     |
| **Em Andamento** | Ocorrências com recursos já alocados em combate |
| **Finalizadas**  | Ocorrências encerradas                          |

**Estrutura do Card:**

- **Badge de Nível** - Indicador visual de severidade (Nível 2, 3, 5)
- **ID da Ocorrência** - Identificador único (ex: #92372)
- **Localização** - Fazenda e Unidade Produtiva
- **Recursos Sugeridos** - Combinação recomendada pelo algoritmo (ex: "1x Aeronave, 2x Caminhões, 1x 4x4")
- **Botão "Verificar"** - Acessa detalhes e permite aceitar/ajustar alocação

**Interações Disponíveis:**

1. Alternar entre visualização "Quadro" e "Lista"
2. Clicar em "Verificar" para ver detalhes da ocorrência
3. Usar filtros por localização, unidade e data

#### 4.1.3 Tela de Recursos

<div align="center">
  <img src="../assets/tela-recursos-pr.png" alt="Tela de Recursos" width="80%">
  <p><em>Figura 18: Inventário de recursos por tipo, base e status.</em></p>
</div>

**Descrição da Tela:**

A tela de recursos apresenta o inventário completo:

| Coluna                 | Descrição                                                |
| ---------------------- | -------------------------------------------------------- |
| **Tipo**               | Categoria do recurso (Avião, Helicóptero, Caminhão, 4x4) |
| **ID**                 | Identificador único do recurso                           |
| **Estado**             | Localização geográfica (SP, MS, etc.)                    |
| **Base**               | Base operacional de origem                               |
| **Status**             | Disponível (verde) ou Em uso (vermelho)                  |
| **Tempo de Atividade** | Para recursos em uso, tempo desde o despacho             |

**Interações Disponíveis:**

1. Filtrar por localização e tipo de recurso
2. Buscar por ID específico
3. Adicionar novo recurso

---

### 4.2 Fluxo 2: Visualização no Mapa

Este fluxo permite ao operador ter uma visão geográfica completa da situação, identificando focos, recursos e bases no território.

#### User Stories Relacionadas

- **US05:** Visualizar o nível de severidade de cada ocorrência em escala visual de 1 a 5
- **US06:** Visualizar no mapa os focos ativos e os recursos disponíveis

#### 4.2.1 Tela de Mapa - Visão Geral

<div align="center">
  <img src="../assets/tela-mapa-pr.png" alt="Tela de Mapa" width="80%">
  <p><em>Figura 19: Mapa interativo com focos, recursos e bases.</em></p>
</div>

**Descrição da Tela:**

O mapa interativo apresenta a situação geográfica em tempo real:

| Elemento               | Descrição                                      |
| ---------------------- | ---------------------------------------------- |
| **Focos de Incêndio**  | Ícones coloridos por nível de severidade (1-5) |
| **Bases Operacionais** | Marcadores verdes indicando bases com recursos |
| **Áreas de Risco**     | Polígonos destacando regiões afetadas          |
| **Painel de Camadas**  | Controle de visibilidade de elementos          |

**Legenda de Níveis de Foco:**

- 🟢 **Nível 1** - Baixa severidade
- 🟡 **Nível 2** - Severidade moderada
- 🟠 **Nível 3** - Severidade alta
- 🔴 **Nível 4** - Severidade muito alta
- 🔴 **Nível 5** - Severidade crítica

**Painel de Camadas:**

- ✅ Focos
- ✅ Recursos disponíveis
- ☐ Recursos em uso
- ✅ Bases (Aviões, Helicópteros, Caminhões, 4x4)
- ☐ Fazendas
- ☐ UP's

#### 4.2.2 Detalhes da Ocorrência no Mapa

<div align="center">
  <img src="../assets/tela-mapa-pr.png" alt="Detalhes no Mapa" width="80%">
  <p><em>Figura 20: Painel lateral com detalhes da ocorrência selecionada.</em></p>
</div>

**Descrição do Painel:**

Ao selecionar um foco no mapa, o painel lateral exibe:

| Campo                   | Exemplo                           |
| ----------------------- | --------------------------------- |
| **ID da Ocorrência**    | #64328                            |
| **Estado**              | SP                                |
| **Nível de Severidade** | 4                                 |
| **Fazenda**             | Fazenda Boa Vista                 |
| **Tempo de Atividade**  | 10 min                            |
| **Recursos Sugeridos**  | Lista de recursos recomendados    |
| **Bases Sugeridas**     | Bases mais próximas para despacho |

**Interações Disponíveis:**

1. Clicar em um foco para ver detalhes
2. Ativar/desativar camadas no painel
3. Usar filtros de localização e data
4. Zoom e navegação no mapa

---

### 4.3 Fluxo 3: Criação de Ocorrência

Este fluxo guia o operador no registro de uma nova ocorrência quando um foco é detectado/reportado.

#### User Stories Relacionadas

- **US03:** Visualizar lista de ocorrências não atendidas (após criação)
- **US05:** Visualizar nível de severidade (calculado automaticamente)

#### 4.3.1 Passo 1 - Selecionar Localização

<div align="center">
  <img src="../assets/tela-ocorrencia1.png" alt="Criação - Passo 1" width="80%">
  <p><em>Figura 21: Primeiro passo - seleção da localização no mapa.</em></p>
</div>

**Descrição:**
O operador seleciona no mapa a localização estimada da ocorrência. O sistema identifica automaticamente a fazenda/UP mais próxima.

**Campos:**

- Mapa interativo para seleção de ponto
- Identificação automática: "R: Próximo à Fazenda Estrelinhas"

#### 4.3.2 Passo 2 - Canal de Recebimento

<div align="center">
  <img src="../assets/tela-ocorrencia2.png" alt="Criação - Passo 2" width="80%">
  <p><em>Figura 22: Segundo passo - informar canal de recebimento.</em></p>
</div>

**Descrição:**
O operador indica por qual canal a ocorrência foi recebida:

| Canal       | Descrição             |
| ----------- | --------------------- |
| ✅ WhatsApp | Mensagem de campo     |
| ☐ Satélite  | Detecção por satélite |
| ✅ Rádio    | Comunicação via rádio |

#### 4.3.3 Passo 3 - Confirmação do Fogo

<div align="center">
  <img src="../assets/tela-ocorrencia3.png" alt="Criação - Passo 3" width="80%">
  <p><em>Figura 23: Terceiro passo - confirmar se o fogo foi verificado.</em></p>
</div>

**Descrição:**
O operador indica se o fogo já foi confirmado visualmente:

| Opção      | Ação do Sistema                                                  |
| ---------- | ---------------------------------------------------------------- |
| ✅ **Sim** | Sistema calcula severidade e sugere alocação imediata            |
| ○ **Não**  | Sistema executa análise de risco na região e aguarda confirmação |

#### 4.3.4 Passo 4 - Confirmação Final

<div align="center">
  <img src="../assets/tela-ocorrencia4.png" alt="Criação - Passo 4" width="80%">
  <p><em>Figura 24: Quarto passo - confirmação e criação da ocorrência.</em></p>
</div>

**Descrição:**
Tela de confirmação com resumo das informações:

**Mensagem do Sistema (Fogo Confirmado):**

> "O sistema executará uma análise de risco na região; Em seguida, alocará a demanda conforme o nível de gravidade da ocorrência."

**Mensagem do Sistema (Fogo Não Confirmado):**

> "O fogo ainda não foi confirmado; o sistema executará uma análise de risco na região enquanto isso."

**Botão:** `Criar Ocorrência`

**Lembrete:** "Lembre-se de manter o status da ocorrência atualizado."

#### 4.3.5 Passo 5 - Confirmação Final (Sem o fogo confirmado)


&ensp;Se o fogo não for confirmado, a ocorrência ainda será criada, mas com um status de "Aguardando Confirmação". O sistema continuará monitorando a região para detectar qualquer atividade suspeita e atualizará o status automaticamente se o fogo for confirmado posteriormente.


<div align="center">
  <img src="../assets/tela-ocorrencia5.png" alt="Criação - Passo 5" width="80%">
  <p><em>Figura 25: Quinto passo - confirmação e criação da ocorrência sem confirmação de fogo.</em></p>
</div>

---

### 5. Correlação com User Stories

A tabela abaixo apresenta a correlação entre os fluxos do protótipo e as User Stories documentadas:

| User Story | Descrição                                                | Fluxo      | Telas Relacionadas                    |
| ---------- | -------------------------------------------------------- | ---------- | ------------------------------------- |
| **US03**   | Visualizar lista de ocorrências ordenadas por prioridade | Fluxo 1    | Tela Inicial, Kanban                  |
| **US04**   | Ver recursos sugeridos pelo sistema                      | Fluxo 1, 2 | Kanban, Detalhes no Mapa              |
| **US05**   | Visualizar nível de severidade (escala 1-5)              | Fluxo 1, 2 | Todas as telas com indicador de nível |
| **US06**   | Visualizar no mapa focos e recursos                      | Fluxo 2    | Tela de Mapa                          |
| **US07**   | Acompanhar status em Kanban                              | Fluxo 1    | Tela de Ocorrências                   |

### 6. Heurísticas de Nielsen Atendidas

O protótipo foi desenvolvido considerando as heurísticas de usabilidade:

| Heurística                           | Implementação                                         |
| ------------------------------------ | ----------------------------------------------------- |
| **Visibilidade do Status**           | Cards de resumo, indicadores de status em tempo real  |
| **Correspondência com o Mundo Real** | Terminologia da área (ocorrência, foco, severidade)   |
| **Controle e Liberdade**             | Navegação livre entre telas, filtros reversíveis      |
| **Consistência e Padrões**           | Design system uniforme, mesmos padrões de interação   |
| **Prevenção de Erros**               | Confirmação antes de criar ocorrência                 |
| **Reconhecimento**                   | Ícones e cores padronizados para níveis de severidade |
| **Flexibilidade**                    | Visualização em Quadro ou Lista                       |
| **Design Minimalista**               | Interface limpa, informações essenciais em destaque   |
| **Recuperação de Erros**             | Mensagens claras de orientação                        |
| **Ajuda e Documentação**             | Tooltips e legendas no mapa                           |
