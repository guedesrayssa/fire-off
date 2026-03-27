# Documentacao da Aplicacao FireOff

Este documento descreve a aplicacao implementada para o Sistema de Alocacao de Recursos para Incendios Florestais da Suzano.

---

## 1. Visao Geral

O sistema FireOff utiliza algoritmos de **fluxo de custo minimo (Min-Cost Flow)** para otimizar a alocacao de recursos de combate a incendios florestais. A aplicacao integra:

- **Frontend**: Interface React/Next.js para visualizacao e operacao
- **Backend**: API REST Spring Boot com algoritmos de otimizacao
- **Algoritmos**: SSP e Network Simplex para resolver o problema de alocacao

---

## 2. Estrutura de Pastas

```
apps/
├── core/       → Entidades de dominio, logica de negocios
├── graph/      → Algoritmos: SSP, Network Simplex, OR-Tools
├── backend/    → API REST Spring Boot 3.2.2
├── frontend/   → Interface React/Next.js 16
└── risk/       → Modulo de calculo de risco (FWI)

assets/
└── fireoff-bruno/  → Testes de API (136 cenarios)

artefatos/
├── alg_complexidade.md   → Analise de complexidade dos algoritmos
├── grafo_alg1.md         → Documentacao Network Simplex
├── grafo_alg2.md         → Documentacao SSP
└── modelagem_matematica.md → Formulacao do problema
```

---

## 3. Algoritmos Implementados

### 3.1 Successive Shortest Path (SSP)

**Arquivo**: `apps/graph/src/main/java/com/suzano/graph/solver/impl/ssp/SuccessiveShortestPathSolver.java`

**Complexidade**: O(U × (V+E) × log V)

**Caracteristicas**:
- Melhor para fluxo baixo (< 500 unidades)
- Usa potenciais de Johnson para Dijkstra com custos negativos
- Gera rotas nativamente

### 3.2 Network Simplex

**Arquivo**: `apps/graph/src/main/java/com/suzano/graph/solver/impl/networksimplex/NetworkSimplex.java`

**Complexidade**: Θ(V × E)

**Caracteristicas**:
- Melhor para fluxo alto (> 500 unidades)
- Tempo independente do fluxo total U
- Baseado em arvore spanning

### 3.3 Comparacao de Performance

Ambos os algoritmos retornam a **solucao otima** (mesmo custo). A diferenca esta no tempo de execucao:

| Fluxo (U) | SSP (ms) | Network Simplex (ms) | Melhor |
|-----------|----------|----------------------|--------|
| 50        | 1.65     | 10.69                | SSP    |
| 200       | 6.58     | 14.07                | SSP    |
| 500       | 12.93    | 14.58                | SSP    |
| 1000      | 18.01    | 14.16                | NS     |

**Ponto de cruzamento**: ~400-500 unidades de fluxo.

**Visualizacao**: Acesse `/benchmark` no frontend para ver o grafico interativo.

---

## 4. Como Executar

### 4.1 Pre-requisitos

- Java 21
- Maven 3.9+
- Node.js 18+
- PostgreSQL (ou Supabase)

### 4.2 Backend

```bash
# Compilar todos os modulos
mvn clean compile -f apps/pom.xml

# Executar o servidor
mvn spring-boot:run -f apps/backend/pom.xml
```

O backend estara disponivel em `http://localhost:8080`.

### 4.3 Frontend

```bash
# Instalar dependencias
cd apps/frontend
npm install

# Executar em desenvolvimento
npm run dev
```

O frontend estara disponivel em `http://localhost:3000`.

### 4.4 Executar Benchmarks

```bash
# Benchmark completo (640 instancias, 3 algoritmos)
mvn test -f apps/pom.xml -pl graph -Dtest=FullBenchmarkTest
```

---

## 5. Evidencias de Testes

### 5.1 Testes Unitarios (JUnit 5)

```bash
# Executar todos os testes
mvn test -f apps/pom.xml

# Testes por modulo
mvn test -f apps/pom.xml -pl core
mvn test -f apps/pom.xml -pl graph
mvn test -f apps/pom.xml -pl backend

# Cobertura (JaCoCo)
mvn clean test -f apps/pom.xml -pl core
# Relatorio: apps/core/target/site/jacoco/index.html
```

### 5.2 Testes de API (Bruno)

**Localizacao**: `assets/fireoff-bruno/`

**Total**: 136 cenarios de teste

**Estrutura**:
- `auth/` - Autenticacao (login, logout, refresh)
- `bases/` - CRUD de bases operacionais
- `resources/` - CRUD e status de recursos
- `incidents/` - Ciclo de vida de ocorrencias
- `smoke/` - Suite rapida de verificacao

**Executar smoke tests**:
```bash
cd assets/fireoff-bruno
bru run smoke -r
```

### 5.3 Benchmarks de Algoritmos

**Localizacao**: `apps/graph/src/test/java/com/suzano/graph/benchmark/`

**Configuracao**:
- Clusters: 10, 30, 50, 100
- Incidentes: 20, 50, 100, 200
- Fluxo: 50, 200, 500, 1000
- Instancias por configuracao: 10
- **Total**: 640 combinacoes

**Validacao**:
- 100% de equivalencia de custo com OR-Tools
- Tolerancia: 10^-4

---

## 6. Criterios de Avaliacao Atendidos

| Criterio | Status | Evidencia |
|----------|--------|-----------|
| 2+ algoritmos implementados | ✅ | SSP + Network Simplex |
| Comparacao de resultados | ✅ | Pagina /benchmark com grafico |
| Evidencias de testes | ✅ | 136 testes Bruno + 640 benchmarks |
