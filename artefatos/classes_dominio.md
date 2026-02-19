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

Representa a entrada bruta de dados de diferentes fontes de comunicação. Registra notificações enviadas por canais como 0800, câmeras de monitoramento ou mensagens no Whatsapp. Cada report é vinculado obrigatoriamente a uma ocorrência. Essa classe foi criada para que fosse possível representar os reports que a COI recebe em relação a possíveis ocorrências. Quanto mais reports ligados a uma única ocorrência, mais peso essa ocorrência teria.

- **Relacionamentos:**
    - **Report o-- Ocorrência ( *..1 )**: agregação | muitos reports podem estar atrelados a uma ocorrência

### 3.2 Ocorrência

A classe ocorrência gerencia o ciclo de vida de um incidente, desde a abertura até o encerramento. Ela atua como um agregador de Reports e Focos, além de incluir count_reports para contagem de reports e consequentemente priorização de atendimento e o nivel de severidade da ocorrência.

- **Relacionamentos:**
    - **Ocorrência o-- Foco ( 1..* )**: agregação | uma ocorrência agrega múltiplos focos
    - **Ocorrência o-- Report ( 1..* )**: agregação | uma ocorrência agrega múltiplos reports
    - **Ocorrência -- Fazenda ( *..1 )**: associação | uma ocorrência ocorre em uma fazenda

### 3.3 Foco

Define os pontos exatos de atuação do fogo dentro de uma Unidade Produtiva. Permite classificar o tipo de incêndio (copa, rasteiro ou subterrâneo) e metrificar o tempo de combate através dos campos de timestamp.


- **Método elicitado, mas não implementado:**
    - `calcularDistancia()`: Calcularia a distância entre o foco e um rastreador para melhor alocação dos recursos

- **Relacionamentos:**
    - **UnidadeProdutiva *-- Foco ( 1..* )**: composição | um foco ocorre em uma unidade produtiva
    - **Foco -- Recurso ( *..* )**: associação | um foco pode ser atendido por múltiplos recursos

### 3.4 Recurso

Modela os ativos físicos disponíveis para combate e prevenção. Identifica equipamentos (Aeronaves, 4x4, Caminhões Pipa, etc) e suas capacidades técnicas, como intervalo (em minutos) necessário para que o recurso seja despachado após o acionamento, quantidade do recurso e de brigadistas, localização e área de cobertura.

- **Métodos elicitados, mas não implementados:**
    - `atualizar_brigadista()`: Atualiza a quantidade de brigadistas disponíveis
    - `atualizar_localizacao()`: Atualiza a localização do recurso

- **Relacionamentos:**
    - **Rastreador o-- Recurso ( 1..* )**: agregação | múltiplos recursos são armazenados em um rastreador
    - **Recurso -- Foco ( *..* )**: associação | um recurso atende múltiplos focos

### 3.5 Rastreador

Representa as bases físicas onde os recursos ficam estacionados, mantendo uma lista de recursos_disponiveis e suas coordenadas fixas para facilitar a alocação em caso de emergência.

- **Método elicitado, mas não implementado:**
    - `atualizar_disponibilidade()`: Atualiza e retorna a lista de recursos disponíveis

- **Relacionamentos:**
    - **Rastreador o-- Recurso ( 1..* )**: agregação | um rastreador armazena múltiplos recursos

### 3.6 Unidade Florestal

Representa a maior divisão de áreas florestais da Suzano, organizada por estados. Agrupa múltiplos núcleos operacionais.

- **Relacionamentos:**
    - **UnidadeFlorestal *-- Núcleo ( 1..* )**: composição | uma unidade florestal possui múltiplos núcleos

### 3.7 Núcleo

Representa uma subdivisão da Unidade Florestal, agrupando fazendas de uma mesma região operacional.

- **Relacionamentos:**
    - **UnidadeFlorestal *-- Núcleo ( 1..* )**: composição | um núcleo pertence a uma unidade florestal
    - **Núcleo *-- Fazenda ( 1..* )**: composição | um núcleo tem múltiplas fazendas

### 3.8 Fazenda

Representa uma propriedade rural da Suzano ou não e que tem identificação legal (CNPJ) e localização específica.

- **Relacionamentos:**
    - **Núcleo *-- Fazenda ( 1..* )**: composição | uma fazenda pertence a um núcleo
    - **Fazenda *-- UnidadeProdutiva ( 1..* )**: composição | uma fazenda dispõe múltiplas unidades produtivas

### 3.9 Unidade Produtiva

Representa áreas específicas de plantio dentro de uma fazenda, onde ocorre a produção florestal efetiva.

