# Testes de usabilidade

## 1. Introdução

Este documento consolida os roteiros de testes de usabilidade produzidos para o FireOFF com foco nas tarefas mais críticas do sistema: leitura do dashboard, consulta de ocorrências, interpretação do mapa operacional, gestão de recursos e configuração do algoritmo de alocação. A consolidação foi feita a partir de oito roteiros elaborados por integrantes do grupo, cobrindo testes de tarefa, conteúdo e visualização, em alguns casos com uso da técnica do funil.

Os testes foram planejados no formato de guerrilha, com alunos do Inteli, em sessões presenciais nas dependências do instituto durante o horário de desenvolvimento. O objetivo foi observar se usuários sem contexto profundo do projeto conseguem compreender a interface, localizar funcionalidades importantes e interpretar corretamente os dados apresentados.

Esses testes são relevantes porque o FireOFF apoia decisões operacionais em um contexto de alta pressão. Por isso, pequenos problemas de nomenclatura, filtros, status, legendas ou navegação podem gerar dúvida, atraso e erro de interpretação.

### Roteiros analisados

- [Marcus Valente - configuração por nível de risco](https://github.com/m4rcusml/ux-testes-usabilidade-mod5)
- [Davi Duarte - página de recursos](https://gist.github.com/Yuhtin/4e6ef2d86560f92f4cb528fa449885aa)
- [Kethlen Silva - configurações do algoritmo](https://git.inteli.edu.br/kethlen.silva/ponderada-roteiro-teste-usabilidade)
- [Rayssa Guedes - cadastro de novo recurso](https://github.com/guedesrayssa/ponderada-testes-usabilidade)
- [Francisco Ferreira Filho - mapa operacional](https://github.com/fr4ncisco7/ponderada-ux-teste-funil)
- [Luiz Hinuy - dashboard de ocorrências](https://github.com/luiz-hinuy/Ponderada-UX-S10)
- [Leunam Sousa - dashboard inicial](https://github.com/leeunam/testeUsabilidade)
- [Yuri Boczar - ocorrências, dashboard e benchmark](https://github.com/B0czar/S10-M5-UX)

## 2. Roteiro de testes

O conjunto consolidado de testes foi reduzido aos três roteiros mais úteis para validar as jornadas centrais do FireOFF: leitura do panorama operacional, tomada de decisão logística e execução de um fluxo crítico de cadastro.

### Teste 1. Interpretar os cards do dashboard inicial

Planejado por: Leunam Sousa.  
Técnica: teste de visualização de dados com perguntas em funil.

Sequência planejada:
1. Relatar a primeira informação buscada no início do turno.
2. Indicar onde olharia para obter um panorama geral da operação.
3. Explicar o significado dos quatro cards de resumo.
4. Tomar uma decisão inicial com base nos números apresentados.
5. Diferenciar "recursos ativos" e "recursos disponíveis".

Objetivo: descobrir se a home permite ao operador compreender o panorama operacional e decidir seu próximo passo em poucos minutos.

### Teste 2. Ler o mapa e tomar uma decisão logística

Planejado por: Francisco Ferreira Filho.  
Técnica: teste de visualização e tarefa com técnica do funil.

Sequência planejada:
1. Identificar o objetivo principal do mapa e do menu lateral.
2. Filtrar apenas focos críticos e um tipo específico de recurso.
3. Diferenciar visualmente recursos disponíveis e recursos em uso.
4. Explicar como escolher o recurso mais próximo para atender um foco específico.

Objetivo: validar se filtros, cores, ícones, legendas e estados do mapa apoiam decisões rápidas sem aumentar a carga cognitiva.

### Teste 3. Cadastrar um novo recurso

Planejado por: Rayssa Guedes.  
Técnica: teste de tarefa com foco em fluxo multi-etapas.

Sequência planejada:
1. Iniciar o fluxo de criação de recurso.
2. Escolher a forma de informar a localização, por mapa ou coordenadas.
3. Vincular o recurso a uma base operacional.
4. Preencher identificador e tipo operacional.
5. Revisar os dados e confirmar o cadastro.

Objetivo: verificar se o fluxo em etapas mantém contexto, transmite progresso e reduz dúvidas durante o cadastro.

## 3. Tabulação dos testes

Tabela com os dados coletados em cada teste realizado, apontando qual aluno conduziu o teste.

| Nome do usuário | Teste realizado | Concluiu o teste? | Nível de dificuldade | Precisou de ajuda? | Principal dificuldade encontrada | Tempo de execução | Observações |
| --- | --- | --- | --- | --- | --- | --- | --- |
|  |  |  |  |  |  |  |  |
|  |  |  |  |  |  |  |  |
|  |  |  |  |  |  |  |  |
|  |  |  |  |  |  |  |  |
|  |  |  |  |  |  |  |  |
|  |  |  |  |  |  |  |  |
|  |  |  |  |  |  |  |  |
|  |  |  |  |  |  |  |  |

## 4. Resultados dos testes

análise das informações obtidas, com comentários
sobre os principais achados.

## 5. Apontamento de melhorias

lista de ajustes com base nos problemas
observados e feedbacks recebidos nos testes.
