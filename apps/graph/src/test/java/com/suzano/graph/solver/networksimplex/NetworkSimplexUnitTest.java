package com.suzano.graph.solver.networksimplex;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.impl.networksimplex.NetworkSimplex;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("NetworkSimplex - Testes unitários de métodos isolados")
class NetworkSimplexUnitTest {

    /** Garante IDs únicos de incidentes — Incident.equals() é baseado em id. */
    private static final AtomicInteger INCIDENT_ID_SEQ = new AtomicInteger(1);

    private static DynamicResourceCluster cluster(int supply) {
        return new DynamicResourceCluster(
            ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6), supply);
    }

    private static Incident incident(int demand) {
        Farm farm = new Farm("Fazenda Teste");
        // Farm.setLocation() não é lido por Graph/NetworkSimplex; Farm é apenas obrigatório no construtor de Incident como invariante de domínio.
        return new Incident(INCIDENT_ID_SEQ.getAndIncrement(), farm,
            new GeoPoint(-23.6, -46.7), IncidentStatus.OPEN, demand, 1.0);
    }

    /**
     * Cria um grafo 1×1 balanceado com supply == demand.
     * Arco com custo 1.0 e capacidade == supply.
     */
    private static Graph balanced1x1(int supply) {
        DynamicResourceCluster c = cluster(supply);
        Incident i = incident(supply);
        Graph g = new Graph(List.of(c), List.of(i));
        g.addArc(c, i, 1.0, supply);
        g.setSupply(c, supply);
        g.setDemand(i, supply);
        return g;
    }

    /**
     * Cria um grafo 1×1 desbalanceado: supply ≠ demand.
     */
    private static Graph unbalancedGraph() {
        DynamicResourceCluster c = cluster(3);
        Incident i = incident(5);
        Graph g = new Graph(List.of(c), List.of(i));
        g.addArc(c, i, 1.0, 10);
        g.setSupply(c, 3);
        g.setDemand(i, 5);
        return g;
    }

    @Nested
    @DisplayName("new NetworkSimplex() não lança exceção")
    class NoArgConstructor {

        @Test
        @DisplayName("Construtor padrão deve ser criado sem exceção")
        void shouldInstantiateWithoutThrow() {
            assertDoesNotThrow(NetworkSimplex::new);
        }
    }

    @Nested
    @DisplayName("getType() retorna NETWORK_SIMPLEX")
    class GetType {

        @Test
        @DisplayName("getType() deve retornar SolverType.NETWORK_SIMPLEX")
        void shouldReturnNetworkSimplexType() {
            assertEquals(SolverType.NETWORK_SIMPLEX, new NetworkSimplex().getType());
        }
    }

    @Nested
    @DisplayName("solve(null) lança NullPointerException")
    class SolveNull {

        @Test
        @DisplayName("solve(null) deve lançar NullPointerException")
        void shouldThrowOnNullGraph() {
            assertThrows(NullPointerException.class,
                () -> new NetworkSimplex().solve(null));
        }
    }

    @Nested
    @DisplayName("grafo desbalanceado lança IllegalStateException")
    class UnbalancedGraph {

        @Test
        @DisplayName("solve() deve lançar IllegalStateException para grafo desbalanceado")
        void shouldThrowForUnbalancedGraph() {
            assertThrows(IllegalStateException.class,
                () -> new NetworkSimplex().solve(unbalancedGraph()));
        }

        @Test
        @DisplayName("Mensagem deve conter 'desbalanceado'")
        void exceptionMessageShouldMentionDesbalanceado() {
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new NetworkSimplex().solve(unbalancedGraph()));
            assertTrue(ex.getMessage().contains("desbalanceado"),
                "Mensagem deveria conter 'desbalanceado', mas foi: " + ex.getMessage());
        }
    }

    @Nested
    @DisplayName("grafo trivial 1×1 resolve com feasible=true")
    class TrivialGraph {

        @Test
        @DisplayName("solve() deve retornar feasible=true para grafo 1×1 balanceado")
        void shouldReturnFeasibleForTrivialGraph() {
            FlowSolution sol = new NetworkSimplex().solve(balanced1x1(1));
            assertTrue(sol.feasible());
        }
    }

    @Nested
    @DisplayName("metrics.pivotOperations() é não-negativo após solve()")
    class MetricsPivots {

        @Test
        @DisplayName("pivotOperations deve ser >= 0")
        void shouldBeNonNegative() {
            FlowSolution sol = new NetworkSimplex().solve(balanced1x1(2));
            assertTrue(sol.metrics().pivotOperations() >= 0);
        }
    }

    @Nested
    @DisplayName("metrics.executionTimeNanos() é positivo após solve()")
    class MetricsTime {

        @Test
        @DisplayName("executionTimeNanos deve ser > 0")
        void shouldBePositive() {
            FlowSolution sol = new NetworkSimplex().solve(balanced1x1(2));
            assertTrue(sol.metrics().executionTimeNanos() > 0,
                "executionTimeNanos deveria ser positivo, mas foi: "
                    + sol.metrics().executionTimeNanos());
        }
    }

    @Nested
    @DisplayName("metrics.solverType() é NETWORK_SIMPLEX")
    class MetricsSolverType {

        @Test
        @DisplayName("solverType nas métricas deve ser NETWORK_SIMPLEX")
        void shouldBeNetworkSimplex() {
            FlowSolution sol = new NetworkSimplex().solve(balanced1x1(1));
            assertEquals(SolverType.NETWORK_SIMPLEX, sol.metrics().solverType());
        }
    }

    @Nested
    @DisplayName("reutilização: soluções de grafos diferentes são independentes utilizando o Solver")
    class Reuse {

        @Test
        @DisplayName("Solver reutilizado não contamina o custo total da segunda execução")
        void shouldReturnIndependentSolutions() {
            NetworkSimplex solver = new NetworkSimplex();

            FlowSolution sol1 = solver.solve(balanced1x1(3)); // custo = 3
            FlowSolution sol2 = solver.solve(balanced1x1(7)); // custo = 7

            // Os dois resultados devem refletir seus respectivos grafos
            assertEquals(3.0, sol1.totalCost(), 1e-6,
                "Custo da primeira solução deveria ser 3.0");
            assertEquals(7.0, sol2.totalCost(), 1e-6,
                "Custo da segunda solução deveria ser 7.0");
        }

        @Test
        @DisplayName("Solver reutilizado retorna feasible=true para ambos os grafos")
        void bothSolutionsShouldBeFeasible() {
            NetworkSimplex solver = new NetworkSimplex();
            assertTrue(solver.solve(balanced1x1(1)).feasible());
            assertTrue(solver.solve(balanced1x1(4)).feasible());
        }
    }
}
