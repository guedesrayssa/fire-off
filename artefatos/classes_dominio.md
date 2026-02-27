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

As classes do domínio representam as entidades participantes do contexto, cada uma contendo características (agora chamadas de atributos) e comportamentos (agora chamados de métodos). Abaixo estão descritas as classes elicitadas para o domínio do problema, e suas implementações em Java podem ser encontradas no seguinte [link](../apps/core/):

### 3.1 FireReport (Reporte de Incêndio)

Representa uma notificação inicial de um potencial foco de incêndio, antes da confirmação. Registra notificações enviadas por diferentes fontes como satélites, torres de vigilância, patrulhas, cidadãos, sensores IoT ou vigilância aérea. Cada reporte pode ser vinculado a uma ocorrência (Incident) e inclui informações de localização e verificação.

- **Atributos principais:**
    - `id`: identificador único do reporte
    - `source`: fonte do reporte (enum `ReportSource`)
    - `reportedLocation`: localização geográfica reportada (`GeoPoint`)
    - `reportedAt`: timestamp do reporte
    - `verified`: indica se o reporte foi verificado em campo
    - `notes`: observações adicionais

- **Métodos implementados:**
    - `verify()`: marca o reporte como verificado em campo
    - `isAutomatedSource()`: verifica se a fonte é automatizada
    - `isHumanSource()`: verifica se a fonte é humana
    - `distanceTo(FireReport)`: calcula distância até outro reporte

- **Relacionamentos:**
    - **FireReport o-- Incident ( *..1 )**: agregação | muitos reportes podem estar atrelados a uma ocorrência

### 3.2 Incident (Ocorrência)

A classe Incident gerencia o ciclo de vida de um incidente de incêndio, desde a abertura até a resolução. Ela atua como um agregador de reportes (`FireReport`), mantendo o histórico de status e a demanda de recursos por tipo. Substitui a antiga classe "Foco", consolidando a gestão de pontos de incêndio em uma única entidade.

- **Atributos principais:**
    - `id`: identificador único da ocorrência
    - `farm`: fazenda onde ocorreu o incêndio
    - `centerLocation`: localização central calculada (`GeoPoint`)
    - `currentStatus`: status atual (enum `IncidentStatus`)
    - `level`: nível de gravidade (1-5)
    - `riskFactor`: fator de risco calculado
    - `estimatedAreaHectares`: área estimada afetada
    - `resourceDemands`: mapa de demandas por tipo de recurso
    - `statusHistory`: histórico de transições de status

- **Métodos implementados:**
    - `startResponse()`: inicia a operação de resposta (OPEN → IN_PROGRESS)
    - `changeStatus(IncidentStatus)`: altera o status com registro no histórico
    - `addReport(FireReport)`: adiciona um reporte e recalcula o centro
    - `setResourceDemand(ResourceType, int)`: define demanda por tipo de recurso
    - `getTotalResourceDemand()`: retorna demanda total de recursos
    - `isActive()`: verifica se a ocorrência está ativa
    - `getDuration()`: calcula a duração da ocorrência

- **Relacionamentos:**
    - **Incident o-- FireReport ( 1..* )**: agregação | uma ocorrência agrega múltiplos reportes
    - **Incident -- Farm ( *..1 )**: associação | uma ocorrência ocorre em uma fazenda
    - **Incident -- Resource ( *..* )**: associação | uma ocorrência pode ter múltiplos recursos alocados

### 3.3 Resource (Recurso)

Modela os ativos físicos disponíveis para combate a incêndio, como brigadas, caminhões-pipa, veículos 4x4 ou aeronaves. Cada recurso tem sua própria localização geográfica e características operacionais (velocidade, tempo de mobilização).

**Ciclo de vida operacional:** AVAILABLE → DISPATCHED → ON_SITE → RETURNING → AVAILABLE

**Relação com clustering:** Antes de executar o algoritmo de alocação, recursos próximos do mesmo tipo são agrupados em `DynamicResourceCluster` para reduzir o tamanho do grafo de fluxo. A localização do recurso é usada nesse processo de clustering.

- **Atributos principais:**
    - `id`: identificador único do recurso
    - `name`: nome do recurso
    - `type`: tipo do recurso (enum `ResourceType`)
    - `status`: status operacional (enum `OperationalStatus`)
    - `location`: localização atual (`GeoPoint`)
    - `assignedIncident`: ocorrência atualmente atribuída

