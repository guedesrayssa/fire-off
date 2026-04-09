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
├── README.md                      # Documentação principal
├── .gitignore                     # Regras de arquivos locais e gerados
├── assets/                        # Logos, telas e materiais visuais
├── artefatos/                     # Entregáveis e documentação acadêmica
│   ├── modelagem_matematica.md
│   ├── alg_complexidade.md
│   ├── grafo_alg1.md
│   ├── grafo_alg2.md
│   └── visualizacoes/
└── apps/                          # Código-fonte e orquestração
    ├── pom.xml                    # Parent Maven
    ├── core/                      # Domínio compartilhado e enums
    ├── graph/                     # Algoritmos de otimização
    ├── risk/                      # Integração climática e FWI
    ├── backend/                   # API Spring Boot
    │   └── src/
    │       ├── main/java/com/suzano/backend/
    │       ├── main/resources/db/migration/
    │       └── test/java/com/suzano/backend/
    ├── frontend/                  # Aplicação Next.js
    │   ├── public/                # Assets públicos, mapa e favicon
    │   └── src/
    │       ├── app/               # Rotas públicas e privadas
    │       └── components/        # Componentes reutilizáveis
    ├── tests/                     # Testes auxiliares e coleções de API
    │   └── bruno/                 # Coleção Bruno para smoke e fluxo completo
    ├── docker-compose.yml         # Stack frontend + backend
    ├── docker-compose.backend.yml # Stack isolado do backend
    ├── run.sh                     # Bootstrap local do backend
    └── .env.example               # Template de variáveis
```

Observação:
- Arquivos gerados localmente, caches de build e configurações de IDE não fazem parte da estrutura versionada do projeto.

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
git clone https://git.inteli.edu.br/graduacao/2026-1a/t15/g04.git
cd g04
```

### 2. Backend

```bash
# Copiar as variáveis de ambiente
cp apps/.env.example apps/.env
# Edite apps/.env com suas credenciais antes de subir o backend

# Compilar os módulos
mvn clean compile -f apps/pom.xml

# Iniciar o servidor sem recompilar testes
mvn spring-boot:run -f apps/backend/pom.xml -Dmaven.test.skip=true
```

Variáveis esperadas em `apps/.env`:
- `DATABASE_URL`, `DATABASE_USERNAME` e `DATABASE_PASSWORD` para PostgreSQL ou Supabase
- `JWT_SECRET` com pelo menos 256 bits
- `CORS_ALLOWED_ORIGINS` para liberar o frontend local
- `OPENWEATHER_API_KEY` para cálculo de risco em tempo real

Observações:
- O backend usa PostgreSQL por padrão; o projeto não sobe com H2 apenas pela documentação.
- Se `OPENWEATHER_API_KEY` não estiver configurada, o backend continua inicializando, mas o risco climático usa fallback.
- Para atualizar todas as dependências internas antes de rodar apenas o backend, use `mvn -f apps/pom.xml -pl backend -am compile`.

O backend fica disponível em `http://localhost:8080`.

No Windows, o bootstrap equivalente é:

```powershell
Copy-Item apps/.env.example apps/.env
mvn clean compile -f apps/pom.xml
.\apps\run.ps1
```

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

# Executar os serviços em background
docker compose up --build -d

# Acompanhar a inicialização
docker compose ps
docker compose logs -f
```

Os serviços ficam disponíveis em:
- Frontend: http://localhost:3000
- Backend: http://localhost:8080

Observações:
- O backend só é liberado para o frontend depois que o healthcheck de `http://localhost:8080/actuator/health` responde com sucesso.
- O arquivo `apps/.env` precisa apontar para um PostgreSQL acessível; o compose não provisiona banco próprio.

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

