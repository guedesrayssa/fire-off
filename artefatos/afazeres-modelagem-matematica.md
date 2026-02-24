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

2. Seção que Justifica a Combinação Tempo/Risco
   * Atualizar explicação matemática
   * Justificar linearidade
   * Explicar vantagem sobre (1/R)
