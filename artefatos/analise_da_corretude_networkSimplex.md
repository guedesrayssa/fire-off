## Análise da corretude Network Simplex

A análise de corretude é a demonstração formal e matemática de que um algoritmo resolve o problema para o qual foi projetado, comportando-se conforme o esperado para qualquer entrada válida. Em vez de depender apenas de testes de software — que provam a presença de bugs, mas nunca a sua ausência absoluta —, a análise de corretude utiliza lógica e indução para fornecer uma garantia absoluta.

No contexto de algoritmos de otimização, como o Network Simplex, a corretude serve para garantir que:

- O algoritmo nunca entra em um estado inválido (por exemplo, violando a conservação de fluxo).
- O algoritmo não executa infinitamente (prova de terminação).
- Quando o algoritmo para, a solução encontrada é matematicamente ótima de forma global, e não apenas um palpite razoável.

Essa análise eleva a confiança no código do nível empírico ("funciona nos testes que criei") para o nível analítico ("é matematicamente impossível que falhe").

### Laço escolhido

Para fazer a análise de corretude do Network Simplex, para não precisarmos fazer de todo o código, resolvemos fazer apenas do principal laço do nosso algoritmo. 

O laço escolhido foi:

```java
        for (int iter = 0; iter < maxIterations; iter++) { // edge case 20: limite máximo de iterações
            // Selecionar arco entrante
            Arc entering = useBland ? findEnteringArcBland() : findEnteringArc();
            if (entering == null) {
                break; // solução ótima encontrada
            }

            Cycle cycle = findCycle(entering);
            PivotResult pivot = augmentFlow(entering, cycle);
            updateTree(pivot);
            updatePotentials(pivot);
            pivotOperations++;

            // Rastrear degeneração consecutiva e ativar Bland se necessário
            if (pivot.isDegenerate()) {
                consecutiveDegeneratePivots++;
                if (!useBland && consecutiveDegeneratePivots > maxIterations / 10) {
                    useBland = true;
                }
            } else {
                consecutiveDegeneratePivots = 0;
                useBland = false;
            }
        }
```

### O que este laço faz

Este é o **laço de pivoteamento**, o "motor" central do método *Network Simplex*. A cada iteração, ele busca melhorar a alocação de fluxo atual realizando as seguintes etapas:

1. **Seleção:** Procura um arco fora da árvore atual que possa reduzir o custo total se for utilizado (`entering`).
2. **Identificação de Ciclo:** Ao adicionar esse novo arco à árvore, um ciclo fechado é inevitavelmente formado (`findCycle`).
3. **Aumento de Fluxo:** O algoritmo empurra a maior quantidade de fluxo possível por esse ciclo até que algum arco da rota atinja sua capacidade máxima ou zere seu fluxo, tornando-se o arco sainte (`augmentFlow`).
4. **Atualização Topológica e Dual:** O arco sainte é removido da base, o entrante é adicionado, e a estrutura da árvore (`updateTree`) bem como os "preços sombra" ou potenciais dos nós (`updatePotentials`) são recalculados.
5. **Prevenção de Ciclagem:** O laço monitora se o pivotamento não alterou o fluxo real (degeneração) e ativa a Regra de Bland para evitar loops infinitos.

---

### Demonstração Matemática de Corretude

Para provar que este laço funciona corretamente do início ao fim, aplicamos o método de **prova por indução** baseado em um **Invariante do Laço**.

#### 1. Invariante do Laço ($I$)
Seja $k$ o iterador atual. No início de qualquer iteração $k$ do laço, três propriedades simultâneas são estritamente verdadeiras:
* **Estrutura de Árvore:** O conjunto de arcos básicos `treeArcs` forma uma Árvore Geradora (*Spanning Tree*) válida que conecta todos os nós do grafo.
* **Viabilidade Primal:** O fluxo $f_{ij}$ de todos os arcos respeita os limites de capacidade ($0 \le f_{ij} \le u_{ij}$) e as restrições de conservação de fluxo em todos os nós são perfeitamente atendidas.
* **Consistência Dual:** Existe um vetor de potenciais $\pi$ tal que, para todos os arcos que compõem a árvore geradora, o custo reduzido é matematicamente nulo:
  $$\bar{c}_{ij} = c_{ij} - \pi_i + \pi_j = 0$$

