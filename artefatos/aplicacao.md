# Documentação da Aplicação FireOff

Este documento descreve o sistema FireOff, uma aplicação para alocação de recursos de combate a incêndios florestais desenvolvida para a Suzano.

---

## 1. O que é o FireOff

O FireOff resolve um problema de otimização: dado um conjunto de incêndios e recursos disponíveis (brigadas, caminhões, aeronaves), como alocar cada recurso de forma a minimizar o custo total de resposta?

A solução usa algoritmos de fluxo de custo mínimo (Min-Cost Flow). O sistema modela o problema como um grafo bipartido onde recursos são fontes e incêndios são destinos, e encontra a alocação ótima.

A aplicação tem três partes:
- **Frontend** em React/Next.js - interface para operadores e gestores
- **Backend** em Spring Boot - API REST e execução dos algoritmos
- **Módulo de algoritmos** em Java - implementações de SSP e Network Simplex

---

## 2. Estrutura de pastas

```
apps/
├── core/              → Entidades de domínio (Incident, Resource, BaseStation)
├── graph/             → Algoritmos de otimização (SSP, Network Simplex)
├── backend/           → API REST Spring Boot 3.2.2
├── frontend/          → Interface React/Next.js 16
├── risk/              → Cálculo de risco via FWI (Fire Weather Index)
├── docker-compose.yml → Orquestração Docker para produção
└── .env.example       → Template de variáveis de ambiente

assets/
└── fireoff-bruno/  → Testes E2E de API (136 cenários)

artefatos/
├── alg_complexidade.md     → Análise de complexidade
├── grafo_alg1.md           → Documentação do Network Simplex
├── grafo_alg2.md           → Documentação do SSP
└── modelagem_matematica.md → Formulação matemática do problema
```

---

## 3. Stack tecnológica

### 3.1 Frontend

| Tecnologia | Versão | Função |
|------------|--------|--------|
| Next.js | 16.1.6 | Framework React com App Router e Server Components |
| React | 19.2.3 | Biblioteca de interface com o novo compilador React 19 |
| TypeScript | 5.x | Tipagem estática para JavaScript |
| Tailwind CSS | 4.2.1 | Sistema de estilos utility-first |
| Recharts | 3.8.0 | Biblioteca de gráficos para visualização de dados |
| Leaflet | 1.9.4 | Mapas interativos open-source |
| Google Maps | via @vis.gl/react-google-maps | Integração com Google Maps API |
| D3.js | 7.9.0 | Visualizações de dados customizadas |
| Lineicons | 1.0.5 | Biblioteca de ícones |

O frontend usa a arquitetura do Next.js 16 App Router. Páginas em `app/(private)/` são protegidas por autenticação. O sistema de rotas segue a convenção de pastas do App Router, onde cada pasta representa um segmento de URL.

O compilador React 19 (babel-plugin-react-compiler) está habilitado, o que permite otimizações automáticas de re-renders sem necessidade de `useMemo` ou `useCallback` manuais.

### 3.2 Backend

| Tecnologia | Versão | Função |
|------------|--------|--------|
| Java | 21 (LTS) | Linguagem principal |
| Spring Boot | 3.2.2 | Framework web e injeção de dependências |
| Spring Data JPA | via Spring Boot | Acesso a dados com repositórios |
| Spring Security | via Spring Boot | Autenticação e autorização |
| PostgreSQL | via driver 42.x | Banco de dados relacional |
| PostGIS | via Hibernate Spatial | Extensão geográfica para queries espaciais |
| Flyway | via Spring Boot | Migrações de banco de dados |
| JWT (jjwt) | 0.12.x | Tokens de autenticação |
| Maven | 3.9+ | Gerenciamento de dependências e build |

O backend segue uma arquitetura multi-módulo Maven:
- `core`: entidades de domínio sem dependências externas
- `graph`: algoritmos de otimização (depende de core)
- `backend`: API REST (depende de core + graph)
- `risk`: cálculo de risco FWI

---

## 4. Padrões de projeto

### 4.1 Backend

**Repository-Service-Controller**: O backend segue o padrão de três camadas do Spring:

```
Controller (REST endpoints)
    ↓
Service (lógica de negócio)
    ↓
Repository (acesso a dados via JPA)
```

- **Controllers** (`@RestController`) recebem requisições HTTP e delegam para Services
- **Services** (`@Service`) contêm a lógica de negócio e orquestram operações
- **Repositories** (`@Repository`) estendem `JpaRepository` para operações CRUD

**DTO Pattern**: Objetos de transferência de dados separam a representação externa da representação interna. Requests e Responses usam records Java para imutabilidade.

**Domain-Driven Design**: As entidades em `core` são objetos ricos com comportamento, não apenas containers de dados. Por exemplo, `Incident` tem máquina de estados para transições de status (OPEN → IN_PROGRESS → SOLVED → CLOSED).

### 4.2 Frontend

**Server/Client Components**: O Next.js 16 diferencia componentes de servidor (renderizados no servidor, sem interatividade) de componentes de cliente (`"use client"`, com hooks e interatividade).

