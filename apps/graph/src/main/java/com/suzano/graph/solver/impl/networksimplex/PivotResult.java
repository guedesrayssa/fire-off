package com.suzano.graph.solver.impl.ortools.networksimplex;

import com.suzano.graph.flow.Arc;

/**
 * Encapsula o resultado de uma operação de pivot no Network Simplex.
 * <p>
 * Um pivot consiste em:
 * <ul>
 *   <li>Selecionar um arco fora da árvore com custo reduzido negativo ({@code entering})</li>
 *   <li>Enviar fluxo {@code delta} ao longo do ciclo formado</li>
 *   <li>Remover da árvore o arco de menor capacidade residual no ciclo ({@code leaving})</li>
 * </ul>
 * <p>
 * Esta classe é o tipo de retorno de {@link NetworkSimplex#augmentFlow} e é passada
 * diretamente para {@link NetworkSimplex#updateTree} e {@link NetworkSimplex#updatePotentials},
 * evitando que esses métodos precisem recomputar informações já disponíveis.
 *
 * @see NetworkSimplex
 * @see Arc
 */
public class PivotResult {

    // Arco que entra na árvore (tinha custo reduzido negativo)
    public final Arc entering;

    // Arco que sai da árvore (tinha menor capacidade residual no ciclo)
    public final Arc leaving;

    // Quantidade de fluxo enviada ao longo do ciclo neste pivot
    public final int delta;

    /**
     * Constrói um {@code PivotResult} com os três componentes do pivot.
     *
     * @param entering arco que entra na base
     * @param leaving  arco que sai da base
     * @param delta    fluxo enviado ao longo do ciclo (>= 0; zero indica pivot degenerado)
     */
    public PivotResult(Arc entering, Arc leaving, int delta) {
        this.entering = entering;
        this.leaving = leaving;
        this.delta = delta;
    }

    /**
     * Indica se este pivot é degenerado (nenhum fluxo foi efetivamente movido).
     * <p>
     * Pivots degenerados ocorrem quando {@code delta == 0} e podem causar ciclagem
     * se não tratados adequadamente.
     *
     * @return {@code true} se {@code delta == 0}
     */
    public boolean isDegenerate() {
        return delta == 0;
    }

    @Override
    public String toString() {
        return String.format("PivotResult[entering=%s, leaving=%s, delta=%d%s]",
            entering, leaving, delta, isDegenerate() ? " (degenerate)" : "");
    }
}
