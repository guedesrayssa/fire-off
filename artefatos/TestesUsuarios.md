# Testes de usabilidade

## 1. Introdução

Este documento consolida os roteiros de testes de usabilidade produzidos para o FireOFF com foco nas tarefas mais críticas do sistema: leitura do dashboard, consulta de ocorrências, interpretação do mapa operacional, gestão de recursos e configuração do algoritmo de alocação. A consolidação foi feita a partir de oito roteiros elaborados por integrantes do grupo, cobrindo testes de tarefa, conteúdo e visualização, em alguns casos com uso da técnica do funil.

Os testes foram planejados no formato de guerrilha, com alunos do Inteli e da USP, em sessões presenciais nas dependências do instituto durante o horário de desenvolvimento e no Share. O objetivo foi observar se usuários sem contexto profundo do projeto conseguem compreender a interface, localizar funcionalidades importantes e interpretar corretamente os dados apresentados.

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

| Nome do usuário | Teste realizado | Aluno condutor | Concluiu o teste? | Nível de dificuldade | Precisou de ajuda? | Principal dificuldade encontrada | Tempo de execução | Observações |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Fabianne Silva | Teste 3 | Marcus Valente | Sim | 1/10 | Não | Nenhuma | 2 minutos | Não teve dificuldade em criar o recurso, mas não soube encontrar o recurso criado após a criação. Falou que deixamos a interface bem intuitiva e bonita, acessou as telas necessárias rapidamente e preenchei os dados corretamente |
| Giovanna Britto | Teste 3 | Marcus Valente | Sim | 8/10 | Não | Ao selecionar o ponto no mapa, não apareceram as bases aí ela teve que mudar pra cordenada pra aparecer e depois foi difícil saber se o recurso foi realmente criado ou não | 1:30 min | Ela dise que a interface tá boa e intuitiva, deu pra entender os termos usados e saber o que precisava ser feito mesmo sendo de fora da área |
| Carlos Daniel | Teste 3 | Marcus Valente | Sim | 6/10 | Não | A principal dificuldade foi entender o que devia ser feito. Na verdade, era para o teste 2 ser realizado mas sem querer o usuário realizou o teste 3, de criar um recurso | 7 minutos | Foi dito que precisa ter mais clareza na tela inicial sobre o que está acontecendo na tela, pois dependendo do que precisa ser feito, não se sabia onde precisava ir |
| Eduardo Lúcio | Teste 2 | Marcus Valente | Sim | 7/10 | Sim, na parte de diferenciar visualmente recursos disponíveis de recursos em uso | Ele disse que precisa ter uma certa quantidade de conhecimento prévio sobre o contexto do problema e da aplicação para entender os marcadores do mapa | 13 minutos | Disse que está bonito e que a legenda abaixo dos filtros ajuda, mas ainda faltou um pouco de clareza |
| Carlos Daniel | Teste 2 | Marcus Valente | Sim | 5/10 | Sim, para saber onde ficava a tela do mapa para tomar a decisão | Foi entender quais recursos eu tenho disponiveis, quais ja estão sendo usados e onde esses recursos estão | 3 minutos | Interface está tranquila, mas precisa ser mais fragmentada (clusterização dos focos e bases) ou outra barra lateral que dá informações sobre o uso dos recursos |
| Leonardo Pedrosa | Teste 1 | Marcus Valente | Sim | 1/10 | Sim | Os botões poderiam estar um pouco mais destacados | 2 minutos | Sem observações |
| Rebeca Namura | Teste 1 | Marcus Valente | Sim | 2/10 | Sim, mas para entender coisas pontuais | Entender a diferença entre recursos ativos e disponíveis, estava ambíguo para ela | 4 minutos | Ela disse que não dava para tomar alguma decisão pela pouca quantidade de informações, sugeriu que houvessem informações menos genéricas |

## 4. Resultados dos testes

Os testes foram realizados por Fabianne Silva, Giovanna Britto, Carlos Daniel, Eduardo Lúcio, Leonardo Pedrosa e Rebeca Namura, e todos foram conduzidos por Marcus Valente. Para fins de registro nesta etapa, os participantes foram descritos como alunos do 1º, 2º e 3º ano dos cursos de Ciência da Computação, Sistemas de Informação do Inteli e Ciências Moleculares da Usp.

### Fabianne Silva

![Fabianne Silva realizando o teste](../assets/testes/fabianne-silva.jpg)

Fabianne Silva, aluna do 1º ano de Sistemas de Informação, realizou o Teste 3, de cadastro de novo recurso. A participante concluiu a tarefa sem pedir ajuda, relatou dificuldade muito baixa, estimada em 1/10, e levou aproximadamente 2 minutos para finalizar o fluxo. Em sua percepção, a interface estava intuitiva e visualmente agradável, com acesso rápido às telas necessárias e preenchimento correto dos dados. Ainda assim, após a criação, ela não soube encontrar o recurso cadastrado, o que indica que o fluxo de confirmação e localização do item recém-criado ainda pode ser mais claro.

### Giovanna Britto

![Giovanna Britto realizando o teste](../assets/testes/giovanna-britto.jpg)

Giovanna Britto, aluna do 3º ano de Ciência da Computação, também realizou o Teste 3. Ela concluiu a tarefa sem ajuda externa, mas relatou dificuldade alta, de 8/10, em um tempo aproximado de 1 minuto e 30 segundos. O principal problema ocorreu ao selecionar um ponto no mapa sem que as bases aparecessem, o que a levou a trocar para o preenchimento por coordenadas para seguir o fluxo. Além disso, houve dúvida para entender se o recurso havia sido realmente criado ao final. Apesar disso, a participante comentou que a interface estava boa, intuitiva e com termos compreensíveis mesmo para alguém sem familiaridade prévia com a área.

