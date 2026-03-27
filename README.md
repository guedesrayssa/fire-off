<div align="center">
    <h5>Um projeto do Instituto de Tecnologia e Liderança</h5>
  <a href="https://www.inteli.edu.br/">
    <img src="./assets/inteli.png" alt="Inteli Logo" width="80px">
  </a>

<br>

  <p>
    <h5>Parceiro do Módulo:</h5>
    <a href="https://www.suzano.com.br/">
      <img src="./assets/suzano-logo.svg" alt="Suzano Logo" width="200px">
    </a>
  </p>
</div>

---

# FireOFF - Sistema de Alocação de Recursos para Combate a Incêndios Florestais

**Grupo 04 - Turma 15 CC**

## Integrantes

| Integrante                             | Contato                                                                       |
| -------------------------------------- | ----------------------------------------------------------------------------- |
| **Davi Duarte Rodrigues**              | <a href="https://www.linkedin.com/in/daviduarte/">LinkedIn</a>                |
| **Francisco de Araujo Ferreira Filho** | <a href="https://www.linkedin.com/in/francisco-filho-87b243346/">LinkedIn</a> |
| **Kethlen Martins da Silva**           | <a href="https://www.linkedin.com/in/kethlenmartins/">LinkedIn</a>            |
| **Leunam Sousa de Jesus**              | <a href="https://www.linkedin.com/in/leunam/">LinkedIn</a>                    |
| **Luiz Felipe Paravatti Maciel Hinuy** | <a href="https://www.linkedin.com/in/luizhinuy/">LinkedIn</a>                 |
| **Marcus Felipe Santos Valente**       | <a href="https://www.linkedin.com/in/marcus-valente/">LinkedIn</a>            |
| **Rayssa Guedes França**               | <a href="https://www.linkedin.com/in/rayssaguedess/">LinkedIn</a>             |
| **Yuri Lessa Boczar**                  | <a href="https://www.linkedin.com/in/yuriboczar/">LinkedIn</a>                |

---

## Descrição do Projeto

Este projeto, desenvolvido em parceria com a **Suzano Papel e Celulose**, visa otimizar o combate a incêndios florestais através de algoritmos de teoria dos grafos. A solução utiliza Min-Cost Flow para recomendar automaticamente a melhor alocação de recursos (caminhões, aeronaves e brigadas) para focos de incêndio, considerando variáveis como distância, disponibilidade, intensidade do fogo e segurança das equipes. O sistema reduz o tempo de resposta e maximiza a eficiência operacional.

---

## Estrutura do Repositório

```
/
├── README.md                 # Este arquivo
├── .gitignore                # Arquivos ignorados pelo Git
├── assets/                   # Logos e imagens
├── artefatos/                # Documentação do projeto
└── apps/                     # Aplicações do projeto
    ├── core/                 # Lógica principal e algoritmos
    │   ├── src/
    │   │   ├── main/java/    # Código-fonte Java
    │   │   └── test/java/    # Testes unitários
    │   └── pom.xml           # Configuração Maven
    ├── graph/                # Algoritmo de otimização (Min-Cost Flow)
    │   ├── src/
    │   │   ├── main/java/    # Código-fonte Java
    │   │   └── test/java/    # Testes unitários
    │   └── pom.xml           # Configuração Maven
    └── backend/              # API REST para integração
        ├── src/
        │   ├── main/java/    # Código-fonte Java
        │   └── test/java/    # Testes unitários
        └── pom.xml           # Configuração Maven
    
```

---

## Configuração do Ambiente de Desenvolvimento

### Pré-requisitos

