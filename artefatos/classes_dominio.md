# Classes de Domínio do Problema

## 1. Introdução

A programação orientada a objetos (POO) é um paradigma computacional - ou seja, uma forma de escrever códigos e programas - que gira em torno da criação de objetos e da elicitação de suas características e comportamentos. Tendo se popularizado na segunda metade do século XX, essa maneira de programar se mostrou efetiva na representação de problemas complexos da vida real por meio da abstração de aspectos mais específicos e da generalização para a resolução dos desafios.

## 2. Diagrama de classes UML

Para abstrair a realidade e criar modelagems, utiliza-se UML (Unified Modeling Language), uma ferramenta amplamente usada no mercado para a modelagem abstrata de sistemas e entidades antes da implementação. 

Dentre as possibilidades de representação com UML e levando em consideração a POO, escolheu-se o diagrama de classes: uma abstração das entidades presentes no contexto do problema, suas características e comportamentos. Segundo a IBM (2021), modelos e diagramas funcionam como representações de um aplicativo real, onde o modelo oferece a visão abstrata e o diagrama a representação concreta.

Nesse sentido, foi desenvolvido um diagrama em conformidade com as principais classes e relacionamentos que foram identificados a partir dos dados fornececidos pelo parceiro. A seguir, uma representação visual do modelo estrutural junto de uma explicação técnica sobre cada componente.

![diagrama_uml](../assets/diagrama_uml.png)

Ao criar o diagrama de classes do domínio, o problema e suas entidades ficam mapeadas de forma a facilitar modelagens futuras para a implementação de uma solução em grafos, visto que os comportamentos de cada classe e seus relacionamentos já foram elicitados.

## 3. Classes

As classes do domínio representam as entidades participantes do contexto, cada uma contendo características (agora chamadas de atributos) e comportamentos (agora chamados de métodos). Abaixo estão descritas as classes elicitadas para o domínio do problema, e suas implementações em Java podem ser encontradas no seguinte [link](../apps/dominio/):

### 3.1 Report

Representa a entrada bruta de dados de diferentes fontes de comunicação. Registra notificações enviadas por canais como 0800, câmeras de monitoramento ou mensagens no Whatsapp. Cada report é vinculado obrigatoriamente a uma ocorrência através do id_ocorrencia.

- **Atributos:**
    - `id`: Identificador único do report
    - `tipo`: Tipo de fonte do report (0800, câmera, satélite)
    - `timestamp`: Data e hora da criação do report
    - `ocorrencia`: Referência à ocorrência relacionada

- **Métodos:**
    - `getId()`: Retorna o ID do report
    - `getTipo()`: Retorna o tipo do report
    - `getTimestamp()`: Retorna o timestamp do report
    - `getOcorrencia()`: Retorna a ocorrência relacionada

- **Relacionamentos:**
    - **Report → Ocorrência**: *--1 | muitos reports podem estar atrelados a uma ocorrência

### 3.2 Ocorrência

A classe ocorrência gerencia o ciclo de vida de um incidente, desde a abertura até o encerramento. Ela atua como um agregador de Reports e Focos, além de incluir count_reports para contagem de reports e consequentemente priorização de atendimento e o nivel de severidade da ocorrência, além do métodos calcularDistancia() para auxiliar na logística de combate.

- **Atributos:**
    - `id`: Identificador único da ocorrência
    - `nome`: Nome descritivo da ocorrência
    - `status`: Status atual da ocorrência (aberta, em atendimento, encerrada)
    - `iniciado_em`: Data e hora de início da ocorrência
    - `encerrado_em`: Data e hora de encerramento da ocorrência
    - `count_reports`: Contador de reports relacionados
    - `latitude`: Latitude da localização da ocorrência
    - `longitude`: Longitude da localização da ocorrência
    - `nivel`: Nível de risco da ocorrência
    - `id_fazenda`: Identificador da fazenda relacionada
    - `focos`: Lista de focos de incêndio relacionados
    - `reports`: Lista de reports relacionados

