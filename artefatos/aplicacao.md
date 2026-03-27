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
├── core/       → Entidades de domínio (Incident, Resource, BaseStation)
├── graph/      → Algoritmos de otimização (SSP, Network Simplex)
├── backend/    → API REST Spring Boot 3.2.2
├── frontend/   → Interface React/Next.js 16
└── risk/       → Cálculo de risco via FWI (Fire Weather Index)

assets/
└── fireoff-bruno/  → Testes de API (136 cenários)

artefatos/
├── alg_complexidade.md     → Análise de complexidade
├── grafo_alg1.md           → Documentação do Network Simplex
├── grafo_alg2.md           → Documentação do SSP
└── modelagem_matematica.md → Formulação matemática do problema
```

---

## 3. Algoritmos implementados

### 3.1 Successive Shortest Path (SSP)

Localização: `apps/graph/src/main/java/com/suzano/graph/solver/impl/ssp/SuccessiveShortestPathSolver.java`

O SSP funciona assim: encontra o caminho mais barato entre qualquer recurso disponível e qualquer incêndio, envia o máximo de fluxo possível por esse caminho, e repete até atender toda a demanda.

Complexidade: O(U × (V+E) × log V), onde U é o fluxo total.

Na prática, isso significa que o tempo cresce linearmente com a quantidade de recursos alocados. Para 50 unidades de fluxo, roda em ~1.6ms. Para 1000 unidades, ~18ms.

### 3.2 Network Simplex

Localização: `apps/graph/src/main/java/com/suzano/graph/solver/impl/networksimplex/NetworkSimplex.java`

O Network Simplex é uma especialização do método Simplex para redes. Mantém uma árvore geradora e faz pivoteamento para melhorar a solução iterativamente.

Complexidade: Θ(V × E), independente do fluxo total.

O tempo fica em torno de 14-15ms independente de quantos recursos são alocados. Para fluxos pequenos é mais lento que o SSP, mas para fluxos grandes é mais rápido.

### 3.3 Comparação de performance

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

## 4. Como executar

### 4.1 Pré-requisitos

- Java 21
- Maven 3.9 ou superior
- Node.js 18 ou superior
- PostgreSQL (ou conta no Supabase)

### 4.2 Backend

```bash
# Compilar os módulos
mvn clean compile -f apps/pom.xml

# Iniciar o servidor
mvn spring-boot:run -f apps/backend/pom.xml
```

O backend fica disponível em `http://localhost:8080`.

### 4.3 Frontend

```bash
cd apps/frontend
npm install
npm run dev
```

O frontend fica disponível em `http://localhost:3000`.

### 4.4 Benchmarks

Para rodar a suite completa de benchmarks (640 instâncias, 3 algoritmos):

```bash
mvn test -f apps/pom.xml -pl graph -Dtest=FullBenchmarkTest
```

---

## 5. Testes

### 5.1 Testes unitários (JUnit 5)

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

### 5.2 Testes de API (Bruno)

Os testes de API usam o [Bruno](https://www.usebruno.com/), um cliente de API open source.

Localização: `assets/fireoff-bruno/`

A coleção tem 136 cenários organizados em pastas:
- `auth/` - login, logout, refresh token
- `bases/` - CRUD de bases operacionais
- `resources/` - CRUD e transições de status de recursos
- `incidents/` - ciclo de vida completo de ocorrências
- `smoke/` - testes rápidos de sanidade

#### Instalação do Bruno CLI

Para rodar os testes via terminal, instale o CLI do Bruno:

```bash
npm install -g @usebruno/cli
```

#### Executar os testes

```bash
cd assets/fireoff-bruno

# Smoke tests (rápido, verifica se o básico funciona)
bru run smoke -r

# Coleção completa
bru run -r
```

### 5.3 Benchmarks de algoritmos

Localização: `apps/graph/src/test/java/com/suzano/graph/benchmark/`

Os benchmarks testam os algoritmos em 640 combinações diferentes:
- Clusters: 10, 30, 50, 100
- Incêndios: 20, 50, 100, 200
- Fluxo: 50, 200, 500, 1000
- 10 instâncias por configuração

Cada execução compara o resultado com o Google OR-Tools (solver de referência). Em todos os 640 casos, os algoritmos retornaram o mesmo custo ótimo, com tolerância de 10⁻⁴.

---

## 6. Critérios de avaliação

| Critério | Atendido | Como verificar |
|----------|----------|----------------|
| 2+ algoritmos implementados | Sim | SSP e Network Simplex em `apps/graph/` |
| Comparação de resultados | Sim | Página `/settings/algorithm/benchmark` no frontend |
| Evidências de testes | Sim | 136 testes Bruno + 640 benchmarks + testes unitários |
