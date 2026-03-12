package com.suzano.graph.solver.impl.networksimplex;

import com.suzano.graph.flow.Arc;

import java.util.List;

/**
 * Representa o ciclo formado na árvore geradora básica quando um arco entra na base.
 * <p>
 * No Network Simplex, ao inserir um arco fora da árvore, forma-se exatamente um ciclo.
 * Este ciclo é percorrido para determinar a quantidade de fluxo a enviar ({@code delta})
 * e o arco de menor capacidade residual que sairá da base ({@code leaving}).
 * <p>
 * A lista {@code forward} indica, para cada arco na mesma posição em {@code arcs},
 * se o fluxo deve ser aumentado ({@code true}) ou diminuído ({@code false}) ao longo do ciclo.
 *
 * @see NetworkSimplex
 * @see Arc
 */
public class Cycle {

    // Arcos que formam o ciclo, em ordem de travessia
    public final List<Arc> arcs;

    // Direção do fluxo em cada arco: true = aumenta fluxo, false = diminui fluxo
    public final List<Boolean> forward;

    /**
     * Constrói um {@code Cycle} a partir das listas de arcos e direções.
     * <p>
     * As duas listas devem ter o mesmo tamanho; a posição {@code i} de {@code forward}
     * corresponde ao arco na posição {@code i} de {@code arcs}.
     *
     * @param arcs    arcos que compõem o ciclo, em ordem de travessia
     * @param forward direções de fluxo para cada arco ({@code true} = aumenta, {@code false} = diminui)
     * @throws IllegalArgumentException se as listas tiverem tamanhos diferentes
     */
    public Cycle(List<Arc> arcs, List<Boolean> forward) {
        if (arcs.size() != forward.size()) {
            throw new IllegalArgumentException(
                    "Listas arcs e forward devem ter o mesmo tamanho. " +
                            "arcs=" + arcs.size() + ", forward=" + forward.size());
        }
        this.arcs = arcs;
        this.forward = forward;
    }

    /**
     * Retorna o número de arcos no ciclo.
     *
     * @return tamanho do ciclo
     */
    public int size() {
        return arcs.size();
    }

    @Override
    public String toString() {
        return String.format("Cycle[size=%d]", arcs.size());
    }
}