- **Métodos:**
    - `getId()`: Retorna o ID da ocorrência
    - `getNome()`: Retorna o nome da ocorrência
    - `getStatus()`: Retorna o status atual
    - `getIniciadoEm()`: Retorna a data/hora de início
    - `getEncerradoEm()`: Retorna a data/hora de encerramento
    - `getCountReports()`: Retorna a contagem de reports
    - `getLatitude()`: Retorna a latitude
    - `getLongitude()`: Retorna a longitude
    - `getNivel()`: Retorna o nível de risco
    - `getIdFazenda()`: Retorna o ID da fazenda
    - `getFocos()`: Retorna a lista de focos
    - `getReports()`: Retorna a lista de reports

- **Relacionamentos:**
    - **Ocorrência → Foco**: 1--* | uma ocorrência possui múltiplos focos
    - **Ocorrência → Report**: 1--* | uma ocorrência possui múltiplos reports
    - **Ocorrência → Fazenda**: 1--1 | uma ocorrência ocorre em uma fazenda

### 3.3 Foco

Define os pontos exatos de atuação do fogo dentro de uma Unidade Produtiva. Permite classificar o tipo de incêndio (copa, rasteiro ou subterrâneo) e metrificar o tempo de combate através dos campos de timestamp.

- **Atributos:**
    - `id`: Identificador único do foco
    - `latitude`: Latitude do foco de incêndio
    - `longitude`: Longitude do foco de incêndio
    - `nivel`: Nível de severidade do foco
    - `status`: Status atual do foco (ativo, controlado, extinto)
    - `iniciado_em`: Data e hora de detecção do foco
    - `finalizado_em`: Data e hora de extinção do foco
    - `tipo_de_incendio`: Tipo de incêndio (copa, rasteiro, subterrâneo)
    - `unidadeProdutiva`: Referência à unidade produtiva onde ocorre o foco
    - `recursosAtendimento`: Lista de recursos alocados para atendimento

- **Métodos:**
    - `atualizar_status()`: Atualiza e retorna o status atual do foco
    - `getId()`: Retorna o ID do foco
    - `getLatitude()`: Retorna a latitude
    - `getLongitude()`: Retorna a longitude
    - `getNivel()`: Retorna o nível de severidade
    - `getStatus()`: Retorna o status atual
    - `getIniciadoEm()`: Retorna a data/hora de início
    - `getFinalizadoEm()`: Retorna a data/hora de finalização
    - `getTipoDeIncendio()`: Retorna o tipo de incêndio
    - `getUnidadeProdutiva()`: Retorna a unidade produtiva relacionada
    - `getRecursosAtendimento()`: Retorna a lista de recursos alocados

- **Método elicitado, mas não implementado:**
    - `calcularDistancia()`: Calcula a distância entre o foco e um rastreador

- **Relacionamentos:**
    - **Foco → UnidadeProdutiva**: 1--1 | um foco ocorre em uma unidade produtiva
    - **Foco → Recurso**: 1--* | um foco pode ser atendido por múltiplos recursos

### 3.4 Recurso

Modela os ativos físicos disponíveis para combate e prevenção. Identifica equipamentos (Aeronaves, 4x4, Caminhões Pipa) e suas capacidades técnicas, como intervalo (em minutos) necessário para que o recurso seja despachado após o acionamento, quantidade do recurso e de brigadistas, localização e área de cobertura.

- **Atributos:**
    - `id_recurso`: Identificador único do recurso
    - `brigadistas`: Quantidade de brigadistas disponíveis
    - `area_cobertura`: Área de cobertura do recurso
    - `tempo_preparacao`: Tempo necessário para preparação e despacho (em minutos)
    - `latitude`: Latitude da localização do recurso
    - `longitude`: Longitude da localização do recurso

- **Métodos:**
    - `getIdRecurso()`: Retorna o ID do recurso
    - `getBrigadistas()`: Retorna a quantidade de brigadistas
    - `getAreaCobertura()`: Retorna a área de cobertura
    - `getTempoPreparacao()`: Retorna o tempo de preparação
    - `getLatitude()`: Retorna a latitude
    - `getLongitude()`: Retorna a longitude

- **Métodos elicitados, mas não implementados:**
    - `atualizar_brigadista()`: Atualiza a quantidade de brigadistas disponíveis
    - `atualizar_localizacao()`: Atualiza a localização do recurso