- **Métodos implementados:**
    - `dispatch()`: despacha o recurso para uma ocorrência
    - `arriveOnSite()`: marca chegada no local
    - `startReturn()`: inicia retorno à base
    - `returnToBase()`: marca retorno e disponibilidade
    - `setMaintenance()` / `setOutOfService()`: coloca recurso indisponível
    - `isAvailable()` / `isOperating()` / `isUnavailable()`: consultas de status
    - `estimateResponseTimeMinutes(GeoPoint)`: estima tempo de resposta
    - `canReachWithin(GeoPoint, int)`: verifica se alcança destino no tempo

- **Relacionamentos:**
    - **Resource -- Incident ( *..* )**: associação | um recurso pode atender múltiplas ocorrências
    - **Resource -- DynamicResourceCluster**: agrupamento | recursos podem ser agrupados para otimização

### 3.4 BaseStation (Estação Base)

Representa uma instalação fixa como torre de vigilância, quartel de bombeiros ou ponto de apoio operacional. Serve como referência geográfica fixa, sem manter lista de recursos associados (simplificado em relação à versão anterior "Rastreador").

- **Atributos principais:**
    - `id`: identificador único da estação
    - `name`: nome da estação
    - `location`: localização geográfica (`GeoPoint`)

- **Métodos implementados:**
    - `distanceTo(GeoPoint)`: calcula distância até um ponto

### 3.5 DynamicResourceCluster (Cluster Dinâmico de Recursos)

Representa um agrupamento dinâmico de recursos para otimização do algoritmo de alocação. Em vez de modelar cada recurso como nó individual no grafo (o que faria o grafo crescer demais em cenários com milhares de recursos), esta classe representa um conjunto de recursos próximos e do mesmo tipo agregado num único nó.

**Conceito:** Antes de rodar o algoritmo de Min-Cost Flow, um passo de pré-processamento agrupa recursos que estão geograficamente próximos e compartilham o mesmo tipo. Cada cluster vira um nó no grafo com capacidade igual à quantidade de recursos agrupados. Isso transforma o problema de alocação binária (cada recurso vai ou não) em um problema de fluxo (quantos recursos do cluster vão para cada ocorrência).

**Centróide:** O centróide do cluster é usado para calcular distâncias e custos de deslocamento até as ocorrências. Como os recursos estão próximos entre si, essa aproximação é razoável e simplifica muito o grafo.

**Algoritmos de agrupamento possíveis:**
- Agrupamento por grade espacial (dividir o mapa em células)
- K-means ou DBSCAN para clustering baseado em densidade
- Agrupamento por distância máxima entre recursos
- Uso de estruturas espaciais como R-tree ou quadtree

**Nota:** Esta classe é imutável após construção e deve ser gerada pelo algoritmo de clustering antes de cada execução do MCF.

- **Atributos principais:**
    - `id`: identificador único do cluster
    - `type`: tipo dos recursos agrupados (enum `ResourceType`)
    - `centroid`: ponto central do cluster (`GeoPoint`)
    - `resourceCount`: quantidade de recursos no cluster (= capacidade no grafo)
    - `averageSpeedKmh`: velocidade média dos recursos
    - `averageMobilizationTimeMinutes`: tempo médio de mobilização

- **Métodos implementados:**
    - `getCapacity()`: retorna capacidade do nó no grafo (sinônimo de resourceCount)
    - `distanceTo(GeoPoint)`: calcula distância do centróide até destino
    - `estimateResponseTimeMinutes(GeoPoint)`: estima tempo de resposta (mobilização + deslocamento)
    - `canReachWithin(GeoPoint, double)`: verifica se alcança destino no tempo limite

### 3.6 ForestUnit (Unidade Florestal)

Representa a maior divisão de áreas florestais da Suzano, organizada por estados. Agrupa múltiplos núcleos operacionais.

- **Atributos principais:**
    - `id`: identificador único
    - `name`: nome da unidade
    - `state`: estado da federação
    - `centerLocation`: localização central (`GeoPoint`)
    - `totalAreaHectares`: área total em hectares

- **Métodos implementados:**
    - `addNucleus(Nucleus)`: adiciona um núcleo
    - `getTotalFarmCount()`: conta fazendas em todos os núcleos
    - `getTotalProductiveUnitCount()`: conta unidades produtivas
    - `findNucleusByName(String)`: busca núcleo por nome

- **Relacionamentos:**
    - **ForestUnit *-- Nucleus ( 1..* )**: composição | uma unidade florestal possui múltiplos núcleos

### 3.7 Nucleus (Núcleo)

