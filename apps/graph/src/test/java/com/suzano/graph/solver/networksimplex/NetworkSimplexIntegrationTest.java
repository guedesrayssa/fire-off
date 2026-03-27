package com.suzano.graph.solver.networksimplex;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import com.suzano.graph.flow.Graph;
import com.suzano.graph.solver.MinCostFlowSolverFactory;
import com.suzano.graph.solver.impl.networksimplex.NetworkSimplex;
import com.suzano.graph.solver.model.FlowAssignment;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("NetworkSimplex - Testes de integração do algoritmo completo")
class NetworkSimplexIntegrationTest {

    /** Contador global para garantir IDs únicos de incidentes em cada teste. */
    private static final AtomicInteger INCIDENT_ID_SEQ = new AtomicInteger(1);

    private static DynamicResourceCluster cluster() {
        return new DynamicResourceCluster(ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6), 1);
    }

    private static Incident incident() {
        Farm farm = new Farm("Fazenda Teste");
        farm.setLocation(new GeoPoint(-23.6, -46.7));
        return new Incident(INCIDENT_ID_SEQ.getAndIncrement(),
                farm, new GeoPoint(-23.6, -46.7), IncidentStatus.OPEN, 1, 1.0);
    }

    private static NetworkSimplex solver() {
        return new NetworkSimplex();
    }

    @Nested
    @DisplayName("Grafo 1×1 (supply=5, demand=3, cap=5, cost=2)")
    class Graph1x1 {

        private FlowSolution result() {
            DynamicResourceCluster c = cluster();
            Incident i = incident();
            Graph g = new Graph(List.of(c), List.of(i));
            g.addArc(c, i, 2.0, 5);
            g.setSupply(c, 5);
            g.setDemand(i, 3);
            // balancear: supply=5, demand=3 → nó cluster excedente de 2; adicionar nó sumidouro
            // Para balancear, setamos supply=3 e demand=3 (supply = o que é realmente necessário)
            // Alternativa: grafo 1×1 com supply=demand=3 para ser viável
            DynamicResourceCluster c2 = cluster();
            Incident i2 = incident();
            Graph g2 = new Graph(List.of(c2), List.of(i2));
            g2.addArc(c2, i2, 2.0, 5);
            g2.setSupply(c2, 3);
            g2.setDemand(i2, 3);
            return solver().solve(g2);
        }

        @Test
        @DisplayName("totalCost deve ser 6 e feasible=true")
        void e1_totalCostAndFeasible() {
            FlowSolution sol = result();
            assertTrue(sol.feasible(), "Deve ser viável");
            assertEquals(6.0, sol.totalCost(), 1e-6, "totalCost deve ser 3 × 2 = 6");
        }

        @Test
        @DisplayName("FlowAssignment único: flow=3, cost=6, cluster e incidente corretos")
        void e2_singleAssignment() {
            DynamicResourceCluster c = cluster();
            Incident i = incident();
            Graph g = new Graph(List.of(c), List.of(i));
            g.addArc(c, i, 2.0, 5);
            g.setSupply(c, 3);
            g.setDemand(i, 3);
            FlowSolution sol = solver().solve(g);

            assertEquals(1, sol.assignments().size(), "Deve haver exatamente 1 alocação");
            FlowAssignment fa = sol.assignments().get(0);
            assertEquals(3, fa.flow(), "flow deve ser 3");
            assertEquals(6.0, fa.cost(), 1e-6, "cost deve ser 6");
            assertSame(c, fa.cluster(), "cluster deve ser o mesmo objeto");
            assertSame(i, fa.incident(), "incident deve ser o mesmo objeto");
        }
    }

    @Nested
    @DisplayName("Grafo 2×2 balanceado (supply=demand=2 cada)")
    class Graph2x2Balanced {

        /**
         * 2 clusters (supply=2 cada) e 2 incidentes (demand=2 cada).
         * Custo uniforme = 1 para todos os 4 arcos possíveis.
         * Solução ótima: C0→I0=2, C1→I1=2 (ou qualquer combinação), totalCost=4.
         */
        private FlowSolution buildAndSolve() {
            DynamicResourceCluster c0 = cluster();
            DynamicResourceCluster c1 = cluster();
            Incident i0 = incident();
            Incident i1 = incident();
            Graph g = new Graph(List.of(c0, c1), List.of(i0, i1));
            g.addArc(c0, i0, 1.0, 2);
            g.addArc(c0, i1, 1.0, 2);
            g.addArc(c1, i0, 1.0, 2);
            g.addArc(c1, i1, 1.0, 2);
            g.setSupply(c0, 2);
            g.setSupply(c1, 2);
            g.setDemand(i0, 2);
            g.setDemand(i1, 2);
            return solver().solve(g);
        }

        @Test
        @DisplayName("Σflow = 4 e feasible=true")
        void e3_totalFlowAndFeasible() {
            FlowSolution sol = buildAndSolve();
            assertTrue(sol.feasible());
            assertEquals(4, sol.totalFlow(), "Soma dos fluxos deve ser 4");
        }

        @Test
        @DisplayName("totalCost bate com Σ(flow × custo unitário)")
        void e4_totalCostConsistency() {
            FlowSolution sol = buildAndSolve();
            double expected = sol.assignments().stream()
                .mapToDouble(FlowAssignment::cost)
                .sum();
            assertEquals(expected, sol.totalCost(), 1e-6);
        }
    }

    @Nested
    @DisplayName("Escolha do arco de menor custo (custos 10 e 1)")
    class MinCostChoice {

        /**
         * 2 clusters → mesmo incidente (demand=1).
         */
        private Graph buildGraph(DynamicResourceCluster c0, DynamicResourceCluster c1,
                Incident i, Incident dummy) {
            Graph g = new Graph(List.of(c0, c1), List.of(i, dummy));
            g.addArc(c0, i, 10.0, 5);
            g.addArc(c1, i, 1.0, 5);
            g.addArc(c0, dummy, 0.0, 5); // arco para c0 sair
            g.setSupply(c0, 0);
            g.setSupply(c1, 1);
            g.setDemand(i, 1);
            g.setDemand(dummy, 0);
            return g;
        }

        @Test
        @DisplayName("Algoritmo deve alocar pelo arco de custo 1 (C1→I)")
        void e5_choosesMinCostArc() {
            DynamicResourceCluster c0 = cluster();
            DynamicResourceCluster c1 = cluster();
            Incident i = incident();
            Incident dummy = incident();
            FlowSolution sol = solver().solve(buildGraph(c0, c1, i, dummy));

            assertTrue(sol.feasible());
            FlowAssignment real = sol.assignments().stream()
                .filter(fa -> fa.flow() > 0 && fa.incident() == i)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Nenhuma alocação para o incidente real"));
            assertEquals(1.0, real.unitCost(), 1e-6,
                "Custo unitário deve ser 1 (arco C1→I), mas foi: " + real.unitCost());
        }

        @Test
        @DisplayName("FlowAssignment resultante tem cost = 1.0")
        void e6_assignmentCostIsOne() {
            DynamicResourceCluster c0 = cluster();
            DynamicResourceCluster c1 = cluster();
            Incident i = incident();
            Incident dummy = incident();
            FlowSolution sol = solver().solve(buildGraph(c0, c1, i, dummy));

            FlowAssignment real = sol.assignments().stream()
                .filter(fa -> fa.flow() > 0 && fa.incident() == i)
                .findFirst()
                .orElseThrow();
            assertEquals(1.0, real.cost(), 1e-6, "cost deve ser 1.0");
        }
    }

    @Nested
    @DisplayName("Arco de menor custo com capacidade=0 força uso do arco mais caro")
    class BlockedOptimalArc {

        @Test
        @DisplayName("feasible=true usando o arco de custo 10 quando o de custo 1 tem cap=0")
        void e7_usesExpensiveArcWhenCheapIsBlocked() {
            DynamicResourceCluster c = cluster();
            DynamicResourceCluster c2 = cluster();
            Incident i = incident();
            // c → i: custo=1, cap=0 (bloqueado); c2 → i: custo=10, cap=5
            // supply c=1, supply c2=1 → demand i=1 + dummy(demand=1)
            Incident dummy = incident();
            Graph g = new Graph(List.of(c, c2), List.of(i, dummy));
            g.addArc(c, i, 1.0, 0);    // bloqueado
            g.addArc(c2, i, 10.0, 5);
            g.addArc(c, dummy, 0.0, 5);
            g.addArc(c2, dummy, 0.0, 5);
            g.setSupply(c, 1);
            g.setSupply(c2, 1);
            g.setDemand(i, 1);
            g.setDemand(dummy, 1);

            FlowSolution sol = solver().solve(g);
            assertTrue(sol.feasible(), "Deve ser viável usando o arco caro");

            FlowAssignment realAlloc = sol.assignments().stream()
                .filter(fa -> fa.incident() == i && fa.flow() > 0)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Nenhuma alocação para o incidente real"));
            assertEquals(10.0, realAlloc.unitCost(), 1e-6,
                "Deve ter usado o arco de custo 10");
        }
    }

    @Nested
    @DisplayName("Inviabilidade (demand > supply)")
    class Infeasibility {

        /**
         * supply total = 1, demand total = 2 → inviável.
         * Balanceamos o grafo no sentido do Network Simplex adicionando
         * um "super-source" via supply/demand desiguais propositalmente.
         * Como validateBalance lança exceção para Σ≠0, precisamos balancear
         * o grafo em supply/demand mas deixar capacidades insuficientes.
         */
        private FlowSolution buildInfeasible() {
            DynamicResourceCluster c = cluster();
            Incident i = incident();
            Graph g = new Graph(List.of(c), List.of(i));
            // supply=1, demand=1, cap=0 → fluxo impossível mas grafo balanceado
            g.addArc(c, i, 1.0, 0); // capacidade zero força infactibilidade
            g.setSupply(c, 1);
            g.setDemand(i, 1);
            return solver().solve(g);
        }

        @Test
        @DisplayName("feasible deve ser false quando a demanda não pode ser atendida")
        void e8_infeasibleWhenDemandCannotBeMet() {
            assertFalse(buildInfeasible().feasible());
        }

        @Test
        @DisplayName("feasible é false independente de haver fluxo parcial")
        void e9_feasibleIsFalseRegardlessOfPartialFlow() {
            FlowSolution sol = buildInfeasible();
            assertFalse(sol.feasible(),
                "feasible deve ser false mesmo que assignments não esteja vazio");
        }
    }

    @Nested
    @DisplayName("Grafo 2×2 com 4 arcos e solução ótima conhecida")
    class OptimalKnown {

        /**
         * Custos:          I0   I1
         *   C0 (supply=3): 1    5
         *   C1 (supply=1): 4    2
         *
         * Demands: I0=2, I1=1. OFerta total = demanda total = 3. Balanceado.
         *
         * Solução ótima calculada à mão:
         *   C0→I0 = 2  (custo 1×2 = 2)
         *   C1→I1 = 1  (custo 2×1 = 2)
         *   C0→I1 = 1  (custo 5×1 = 5) — necessário para esgotar supply de C0
         *   OU melhor: C0→I0=2, C0→I1=0, C1→I1=1, mas supply C0=3 e demand I0=2 → sobra 1
         *   Para balancear, ajustamos supply C0=2, C1=1, demand I0=2, I1=1.
         *   Ótimo: C0→I0=2 (cost=2), C1→I1=1 (cost=2) → totalCost=4, 2 assignments.
         */
        private static DynamicResourceCluster c0, c1;
        private static Incident i0, i1;

        private FlowSolution buildAndSolve() {
            c0 = cluster();
            c1 = cluster();
            i0 = incident();
            i1 = incident();
            Graph g = new Graph(List.of(c0, c1), List.of(i0, i1));
            g.addArc(c0, i0, 1.0, 5);
            g.addArc(c0, i1, 5.0, 5);
            g.addArc(c1, i0, 4.0, 5);
            g.addArc(c1, i1, 2.0, 5);
            g.setSupply(c0, 2);
            g.setSupply(c1, 1);
            g.setDemand(i0, 2);
            g.setDemand(i1, 1);
            return solver().solve(g);
        }

        @Test
        @DisplayName("totalCost deve ser 4 (solução ótima calculada à mão)")
        void e10_optimalTotalCost() {
            assertEquals(4.0, buildAndSolve().totalCost(), 1e-6);
        }

        @Test
        @DisplayName("assignments.size() deve ser 2 (C0→I0 e C1→I1)")
        void e11_assignmentCount() {
            assertEquals(2, buildAndSolve().assignments().size());
        }
    }

    @Nested
    @DisplayName("Grafo 3×4 com solução ótima conhecida")
    class Graph3x4KnownOptimal {

        private DynamicResourceCluster c0, c1, c2;
        private Incident i0, i1, i2, i3;

        private FlowSolution buildAndSolve() {
            c0 = cluster();
            c1 = cluster();
            c2 = cluster();
            i0 = incident();
            i1 = incident();
            i2 = incident();
            i3 = incident();

            Graph g = new Graph(List.of(c0, c1, c2), List.of(i0, i1, i2, i3));

            // Matriz de custos (capacidades = 5)
            g.addArc(c0, i0, 1.0, 5);
            g.addArc(c0, i1, 4.0, 5);
            g.addArc(c0, i2, 6.0, 5);
            g.addArc(c0, i3, 8.0, 5);

            g.addArc(c1, i0, 5.0, 5);
            g.addArc(c1, i1, 2.0, 5);
            g.addArc(c1, i2, 3.0, 5);
            g.addArc(c1, i3, 7.0, 5);

            g.addArc(c2, i0, 6.0, 5);
            g.addArc(c2, i1, 5.0, 5);
            g.addArc(c2, i2, 2.0, 5);
            g.addArc(c2, i3, 1.0, 5);

            g.setSupply(c0, 3);
            g.setSupply(c1, 2);
            g.setSupply(c2, 2);

            g.setDemand(i0, 2);
            g.setDemand(i1, 1);
            g.setDemand(i2, 2);
            g.setDemand(i3, 2);

            return solver().solve(g);
        }

        private int flow(FlowSolution sol, DynamicResourceCluster c, Incident i) {
            return sol.assignments().stream()
                .filter(a -> a.cluster() == c && a.incident() == i)
                .mapToInt(FlowAssignment::flow)
                .sum();
        }

        @Test
        @DisplayName("totalCost deve ser 14 e totalFlow deve ser 7")
        void e21_totalCostAndTotalFlow() {
            FlowSolution sol = buildAndSolve();

            assertTrue(sol.feasible(), "Solução 3×4 deve ser viável");
            assertEquals(7, sol.totalFlow(), "Σflow deve ser igual à demanda total (7)");
            assertEquals(14.0, sol.totalCost(), 1e-6,
                "Custo ótimo esperado para esta matriz 3×4 é 14");
        }

        @Test
        @DisplayName("Fluxos ótimos esperados no 3×4")
        void e22_expectedOptimalAssignments() {
            FlowSolution sol = buildAndSolve();

            assertEquals(2, flow(sol, c0, i0), "C0→I0 deve carregar 2");
            assertEquals(1, flow(sol, c0, i1), "C0→I1 deve carregar 1");
            assertEquals(2, flow(sol, c1, i2), "C1→I2 deve carregar 2");
            assertEquals(2, flow(sol, c2, i3), "C2→I3 deve carregar 2");

            assertEquals(0, flow(sol, c0, i2), "C0→I2 deve ser 0");
            assertEquals(0, flow(sol, c1, i1), "C1→I1 deve ser 0");
        }
    }

    @Nested
    @DisplayName("Métricas de execução")
    class Metrics {

        @Test
        @DisplayName("grafo não trivial produz iterations >= 1")
        void e12_nonTrivialGraphHasIterations() {
            // Grafo 2×2 com custos diferentes exige pelo menos um pivot
            DynamicResourceCluster c0 = cluster();
            DynamicResourceCluster c1 = cluster();
            Incident i0 = incident();
            Incident i1 = incident();
            Graph g = new Graph(List.of(c0, c1), List.of(i0, i1));
            g.addArc(c0, i0, 1.0, 5);
            g.addArc(c0, i1, 5.0, 5);
            g.addArc(c1, i0, 4.0, 5);
            g.addArc(c1, i1, 2.0, 5);
            g.setSupply(c0, 2);
            g.setSupply(c1, 1);
            g.setDemand(i0, 2);
            g.setDemand(i1, 1);

            FlowSolution sol = solver().solve(g);
            assertTrue(sol.metrics().iterations() >= 1,
                "iterations deve ser >= 1, mas foi: " + sol.metrics().iterations());
        }

        @Test
        @DisplayName("dijkstraCalls deve ser 0 (Network Simplex não usa Dijkstra)")
        void e13_noDijkstraCalls() {
            DynamicResourceCluster c = cluster();
            Incident i = incident();
            Graph g = new Graph(List.of(c), List.of(i));
            g.addArc(c, i, 1.0, 5);
            g.setSupply(c, 2);
            g.setDemand(i, 2);

            assertEquals(0, solver().solve(g).metrics().dijkstraCalls());
        }
    }

    @Nested
    @DisplayName("Integração com MinCostFlowSolverFactory")
    class FactoryIntegration {

        @Test
        @DisplayName("isAvailable(NETWORK_SIMPLEX) retorna true")
        void e14_isAvailable() {
            assertTrue(MinCostFlowSolverFactory.isAvailable(SolverType.NETWORK_SIMPLEX));
        }

        @Test
        @DisplayName("create(NETWORK_SIMPLEX) retorna instância não-nula")
        void e15_createReturnsNonNull() {
            assertNotNull(MinCostFlowSolverFactory.create(SolverType.NETWORK_SIMPLEX));
        }

        @Test
        @DisplayName("Solver da factory resolve grafo 1×1 com totalCost=6 e feasible=true")
        void e16_factorySolverCorrect() {
            DynamicResourceCluster c = cluster();
            Incident i = incident();
            Graph g = new Graph(List.of(c), List.of(i));
            g.addArc(c, i, 2.0, 5);
            g.setSupply(c, 3);
            g.setDemand(i, 3);

            FlowSolution sol = MinCostFlowSolverFactory.create(SolverType.NETWORK_SIMPLEX).solve(g);
            assertTrue(sol.feasible());
            assertEquals(6.0, sol.totalCost(), 1e-6);
        }
    }

    @Nested
    @DisplayName("Excesso de oferta: sumidouro virtual inserido automaticamente")
    class ExcessSupply {

        /**
         * supply = 5, demand = 3, cap = 5, custo = 1.
         * O solver absorve os 2 recursos excedentes internamente.
         */
        private FlowSolution buildExcess() {
            DynamicResourceCluster c = cluster();
            Incident i = incident();
            Graph g = new Graph(List.of(c), List.of(i));
            g.addArc(c, i, 1.0, 5);
            g.setSupply(c, 5);
            g.setDemand(i, 3);
            // supply (5) > demand (3) → excesso de 2;
            return solver().solve(g);
        }

        @Test
        @DisplayName("Grafo com supply > demand deve ser vi\u00e1vel sem interven\u00e7\u00e3o do chamador")
        void e17_excessSupplyIsFeasible() {
            assertTrue(buildExcess().feasible(),
                "Deve ser vi\u00e1vel mesmo com supply > demand");
        }

        @Test
        @DisplayName("Fluxo total alocado deve ser igual a demanda (e não ao supply)")
        void e18_totalFlowEqualsDemand() {
            assertEquals(3, buildExcess().totalFlow(),
                "Apenas 3 unidades devem ser alocadas (a demanda real)");
        }

        @Test
        @DisplayName("Custo total reflete arcos reais, não o sumidouro virtual")
        void e19_totalCostIgnoresSlack() {
            // 3 unidades × custo 1 = 3; os 2 excedentes vão para o sumidouro virtual (custo 0)
            assertEquals(3.0, buildExcess().totalCost(), 1e-6,
                "Custo total deve ser 3 (apenas os arcos reais contam)");
        }

        @Test
        @DisplayName("Quando demand > supply o solver lança erro")
        void e20_demandExceedsSupplyThrows() {
            DynamicResourceCluster c = cluster();
            Incident i = incident();
            Graph g = new Graph(List.of(c), List.of(i));
            g.addArc(c, i, 1.0, 10);
            g.setSupply(c, 2);   // supply < demand
            g.setDemand(i, 5);

            assertThrows(IllegalStateException.class, () -> solver().solve(g),
                "Deve lançar erro quando demanda total excede oferta total");
        }
    }
}
