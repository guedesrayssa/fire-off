# Documentação da Implementação do Front-End

Este documento consolida a implementação em código do front-end do projeto, desenvolvido com base no [Protótipo de Frontend](prototipo_frontend.md) e alinhado aos requisitos definidos no [Entendimento de UX](entendimento_ux.md).

---

## Sumário

1. [User Stories Priorizadas no MVP](#1-user-stories-priorizadas-no-mvp)
2. [Visão Geral da Implementação](#2-visão-geral-da-implementação)
3. [Correspondência com o Protótipo](#3-correspondência-com-o-protótipo)
4. [Visualização de Dados (Canvas/Mapa e Gráficos)](#4-visualização-de-dados-canvasmapa-e-gráficos)
5. [Instruções de Execução](#5-instruções-de-execução)

---

## 1. User Stories Priorizadas no MVP

As User Stories abaixo foram priorizadas e estão diretamente correlacionadas aos fluxos do protótipo e às telas implementadas no front-end:

| ID  | Descrição | Fluxo | Status na Implementação |
|-----|-----------|-------|-------------------------|
| **US03** | **Como** gestor de monitoramento, **quero** visualizar a lista de ocorrências não atendidas ordenadas por prioridade, **para** identificar rapidamente quais focos precisam de atenção imediata. | Fluxo 1: Gestão de Ocorrências | ✅ Tela Inicial e Kanban |
| **US04** | **Como** gestor de monitoramento, **quero** ver os recursos sugeridos pelo sistema para cada ocorrência, **para** agilizar o despacho com a combinação adequada de equipamentos. | Fluxo 1, 2 | ✅ Kanban, Detalhes no Mapa, Cards |
| **US05** | **Como** gestor de monitoramento, **quero** visualizar o nível de severidade de cada ocorrência em uma escala visual de 1 a 5, **para** priorizar o atendimento das mais críticas. | Fluxo 1, 2 | ✅ Indicadores em tabelas, cards e mapa |
| **US06** | **Como** gestor de monitoramento, **quero** visualizar no mapa os focos ativos e os recursos disponíveis, **para** ter uma visão geográfica da situação operacional. | Fluxo 2: Visualização no Mapa | ✅ Tela de Mapa interativo |
| **US07** | **Como** gestor de monitoramento, **quero** acompanhar o status das ocorrências em um quadro Kanban, **para** ter visão clara do fluxo de atendimento. | Fluxo 1 | ✅ Tela de Ocorrências (Quadro/Lista) |

**Fluxo 3 – Criação de Ocorrência** (relacionado a US03 e US05): Implementado na página `/occurrences/new`, com fluxo em etapas (localização, canal de recebimento, confirmação do fogo e criação).

> **Referência:** As User Stories estão documentadas em [entendimento_ux.md](entendimento_ux.md) e a correlação com os fluxos em [prototipo_frontend.md](prototipo_frontend.md).

---

## 2. Visão Geral da Implementação

### 2.1 Stack Tecnológica

| Tecnologia | Versão | Uso |
|------------|--------|-----|
| Next.js | 16.1.6 | Framework React com App Router |
| React | 19.2.3 | Interface |
| TypeScript | ^5 | Tipagem estática |
| Tailwind CSS | ^4.2.1 | Estilização |
| Recharts | ^3.8.0 | Gráficos e visualizações |
| @vis.gl/react-google-maps / Google Maps JavaScript API | - | Mapas interativos e renderização das camadas do mapa |
| Poppins (Google Fonts) | - | Tipografia (conforme protótipo) |

### 2.2 Estrutura de Rotas

| Rota | Descrição |
|------|-----------|
| `/` | Landing page da aplicação |
| `/login` | Tela de autenticação |
| `/register` | Tela de cadastro de usuário |
| `/home` | Página inicial do operador com visão geral |
| `/occurrences` | Lista e Kanban de ocorrências |
| `/occurrences/new` | Cadastro de nova ocorrência em etapas |
| `/resources` | Inventário de recursos |
| `/resources/new` | Cadastro de novo recurso |
| `/map` | Mapa interativo com focos e recursos |
| `/settings` | Página principal de configurações |
| `/settings/account` | Configurações da conta |
| `/settings/algorithm/pesos-algoritmo` | Configuração de pesos do algoritmo |
| `/settings/algorithm/niveis-risco` | Configurações de níveis de risco |
| `/settings/security` | Configurações de segurança |

### 2.3 Funcionalidades Entregues

- **Página inicial (Gestor Executivo):** Cards de resumo (ocorrências em andamento, recursos em uso/disponíveis), tabelas de ocorrências, mapa em tempo real e gráficos de KPIs.
- **Página inicial (Operador):** Cards de resumo (ocorrências não atendidas, em andamento, recursos em uso/disponíveis), tabelas de ocorrências, mapa em tempo real e botão "Nova ocorrência".
- **Cadastro de ocorrências:** Fluxo em etapas (canal de recebimento, confirmação do fogo, criação).
- **Tomada de decisão do operador:** Kanban com drag-and-drop, visualização de recursos sugeridos, indicadores de severidade e botão "Verificar" para aceitar/ajustar alocação.
- **Mapa interativo:** Focos coloridos por severidade, bases operacionais, recursos, painéis de camadas e filtros.

---

## 3. Correspondência com o Protótipo

A implementação segue o planejamento do [prototipo_frontend.md](prototipo_frontend.md):

| Elemento do Protótipo | Implementação |
|------------------------|---------------|
| Paleta de cores (azul escuro, verde azulado, verde claro) | Tailwind com tokens customizados (`#1B2431`, `#007F74`, `#3AFF8F`) |
| Tipografia Poppins | Configurada no `layout.tsx` |
| Tela de Login | `/login` |
| Tela Inicial – Operador | `/home` com cards, tabelas e mapa |
| Tela de Ocorrências (Kanban/Lista) | `/occurrences` com alternância de visualização |
| Tela de Recursos | `/resources` |
| Tela de Mapa | `/map` |
| Fluxo Criação de Ocorrência | `/occurrences/new` (passos 1–4) |

### 3.1 Melhorias e Diferenças em Relação ao Protótipo

| Melhoria/Diferença | Justificativa |
|--------------------|---------------|
| Uso de dados mock | Primeira entrega sem integração com back-end; dados em `src/data/` para demonstração funcional. |
| Configurações de algoritmo | Tela extra para pesos do algoritmo (tempo x risco), alinhada à modelagem matemática. |

### 3.2 Itens que não foram implementados

&ensp;Algumas páginas e funcionalidades que foram mapeadas no protótipo não foram implementadas no frontend, devido à limitações das informações disponibilizadas pelo parceiro ou por conta da reavaliação da necessidade dessas funcionalidades pela equipe de desenvolvimento.

| Item | Justificativa |
|------|---------------|
| Tela de configurações de recursos por nível | Não foi implementada pois era uma funcionalidade "duplicada" da tela de Configurações de níveis de risco. |
| Tela de configurações de alocação personalizada | Não foi implementada pois era uma funcionalidade "duplicada" da tela de Configurações de níveis de risco.|
| Tela da sidebar de "Atualizações" | Não foi implementada pois era uma funcionalidade que não era possível de ser implementada |
---

## 4. Visualização de Dados (Canvas/Mapa e Gráficos)

### 4.1 Mapa Interativo

- **Biblioteca:** `@vis.gl/react-google-maps`, com suporte da Google Maps JavaScript API.
- **Observação de implementação:** O mapa é renderizado com `@vis.gl/react-google-maps` e Google Maps JavaScript API. As camadas visuais são feitas com `AdvancedMarker` e `Map`, `google.maps.Polyline` para as conexões e `@googlemaps/markerclusterer` para o agrupamento de marcadores.
- **Elementos visuais:**
  - Focos de incêndio com ícones/cores por nível de severidade (1–5).
  - Bases operacionais com marcadores.
  - Linhas de conexão entre bases e ocorrências.
  - Clustering de marcadores.
- **Interações:**
  - Clique em foco/base para abrir painel de detalhes.
  - Filtros por camadas (focos, recursos disponíveis/em uso, bases).
  - Busca de localização.

### 4.2 Tabelas e Cards

- Tabelas de ocorrências com colunas: ID, Estado, Grau de severidade, Recursos alocados, Tempo de atividade.
- Cards de severidade com indicadores visuais (verde, amarelo, laranja, vermelho).

### 4.3 Kanban

- Colunas: Pendentes, Em andamento, Finalizadas.
- Cards com nível de severidade, ID, localização, recursos sugeridos e área estimada.
- Drag-and-drop para mudança de status.

### 4.4 Gráficos (Recharts)

- Uso de Recharts para KPIs e visualizações de dados quando aplicável.
- A página inicial também apresenta um heatmap com visão nacional do risco de incêndio por município, como visualização complementar aos cards, tabelas e mapa operacional.

---

## 5. Instruções de Execução

### 5.1 Pré-requisitos

| Ferramenta | Versão Mínima | Observação |
|------------|---------------|------------|
| Node.js | 18.x ou 20.x | Recomendado LTS |
| npm | 9+ | Ou yarn/pnpm/bun |

### 5.2 Dependências

O projeto utiliza as dependências definidas em `apps/frontend/package.json`. Principais:

- Next.js, React, TypeScript
- Tailwind CSS, Recharts
- @vis.gl/react-google-maps, Google Maps JavaScript API e @googlemaps/markerclusterer (mapas)
- @lineiconshq/react-lineicons (ícones)

### 5.3 Instalação

```bash
# 1. Navegar até a pasta do front-end
cd apps/frontend

# 2. Instalar dependências
npm install
# ou: yarn install | pnpm install | bun install
```

### 5.4 Variáveis de Ambiente (opcional)

Para o mapa com Google Maps, configure a chave de API:

```env
NEXT_PUBLIC_GOOGLE_MAPS_API_KEY=sua_chave_aqui
```

Sem a chave, o mapa pode exibir limitações ou mensagens de aviso. O restante da aplicação funciona normalmente com dados mock.

### 5.5 Executar Localmente

```bash
# Modo desenvolvimento (com hot reload)
npm run dev
# ou: yarn dev | pnpm dev | bun dev
```

Acesse: **http://localhost:3000**

### 5.6 Build para Produção

```bash
# Build
npm run build

# Executar build
npm start
```

### 5.7 Estrutura de Pastas do Front-End

```
apps/frontend/
├── public/                              # Arquivos estáticos e assets do mapa
│   └── map-elements/
│       └── markers/
└── src/
    ├── app/                             # Rotas e layouts com App Router
    │   ├── (public)/                    # Rotas públicas
    │   │   ├── login/
    │   │   └── register/
    │   ├── (private)/                   # Rotas autenticadas
    │   │   ├── home/
    │   │   ├── map/
    │   │   ├── occurrences/
    │   │   │   └── new/
    │   │   ├── resources/
    │   │   │   └── new/
    │   │   └── settings/
    │   │       ├── account/
    │   │       ├── algorithm/
    │   │       │   ├── niveis-risco/
    │   │       │   └── pesos-algoritmo/
    │   │       └── security/
    ├── components/                      # Componentes reutilizáveis e específicos
    │   ├── algorithm/
    │   ├── algoritmo/
    │   ├── specific/
    │   │   ├── home/
    │   │   │   └── info-card/
    │   │   └── occurrences/
    │   └── ui/
    │       ├── button/
    │       ├── filterButton/
    │       ├── footer/
    │       ├── header/
    │       ├── icon/
    │       ├── map/
    │       ├── sidebar/
    │       └── table/
    ├── contexts/                        # Contextos React de mapa e navegação
    ├── data/                            # Dados mock e filtros
    ├── services/                        # Serviços da aplicação
    └── types/                           # Tipos e enums TypeScript
```

### 5.8 Acesso Rápido às Telas Principais

Após iniciar o servidor, as telas implementadas estarão disponíveis em:

- **Landing Page:** http://localhost:3000/
- **Login:** http://localhost:3000/login
- **Cadastro:** http://localhost:3000/register
- **Página Inicial (Home):** http://localhost:3000/home
- **Ocorrências:** http://localhost:3000/occurrences
- **Nova Ocorrência:** http://localhost:3000/occurrences/new
- **Mapa:** http://localhost:3000/map
- **Recursos:** http://localhost:3000/resources
- **Novo Recurso:** http://localhost:3000/resources/new
- **Configurações:** http://localhost:3000/settings
- **Configurações da Conta:** http://localhost:3000/settings/account
- **Configurações de Pesos do Algoritmo:** http://localhost:3000/settings/algorithm/pesos-algoritmo
- **Configurações de níveis de risco:** http://localhost:3000/settings/algorithm/niveis-risco
- **Configurações de Segurança:** http://localhost:3000/settings/security

> **Nota:** Na primeira entrega parcial, o front-end não está necessariamente integrado ao back-end. As telas utilizam dados mock para demonstração funcional.

### 5.9 Fotos das páginas

Abaixo estão as capturas de tela identificadas na pasta `assets/`, apresentadas na mesma ordem das rotas listadas na seção anterior.

<div align="center">

  <strong>Login</strong><br />
  <sub><code>/login</code></sub><br /><br />
  <img src="../assets/login.png" alt="Login" width="800" />
  <br /><br />

  <strong>Cadastro</strong><br />
  <sub><code>/register</code></sub><br /><br />
  <img src="../assets/criar conta.png" alt="Cadastro" width="800" />
  <br /><br />

  <strong>Página Inicial</strong><br />
  <sub><code>/home</code></sub><br /><br />
  <img src="../assets/home.jpeg" alt="Página Inicial" width="800" />
  <br /><br />

  <strong>Página Inicial - Heatmap</strong><br />
  <sub><code>/home</code></sub><br /><br />
  <img src="../assets/d3 na home.jpeg" alt="Página Inicial" width="800" />
  <br /><br />

  <strong>Ocorrências</strong><br />
  <sub><code>/occurrences</code></sub><br /><br />
  <img src="../assets/Ocorr_ncias _ FireOff.jpeg" alt="Ocorrências" width="800" />
  <br /><br />

  <strong>Nova Ocorrência</strong><br />
  <sub><code>/occurrences/new</code></sub><br /><br />
  <img src="../assets/criar ocorrencia.jpeg" alt="Nova Ocorrência" width="800" />
  <br /><br />

  <strong>Mapa</strong><br />
  <sub><code>/map</code></sub><br /><br />
  <img src="../assets/mapa.jpeg" alt="Mapa" width="800" />
  <br /><br />

  <strong>Recursos</strong><br />
  <sub><code>/resources</code></sub><br /><br />
  <img src="../assets/tela-recursos-pr.png" alt="Recursos" width="800" />
  <br /><br />

  <strong>Novo Recurso</strong><br />
  <sub><code>/resources/new</code></sub><br /><br />
  <img src="../assets/criar recursos.jpeg" alt="Novo Recurso" width="800" />
  <br /><br />

  <strong>Configurações</strong><br />
  <sub><code>/settings</code></sub><br /><br />
  <img src="../assets/ config.jpeg" alt="Configurações" width="800" />
  <br /><br />

  <strong>Configurações da Conta</strong><br />
  <sub><code>/settings/account</code></sub><br /><br />
  <img src="../assets/config de conta.jpeg" alt="Configurações da Conta" width="800" />
  <br /><br />

  <strong>Configurações de Pesos do Algoritmo</strong><br />
  <sub><code>/settings/algorithm/pesos-algoritmo</code></sub><br /><br />
  <img src="../assets/config algoritimo pesos.jpeg" alt="Pesos do Algoritmo" width="800" />
  <br /><br />

  <strong>Níveis de Risco</strong><br />
  <sub><code>/settings/algorithm/niveis-risco</code></sub><br /><br />
  <img src="../assets/config algoritimos nivel de risco.jpeg" alt="Níveis de Risco" width="800" />
  <br /><br />

  <strong>Configurações de Segurança</strong><br />
  <sub><code>/settings/security</code></sub><br /><br />
  <img src="../assets/config seguranca.jpeg" alt="Configurações de Segurança" width="800" />
</div>
