## Análise de Corretude Algébrica: Network Simplex

A análise de corretude é a demonstração formal e matemática de que um algoritmo resolve o problema para o qual foi projetado, comportando-se conforme o esperado para qualquer entrada válida. No contexto de algoritmos de otimização em redes, a corretude eleva a confiança no código do nível empírico para o analítico, garantindo que a solução atende rigorosamente às **Condições de Karush-Kuhn-Tucker (KKT)**.
> As Condições de Karush-Kuhn-Tucker (KKT) são um conjunto de equações e inequações matemáticas que servem como o "teste definitivo" para problemas de otimização. Em problemas de Programação Linear (como o Fluxo de Custo Mínimo), se uma solução obedece a todas as condições KKT, é garantido matematicamente que ela é o ótimo global — ou seja, não existe nenhuma outra configuração no universo que seja melhor.

Para esta demonstração, formalizamos o problema da alocação de recursos florestais como um Problema de Fluxo de Custo Mínimo num dígrafo $G = (N, A)$, onde $N$ é o conjunto de nós (bases e incidentes) e $A$ é o conjunto de arcos (rotas).

No contexto de algoritmos de otimização, como o Network Simplex, a corretude serve para garantir que:

- O algoritmo nunca entra em um estado inválido (por exemplo, violando a conservação de fluxo).
- O algoritmo não executa infinitamente (prova de terminação).
- Quando o algoritmo para, a solução encontrada é matematicamente ótima de forma global, e não apenas um palpite razoável.

### Laço de Pivoteamento Analisado

O foco da demonstração incide sobre o bloco iterativo central do algoritmo:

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
### O que este laço faz?

Este é o **laço de pivoteamento**, o "motor" central do método *Network Simplex*. A cada iteração, ele busca melhorar a alocação de fluxo atual realizando as seguintes etapas:

1. **Seleção:** Procura um arco fora da árvore atual que possa reduzir o custo total se for utilizado (`entering`).
2. **Identificação de Ciclo:** Ao adicionar esse novo arco à árvore, um ciclo fechado é inevitavelmente formado (`findCycle`).
3. **Aumento de Fluxo:** O algoritmo empurra a maior quantidade de fluxo possível por esse ciclo até que algum arco da rota atinja sua capacidade máxima ou zere seu fluxo, tornando-se o arco sainte (`augmentFlow`).
4. **Atualização Topológica e Dual:** O arco sainte é removido da base, o entrante é adicionado, e a estrutura da árvore (`updateTree`) bem como os "preços sombra" ou potenciais dos nós (`updatePotentials`) são recalculados.
5. **Prevenção de Ciclagem:** O laço monitora se o pivotamento não alterou o fluxo real (degeneração) e ativa a Regra de Bland para evitar loops infinitos.

---

### Demonstração Matemática de Corretude por Indução

A corretude é estabelecida provando-se que um conjunto de invariantes se sustenta a cada iteração, culminando nas condições de otimalidade global no momento de parada.

#### 1. Invariante do Laço ($I$)
Seja $k$ a $k$-ésima iteração. No instante imediatamente anterior à avaliação de `entering`, o estado do sistema garante três propriedades fundamentais:

**A. Topologia de Árvore Básico-Viável:** O conjunto de arcos básicos $T \subset A$ forma uma árvore geradora de $G$. Os arcos não-básicos particionam-se em $L$ (fluxo no limite inferior, $f_{ij} = 0$) e $U$ (fluxo no limite superior, $f_{ij} = u_{ij}$).

**B. Viabilidade Primal:** As leis de conservação de fluxo e limites de capacidade são estritamente obedecidas:
$$ \sum_{\{j \mid (i,j) \in A\}} f_{ij} - \sum_{\{j \mid (j,i) \in A\}} f_{ji} = b_i \quad \forall i \in N $$
$$ 0 \le f_{ij} \le u_{ij} \quad \forall (i,j) \in A $$
Onde $b_i$ é a oferta/demanda do nó $i$ e $u_{ij}$ é a capacidade do arco $(i,j)$.

**C. Consistência Dual:** Existe um vetor de potenciais duais $\pi \in \mathbb{R}^{|N|}$ tal que, para todos os arcos pertencentes à árvore $T$, o custo reduzido $\bar{c}_{ij}$ é estritamente nulo:
$$ \bar{c}_{ij} = c_{ij} - \pi_i + \pi_j = 0 \quad \forall (i,j) \in T $$

#### 2. Base da Indução (Inicialização $k = 0$)
O método de inicialização (`buildInitialTree`) introduz um nó artificial $r$ (raiz) e arcos artificiais conectando $r$ a todo $i \in N$.
* O grafo em estrela resultante garante a condição de árvore geradora ($|T| = |N| - 1$).
* Os fluxos artificiais são definidos trivialmente como $f_{ri} = b_i$ ou $f_{ir} = -b_i$, satisfazendo imediatamente a equação de conservação (**Viabilidade Primal**).
* Os potenciais são computados propagando $\pi_i = c_{ri} + \pi_r$, o que força algebricamente $\bar{c}_{ij} = 0$ para todo o conjunto $T$ inicial (**Consistência Dual**).
Logo, $I(0)$ é verdadeiro.

