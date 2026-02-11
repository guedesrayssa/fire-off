# Classes de Domínio do Problema

## 1. Introdução

A programação orientada a objetos (POO) é um paradigma computacional - ou seja, uma forma de escrever códigos e programas - que gira em torno da criação de objetos e da elicitação de suas características e comportamentos. Tendo se popularizado na segunda metade do século XX, essa maneira de programar se mostrou efetiva na representação de problemas complexos da vida real por meio da abstração de aspectos mais específicos e da generalização para a resolução dos desafios.

## 2. Diagrama de classes UML

Para abstrair a realidade e criar modelagems, utiliza-se UML (Unified Modeling Language), uma ferramenta amplamente usada no mercado para a modelagem abstrata de sistemas e entidades antes da implementação. 

Dentre as possibilidades de representação com UML e levando em consideração a POO, escolheu-se o diagrama de classes: uma abstração das entidades presentes no contexto do problema, suas características e comportamentos. Segundo a IBM (2021), modelos e diagramas funcionam como representações de um aplicativo real, onde o modelo oferece a visão abstrata e o diagrama a representação concreta.

Nesse sentido, foi desenvolvido um diagrama em conformidade com as principais classes e relacionamentos que foram identificados a partir dos dados fornececidos pelo parceiro. A seguir, uma representação visual do modelo estrutural junto de uma explicação técnica sobre cada componente.

![diagrama_uml](../assets/diagrama_uml.png)

## 3. Classes

As classes do domínio representam as entidades participantes do contexto, cada uma contendo características (agora chamadas de atributos) e comportamentos (agora chamados de métodos). Abaixo estão descritas as classes elicitadas para o domínio do problema, e suas implementações em Java podem ser encontradas no seguinte [link](../apps/dominio/):

### 3.1 Report

Representa a entrada bruta de dados de diferentes fontes de comunicação. Registra notificações enviadas por canais como 0800, câmeras de monitoramento ou satélites. Cada report é vinculado obrigatoriamente a uma ocorrência através do id_ocorrencia.

**Atributos:**

**Métodos:**

### 3.2 Ocorrência

A classe ocorrência gerencia o ciclo de vida de um incidente, desde a abertura até o encerramento. Ela atua como um agregador de Reports e Focos, além de incluir count_reports para contagem de reports e consequentemente priorização de atendimento e o nivel de severidade da ocorrência, além do métodos calcularDistancia() para auxiliar na logística de combate.

**Atributos:**

**Métodos:**

### 3.3 Foco

Define os pontos exatos de atuação do fogo dentro de uma área maior. Permite classificar o tipo de incêndio (copa, rasteiro ou subterrâneo) e metrificar o tempo de combate através dos campos de timestamp.

**Atributos:**

**Métodos:**

### 3.4 Recurso

Modela os ativos físicos disponíveis para combate e prevenção. Identifica equipamentos (Aeronaves, 4x4, Caminhões Pipa) e suas capacidades técnicas, como intervalo (em minutos) necessário para que o recurso seja despachado após o acionamento, quantidade do recurso e de brigadistas, localização e área de cobertura.

**Atributos:**

**Métodos:**

### 3.5 Rastreador

Funciona como o inventário geolocalizado da Suzano. Representa as bases físicas onde os recursos ficam estacionados, mantendo uma lista de recursos_disponiveis e suas coordenadas fixas para facilitar a alocação em caso de emergência.

**Atributos:**

**Métodos:**

## 4. Testes

## 5. Conclusão

## 6. Referências bibliográficas

IBM. Modelos e Diagramas UML. Rational Software Architect Standard Edition, versão 7.5.0. 2021. Disponível em: https://www.ibm.com/docs/pt-br/rsas/7.5.0?topic=models-uml-diagrams. Acesso em: 9 fev. 2026.