*Justificativa do invariante:* Ao garantir que essas três propriedades nunca sejam violadas, o algoritmo assegura que sempre caminha por soluções fisicamente válidas. Se o invariante se sustentar até o laço terminar, a parada indicará o ótimo global.

#### 2. Prova de Inicialização (Base da Indução)
Antes de o laço `for` ser executado pela primeira vez ($iter = 0$), o código executa o método `buildInitialTree()`.
* A criação de arcos artificiais conectando todos os nós a uma raiz forma um grafo em estrela, satisfazendo a **Estrutura de Árvore**.
* O fluxo inicial é injetado artificialmente apenas para suprir as ofertas/demandas exatas de cada nó, garantindo a **Viabilidade Primal**.
* O método `computePotentials()` calcula os valores de $\pi$ a partir da raiz artificial, forçando a equação $\bar{c}_{ij} = 0$ para todos os arcos da árvore inicial, garantindo a **Consistência Dual**.
* **Conclusão:** O invariante é verdadeiro antes da primeira iteração.

#### 3. Prova de Manutenção (Passo Indutivo)
Supondo que o invariante é verdadeiro no início da iteração $k$, analisamos as ações do laço:
* O código seleciona um arco entrante com $\bar{c}_{ij} < 0$. Isso cria um único ciclo na árvore.
* O fluxo $\Delta$ adicionado em `augmentFlow` é estritamente limitado pela menor capacidade residual do ciclo. Logo, nenhuma capacidade é extrapolada e a soma do fluxo que entra e sai dos nós permanece balanceada, preservando a **Viabilidade Primal**.
* Remover o arco limitante (sainte) e inserir o entrante desfaz o ciclo sem desconectar o grafo. Logo, a **Estrutura de Árvore** é mantida.
* `updatePotentials()` recalcula $\pi$ apenas para a subárvore realocada, alinhando os potenciais ao novo arco para que $\bar{c}_{ij} = 0$, sem invalidar o resto da árvore. A **Consistência Dual** é preservada.
* **Conclusão:** A execução completa do corpo do laço preserva a integridade do Invariante para a iteração $k+1$.

#### 4. Condição de Término e Otimização
O laço possui uma condição explícita de término antecipado:
```java
if (entering == null) { break; }
```
* Essa condição é engatilhada se, e somente se, todos os arcos não-básicos (fora da árvore) possuírem custos reduzidos positivos ou nulos ($\bar{c}_{ij} \ge 0$).
* Sabemos pelo invariante que a solução é viável e que os arcos da árvore têm $\bar{c}_{ij} = 0$.
* **Conclusão:** Segundo as Condições de Karush-Kuhn-Tucker (KKT) e o Teorema Forte da Dualidade em otimização linear, uma solução primal-viável acompanhada de uma solução dual-viável ($\bar{c}_{ij} \ge 0$ para todo arco) representa, inequivocamente, o **ótimo global**. Portanto, quando o algoritmo para, a alocação de fluxo retornada é a mais eficiente possível.

#### 5. Prova de Terminação (Ausência de Laço Infinito)
Para que a prova seja total, é necessário demonstrar que o laço não executa infinitamente em instâncias complexas:
* Sempre que o pivô move um fluxo $\Delta > 0$, o custo total diminui estritamente. Como o número de árvores geradoras é finito, o algoritmo terminaria.
* Para o cenário onde $\Delta = 0$ (pivô degenerado), o custo objetivo não se altera, abrindo brecha teórica para ciclagem infinita.
* No entanto, o laço monitora a variável `consecutiveDegeneratePivots`. Ao detectar um limiar de degenerações seguidas, ele altera a heurística de busca de `findEnteringArc()` para `findEnteringArcBland()` (`useBland = true`).
* A **Regra de Bland** é uma técnica comprovada matematicamente que impede a revisitação de bases idênticas durante empates. Com isso, o ciclo degenerado é forçosamente quebrado, provando que **o laço é finito** e atingirá a condição de término em tempo hábil.