- **Relacionamentos:**
    - **Recurso → Rastreador**: *--1 | múltiplos recursos são armazenados em um rastreador
    - **Recurso → Foco**: *--* | um recurso atende múltiplos focos

### 3.5 Rastreador

Representa as bases físicas onde os recursos ficam estacionados, mantendo uma lista de recursos_disponiveis e suas coordenadas fixas para facilitar a alocação em caso de emergência.

- **Atributos:**
    - `id`: Identificador único do rastreador
    - `latitude`: Latitude da base de recursos
    - `longitude`: Longitude da base de recursos
    - `recursos_disponiveis`: Lista de recursos disponíveis na base

- **Métodos:**
    - `getId()`: Retorna o ID do rastreador
    - `getLatitude()`: Retorna a latitude
    - `getLongitude()`: Retorna a longitude
    - `getRecursosDisponiveis()`: Retorna a lista de recursos disponíveis

- **Método elicitado, mas não implementado:**
    - `atualizar_disponibilidade()`: Atualiza e retorna a lista de recursos disponíveis

- **Relacionamentos:**
    - **Rastreador → Recurso**: 1--* | um rastreador armazena múltiplos recursos

### 3.6 Unidade Florestal

Representa a maior divisão administrativa da Suzano, organizada por estados. Agrupa múltiplos núcleos operacionais.

- **Atributos:**
    - `id`: Identificador único da unidade florestal
    - `estado`: Estado onde a unidade está localizada
    - `nome`: Nome da unidade florestal
    - `nucleos`: Lista de núcleos pertencentes à unidade

- **Métodos:**
    - `getId()`: Retorna o ID da unidade florestal
    - `getEstado()`: Retorna o estado
    - `getNome()`: Retorna o nome da unidade
    - `getNucleos()`: Retorna a lista de núcleos

- **Relacionamentos:**
    - **UnidadeFlorestal → Núcleo**: 1--* | uma unidade florestal possui múltiplos núcleos

### 3.7 Núcleo

Representa uma subdivisão da Unidade Florestal, agrupando fazendas de uma mesma região operacional.

- **Atributos:**
    - `id`: Identificador único do núcleo
    - `nome`: Nome do núcleo
    - `unidade`: Referência à unidade florestal
    - `fazendas`: Lista de fazendas do núcleo

- **Métodos:**
    - `getId()`: Retorna o ID do núcleo
    - `getNome()`: Retorna o nome do núcleo
    - `getUnidade()`: Retorna a unidade florestal relacionada
    - `getFazendas()`: Retorna a lista de fazendas

- **Relacionamentos:**
    - **Núcleo → UnidadeFlorestal**: 1--1 | um núcleo pertence a uma unidade florestal
    - **Núcleo → Fazenda**: 1--* | um núcleo tem múltiplas fazendas

### 3.8 Fazenda

Representa uma propriedade rural da Suzano ou não e que tem identificação legal (CNPJ) e localização específica.

- **Atributos:**
    - `id`: Identificador único da fazenda
    - `nome`: Nome da fazenda
    - `cnpj`: CNPJ da fazenda
    - `endereco`: Endereço da fazenda
    - `nucleo`: Referência ao núcleo ao qual pertence
    - `unidadesProdutivas`: Lista de unidades produtivas da fazenda

- **Métodos:**
    - `getId()`: Retorna o ID da fazenda
    - `getNome()`: Retorna o nome da fazenda
    - `getCnpj()`: Retorna o CNPJ
    - `getEndereco()`: Retorna o endereço
    - `getNucleo()`: Retorna o núcleo relacionado
    - `getUnidadesProdutivas()`: Retorna a lista de unidades produtivas

- **Relacionamentos:**
    - **Fazenda → Núcleo**: 1--1 | uma fazenda pertence a um núcleo
    - **Fazenda → UnidadeProdutiva**: 1--* | uma fazenda dispõe múltiplas unidades produtivas

### 3.9 Unidade Produtiva

Representa áreas específicas de plantio dentro de uma fazenda, onde ocorre a produção florestal efetiva.