- Páginas de dados estáticos usam Server Components para melhor performance
- Componentes com interação (formulários, mapas) usam Client Components

**Context API**: Estado global compartilhado via React Context para autenticação e preferências do usuário.

**Composição de componentes**: Componentes pequenos e focados são compostos para formar interfaces complexas. A pasta `components/ui/` contém primitivos reutilizáveis.

---

## 5. Algoritmos implementados

### 5.1 Successive Shortest Path (SSP)

Localização: `apps/graph/src/main/java/com/suzano/graph/solver/impl/ssp/SuccessiveShortestPathSolver.java`

O SSP funciona assim: encontra o caminho mais barato entre qualquer recurso disponível e qualquer incêndio, envia o máximo de fluxo possível por esse caminho, e repete até atender toda a demanda.

O algoritmo usa potenciais de Johnson para transformar custos negativos (arcos reversos do grafo residual) em não-negativos, permitindo usar Dijkstra em vez do mais lento Bellman-Ford.

Complexidade: O(U × (V+E) × log V), onde U é o fluxo total.

Na prática, isso significa que o tempo cresce linearmente com a quantidade de recursos alocados. Para 50 unidades de fluxo, roda em ~1.6ms. Para 1000 unidades, ~18ms.

### 5.2 Network Simplex

Localização: `apps/graph/src/main/java/com/suzano/graph/solver/impl/networksimplex/NetworkSimplex.java`

O Network Simplex é uma especialização do método Simplex para redes. Mantém uma árvore geradora e faz pivoteamento para melhorar a solução iterativamente.

O algoritmo inicia com arcos artificiais (penalidade big-M) e vai substituindo por arcos reais até encontrar a solução ótima. Usa a Regra de Bland para evitar ciclagem em casos degenerados.

Complexidade: Θ(V × E), independente do fluxo total.

O tempo fica em torno de 14-15ms independente de quantos recursos são alocados. Para fluxos pequenos é mais lento que o SSP, mas para fluxos grandes é mais rápido.

### 5.3 Comparação de performance

Os dois algoritmos encontram a mesma solução ótima - a diferença está no tempo de execução.

| Fluxo (U) | SSP (ms) | Network Simplex (ms) | Mais rápido |
|-----------|----------|----------------------|-------------|
| 50        | 1.65     | 10.69                | SSP         |
| 200       | 6.58     | 14.07                | SSP         |
| 500       | 12.93    | 14.58                | SSP         |
| 1000      | 18.01    | 14.16                | NS          |

O ponto de cruzamento fica entre 400 e 500 unidades de fluxo. Abaixo disso, SSP é mais rápido. Acima, Network Simplex.

O frontend tem uma página em `/settings/algorithm/benchmark` que mostra esses dados em um gráfico interativo.

---

## 6. Como executar

### 6.1 Pré-requisitos

**Para desenvolvimento:**
- Java 21
- Maven 3.9 ou superior
- Node.js 18 ou superior
- PostgreSQL (ou conta no Supabase)

**Para produção (Docker):**
- Docker 24 ou superior
- Docker Compose v2

### 6.2 Backend

```bash
# Compilar os módulos
mvn clean compile -f apps/pom.xml

# Iniciar o servidor
mvn spring-boot:run -f apps/backend/pom.xml
```

O backend fica disponível em `http://localhost:8080`.

### 6.3 Frontend

```bash
cd apps/frontend
npm install
npm run dev
```

O frontend fica disponível em `http://localhost:3000`.

### 6.4 Benchmarks

Para rodar a suite completa de benchmarks (640 instâncias, 3 algoritmos):

```bash
mvn test -f apps/pom.xml -pl graph -Dtest=FullBenchmarkTest
```

### 6.5 Docker (produção)

O projeto inclui configuração Docker para deploy em produção. Os containers são otimizados com multi-stage builds para imagens pequenas e seguras.

**Estrutura de arquivos:**

```
apps/
├── backend/
│   ├── Dockerfile        # Multi-stage: Maven → JRE Alpine (~200MB)
│   └── .dockerignore
├── frontend/
│   ├── Dockerfile        # Multi-stage: Node → standalone (~100MB)
│   └── .dockerignore
├── docker-compose.yml    # Orquestração dos serviços
└── .env.example          # Template de variáveis de ambiente
```

**Configurar variáveis de ambiente:**

```bash
cd apps
cp .env.example .env
```

Edite o arquivo `.env` com suas credenciais:

```bash
# Banco de dados (Supabase ou PostgreSQL)
DATABASE_URL=jdbc:postgresql://seu-host:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=sua-senha

# Segurança
JWT_SECRET=chave-secreta-com-pelo-menos-256-bits

# CORS (origens permitidas para o frontend)
CORS_ALLOWED_ORIGINS=http://localhost:3000

# APIs externas
OPENWEATHER_API_KEY=sua-chave-openweather

# Frontend
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_GOOGLE_MAPS_API_KEY=sua-chave-google-maps
```

**Compilar as imagens:**

```bash
cd apps
docker compose build
```