| Ferramenta | Versão Mínima | Download |
|------------|---------------|----------|
| Java JDK   | 21            | [Oracle JDK](https://www.oracle.com/java/technologies/downloads/#java21) ou [Eclipse Temurin](https://adoptium.net/) |
| Maven      | 3.9+          | [Apache Maven](https://maven.apache.org/download.cgi) |

### Extensões do Visual Studio Code

Instale as seguintes extensões para uma experiência completa de desenvolvimento:

| Extensão | ID | Descrição |
|----------|-----|-----------|
| **Extension Pack for Java** | `vscjava.vscode-java-pack` | Suporte completo a Java |
| **Maven for Java** | `vscjava.vscode-maven` | Integração Maven |
| **GitLens** | `eamodio.gitlens` | Visualização Git |

Para instalar todas de uma vez, execute no terminal:

```bash
code --install-extension vscjava.vscode-java-pack
code --install-extension vscjava.vscode-maven
code --install-extension eamodio.gitlens
```

---

## Instalação e Execução

### 1. Clone o Repositório

```bash
git clone https://github.com/Intelihub/2025-1A-T15-IN05-G04.git
cd 2025-1A-T15-IN05-G04
```

### 2. Configurar Variáveis de Ambiente
Ajuste o caminho do JDK conforme sua instalação.

#### Windows (PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21" 
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

#### macOS/Linux (bash/zsh)
```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH=$JAVA_HOME/bin:$PATH
```

### 3. Executar a Aplicação Core

```bash
cd apps/core
mvn clean compile
```

**No VS Code:** Abra a pasta `apps/core` e pressione `F5` ou clique em `Run > Start Debugging`.

---

## Execução de Testes

### Testes Java (JUnit)

```bash
# Testar módulo core
cd apps/core
mvn test

# Executar teste específico
mvn test -Dtest=NomeDaClasse
```

**No VS Code:** Abra a pasta `apps/core` e execute os testes via Test Explorer.

---

## Corpo Docente

| Função           | Nome                              | Link                                                                        |
| ---------------- | --------------------------------- | --------------------------------------------------------------------------- |
| **Orientador**   | Tomaz Mikio Sasaki                | <a href="https://www.linkedin.com/in/tmsasaki/">LinkedIn</a>                |
| **Coordenadora** | Michele Bazana de Souza           | <a href="https://www.linkedin.com/in/michelebazana/">LinkedIn</a>           |
| **Instrutora**   | Bruna Mayer Costa                 | <a href="https://www.linkedin.com/in/bruna-mayer/">LinkedIn</a>             |
| **Instrutor**    | Fillipe Manoel Xavier Resina      | <a href="https://www.linkedin.com/in/fillipe-resina-b2211a22/">LinkedIn</a> |
| **Instrutora**   | Laiza Ribeiro Silva               | <a href="https://www.linkedin.com/in/laizaribeiro/">LinkedIn</a>            |
| **Instrutora**   | Maria Cristina Nogueira Gramani   | <a href="https://www.linkedin.com/in/cristinagramani/">LinkedIn</a>         |
| **Instrutora**   | Natalia Varela da Rocha Kloeckner | <a href="https://www.linkedin.com/in/nfrfranca/">LinkedIn</a>               |

---

## Histórico de Lançamentos

- **SPRINT4**: 16/03~27/03 2026
  - Landing page e tela de configuração de conta
  - Backend Spring Boot com API REST completa
  - Análise de complexidade e performance dos algoritmos
  - Integração frontend-backend para ocorrências e recursos
  - Testes E2E de API com Bruno (136 cenários)
- **SPRINT3**: 02/03~13/03 2026
  - Implementação do algoritmo Successive Shortest Path (SSP)
  - Implementação do algoritmo Network Simplex
  - Benchmarks de algoritmos (640 instâncias validadas contra OR-Tools)
  - Evolução do artigo científico com seções de metodologia
- **SPRINT2**: 19/02~27/02 2026
  - Estruturação do repositório e módulos Java (Domain Driven Design)
  - Refinamento da modelagem matemática do problema de alocação
  - Versão inicial do artigo científico com revisão bibliográfica
  - Protótipo de baixa e alta no figma (Wireframe e Mockup)
- **SPRINT1**: 02/02~13/02 20256
  - [Entendimento do Negócio](Entendimento_negocio.md)
  - [Entendimento da Experiência do Usuário](entendimento_ux.md)
  - [Início da Modelagem Matemática](modelagem_matematica.md)
  - [Classes de Domínio UML](classes_dominio.md)

---

## Licença

<img style="height:22px!important;margin-left:3px;vertical-align:text-bottom;" src="https://mirrors.creativecommons.org/presskit/icons/cc.svg?ref=chooser-v1"><img style="height:22px!important;margin-left:3px;vertical-align:text-bottom;" src="https://mirrors.creativecommons.org/presskit/icons/by.svg?ref=chooser-v1">

<p>
  <a property="dct:title" rel="cc:attributionURL" href="https://github.com/Intelihub/2025-1A-T15-IN05-G04">FireOFF</a> by
  <a rel="cc:attributionURL dct:creator" property="cc:attributionName" href="https://github.com/Intelihub/2025-1A-T15-IN05-G04">
    Inteli, Davi Duarte, Francisco Filho, Kethlen Martins, Leunam Sousa de Jesus, Luiz Hinuy, Marcus Valente, Rayssa Guedes, Yuri Boczar
  </a> is licensed under
  <a href="http://creativecommons.org/licenses/by/4.0/?ref=chooser-v1" target="_blank" rel="license noopener noreferrer" style="display:inline-block;">
    Attribution 4.0 International
  </a>.
</p>