- **Atributos:**
    - `id`: Identificador único da unidade produtiva
    - `nome`: Nome da unidade produtiva
    - `fazenda`: Referência à fazenda à qual pertence
    - `infosAmbientais`: Lista de informações ambientais coletadas
    - `focos`: Lista de focos de incêndio ocorridos na área

- **Métodos:**
    - `getId()`: Retorna o ID da unidade produtiva
    - `getNome()`: Retorna o nome da unidade
    - `getFazenda()`: Retorna a fazenda relacionada
    - `getInfosAmbientais()`: Retorna a lista de informações ambientais
    - `getFocos()`: Retorna a lista de focos

- **Relacionamentos:**
    - **UnidadeProdutiva → Fazenda**: 1--1 | uma unidade produtiva pertence a uma fazenda
    - **UnidadeProdutiva → InfosAmbientais**: 1--* | uma unidade produtiva contém múltiplas informações ambientais
    - **UnidadeProdutiva → Foco**: 1--* | uma unidade produtiva tem múltiplos focos

### 3.10 Informações Ambientais

Armazena dados históricos e atuais sobre condições ambientais que influenciam o risco de incêndios, incluindo clima, bioma e índices de material combustível.

- **Atributos:**
    - `id`: Identificador único das informações ambientais
    - `data_coleta`: Data e hora da coleta dos dados
    - `bioma`: Tipo de bioma da região
    - `topografia`: Características topográficas da área
    - `historico_temperatura`: Histórico de temperaturas
    - `historico_incendios`: Histórico de incêndios anteriores
    - `historico_chuvas`: Histórico de precipitação
    - `ima`: Índice de Material Combustível
    - `unidadeProdutiva`: Referência à unidade produtiva

- **Métodos:**
    - `getId()`: Retorna o ID das informações ambientais
    - `getDataColeta()`: Retorna a data de coleta
    - `getBioma()`: Retorna o tipo de bioma
    - `getTopografia()`: Retorna a topografia
    - `getHistoricoTemperatura()`: Retorna o histórico de temperatura
    - `getHistoricoIncendios()`: Retorna o histórico de incêndios
    - `getHistoricoChuvas()`: Retorna o histórico de chuvas
    - `getIma()`: Retorna o índice de material combustível
    - `getUnidadeProdutiva()`: Retorna a unidade produtiva relacionada

- **Relacionamentos:**
    - **InfosAmbientais → UnidadeProdutiva**: 1--1 | informações ambientais pertencem a uma unidade produtiva

## 4. Testes

Os testes unitários são testes responsáveis por assegurar que as menores unidades de código funcionem de acordo com o comportamento esperado, sendo elas as funções e métodos dos programas. No contexto do projeto, em que utiliza-se, o foco dos teste unitários foi assegurar o comportamento dos métodos das classes implementadas.

Para executar os testes, foram descritos cenários de testes para cada método e foi criada uma classe de teste para cada classe já implementada. Além disso, o JUnit foi escolhido como framework para testes, visto a sua facilidade de uso e ferramentas já prontas.

Abaixo, estão descritos os casos de teste divididos por classes e métodos. Ainda, foram divididos os testes em dois tipos: primários (aqueles que testam funcionalidades como constructor e getters) e secundários (aqueles que testam validações de tipos).

### 4.0 Como rodar os testes

Requisitos:
- Java 17 instalado
- Maven instalado

Instalação (para Linux/Ubuntu):

```bash
sudo apt-get update
sudo apt-get install -y openjdk-17-jdk maven
```

Comandos:

```bash
cd apps/dominio
```

```bash
mvn -version
```

```bash
mvn test
```

Para limpar e executar novamente os testes:

```bash
mvn clean test
```

