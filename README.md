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
│   └── fireoff-bruno/        # Testes E2E de API (136 cenários)
├── artefatos/                # Documentação do projeto
│   ├── alg_complexidade.md   # Análise de complexidade
│   ├── grafo_alg1.md         # Documentação do Network Simplex
│   ├── grafo_alg2.md         # Documentação do SSP
│   └── modelagem_matematica.md # Formulação matemática do problema
└── apps/                     # Aplicações do projeto
    ├── core/                 # Entidades de domínio (Incident, Resource, BaseStation)
    ├── graph/                # Algoritmos de otimização (SSP, Network Simplex)
    ├── backend/              # API REST Spring Boot 3.2.2
    ├── frontend/             # Interface React/Next.js 16
    ├── risk/                 # Cálculo de risco via FWI (Fire Weather Index)
    ├── docker-compose.yml    # Orquestração Docker para produção
    └── .env.example          # Template de variáveis de ambiente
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

### Pré-requisitos

**Para desenvolvimento:**
- Java 21
- Maven 3.9 ou superior
- Node.js 18 ou superior
- PostgreSQL (ou conta no Supabase)

**Para produção (Docker):**
- Docker 24 ou superior
- Docker Compose v2

### 1. Clone o Repositório

```bash
git clone https://github.com/Intelihub/2025-1A-T15-IN05-G04.git
cd 2025-1A-T15-IN05-G04
```

### 2. Backend

```bash
# Compilar os módulos
mvn clean compile -f apps/pom.xml

# Iniciar o servidor
mvn spring-boot:run -f apps/backend/pom.xml
```

O backend fica disponível em `http://localhost:8080`.

### 3. Frontend

```bash
cd apps/frontend
npm install
npm run dev
```

O frontend fica disponível em `http://localhost:3000`.

### 4. Docker (produção)

```bash
cd apps
cp .env.example .env
# Edite o arquivo .env com suas credenciais

# Compilar as imagens
docker compose build

# Executar os serviços
docker compose up
```

Os serviços ficam disponíveis em:
- Frontend: http://localhost:3000
- Backend: http://localhost:8080

---

## Execução de Testes

### Testes Java (JUnit)

```bash
# Todos os módulos
mvn test -f apps/pom.xml

# Módulo específico
mvn test -f apps/pom.xml -pl core
mvn test -f apps/pom.xml -pl graph
mvn test -f apps/pom.xml -pl backend

# Relatório de cobertura (JaCoCo)
mvn clean test -f apps/pom.xml -pl core
# O relatório fica em: apps/core/target/site/jacoco/index.html
```

### Testes E2E de API (Bruno)

Os testes de API usam o [Bruno](https://www.usebruno.com/). Localização: `assets/fireoff-bruno/`

```bash
# Instalar Bruno CLI
npm install -g @usebruno/cli

# Executar testes
cd assets/fireoff-bruno
bru run -r
```

### Benchmarks de algoritmos

```bash
mvn test -f apps/pom.xml -pl graph -Dtest=FullBenchmarkTest
```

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