### Carlos Daniel

![Carlos Daniel realizando o teste](../assets/testes/carlos-daniel.jpg)

Carlos Daniel participou de dois testes. No Teste 3, considerando-o como aluno do 2º ano de Ciências Moleculares na Usp, ele concluiu a tarefa sem ajuda, com dificuldade moderada de 6/10, em cerca de 7 minutos. O principal ponto observado foi a falta de clareza sobre o que deveria ser feito na tela inicial, tanto que o participante acabou executando o Teste 3 quando originalmente o esperado era o Teste 2. Isso sugere problema de orientação inicial e de compreensão do contexto da interface.

No Teste 2, Carlos Daniel concluiu a atividade, mas precisou de ajuda para localizar a tela do mapa necessária para a decisão logística. A dificuldade percebida foi 5/10, com tempo aproximado de 3 minutos. Segundo ele, o principal desafio foi entender quais recursos estavam disponíveis, quais já estavam em uso e onde esses recursos estavam localizados. Como comentário adicional, avaliou a interface como tranquila, mas sugeriu uma organização mais fragmentada, com clusterização dos focos e das bases ou uma barra lateral complementar com informações mais diretas sobre o uso dos recursos.

### Eduardo Lúcio

![Eduardo Lúcio realizando o teste](../assets/testes/eduardo-lucio.jpg)

Eduardo Lúcio, aluno do 2º ano de Sistemas de Informação, realizou o Teste 2 e concluiu a atividade com dificuldade de 7/10, em aproximadamente 13 minutos. Ele precisou de ajuda especificamente para diferenciar visualmente recursos disponíveis de recursos em uso. Sua principal observação foi que a tela ainda exige certo conhecimento prévio sobre o contexto do problema e sobre a própria aplicação para interpretar corretamente os marcadores do mapa. Ao mesmo tempo, destacou que a interface está bonita e que a legenda abaixo dos filtros ajuda, embora ainda falte clareza geral.

### Leonardo Pedrosa

![Leonardo Pedrosa realizando o teste](../assets/testes/leonardo-pedrosa.jpg)

Leonardo Pedrosa, aluno do 3º ano de Ciência da Computação, realizou o Teste 1 e concluiu a atividade em cerca de 2 minutos. Embora o nível de dificuldade tenha sido muito baixo, de 1/10, ele precisou de ajuda durante a execução. A principal observação feita foi que os botões poderiam estar mais destacados visualmente, o que aponta para uma oportunidade de reforçar a hierarquia dos elementos clicáveis na home.

### Rebeca Namura

![Rebeca Namura realizando o teste](../assets/testes/rebeca-namura.jpg)

Rebeca Namura, aluna do 2º ano de Ciência da Computação, também realizou o Teste 1. Ela concluiu a atividade com dificuldade de 2/10, em aproximadamente 4 minutos, e precisou de ajuda apenas para entender alguns pontos mais específicos. Sua principal dificuldade foi compreender a diferença entre recursos ativos e recursos disponíveis, que lhe pareceu ambígua. Como observação complementar, apontou que as informações exibidas ainda eram insuficientes para sustentar uma decisão mais concreta dentro da tela inicial.

De forma geral, os testes indicam que a interface transmite uma boa percepção visual inicial e, em muitos casos, foi descrita como intuitiva. Mesmo assim, surgiram padrões claros de problema: dificuldade para entender estados dos recursos, falta de clareza sobre confirmação de ações concluídas, necessidade de melhor orientação inicial entre telas e ambiguidades na leitura do mapa e dos cards do dashboard.

## 5. Apontamento de melhorias

- Melhorar o feedback de criação de recurso, deixando explícito quando o cadastro foi concluído com sucesso e onde o novo recurso pode ser encontrado depois.
- Corrigir o comportamento da seleção de ponto no mapa para garantir que as bases apareçam corretamente sem obrigar o usuário a trocar para coordenadas.
- Deixar mais clara a distinção entre recursos disponíveis e recursos em uso, tanto na home quanto no mapa, com reforço visual e textual.
- Reforçar a orientação inicial das telas para que o usuário entenda com mais facilidade o que deve fazer e para onde deve navegar em cada teste.
- Destacar melhor os botões e demais elementos de ação, principalmente nas telas iniciais e de cadastro.
- Incluir mais contexto operacional na tela inicial para que o usuário consiga tomar decisões com base nas informações apresentadas, sem depender de interpretação externa.
- Aprimorar a legenda e os marcadores do mapa para reduzir a necessidade de conhecimento prévio sobre o domínio do problema.
- Considerar clusterização de focos e bases, ou uma barra lateral complementar, para organizar melhor a leitura espacial e operacional dos recursos.

## 6. Conclusão

Os testes de usabilidade realizados ao longo desta sprint foram importantes para validar a percepção geral dos usuários sobre a interface do FireOFF e para identificar pontos de melhoria nas telas mais centrais do sistema. De forma geral, os participantes conseguiram concluir as tarefas propostas, mas os registros também mostraram problemas relevantes de clareza na navegação, diferenciação entre estados dos recursos, entendimento dos elementos do mapa e confirmação de ações concluídas.

Apesar de os pontos levantados na seção 5 serem úteis e coerentes com os resultados obtidos, eles não serão implementados nesta sprint por conta do pouco tempo restante para sua finalização. Ainda assim, essas observações ficam registradas como direcionamentos importantes para trabalhos futuros, podendo servir de base para novas iterações da interface e para evoluções posteriores do projeto.