### 4.1 Report

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T01 | construtor `Report(...)`, getters | Cria report com valores válidos e valida getters principais | Primário | Passou |
| T02 | `getId()` | Retorna ID correto | Primário | Passou |
| T03 | `getTipo()` | Retorna tipo correto | Primário | Passou |
| T04 | `getTimestamp()` | Retorna timestamp correto | Primário | Passou |
| T05 | `getIdOcorrencia()` | Retorna ID da ocorrência associada | Primário | Passou |
| T06 | construtor `Report(...)`, `getTipo()` | Cria report do tipo câmera | Primário | Passou |
| T07 | construtor `Report(...)`, `getTipo()` | Cria report do tipo satélite | Primário | Passou |
| T08 | construtor `Report(...)` | Falha com id inválido | Secundário | Passou |
| T09 | construtor `Report(...)` | Falha com tipo nulo | Secundário | Passou |
| T10 | construtor `Report(...)` | Falha com tipo vazio | Secundário | Passou |
| T11 | construtor `Report(...)` | Falha com timestamp nulo | Secundário | Passou |
| T12 | construtor `Report(...)` | Falha com id_ocorrencia inválido | Secundário | Passou |

### 4.2 Ocorrência

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T13 | construtor `Ocorrencia(...)`, getters | Cria ocorrência com valores válidos | Primário | Passou |
| T14 | `getIdFocos()`, `getIdReports()` | Listas de IDs de focos e reports iniciam vazias | Primário | Passou |
| T15 | `getEncerradoEm()` | `encerrado_em` inicia como `null` | Primário | Passou |
| T16 | `calcularDistancia()` | Calcula distância com comportamento atual | Primário | Passou |
| T17 | getters da classe | Valida todos os getters | Primário | Passou |
| T18 | construtor `Ocorrencia(...)`, `getNivel()` | Cria ocorrência com nível baixo | Primário | Passou |
| T19 | construtor `Ocorrencia(...)`, `getNivel()` | Cria ocorrência com nível médio | Primário | Passou |
| T20 | construtor `Ocorrencia(...)` | Falha com id inválido | Secundário | Passou |
| T21 | construtor `Ocorrencia(...)` | Falha com nome nulo | Secundário | Passou |
| T22 | construtor `Ocorrencia(...)` | Falha com status vazio | Secundário | Passou |
| T23 | construtor `Ocorrencia(...)` | Falha com iniciado_em nulo | Secundário | Passou |
| T24 | construtor `Ocorrencia(...)` | Falha com count_reports negativo | Secundário | Passou |
| T25 | construtor `Ocorrencia(...)` | Falha com latitude inválida | Secundário | Passou |
| T26 | construtor `Ocorrencia(...)` | Falha com longitude inválida | Secundário | Passou |
| T27 | construtor `Ocorrencia(...)` | Falha com nível vazio | Secundário | Passou |
| T28 | construtor `Ocorrencia(...)` | Falha com id_fazenda inválido | Secundário | Passou |

### 4.3 Foco

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T29 | construtor `Foco(...)`, getters | Cria foco e valida campos principais | Primário | Passou |
| T30 | `getFinalizadoEm()` | `finalizado_em` inicia como `null` | Primário | Passou |
| T31 | `getIdRecursosAtendimento()` | Lista de recursos inicia vazia | Primário | Passou |
| T32 | `atualizar_status(Status)` | Atualiza status e retorna novo valor | Primário | Passou |
| T33 | construtor `Foco(...)`, `getTipoDeIncendio()` | Foco do tipo rasteiro | Primário | Passou |
| T34 | construtor `Foco(...)`, `getTipoDeIncendio()` | Foco do tipo subterrâneo | Primário | Passou |
| T35 | construtor `Foco(...)`, `getStatus()` | Foco com status encerrado | Primário | Passou |
| T36 | getters da classe | Valida todos os getters | Primário | Passou |
| T37 | construtor `Foco(...)` | Falha com id inválido | Secundário | Passou |
| T38 | construtor `Foco(...)` | Falha com latitude inválida | Secundário | Passou |
| T39 | construtor `Foco(...)` | Falha com longitude inválida | Secundário | Passou |
| T40 | construtor `Foco(...)` | Falha com nível vazio | Secundário | Passou |
| T41 | `atualizar_status(Status)` | Falha com status nulo | Secundário | Passou |
| T42 | construtor `Foco(...)` | Falha com iniciado_em nulo | Secundário | Passou |
| T43 | construtor `Foco(...)` | Falha com tipo_de_incendio vazio | Secundário | Passou |
| T44 | construtor `Foco(...)` | Falha com id_unidade_produtiva inválido | Secundário | Passou |
| T45 | `atualizar_status(Status)` | Transição de EM_ATENDIMENTO para ENCERRADO com finalizado_em | Primário | Passou |
| T46 | `atualizar_status(Status)` | Transição de EM_ATENDIMENTO para INICIADO | Primário | Passou |