Representa uma subdivisão da Unidade Florestal, agrupando fazendas de uma mesma região operacional.

- **Atributos principais:**
    - `id`: identificador único
    - `name`: nome do núcleo
    - `centerLocation`: localização central (`GeoPoint`)
    - `coverageRadiusKm`: raio de cobertura em km

- **Métodos implementados:**
    - `addFarm(Farm)`: adiciona uma fazenda
    - `getTotalAreaHectares()`: soma área de todas as fazendas
    - `getTotalProductiveUnitCount()`: conta unidades produtivas
    - `findFarmByName(String)`: busca fazenda por nome
    - `isWithinCoverage(GeoPoint)`: verifica se ponto está na área de cobertura

- **Relacionamentos:**
    - **ForestUnit *-- Nucleus ( 1..* )**: composição | um núcleo pertence a uma unidade florestal
    - **Nucleus *-- Farm ( 1..* )**: composição | um núcleo tem múltiplas fazendas

### 3.8 Farm (Fazenda)

Representa uma propriedade rural (da Suzano ou de terceiros) com identificação legal e localização específica.

- **Atributos principais:**
    - `id`: identificador único
    - `name`: nome da fazenda
    - `location`: localização geográfica (`GeoPoint`)
    - `areaHectares`: área em hectares
    - `registrationCode`: código de registro (CNPJ ou matrícula)

- **Métodos implementados:**
    - `addProductiveUnit(ProductiveUnit)`: adiciona unidade produtiva
    - `findProductiveUnitByName(String)`: busca unidade por nome
    - `getForestUnit()`: retorna unidade florestal via núcleo
    - `distanceTo(Farm)`: calcula distância até outra fazenda

- **Relacionamentos:**
    - **Nucleus *-- Farm ( 1..* )**: composição | uma fazenda pertence a um núcleo
    - **Farm *-- ProductiveUnit ( 1..* )**: composição | uma fazenda dispõe múltiplas unidades produtivas
    - **Farm -- Incident ( 1..* )**: associação | uma fazenda pode ter múltiplas ocorrências

### 3.9 ProductiveUnit (Unidade Produtiva)

Representa áreas específicas de plantio dentro de uma fazenda (talhões florestais), onde ocorre a produção florestal efetiva.

- **Atributos principais:**
    - `id`: identificador único
    - `name`: nome da unidade
    - `code`: código identificador (ex: "SM-A1")
    - `location`: localização geográfica (`GeoPoint`)
    - `areaHectares`: área em hectares

- **Métodos implementados:**
    - `distanceTo(ProductiveUnit)`: calcula distância até outra unidade

- **Relacionamentos:**
    - **Farm *-- ProductiveUnit ( 1..* )**: composição | uma unidade produtiva pertence a uma fazenda

### 3.10 EnvironmentalInfo (Informações Ambientais)

Record imutável que armazena dados ambientais de uma unidade produtiva para análise de risco de incêndio. Os dados são atualizados recorrentemente para refletir condições atuais do ambiente, como temperatura, umidade, vento, histórico de incêndios, entre outros fatores relevantes.

**Nota sobre persistência:** Não faz sentido guardar esses dados em banco de dados ou vincular a outro domínio, pois são informações que mudam constantemente e são usadas apenas para análise de risco em tempo real.

