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
4. [Fluxos de Usabilidade Interativos](#4-fluxos-de-usabilidade-interativos)

## 1. Wireframes

&ensp;Os wireframes apresentam a estrutura básica e o fluxo das principais telas da aplicação, sem detalhes visuais, focando na disposição dos elementos e na navegação.

&ensp;Os wireframes de desktop foram desenvolvidos para resolução padrão de 1440x1024 pixels, considerando o uso em ambientes de trabalho de escritório dos operadores. Além de um grid de 12 colunas.

<div align="center">
  <sub>Figura 1: Tela Login - Wireframe</sub><br>
  <img src="../assets/tela-login-wr.png" alt="Wireframe da Tela de Login" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>


<div align="center">
  <sub>Figura 1: Tela Inicial - Wireframe</sub><br>
  <img src="../assets/tela-inicial-wr.png" alt="Wireframe da Tela Inicial" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

<div align="center">
  <sub>Figura 1: Tela Recursos - Wireframe</sub><br>
  <img src="../assets/tela-recursos-wr.png" alt="Wireframe da Tela de Recursos" style="max-width:100%; height:auto;">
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
  <sub>Figura x: Paleta de Cores</sub><br>
  <img src="../assets/paleta-cores.png" alt="Paleta de Cores" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

&ensp;A tipografia foi selecionada para garantir legibilidade em diferentes tamanhos e contextos de uso. A fonte escolhida é a **"Poppins"**, que oferece uma boa legibilidade e um estilo moderno, alinhado com a identidade visual da Suzano.

- **Poppins Regular**: Utilizada para textos corpo e conteúdo geral.
- **Poppins Medium**: Aplicada em subtítulos e elementos de navegação.
- **Poppins SemiBold**: Reservada para títulos, cabeçalhos e botões de ação.


## 3. Protótipo de Alta Fidelidade

Os protótipos de alta fidelidade apresentam a interface finalizada, incluindo cores, tipografia, elementos visuais e comportamentos interativos.

### Tela de Login

<div align="center">
  <sub>Figura x: Tela de Login - Protótipo de Alta Fidelidade</sub><br>
  <img src="../assets/tela-login-pr.png" alt="tela-login-pr" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela Inicial

A tela inicial foi dividida em duas visualizações diferentes, uma mais técnica destinada ao operador de monitoramento e outra mais simplificada para o gestor executivo, cada uma com seus respectivos elementos e funcionalidades adaptados às necessidades de cada perfil de usuário.

#### Visualização do Operador de Monitoramento

<div align="center">
  <sub>Figura x: Tela Inicial - Operador de Monitoramento</sub><br>
  <img src="../assets/tela-inicial-operador.png" alt="Tela Inicial - Operador de Monitoramento" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

#### Visualização do Gestor Executivo

<div align="center">
  <sub>Figura x: Tela Inicial - Gestor Executivo</sub><br>
  <img src="../assets/tela-inicial-executivo.png" alt="Tela Inicial - Gestor Executivo" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

### Tela de Ocorrências

A tela de ocorrências apresenta uma lista expandida (ou quadro, podendo ser trocado o modo de vizualização) detalhada dos incidentes registrados, com informações como localização, status, recursos alocados e tempo de resposta. A interface é projetada para facilitar a rápida identificação e priorização das ocorrências, utilizando cores para indicar a gravidade e o status de cada incidente.

<div align="center">
  <sub>Figura x: Tela de Ocorrências</sub><br>
  <img src="../assets/tela-ocorrencias-pr.png" alt="Tela de Ocorrências" style="max-width:100%; height:auto;">
  <br><sup>Fonte: Autoria própria (2025).</sup>
</div>

## 4. Fluxos de Usabilidade Interativos

&ensp;Esta seção apresenta 3 fluxos de usabilidade que representam as principais User Stories mapeadas no documento de **Entendimento de UX**. Cada fluxo detalha a jornada do usuário desde o início da interação até a conclusão da tarefa, demonstrando como o sistema atende às necessidades operacionais e estratégicas da Suzano.

