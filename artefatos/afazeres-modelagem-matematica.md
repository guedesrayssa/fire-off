# Coisas pra fazer no modelo matemático pra atender ao artefato 5 e os feedbacks

1. Mudar o algoritmo de binário para de fluxo

* Remover variáveis binárias (x_{ij} \in {0,1})
* Substituir por variável de fluxo contínua (x_{i,j,t} \ge 0)

1.1. Como mudar pra fluxo
   * Remover nós que representam recursos individuais
   * Substituir por nós agregados que representam um conjunto de recursos do mesmo tipo

1.2. Restrições de Alocação Individual
   * Remover restrição “cada recurso só pode ser alocado a uma ocorrência”
   * Substituir por restrição de capacidade agregada por tipo

1.3. Parâmetros do Modelo
   * Incluir (S_{i,t}) (quantidade disponível por conjunto de recurso)
   * Incluir (dem_{j,t}) (demanda por tipo)
   * Talvez ajustar definição de tempo e risco

2. Função Objetivo
   * Remover forma ( \alpha T + \beta / R )
   * Atualizar para:
     * ( \alpha T - \beta R )
     * ou versão normalizada ( \alpha \hat T + \beta(1-\hat R) )

3. Seção que Justifica a Combinação Tempo/Risco
   * Atualizar explicação matemática
   * Justificar linearidade
   * Explicar vantagem sobre (1/R)

4. Adicionar seção de Normalização
   * Inserir definição formal de normalização
   * Justificar necessidade (escala diferente das variáveis)

5. Representação em Grafo
   * Atualizar diagrama conceitual
   * Explicar que agora é um Problema de Fluxo de Custo Mínimo
   * Ajustar descrição das arestas (capacidade e custo unitário)

6. Classificação do Problema
   * Atualizar para: “Problema de Fluxo de Custo Mínimo”
   * Remover qualquer referência a “programação binária”

7. Seção de Complexidade (achei legal citar)
   * Atualizar implicações computacionais
   * Destacar redução de nós e variáveis