- **Relacionamentos:**
    - **Fazenda *-- UnidadeProdutiva ( 1..* )**: composição | uma unidade produtiva pertence a uma fazenda
    - **UnidadeProdutiva *-- InfosAmbientais ( 1..* )**: composição | uma unidade produtiva contém múltiplas informações ambientais
    - **UnidadeProdutiva *-- Foco ( 1..* )**: composição | uma unidade produtiva tem múltiplos focos

### 3.10 Informações Ambientais

Armazena dados históricos e atuais sobre condições ambientais que influenciam o risco de incêndios, incluindo clima, bioma e índices de material combustível. Os atributos dessa classe serão utilizadas na posterior definição de níveis de risco para cada ocorrência.

- **Relacionamentos:**
    - **UnidadeProdutiva *-- InfosAmbientais ( 1..* )**: composição | informações ambientais pertencem a uma unidade produtiva

## 4. Testes

Os testes unitários são testes responsáveis por assegurar que as menores unidades de código funcionem de acordo com o comportamento esperado, sendo elas as funções e métodos dos programas. No contexto do projeto, em que utiliza-se, o foco dos teste unitários foi assegurar o comportamento dos métodos das classes implementadas.

Para executar os testes, foram descritos cenários de testes para cada método e foi criada uma classe de teste para cada classe já implementada. Além disso, o JUnit foi escolhido como framework para testes, visto a sua facilidade de uso e ferramentas já prontas.

Abaixo, estão descritos os casos de teste divididos por classes e métodos. Os testes unitários cobrem construtores, getters e setters de todas as classes, com um caso de sucesso e um caso de falha por categoria. O conjunto atual possui 60 testes e todos passaram (100%).

### 4.0 Como rodar os testes

Requisitos:
- Java 17 instalado
- Maven instalado

#### 4.0.1 Instalação - macOS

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

#### 4.0.2 Instalação - Windows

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

#### 4.0.3 Instalação - Linux/Ubuntu

```bash
sudo apt-get update
sudo apt-get install -y openjdk-17-jdk maven
```

#### 4.0.4 Comandos para rodar os testes

Navegue até o diretório do projeto:

