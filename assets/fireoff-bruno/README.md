# Colecao Bruno da API FireOff

Este documento descreve a colecao Bruno utilizada para validar a API do projeto FireOff. O objetivo da automacao e permitir execucao local com o arquivo `environments/local.yml`, preservando a ordem correta de autenticacao, criacao de fixtures e cenarios dependentes entre si.

---

## Visao Geral

A colecao esta organizada por recurso de API e cobre fluxos de autenticacao, bases, recursos, unidades produtivas e incidentes.

Para uso manual, qualquer request pode ser executado isoladamente no Bruno. Para automacao, a recomendacao atual e utilizar o runner full em `scripts/run-full.sh`, pois ele:

- usa o `local.yml` ignorado pelo Git
- inicializa `accessToken` e `refreshToken` durante a propria execucao
- aplica uma ordem explicita para requests que dependem de IDs e estados anteriores
- valida o status HTTP esperado de cada request no fim da execucao

---

## Estrutura da Colecao

- `auth/`: cadastro, login, refresh e logout.
- `bases/`: criacao e consulta de bases operacionais.
- `resources/`: criacao, consulta e transicao de status de recursos.
- `productive-units/`: criacao e consulta de unidades produtivas.
- `incidents/`: criacao, confirmacao, atualizacao, transicoes, resolucao, consulta por status e busca por proximidade.
- `smoke/`: suite curta com asserts Bruno para verificacao rapida ponta a ponta.
- `scripts/`: automacao full e validacao do relatorio gerado pelo `bru run`.

---

## Ambiente

| Item | Descricao |
| --- | --- |
| Bruno CLI | Necessario ter o comando `bru` disponivel no terminal |
| Ambiente versionado | `environments/local.template.yml` |
| Ambiente local | `environments/local.yml` |
| URL padrao | `http://localhost:8080` |

O arquivo `environments/local.yml` nao deve ser commitado. E nele que ficam as variaveis locais de execucao, incluindo `baseUrl`, credenciais de teste e os identificadores persistidos pela propria colecao.

As principais variaveis dinamicas utilizadas pelo fluxo completo sao:

- `accessToken`
- `refreshToken`
- `userId`
- `baseStationId`
- `selectedResourceId`
- `availableResourceId`
- `productiveUnitId`
- `incidentId`
- `openIncidentId`
- `waitingOperatorIncidentId`
- `inProgressIncidentId`
- `solvedIncidentId`

---

## Execucao Rapida

Para uma verificacao curta da API, execute a suite smoke:

```bash
cd assets/fireoff-bruno
bru run smoke -r --env-file environments/local.yml --sandbox developer
```

A suite smoke cobre autenticacao, criacao de base, recurso, unidade produtiva e incidente com `tests` Bruno.

---

## Execucao Full

A execucao full deve ser feita pelo runner versionado, pois a ordem padrao recursiva da colecao nao e suficiente para cenarios que dependem de autenticacao, rotacao de token, IDs persistidos e transicoes de estado.

```bash
cd assets/fireoff-bruno
./scripts/run-full.sh
```

Opcionalmente, e possivel informar o diretorio de saida dos relatorios:

```bash
cd assets/fireoff-bruno
./scripts/run-full.sh /tmp/fireoff-bruno-full
```

O runner executa os grupos nesta ordem:

1. autenticacao e refresh de token
2. bases
3. recursos
4. unidades produtivas
5. incidentes, com ordem explicita e repeticao de requests quando o fluxo exige novos IDs
6. logout

Ao final, o script chama `scripts/validate_full_run.py`, que compara o relatorio JSON com a lista ordenada de requests e seus respectivos status esperados.

---

## Relatorios

O runner full gera o arquivo abaixo:

- `full-run.json`: relatorio bruto do `bru run`, usado como entrada da validacao automatica

Por padrao, o arquivo e salvo em `/tmp/fireoff-bruno-full/full-run.json`.

---

## Observacoes Importantes

- A automacao full usa o proprio `environments/local.yml`. Nao e necessario preencher `accessToken` ou `refreshToken` manualmente antes da execucao.
- O runner limpa as variaveis dinamicas no inicio usando `--env-var`, evitando dependencia de execucoes anteriores.
- Alguns requests da colecao ainda refletem o comportamento atual do backend, mesmo quando o nome do arquivo sugere outro contrato HTTP.
- Os cenarios de `incidents` nao devem depender do traversal recursivo da pasta. O fluxo completo precisa de ordem explicita porque alguns requests sobrescrevem `incidentId` e outros sao destrutivos, como `delete`.
- Os requests de `incidents/nearby` foram ajustados para enviar a query string diretamente na URL, evitando perda de parametros durante o `bru run`.

---

## Limitacoes Conhecidas

- `resources/item/*`, `resources/by-base/*`, `resources/status/*` e `productive-units/item/*` hoje retornam `400` por uma limitacao atual do backend no binding de `@PathVariable`.
- `resources/collection/create-resource-invalid-type.yml` e `incidents/collection/create/create-incident-invalid-source-error.yml` atualmente retornam `403` com o backend em execucao local.
- `incidents/status/list-incidents-by-status-empty-failure.yml` atualmente retorna `403` para o path vazio `/api/incidents/status/`.
- Os requests de sucesso em `incidents/nearby/*.yml` atualmente retornam `403` no backend local, enquanto os cenarios invalidos ja retornam `400`.

Esses comportamentos estao refletidos no validador atual para que a execucao full seja reproduzivel no estado presente do projeto.