Os testes de API usam o [Bruno](https://www.usebruno.com/). Localização: `apps/tests/bruno/`

```bash
# Instalar Bruno CLI
npm install -g @usebruno/cli

# Criar um ambiente local a partir do template
cp apps/tests/bruno/environments/local.template.yml apps/tests/bruno/environments/local.yml

# Executar testes
cd apps/tests/bruno
bru run -r
```

Para gerar dados sintéticos sem acesso à base do parceiro:
- Use a suíte `apps/tests/bruno/smoke/`, que já cria usuários descartáveis e popula IDs de teste automaticamente.
- A request `smoke/01-register-operator.yml` registra um operador com email único a cada execução.
- O arquivo `apps/tests/bruno/environments/local.template.yml` documenta todas as variáveis necessárias para rodar localmente.

Para quem tem acesso aos dados reais do parceiro:
- Basta apontar `DATABASE_URL`, `DATABASE_USERNAME` e `DATABASE_PASSWORD` no arquivo `apps/.env`.
- A API local aplica as migrations do Flyway automaticamente ao iniciar.

No Windows:
- Para a smoke suite, use `bru run smoke -r --env-file environments/local.yml --sandbox developer`.
- Para a suíte completa, use `.\scripts\run-full.ps1`.
- Em macOS e Linux, o runner equivalente continua sendo `./scripts/run-full.sh`.

Runner full no macOS e Linux:

```bash
cd apps/tests/bruno
./scripts/run-full.sh
```

Runner full no Windows:

```powershell
cd apps/tests/bruno
.\scripts\run-full.ps1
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
- **SPRINT1**: 02/02~13/02 2026
  - [Entendimento do Negócio](./artefatos/Entendimento_negocio.md)
  - [Entendimento da Experiência do Usuário](./artefatos/entendimento_ux.md)
  - [Início da Modelagem Matemática](./artefatos/modelagem_matematica.md)
  - [Classes de Domínio UML](./artefatos/classes_dominio.md)

---

## Licença

<img style="height:22px!important;margin-left:3px;vertical-align:text-bottom;" src="https://mirrors.creativecommons.org/presskit/icons/cc.svg?ref=chooser-v1"><img style="height:22px!important;margin-left:3px;vertical-align:text-bottom;" src="https://mirrors.creativecommons.org/presskit/icons/by.svg?ref=chooser-v1">

<p>
  <a property="dct:title" rel="cc:attributionURL" href="https://git.inteli.edu.br/graduacao/2026-1a/t15/g04">FireOFF</a> by
  <a rel="cc:attributionURL dct:creator" property="cc:attributionName" href="https://git.inteli.edu.br/graduacao/2026-1a/t15/g04">
    Inteli, Davi Duarte, Francisco Filho, Kethlen Martins, Leunam Sousa de Jesus, Luiz Hinuy, Marcus Valente, Rayssa Guedes, Yuri Boczar
  </a> is licensed under
  <a href="http://creativecommons.org/licenses/by/4.0/?ref=chooser-v1" target="_blank" rel="license noopener noreferrer" style="display:inline-block;">
    Attribution 4.0 International
  </a>.
</p>

## Dados do Projeto

- O repositório não versiona dados sensíveis do parceiro.
- As credenciais e integrações externas ficam fora do Git, em `apps/.env`.
- Para desenvolvimento e demonstração, o fluxo recomendado é usar a coleção Bruno para criar usuários e entidades de teste sem depender de dados reais.

## Compatibilidade

| Plataforma | Backend local | Frontend local | Docker Compose | Bruno smoke | Runner full |
| --- | --- | --- | --- | --- | --- |
| macOS | Sim | Sim | Sim | Sim | Sim |
| Linux | Sim | Sim | Sim | Sim | Sim |
| Windows | Sim | Sim | Sim | Sim | Sim, via `run-full.ps1` |

Observações:
- O caminho mais previsível nas três plataformas é `docker compose -f apps/docker-compose.yml up --build -d`.
- O backend e o frontend usam Java, Maven, Node e Next.js sem dependência explícita de separador de caminho do sistema.
- O módulo `graph` usa `com.google.ortools:ortools-java`, que já resolve artefatos nativos para Windows, macOS e Linux no build Maven.
- Os runners Unix com `bash` continuam no repositório, mas agora os fluxos principais também têm equivalente em PowerShell para Windows.