### 4.4 Recurso

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T47 | construtor `Recurso(...)`, getters | Cria recurso com valores válidos | Primário | Passou |
| T48 | `getIdRecurso()` | Retorna ID do recurso | Primário | Passou |
| T49 | `getBrigadistas()` | Retorna quantidade de brigadistas | Primário | Passou |
| T50 | `getAreaCobertura()` | Retorna área de cobertura | Primário | Passou |
| T51 | `getTempoPreparacao()` | Retorna tempo de preparação | Primário | Passou |
| T52 | `getLatitude()` | Retorna latitude com delta | Primário | Passou |
| T53 | `getLongitude()` | Retorna longitude com delta | Primário | Passou |
| T54 | construtor `Recurso(...)`, `getBrigadistas()` | Recurso com poucos brigadistas | Primário | Passou |
| T55 | construtor `Recurso(...)`, `getBrigadistas()` | Recurso com muitos brigadistas | Primário | Passou |
| T56 | construtor `Recurso(...)`, `getTempoPreparacao()` | Recurso com tempo de preparação rápido | Primário | Passou |
| T57 | construtor `Recurso(...)` | Falha com id inválido | Secundário | Passou |
| T58 | construtor `Recurso(...)` | Falha com brigadistas negativos | Secundário | Passou |
| T59 | construtor `Recurso(...)` | Falha com área de cobertura vazia | Secundário | Passou |
| T60 | construtor `Recurso(...)` | Falha com tempo de preparação negativo | Secundário | Passou |
| T61 | construtor `Recurso(...)` | Falha com latitude inválida | Secundário | Passou |
| T62 | construtor `Recurso(...)` | Falha com longitude inválida | Secundário | Passou |

### 4.5 Rastreador

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T63 | construtor `Rastreador(...)`, getters | Cria rastreador com valores válidos | Primário | Passou |
| T64 | `getIdRecursosDisponiveis()` | Lista de recursos inicia vazia | Primário | Passou |
| T65 | `getId()` | Retorna ID do rastreador | Primário | Passou |
| T66 | `getLatitude()` | Retorna latitude com delta | Primário | Passou |
| T67 | `getLongitude()` | Retorna longitude com delta | Primário | Passou |
| T68 | `getIdLocal()` | Retorna ID local armazenado | Primário | Passou |
| T69 | `getIdRecursosDisponiveis()` | Retorna lista de recursos disponíveis | Primário | Passou |
| T68 | `getIdLocal()` | Retorna ID local armazenado | Primário | Passou |
| T69 | `getIdRecursosDisponiveis()` | Retorna lista de recursos disponíveis | Primário | Passou |
| T70 | construtor `Rastreador(...)`, `getLatitude()`, `getLongitude()` | Rastreador em localização diferente | Primário | Passou |
| T71 | construtor `Rastreador(...)` | Falha com id inválido | Secundário | Passou |
| T72 | construtor `Rastreador(...)` | Falha com id_local inválido | Secundário | Passou |
| T73 | construtor `Rastreador(...)` | Falha com latitude inválida | Secundário | Passou |
| T74 | construtor `Rastreador(...)` | Falha com longitude inválida | Secundário | Passou |

### 4.6 Unidade Florestal

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T75 | construtor `UnidadeFlorestal(...)`, getters | Cria unidade florestal com valores válidos | Primário | Passou |
| T76 | `getIdNucleos()` | Lista de núcleos inicia vazia | Primário | Passou |
| T77 | `getId()` | Retorna ID da unidade florestal | Primário | Passou |
| T78 | `getEstado()` | Retorna estado | Primário | Passou |
| T79 | `getNome()` | Retorna nome | Primário | Passou |
| T80 | `getIdNucleos()` | Retorna lista de IDs de núcleos | Primário | Passou |
| T81 | construtor `UnidadeFlorestal(...)`, `getEstado()`, `getNome()` | Unidade florestal em MG | Primário | Passou |
| T82 | construtor `UnidadeFlorestal(...)`, `getEstado()`, `getNome()` | Unidade florestal no ES | Primário | Passou |
| T83 | construtor `UnidadeFlorestal(...)` | Falha com id inválido | Secundário | Passou |
| T84 | construtor `UnidadeFlorestal(...)` | Falha com estado vazio | Secundário | Passou |
| T85 | construtor `UnidadeFlorestal(...)` | Falha com nome vazio | Secundário | Passou |