#### 3. Passo Indutivo: Modelagem Algébrica da Iteração $k$
Assumindo $I(k)$ verdadeiro, o laço executa as seguintes operações vetoriais:

| Operação Algébrica | Implementação | Propósito e Manutenção do Invariante |
| :--- | :--- | :--- |
| **Seleção ($p,q$)** | `findEnteringArc()` | Busca um arco $(p,q) \notin T$ que viole a dualidade: $\bar{c}_{pq} < 0$ (se $(p,q) \in L$) ou $\bar{c}_{pq} > 0$ (se $(p,q) \in U$). |
| **Identificação do Ciclo ($W$)** | `findCycle(entering)` | Adicionar $(p,q)$ a $T$ cria o ciclo fundamental $W$. Define-se a partição $W^+$ (arcos no mesmo sentido que o incremento de fluxo) e $W^-$ (arcos no sentido oposto). |
| **Cálculo de Gargalo ($\Delta$)** | `augmentFlow(...)` | Computa o fluxo máximo permissível no ciclo limitante sem violar as restrições primais: $$ \Delta = \min \left\{ \min_{(i,j) \in W^+} (u_{ij} - f_{ij}), \min_{(i,j) \in W^-} f_{ij} \right\} $$ |
| **Pivoteamento Primal** | `augmentFlow(...)` | Atualiza o vetor de fluxos $f$: <br> $$ f_{ij}^{(k+1)} = f_{ij}^{(k)} + \Delta \quad \forall (i,j) \in W^+ $$ <br> $$ f_{ij}^{(k+1)} = f_{ij}^{(k)} - \Delta \quad \forall (i,j) \in W^- $$ A álgebra de soma/subtração anula-se nos nós intermediários, preservando a **Viabilidade Primal**. O arco limitante que define $\Delta$ torna-se o arco sainte $(r,s)$. |
| **Atualização Topológica** | `updateTree(pivot)` | Atualiza a base: $$ T^{(k+1)} = \left( T^{(k)} \cup \{(p,q)\} \right) \setminus \{(r,s)\} $$ Garantindo que a nova topologia seja acíclica (**Topologia de Árvore**). |
| **Atualização Dual** | `updatePotentials(...)` | A remoção de $(r,s)$ divide $T$ em dois componentes $T_1$ e $T_2$. Aplica-se um deslocamento $\delta = \pm \bar{c}_{pq}$ aos potenciais $\pi_i$ para $\forall i \in T_2$, forçando que a nova métrica $\bar{c}_{pq}^{(k+1)} = 0$, preservando a **Consistência Dual**. |

Como o vetor resultante satisfaz A, B e C, prova-se que **$I(k+1)$ é verdadeiro**.

#### 4. Otimalidade Algébrica na Parada (Teorema de KKT)
A condição de interrupção do laço dita o encerramento da busca:
```java
if (entering == null) { break; }
```
Do ponto de vista algébrico, esta linha de código atesta que não existem mais candidatos à entrada. Isso formaliza as condições de Folga Complementar (*Complementary Slackness*) de Karush-Kuhn-Tucker:
1.  Para todo $(i,j) \in T$, $\bar{c}_{ij} = 0$.
2.  Para todo $(i,j) \in L$ (fluxo zerado), $\bar{c}_{ij} \ge 0$.
3.  Para todo $(i,j) \in U$ (capacidade máxima alcançada), $\bar{c}_{ij} \le 0$.

De acordo com o Teorema Fundamental da Programação Linear, a obediência estrita a essas desigualdades duais garante que o vetor de fluxos atual $f^*$ é o minimizador global da função objetivo $\sum c_{ij} f_{ij}$. **A corretude da solução ótima é matematicamente garantida.**

#### 5. Prova de Terminação e Anti-Ciclagem (Regra de Bland)
Dada a natureza finita de permutações de árvores geradoras ($ \binom{|A|}{|N|-1} $), o laço convergiria inerentemente se $\Delta > 0$ em todas as iterações, pois a função objetivo descenderia monotonicamente. 

O edge case matricial ocorre quando $\Delta = 0$ (pivô degenerado), resultante de um ciclo restrito por um fluxo inicial já saturado. Múltiplos pivôs degenerados $\Delta = 0$ mantêm o custo objetivo inalterado, permitindo que as iterações transitem indefinidamente pelas mesmas topologias equivalentes.
* Para provar o rompimento da ciclagem, rastreia-se a condição `pivot.isDegenerate()`.
* Caso o limiar seja atingido, aciona-se a heurística de entrada modificada (`useBland = true`).
* A **Regra de Bland** impõe um ordenamento léxico estrito na escolha do arco $(p,q)$ (ex: pelo menor índice do nó). A literatura da álgebra linear garante que esta regra previne a revisitação de bases, quebrando o ciclo e assegurando a terminação em tempo finito.