**Referência:** As variáveis foram interpretadas a partir de artigo científico sobre fatores de risco de incêndios florestais ([fonte](https://ostr-backend-prod.azure.cloud.nrcan-rncan.gc.ca/server/api/core/bitstreams/5a865686-e097-40df-abc0-65f54c6ff379/content)).

- **Atributos (parâmetros do record):**
    - `collectionDate`: data de coleta das informações
    - `averageTemperatureCelsius`: temperatura média em °C
    - `averageHumidityPercent`: umidade relativa média em %
    - `averageWindSpeedKmh`: velocidade média do vento em km/h
    - `historicalFireCount`: número de incêndios históricos na região
    - `forestManagementIndex`: índice de manejo florestal (0.0 a 1.0)
    - `daysSinceLastRain`: dias desde a última chuva

## 4. Classes Utilitárias

### 4.1 GeoPoint (Ponto Geográfico)

Record imutável que representa um ponto geográfico com latitude, longitude e altitude opcional. Utilizado por todas as classes que necessitam de localização.

- **Atributos:**
    - `latitude`: latitude em graus decimais (-90 a 90)
    - `longitude`: longitude em graus decimais (-180 a 180)
    - `altitude`: altitude em metros (padrão: 0)

- **Métodos:**
    - `distanceTo(GeoPoint)`: distância rápida (aproximação equirretangular)
    - `preciseDistanceTo(GeoPoint)`: distância precisa (Haversine)
    - `altitudeDifferenceTo(GeoPoint)`: diferença de altitude
    - `isWithin(GeoPoint, double)`: verifica se está dentro de distância
    - `lat()` / `lon()`: aliases para latitude/longitude

### 4.2 GeoUtils (Utilitários Geográficos)

Classe utilitária com funções estáticas para cálculos geográficos.

- **Constantes:**
    - `EARTH_RADIUS_KM = 6371.0`: raio médio da Terra
    - `DEG_TO_KM = 111.32`: km por grau de latitude no equador

- **Métodos:**
    - `fastDistance(GeoPoint, GeoPoint)`: distância rápida (até ~500km)
    - `haversine(GeoPoint, GeoPoint)`: distância precisa global
    - `bearing(GeoPoint, GeoPoint)`: azimute entre pontos
    - `destination(GeoPoint, double, double)`: ponto de destino
    - `midpoint(GeoPoint, GeoPoint)`: ponto médio
    - `isInBoundingBox(GeoPoint, ...)`: verifica se ponto está em caixa
    - `boundingBox(GeoPoint[], double)`: calcula caixa delimitadora

## 5. Enumerações

As enumerações definem conjuntos fixos de valores para classificar entidades do domínio.

### 5.1 IncidentStatus (Status da Ocorrência)

Define o ciclo de vida de uma ocorrência de incêndio.

| Valor | Nome de Exibição | Descrição |
| --- | --- | --- |
| `OPEN` | Aberta | Ocorrência registrada, aguardando atendimento |
| `WAITING_OPERATOR` | Aguardando Operador | Recursos selecionados, aguardando designação |
| `IN_PROGRESS` | Em Andamento | Operações de resposta ativas |
| `SOLVED` | Resolvida | Todos os focos controlados |

- **Métodos:** `isActive()`, `canAddReports()`, `next()`

### 5.2 OperationalStatus (Status Operacional do Recurso)

Define o ciclo de vida operacional de um recurso.

| Valor | Nome de Exibição | Descrição |
| --- | --- | --- |
| `AVAILABLE` | Disponível | Pronto para ser despachado |
| `DISPATCHED` | Despachado | Em deslocamento para o local |
| `ON_SITE` | No Local | Atuando no combate |
| `RETURNING` | Retornando | Em deslocamento de volta à base |
| `MAINTENANCE` | Em Manutenção | Indisponível por manutenção |
| `OUT_OF_SERVICE` | Fora de Serviço | Indisponível por tempo indeterminado |

- **Métodos:** `isAvailableForDispatch()`, `isOperating()`, `isUnavailable()`

### 5.3 ReportSource (Fonte do Reporte)

Classifica a origem de um reporte de incêndio.

| Valor | Nome | Automatizado | Confiança Base |
| --- | --- | --- | --- |
| `SATELLITE` | Satélite | Sim | 0.85 |
| `TOWER` | Torre de Vigilância | Não | 0.95 |
| `PATROL` | Patrulha | Não | 0.90 |
| `CITIZEN` | Cidadão | Não | 0.70 |
| `AIRCRAFT` | Vigilância Aérea | Não | 0.95 |

- **Métodos:** `isAutomated()`, `isHuman()`, `getBaseConfidence()`, `requiresVerification()`

### 5.4 ResourceType (Tipo de Recurso)

Define os tipos de recursos disponíveis para alocação.

| Valor | Nome | Velocidade (km/h) | Mobilização (min) |
| --- | --- | --- | --- |
| `BRIGADE` | Brigada | 40 | 20 |
| `TRUCK` | Caminhão-Pipa | 70 | 10 |
| `VEHICLE_4X4` | Veículo 4x4 | 50 | 10 |
| `AIRCRAFT` | Aeronave | 250 | 30 |

- **Métodos:** `estimateTravelTimeMinutes(double)`, `canReachWithin(double, int)`, `isGroundBased()`, `isAerial()`

### 5.5 Topography (Topografia)

Define tipos de topografia que influenciam propagação de fogo e dificuldade de combate.

| Valor | Nome | Modificador de Risco | Declividade Máxima (%) |
| --- | --- | --- | --- |
| `FLAT` | Plano | 0.0 | 3 |
| `GENTLE` | Suave ondulado | 0.1 | 8 |
| `ROLLING` | Ondulado | 0.2 | 20 |
| `HILLY` | Montanhoso | 0.3 | 45 |
| `STEEP` | Escarpado | 0.4 | 100 |

- **Métodos:** `isDifficultAccess()`, `requiresAerialSupport()`, `fromSlope(double)`

## 6. Testes

Os testes unitários são testes responsáveis por assegurar que as menores unidades de código funcionem de acordo com o comportamento esperado, sendo elas as funções e métodos dos programas. No contexto do projeto, o foco dos teste unitários foi assegurar o comportamento dos métodos das classes implementadas.

Para executar os testes, foram descritos cenários de testes para cada método e foi criada uma classe de teste para cada classe já implementada. Além disso, o JUnit foi escolhido como framework para testes, visto a sua facilidade de uso e ferramentas já prontas.

Abaixo, estão descritos os casos de teste divididos por classes e métodos. Os testes unitários cobrem construtores, getters, setters e métodos de comportamento de todas as classes.

### 6.0 Como rodar os testes

Requisitos:
- Java 17 instalado
- Maven instalado

#### 6.0.1 Instalação - macOS

Usando Homebrew:

```bash
brew install openjdk@17 maven
```

Configure o Java 17 como padrão (adicione ao `.zshrc` ou `.bash_profile`):

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH=$JAVA_HOME/bin:$PATH
```

Ou configure temporariamente apenas para a sessão atual:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
```

#### 6.0.2 Instalação - Windows

**Opção 1: Usando Chocolatey**

No PowerShell como administrador:

```powershell
choco install openjdk17 maven
```

**Opção 2: Instalação manual**

1. Baixe o Java 17 JDK de: https://adoptium.net/
2. Baixe o Maven de: https://maven.apache.org/download.cgi
3. Configure as variáveis de ambiente:
   - `JAVA_HOME`: caminho do JDK (ex: `C:\Program Files\Java\jdk-17`)
   - `MAVEN_HOME`: caminho do Maven (ex: `C:\apache-maven-3.9.12`)
   - Adicione ao `PATH`: `%JAVA_HOME%\bin` e `%MAVEN_HOME%\bin`

#### 6.0.3 Instalação - Linux/Ubuntu

```bash
sudo apt-get update
sudo apt-get install -y openjdk-17-jdk maven
```

#### 6.0.4 Comandos para rodar os testes

Navegue até o diretório do projeto:

```bash
cd apps/core
```

Verifique se Maven está instalado corretamente:

```bash
mvn -version
```

Execute todos os testes:

```bash
mvn test
```

Limpe os arquivos compilados e execute os testes novamente:

```bash
mvn clean test
```

#### 6.0.5 Rodando testes específicos

Execute uma classe de teste específica:

```bash
mvn test -Dtest=FarmTest
```

Execute múltiplas classes:

```bash
mvn test -Dtest=FarmTest,IncidentTest,ResourceTest
```

Execute um método específico:

```bash
mvn test -Dtest=FarmTest#testGetId
```

Execute usando padrões (wildcards):

```bash
# Todos os testes de classes que começam com "Forest"
mvn test -Dtest=Forest*
```

### 6.1 FireReport

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T01 | construtor `FireReport(...)` | Sucesso ao criar report com valores válidos | Passou |
| T02 | construtor `FireReport(...)` | Falha de asserção ao validar valores | Passou |
| T03 | getters | Sucesso ao ler valores do report | Passou |
| T04 | getters | Falha de asserção ao comparar valores | Passou |
| T05 | setters | Sucesso ao atualizar valores do report | Passou |
| T06 | setters | Falha de asserção após alteração | Passou |

### 6.2 Incident

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T07 | construtor `Incident(...)` | Sucesso ao criar ocorrência com valores válidos | Passou |
| T08 | construtor `Incident(...)` | Falha de asserção ao validar valores | Passou |
| T09 | getters | Sucesso ao ler valores da ocorrência | Passou |
| T10 | getters | Falha de asserção ao comparar valores | Passou |
| T11 | setters | Sucesso ao atualizar valores da ocorrência | Passou |
| T12 | setters | Falha de asserção após alteração | Passou |

### 6.3 Resource

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T13 | construtor `Resource(...)` | Sucesso ao criar recurso com valores válidos | Passou |
| T14 | construtor `Resource(...)` | Falha de asserção ao validar valores | Passou |
| T15 | getters | Sucesso ao ler valores do recurso | Passou |
| T16 | getters | Falha de asserção ao comparar valores | Passou |
| T17 | setters | Sucesso ao atualizar valores do recurso | Passou |
| T18 | setters | Falha de asserção após alteração | Passou |

### 6.4 BaseStation

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T19 | construtor `BaseStation(...)` | Sucesso ao criar estação base com valores válidos | Passou |
| T20 | construtor `BaseStation(...)` | Falha de asserção ao validar valores | Passou |
| T21 | getters | Sucesso ao ler valores da estação base | Passou |
| T22 | getters | Falha de asserção ao comparar valores | Passou |
| T23 | setters | Sucesso ao atualizar valores da estação base | Passou |
| T24 | setters | Falha de asserção após alteração | Passou |

### 6.5 ForestUnit

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T25 | construtor `ForestUnit(...)` | Sucesso ao criar unidade florestal com valores válidos | Passou |
| T26 | construtor `ForestUnit(...)` | Falha de asserção ao validar valores | Passou |
| T27 | getters | Sucesso ao ler valores da unidade florestal | Passou |
| T28 | getters | Falha de asserção ao comparar valores | Passou |
| T29 | setters | Sucesso ao atualizar valores da unidade florestal | Passou |
| T30 | setters | Falha de asserção após alteração | Passou |

### 6.6 Nucleus

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T31 | construtor `Nucleus(...)` | Sucesso ao criar núcleo com valores válidos | Passou |
| T32 | construtor `Nucleus(...)` | Falha de asserção ao validar valores | Passou |
| T33 | getters | Sucesso ao ler valores do núcleo | Passou |
| T34 | getters | Falha de asserção ao comparar valores | Passou |
| T35 | setters | Sucesso ao atualizar valores do núcleo | Passou |
| T36 | setters | Falha de asserção após alteração | Passou |

### 6.7 Farm

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T37 | construtor `Farm(...)` | Sucesso ao criar fazenda com valores válidos | Passou |
| T38 | construtor `Farm(...)` | Falha de asserção ao validar valores | Passou |
| T39 | getters | Sucesso ao ler valores da fazenda | Passou |
| T40 | getters | Falha de asserção ao comparar valores | Passou |
| T41 | setters | Sucesso ao atualizar valores da fazenda | Passou |
| T42 | setters | Falha de asserção após alteração | Passou |

### 6.8 ProductiveUnit

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T43 | construtor `ProductiveUnit(...)` | Sucesso ao criar unidade produtiva com valores válidos | Passou |
| T44 | construtor `ProductiveUnit(...)` | Falha de asserção ao validar valores | Passou |
| T45 | getters | Sucesso ao ler valores da unidade produtiva | Passou |
| T46 | getters | Falha de asserção ao comparar valores | Passou |
| T47 | setters | Sucesso ao atualizar valores da unidade produtiva | Passou |
| T48 | setters | Falha de asserção após alteração | Passou |

### 6.9 EnvironmentalInfo

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T49 | construtor `EnvironmentalInfo(...)` | Sucesso ao criar infos ambientais com valores válidos | Passou |
| T50 | construtor `EnvironmentalInfo(...)` | Falha de asserção ao validar valores | Passou |
| T51 | getters | Sucesso ao ler valores das infos ambientais | Passou |
| T52 | getters | Falha de asserção ao comparar valores | Passou |

### 6.10 Enumerações

| ID | Enum | Cenário de teste | Status |
| --- | --- | --- | --- |
| T53 | `IncidentStatus` | Valores e métodos retornam resultados esperados | Passou |
| T54 | `OperationalStatus` | Valores e métodos retornam resultados esperados | Passou |
| T55 | `ReportSource` | Valores e métodos retornam resultados esperados | Passou |
| T56 | `ResourceType` | Valores e métodos retornam resultados esperados | Passou |
| T57 | `Topography` | Valores e métodos retornam resultados esperados | Passou |

Com a criação e execução dos testes unitários, foi possível validar o comportamento esperado dentro das classes do domínio e entender como os dados são tratados pelas funções, garantindo maior precisão no tratamento dos dados ao longo do crescimento do projeto e mais segurança sobre o retorno de chamadas de funções.

## 7. Referências bibliográficas

IBM. Modelos e Diagramas UML. Rational Software Architect Standard Edition, versão 7.5.0. 2021. Disponível em: https://www.ibm.com/docs/pt-br/rsas/7.5.0?topic=models-uml-diagrams. Acesso em: 9 fev. 2026.