### 4.7 Núcleo

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T86 | construtor `Nucleo(...)`, getters | Cria núcleo com valores válidos | Primário | Passou |
| T87 | `getIdFazendas()` | Lista de IDs de fazendas inicia vazia | Primário | Passou |
| T88 | `getId()` | Retorna ID do núcleo | Primário | Passou |
| T89 | `getNome()` | Retorna nome do núcleo | Primário | Passou |
| T90 | `getIdUnidadeFlorestal()` | Retorna ID da unidade florestal relacionada | Primário | Passou |
| T91 | `getIdFazendas()` | Retorna lista de IDs de fazendas | Primário | Passou |
| T92 | construtor `Nucleo(...)`, `getNome()` | Núcleo norte | Primário | Passou |
| T93 | construtor `Nucleo(...)`, `getNome()` | Núcleo leste | Primário | Passou |
| T94 | construtor `Nucleo(...)` | Falha com id inválido | Secundário | Passou |
| T95 | construtor `Nucleo(...)` | Falha com nome vazio | Secundário | Passou |
| T96 | construtor `Nucleo(...)` | Falha com id_unidade_florestal inválido | Secundário | Passou |

### 4.8 Fazenda

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T97 | construtor `Fazenda(...)`, getters | Cria fazenda com valores válidos | Primário | Passou |
| T98 | `getIdUnidadesProdutivas()` | Lista de IDs de unidades produtivas inicia vazia | Primário | Passou |
| T99 | `getId()` | Retorna ID da fazenda | Primário | Passou |
| T100 | `getNome()` | Retorna nome da fazenda | Primário | Passou |
| T101 | `getCnpj()` | Retorna CNPJ da fazenda | Primário | Passou |
| T102 | `getEndereco()` | Retorna endereço da fazenda | Primário | Passou |
| T103 | `getIdNucleo()` | Retorna ID do núcleo relacionado | Primário | Passou |
| T104 | `getIdUnidadesProdutivas()` | Retorna lista de IDs de unidades produtivas | Primário | Passou |
| T105 | construtor `Fazenda(...)`, `getCnpj()` | Fazenda com outro CNPJ | Primário | Passou |
| T106 | construtor `Fazenda(...)` | Falha com id inválido | Secundário | Passou |
| T107 | construtor `Fazenda(...)` | Falha com nome vazio | Secundário | Passou |
| T108 | construtor `Fazenda(...)` | Falha com cnpj vazio | Secundário | Passou |
| T109 | construtor `Fazenda(...)` | Falha com endereco vazio | Secundário | Passou |
| T110 | construtor `Fazenda(...)` | Falha com id_nucleo inválido | Secundário | Passou |

### 4.9 Unidade Produtiva

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T111 | construtor `UnidadeProdutiva(...)`, getters | Cria unidade produtiva com valores válidos | Primário | Passou |
| T112 | `getIdInfosAmbientais()`, `getIdFocos()` | Listas de IDs iniciam vazias | Primário | Passou |
| T113 | `getId()` | Retorna ID da unidade produtiva | Primário | Passou |
| T114 | `getNome()` | Retorna nome da unidade produtiva | Primário | Passou |
| T115 | `getIdFazenda()` | Retorna ID da fazenda relacionada | Primário | Passou |
| T116 | `getIdInfosAmbientais()` | Retorna lista de IDs de infos ambientais | Primário | Passou |
| T117 | `getIdFocos()` | Retorna lista de IDs de focos | Primário | Passou |
| T118 | construtor `UnidadeProdutiva(...)`, `getNome()` | Unidade produtiva com nome diferente | Primário | Passou |
| T119 | construtor `UnidadeProdutiva(...)`, `getIdFazenda()` | Múltiplas unidades produtivas para a mesma fazenda | Primário | Passou |
| T120 | construtor `UnidadeProdutiva(...)` | Falha com id inválido | Secundário | Passou |
| T121 | construtor `UnidadeProdutiva(...)` | Falha com nome vazio | Secundário | Passou |
| T122 | construtor `UnidadeProdutiva(...)` | Falha com id_fazenda inválido | Secundário | Passou |