```bash
cd apps/dominio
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

#### 4.0.5 Rodando testes específicos

Execute uma classe de teste específica:

```bash
mvn test -Dtest=FazendaTest
```

Execute múltiplas classes:

```bash
mvn test -Dtest=FazendaTest,FocoTest,RecursoTest
```

Execute um método específico:

```bash
mvn test -Dtest=FazendaTest#testGetId
```

Execute usando padrões (wildcards):

```bash
# Todos os testes de classes que começam com "Unidade"
mvn test -Dtest=Unidade*
```

### 4.1 Report

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T01 | construtor `Report(...)` | Sucesso ao criar report com valores válidos | Passou |
| T02 | construtor `Report(...)` | Falha de asserção ao validar valores | Passou |
| T03 | getters | Sucesso ao ler valores do report | Passou |
| T04 | getters | Falha de asserção ao comparar valores | Passou |
| T05 | setters | Sucesso ao atualizar valores do report | Passou |
| T06 | setters | Falha de asserção após alteração | Passou |

### 4.2 Ocorrência

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T07 | construtor `Ocorrencia(...)` | Sucesso ao criar ocorrência com valores válidos | Passou |
| T08 | construtor `Ocorrencia(...)` | Falha de asserção ao validar valores | Passou |
| T09 | getters | Sucesso ao ler valores da ocorrência | Passou |
| T10 | getters | Falha de asserção ao comparar valores | Passou |
| T11 | setters | Sucesso ao atualizar valores da ocorrência | Passou |
| T12 | setters | Falha de asserção após alteração | Passou |

### 4.3 Foco

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T13 | construtor `Foco(...)` | Sucesso ao criar foco com valores válidos | Passou |
| T14 | construtor `Foco(...)` | Falha de asserção ao validar valores | Passou |
| T15 | getters | Sucesso ao ler valores do foco | Passou |
| T16 | getters | Falha de asserção ao comparar valores | Passou |
| T17 | setters | Sucesso ao atualizar valores do foco | Passou |
| T18 | setters | Falha de asserção após alteração | Passou |

### 4.4 Recurso

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T19 | construtor `Recurso(...)` | Sucesso ao criar recurso com valores válidos | Passou |
| T20 | construtor `Recurso(...)` | Falha de asserção ao validar valores | Passou |
| T21 | getters | Sucesso ao ler valores do recurso | Passou |
| T22 | getters | Falha de asserção ao comparar valores | Passou |
| T23 | setters | Sucesso ao atualizar valores do recurso | Passou |
| T24 | setters | Falha de asserção após alteração | Passou |

### 4.5 Rastreador

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T25 | construtor `Rastreador(...)` | Sucesso ao criar rastreador com valores válidos | Passou |
| T26 | construtor `Rastreador(...)` | Falha de asserção ao validar valores | Passou |
| T27 | getters | Sucesso ao ler valores do rastreador | Passou |
| T28 | getters | Falha de asserção ao comparar valores | Passou |
| T29 | setters | Sucesso ao atualizar valores do rastreador | Passou |
| T30 | setters | Falha de asserção após alteração | Passou |

### 4.6 Unidade Florestal

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T31 | construtor `UnidadeFlorestal(...)` | Sucesso ao criar unidade florestal com valores válidos | Passou |
| T32 | construtor `UnidadeFlorestal(...)` | Falha de asserção ao validar valores | Passou |
| T33 | getters | Sucesso ao ler valores da unidade florestal | Passou |
| T34 | getters | Falha de asserção ao comparar valores | Passou |
| T35 | setters | Sucesso ao atualizar valores da unidade florestal | Passou |
| T36 | setters | Falha de asserção após alteração | Passou |

### 4.7 Núcleo

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T37 | construtor `Nucleo(...)` | Sucesso ao criar núcleo com valores válidos | Passou |
| T38 | construtor `Nucleo(...)` | Falha de asserção ao validar valores | Passou |
| T39 | getters | Sucesso ao ler valores do núcleo | Passou |
| T40 | getters | Falha de asserção ao comparar valores | Passou |
| T41 | setters | Sucesso ao atualizar valores do núcleo | Passou |
| T42 | setters | Falha de asserção após alteração | Passou |

### 4.8 Fazenda

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T43 | construtor `Fazenda(...)` | Sucesso ao criar fazenda com valores válidos | Passou |
| T44 | construtor `Fazenda(...)` | Falha de asserção ao validar valores | Passou |
| T45 | getters | Sucesso ao ler valores da fazenda | Passou |
| T46 | getters | Falha de asserção ao comparar valores | Passou |
| T47 | setters | Sucesso ao atualizar valores da fazenda | Passou |
| T48 | setters | Falha de asserção após alteração | Passou |

### 4.9 Unidade Produtiva

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T49 | construtor `UnidadeProdutiva(...)` | Sucesso ao criar unidade produtiva com valores válidos | Passou |
| T50 | construtor `UnidadeProdutiva(...)` | Falha de asserção ao validar valores | Passou |
| T51 | getters | Sucesso ao ler valores da unidade produtiva | Passou |
| T52 | getters | Falha de asserção ao comparar valores | Passou |
| T53 | setters | Sucesso ao atualizar valores da unidade produtiva | Passou |
| T54 | setters | Falha de asserção após alteração | Passou |

### 4.10 Informações Ambientais

| ID | Método | Cenário de teste | Status |
| --- | --- | --- | --- |
| T55 | construtor `InfosAmbientais(...)` | Sucesso ao criar infos ambientais com valores válidos | Passou |
| T56 | construtor `InfosAmbientais(...)` | Falha de asserção ao validar valores | Passou |
| T57 | getters | Sucesso ao ler valores das infos ambientais | Passou |
| T58 | getters | Falha de asserção ao comparar valores | Passou |
| T59 | setters | Sucesso ao atualizar valores das infos ambientais | Passou |
| T60 | setters | Falha de asserção após alteração | Passou |

Com a criação e execução dos testes unitários, foi possível validar o comportamento esperado dentro das classes do domínio e entender como os dados são tratados pelas funções, garantindo maior precisão no tratamento dos dados ao longo do crescimento do projeto e mais segurança sobre o retorno de chamadas de funções.

## 5. Conclusão e próximos passos

O entendimento do domínio e do problema trazido pelo parceiro é um processo iterativo: conforme mais dados e mais contato se tem com o problema, mais a modelagem do domínio fará sentido. Pensando nisso, é possível que a modelagem seja modificada ao longo das próximas sprints, trazendo mais informações e corrigindo informações existentes. Contudo, é esperado que a modelagem atual seja suficiente para a primeira versão da modelagem do domínio e do problema de forma matemática e algorítmica. Nas próximas sprints, serão implementados os métodos já elicitados na seção 3 e novos testes de validação serão escritos.

## 6. Referências bibliográficas

IBM. Modelos e Diagramas UML. Rational Software Architect Standard Edition, versão 7.5.0. 2021. Disponível em: https://www.ibm.com/docs/pt-br/rsas/7.5.0?topic=models-uml-diagrams. Acesso em: 9 fev. 2026.