Este comando constrói duas imagens:
- `suzano-backend`: Spring Boot com Java 21 (JRE Alpine)
- `suzano-frontend`: Next.js standalone (Node Alpine)

**Executar os serviços:**

```bash
docker compose up
```

Os serviços ficam disponíveis em:
- Frontend: http://localhost:3000
- Backend: http://localhost:8080

O frontend aguarda o backend estar saudável (healthcheck via `/actuator/health`) antes de iniciar.

**Comandos úteis:**

```bash
# Executar em background
docker compose up -d

# Ver logs
docker compose logs -f

# Parar serviços
docker compose down

# Rebuild forçado (após mudanças no código)
docker compose up --build
```

**Notas:**
- O banco de dados não está incluído no compose (usa Supabase externo)
- As imagens usam multi-stage build para otimização de tamanho
- O backend expõe o endpoint `/actuator/health` para healthchecks

---

## 7. Testes

### 7.1 Testes unitários (JUnit 5)

Os testes unitários validam comportamento isolado de classes e métodos. Ficam no diretório `src/test/java` de cada módulo.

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

### 7.2 Testes E2E de API (Bruno)

Os testes de API usam o [Bruno](https://www.usebruno.com/), um cliente de API open source.

**O que são testes E2E (End-to-End)?**

Diferente de testes unitários que testam funções isoladas, os testes E2E testam o sistema completo. No caso do Bruno, cada teste faz uma requisição HTTP real para a API rodando em `localhost:8080`, valida a resposta e pode encadear testes usando variáveis de ambiente.

Por exemplo, o teste `create-incident-success.yml`:
1. Faz POST para `/api/incidents` com um JSON de incidente
2. Valida que a resposta tem status 201
3. Salva o `id` retornado em uma variável de ambiente
4. O próximo teste (`get-incident-success.yml`) usa esse `id` para fazer GET `/api/incidents/{id}`

Isso testa o fluxo real que um usuário faria na aplicação, passando por todas as camadas: Controller → Service → Repository → Banco de dados.

**Localização**: `assets/fireoff-bruno/`

**Estrutura da coleção (136 cenários)**:

```
fireoff-bruno/
├── auth/                # Autenticação
│   ├── registration/    # Cadastro de usuários
│   ├── sessions/        # Login e logout
│   └── tokens/          # Refresh de tokens JWT
├── bases/               # Bases operacionais
├── resources/           # Recursos (veículos, brigadas)
│   ├── availability/    # Consulta de disponibilidade
│   ├── status/          # Transições de status
│   └── by-base/         # Filtro por base
├── incidents/           # Ocorrências de incêndio
│   ├── active/          # Listagem de ativos
│   ├── status/          # Máquina de estados
│   ├── resolution/      # Resolução de ocorrências
│   └── nearby/          # Busca por proximidade (PostGIS)
├── productive-units/    # Unidades produtivas
└── smoke/               # Testes rápidos de sanidade
```

**Instalação do Bruno CLI**

Para rodar os testes via terminal, instale o CLI do Bruno:

```bash
npm install -g @usebruno/cli
```

**Executar os testes**

```bash
cd assets/fireoff-bruno

# Smoke tests (rápido, verifica se o básico funciona)
bru run smoke -r

# Coleção completa
bru run -r
```

**Como funciona cada teste**

Cada arquivo `.yml` contém:
- `http`: método, URL, headers, body da requisição
- `tests`: asserções sobre a resposta (status code, campos do JSON)
- `after-response`: scripts para salvar variáveis (ex: token de autenticação)

Exemplo de asserção:
```javascript
test("status code is 201", function() {
  expect(res.status).to.equal(201);
});

test("response has id", function() {
  expect(res.body).to.have.property("id");
});
```

### 7.3 Benchmarks de algoritmos

Localização: `apps/graph/src/test/java/com/suzano/graph/benchmark/`

Os benchmarks testam os algoritmos em 640 combinações diferentes:
- Clusters: 10, 30, 50, 100
- Incêndios: 20, 50, 100, 200
- Fluxo: 50, 200, 500, 1000
- 10 instâncias por configuração

Cada execução compara o resultado com o Google OR-Tools (solver de referência). Em todos os 640 casos, os algoritmos retornaram o mesmo custo ótimo, com tolerância de 10⁻⁴.

---

## 8. Critérios de avaliação

| Critério | Atendido | Como verificar |
|----------|----------|----------------|
| 2+ algoritmos implementados | Sim | SSP e Network Simplex em `apps/graph/` |
| Comparação de resultados | Sim | Página `/settings/algorithm/benchmark` no frontend |
| Evidências de testes | Sim | 136 testes Bruno + 640 benchmarks + testes unitários |

---

## 9. Referências técnicas

- Ahuja, Magnanti e Orlin (1993). *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall.
- Johnson, D. B. (1977). "Efficient Algorithms for Shortest Paths in Sparse Networks". Journal of the ACM.
- Google OR-Tools Documentation: https://developers.google.com/optimization
- Next.js 16 Documentation: https://nextjs.org/docs
- Spring Boot 3.2 Documentation: https://docs.spring.io/spring-boot/docs/3.2.x/reference/html/
