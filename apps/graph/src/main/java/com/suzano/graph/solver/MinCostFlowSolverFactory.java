package com.suzano.graph.solver;

import com.suzano.graph.solver.impl.networksimplex.NetworkSimplex;
import com.suzano.graph.solver.impl.ortools.OrToolsMinCostFlowSolver;
import com.suzano.graph.solver.impl.ssp.SuccessiveShortestPathSolver;
import com.suzano.graph.solver.model.SolverType;

import java.util.Objects;

/**
 * Factory para criação de instâncias de {@link MinCostFlowSolver}.
 * <p>
 * Permite seleção dinâmica do algoritmo em runtime, facilitando:
 * <ul>
 *   <li>Configuração via backend/frontend</li>
 *   <li>Execução de benchmarks comparativos</li>
 *   <li>Troca de algoritmo sem alteração de código cliente</li>
 * </ul>
 * </p>
 *
 * <h2>Exemplo de uso</h2>
 * <pre>{@code
 * MinCostFlowSolver solver = MinCostFlowSolverFactory.create(SolverType.SSP);
 * FlowSolution solution = solver.solve(graph);
 * }</pre>
 */
public final class MinCostFlowSolverFactory {

    private MinCostFlowSolverFactory() {
        // Utility class
    }

    /**
     * Cria uma instância do solver para o tipo especificado.
     *
     * @param type tipo do algoritmo desejado
     * @return instância do solver
     * @throws NullPointerException          se type for nulo
     * @throws UnsupportedOperationException se o tipo ainda não foi implementado
     */
    public static MinCostFlowSolver create(SolverType type) {
        Objects.requireNonNull(type, "type não pode ser nulo");

        switch (type) {
            case NETWORK_SIMPLEX -> {
                return new NetworkSimplex();
            }
            case OR_TOOLS -> {
                return new OrToolsMinCostFlowSolver();
            }
            case SSP -> {
                return new SuccessiveShortestPathSolver();
            }
            default -> throw new UnsupportedOperationException(
                    "Tipo de solver desconhecido: " + type);
        }
    }

    /**
     * Verifica se um tipo de solver está disponível para uso.
     *
     * @param type tipo do algoritmo a verificar
     * @return true se o solver está implementado e disponível
     */
    public static boolean isAvailable(SolverType type) {
        try {
            create(type);
            return true;
        } catch (UnsupportedOperationException | NullPointerException ignored) {
            return false;
        }
    }
}