### 4.10 Informações Ambientais

| ID | Método | Cenário de teste | Tipo | Status |
| --- | --- | --- | --- | --- |
| T123 | construtor `InfosAmbientais(...)`, getters | Cria infos ambientais com valores válidos | Primário | Passou |
| T124 | `getId()` | Retorna ID das informações ambientais | Primário | Passou |
| T125 | `getDataColeta()` | Retorna data de coleta | Primário | Passou |
| T126 | `getBioma()` | Retorna bioma | Primário | Passou |
| T127 | `getTopografia()` | Retorna topografia | Primário | Passou |
| T128 | `getHistoricoTemperatura()` | Retorna histórico de temperatura | Primário | Passou |
| T129 | `getHistoricoIncendios()` | Retorna histórico de incêndios | Primário | Passou |
| T130 | `getHistoricoChuvas()` | Retorna histórico de chuvas | Primário | Passou |
| T131 | `getIma()` | Retorna IMA | Primário | Passou |
| T132 | `getIdUnidadeProdutiva()` | Retorna ID da unidade produtiva relacionada | Primário | Passou |
| T133 | construtor `InfosAmbientais(...)`, `getBioma()` | Bioma Mata Atlântica | Primário | Passou |
| T134 | construtor `InfosAmbientais(...)`, `getIma()` | IMA alto | Primário | Passou |
| T135 | construtor `InfosAmbientais(...)`, `getTopografia()` | Topografia montanhosa | Primário | Passou |
| T136 | construtor `InfosAmbientais(...)` | Falha com id inválido | Secundário | Passou |
| T137 | construtor `InfosAmbientais(...)` | Falha com data de coleta nula | Secundário | Passou |
| T138 | construtor `InfosAmbientais(...)` | Falha com bioma vazio | Secundário | Passou |
| T139 | construtor `InfosAmbientais(...)` | Falha com topografia vazia | Secundário | Passou |
| T140 | construtor `InfosAmbientais(...)` | Falha com histórico de temperatura vazio | Secundário | Passou |
| T141 | construtor `InfosAmbientais(...)` | Falha com histórico de incêndios vazio | Secundário | Passou |
| T142 | construtor `InfosAmbientais(...)` | Falha com histórico de chuvas vazio | Secundário | Passou |
| T143 | construtor `InfosAmbientais(...)` | Falha com IMA negativo | Secundário | Passou |
| T144 | construtor `InfosAmbientais(...)` | Falha com id_unidade_produtiva inválido | Secundário | Passou |

Com a criação e execução dos testes unitários, foi possível validar o comportamento esperado dentro das classes do domínio e entender como os dados são tratados pelas funções, garantindo maior precisão no tratamento dos dados ao longo do crescimento do projeto e mais segurança sobre o retorno de chamadas de funções.

## 5. Conclusão e próximos passos

O entendimento do domínio e do problema trazido pelo parceiro é um processo iterativo: conforme mais dados e mais contato se tem com o problema, mais a modelagem do domínio fará sentido. Pensando nisso, é possível que a modelagem seja modificada ao longo das próximas sprints, trazendo mais informações e corrigindo informações existentes. Contudo, é esperado que a modelagem atual seja suficiente para a primeira versão da modelagem do domínio e do problema de forma matemática e algorítmica. Nas próximas sprints, serão implementados os métodos já elicitados na seção 3 e novos testes de validação serão escritos.

## 6. Referências bibliográficas

IBM. Modelos e Diagramas UML. Rational Software Architect Standard Edition, versão 7.5.0. 2021. Disponível em: https://www.ibm.com/docs/pt-br/rsas/7.5.0?topic=models-uml-diagrams. Acesso em: 9 fev. 2026.