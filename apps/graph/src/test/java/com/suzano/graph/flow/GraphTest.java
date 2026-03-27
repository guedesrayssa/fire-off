package com.suzano.graph.flow;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Graph - Grafo bipartido para Min-Cost Flow")
class GraphTest {

    private List<DynamicResourceCluster> clusters;
    private List<Incident> incidents;
    private Graph graph;

    @BeforeEach
    void setUp() {
        // Criar 3 clusters de recursos
        clusters = Arrays.asList(
            new DynamicResourceCluster("C1", ResourceType.WATER_TRUCK, new GeoPoint(-23.5, -46.6), 5, 60, 10),
            new DynamicResourceCluster("C2", ResourceType.UTILITY_VEHICLE, new GeoPoint(-23.4, -46.5), 3, 40, 15),
            new DynamicResourceCluster("C3", ResourceType.AIRPLANE, new GeoPoint(-23.6, -46.7), 2, 200, 30)
        );

        // Criar 2 incidentes
        Farm farm = new Farm("Fazenda Teste");
        farm.setLocation(new GeoPoint(-23.55, -46.65));
        incidents = Arrays.asList(
            new Incident(1, farm, new GeoPoint(-23.7, -46.8), IncidentStatus.OPEN, 3, 2.5),
            new Incident(2, farm, new GeoPoint(-23.8, -46.9), IncidentStatus.OPEN, 4, 3.5)
        );

        graph = new Graph(clusters, incidents);
    }

    @Nested
    @DisplayName("Construção do Grafo")
    class GraphConstruction {

        @Test
        @DisplayName("Deve criar grafo com número correto de nós")
        void shouldCreateGraphWithCorrectNodeCount() {
            assertEquals(5, graph.getNodeCount()); // 3 clusters + 2 incidents
            assertEquals(3, graph.getNumClusters());
            assertEquals(2, graph.getNumIncidents());
        }

        @Test
        @DisplayName("Grafo inicial não deve ter arcos")
        void initialGraphShouldHaveNoArcs() {
            assertEquals(0, graph.getArcCount());
            assertTrue(graph.getAllArcs().isEmpty());
        }

        @Test
        @DisplayName("Deve identificar nós de cluster corretamente")
        void shouldIdentifyClusterNodesCorrectly() {
            assertTrue(graph.isClusterNode(0));
            assertTrue(graph.isClusterNode(1));
            assertTrue(graph.isClusterNode(2));
            assertFalse(graph.isClusterNode(3));
            assertFalse(graph.isClusterNode(4));
        }

        @Test
        @DisplayName("Deve identificar nós de incidente corretamente")
        void shouldIdentifyIncidentNodesCorrectly() {
            assertFalse(graph.isIncidentNode(0));
            assertFalse(graph.isIncidentNode(1));
            assertFalse(graph.isIncidentNode(2));
            assertTrue(graph.isIncidentNode(3));
            assertTrue(graph.isIncidentNode(4));
        }
    }

    @Nested
    @DisplayName("Mapeamento de Entidades")
    class EntityMapping {

        @Test
        @DisplayName("Deve mapear clusters para índices corretos")
        void shouldMapClustersToCorrectIndices() {
            assertEquals(0, graph.getClusterIndex(clusters.get(0)));
            assertEquals(1, graph.getClusterIndex(clusters.get(1)));
            assertEquals(2, graph.getClusterIndex(clusters.get(2)));
        }

        @Test
        @DisplayName("Deve mapear incidentes para índices corretos")
        void shouldMapIncidentsToCorrectIndices() {
            assertEquals(3, graph.getIncidentIndex(incidents.get(0)));
            assertEquals(4, graph.getIncidentIndex(incidents.get(1)));
        }

        @Test
        @DisplayName("Deve recuperar cluster por índice")
        void shouldRetrieveClusterByIndex() {
            assertSame(clusters.get(0), graph.getCluster(0));
            assertSame(clusters.get(1), graph.getCluster(1));
            assertSame(clusters.get(2), graph.getCluster(2));
        }

        @Test
        @DisplayName("Deve recuperar incidente por índice")
        void shouldRetrieveIncidentByIndex() {
            assertSame(incidents.get(0), graph.getIncident(3));
            assertSame(incidents.get(1), graph.getIncident(4));
        }

        @Test
        @DisplayName("Deve lançar exceção para cluster não encontrado")
        void shouldThrowForUnknownCluster() {
            DynamicResourceCluster unknown = new DynamicResourceCluster(
                "Unknown", ResourceType.WATER_TRUCK, new GeoPoint(0, 0), 1, 60, 10);

            assertThrows(IllegalArgumentException.class,
                () -> graph.getClusterIndex(unknown));
        }

        @Test
        @DisplayName("Deve lançar exceção para índice de cluster inválido")
        void shouldThrowForInvalidClusterIndex() {
            assertThrows(IndexOutOfBoundsException.class, () -> graph.getCluster(3));
            assertThrows(IndexOutOfBoundsException.class, () -> graph.getCluster(-1));
        }

        @Test
        @DisplayName("Deve lançar exceção para índice de incidente inválido")
        void shouldThrowForInvalidIncidentIndex() {
            assertThrows(IndexOutOfBoundsException.class, () -> graph.getIncident(0));
            assertThrows(IndexOutOfBoundsException.class, () -> graph.getIncident(5));
        }
    }

    @Nested
    @DisplayName("Adição de Arcos")
    class ArcAddition {

        @Test
        @DisplayName("Deve adicionar arco usando entidades de domínio")
        void shouldAddArcUsingDomainEntities() {
            Arc arc = graph.addArc(clusters.get(0), incidents.get(0), 1.5, 5);

            assertEquals(1, graph.getArcCount());
            assertNotNull(arc);
            assertEquals(0, arc.getFrom());
            assertEquals(3, arc.getTo());
            assertEquals(1.5, arc.getCost(), 0.001);
            assertEquals(5, arc.getCapacity());
        }

        @Test
        @DisplayName("Deve adicionar arco usando índices")
        void shouldAddArcUsingIndices() {
            Arc arc = graph.addArc(1, 4, 2.0, 3);

            assertEquals(1, graph.getArcCount());
            assertEquals(1, arc.getFrom());
            assertEquals(4, arc.getTo());
        }

        @Test
        @DisplayName("Deve criar arco reverso automaticamente")
        void shouldCreateReverseArcAutomatically() {
            Arc forward = graph.addArc(0, 3, 1.5, 5);
            Arc reverse = forward.getReverse();

            assertNotNull(reverse);
            assertEquals(3, reverse.getFrom());
            assertEquals(0, reverse.getTo());
            assertEquals(-1.5, reverse.getCost(), 0.001);
            assertEquals(0, reverse.getCapacity());
            assertTrue(reverse.isReverseArc());
        }

        @Test
        @DisplayName("Arcos reversos devem estar na lista de adjacência")
        void reverseArcsShouldBeInAdjacencyList() {
            graph.addArc(0, 3, 1.5, 5);

            List<Arc> fromCluster = graph.getOutgoingArcs(0);
            List<Arc> fromIncident = graph.getOutgoingArcs(3);

            assertEquals(1, fromCluster.size());
            assertEquals(1, fromIncident.size());
            assertFalse(fromCluster.get(0).isReverseArc());
            assertTrue(fromIncident.get(0).isReverseArc());
        }

        @Test
        @DisplayName("getAllArcs deve retornar apenas arcos diretos")
        void getAllArcsShouldReturnOnlyForwardArcs() {
            graph.addArc(0, 3, 1.5, 5);
            graph.addArc(1, 3, 2.0, 3);
            graph.addArc(0, 4, 1.0, 5);

            List<Arc> allArcs = graph.getAllArcs();

            assertEquals(3, allArcs.size());
            assertTrue(allArcs.stream().noneMatch(Arc::isReverseArc));
        }
    }

    @Nested
    @DisplayName("Supply e Demand")
    class SupplyAndDemand {

        @Test
        @DisplayName("Deve definir supply para clusters")
        void shouldSetSupplyForClusters() {
            graph.setSupply(clusters.get(0), 5);
            graph.setSupply(clusters.get(1), 3);

            assertEquals(5, graph.getSupply(0));
            assertEquals(3, graph.getSupply(1));
            assertEquals(0, graph.getSupply(2));
        }

        @Test
        @DisplayName("Deve definir demand para incidentes")
        void shouldSetDemandForIncidents() {
            graph.setDemand(incidents.get(0), 4);
            graph.setDemand(incidents.get(1), 6);

            assertEquals(4, graph.getDemand(3));
            assertEquals(6, graph.getDemand(4));
        }

        @Test
        @DisplayName("getNetSupply deve retornar supply - demand")
        void getNetSupplyShouldReturnSupplyMinusDemand() {
            graph.setSupply(clusters.get(0), 5);
            graph.setDemand(incidents.get(0), 4);

            assertEquals(5, graph.getNetSupply(0));  // supply node
            assertEquals(-4, graph.getNetSupply(3)); // demand node
        }

        @Test
        @DisplayName("Deve rejeitar supply negativo")
        void shouldRejectNegativeSupply() {
            assertThrows(IllegalArgumentException.class,
                () -> graph.setSupply(clusters.get(0), -1));
        }

        @Test
        @DisplayName("Deve rejeitar demand negativo")
        void shouldRejectNegativeDemand() {
            assertThrows(IllegalArgumentException.class,
                () -> graph.setDemand(incidents.get(0), -1));
        }
    }

    @Nested
    @DisplayName("Consultas de Arcos")
    class ArcQueries {

        @BeforeEach
        void setUpArcs() {
            graph.addArc(0, 3, 1.5, 5);
            graph.addArc(0, 4, 2.0, 5);
            graph.addArc(1, 3, 1.0, 3);
        }

        @Test
        @DisplayName("getOutgoingArcs deve retornar arcos saindo do nó")
        void getOutgoingArcsShouldReturnArcsLeavingNode() {
            List<Arc> arcs = graph.getOutgoingArcs(0);

            assertEquals(2, arcs.size());
            assertTrue(arcs.stream().allMatch(a -> a.getFrom() == 0));
        }

        @Test
        @DisplayName("getResidualArcs deve filtrar por capacidade residual")
        void getResidualArcsShouldFilterByResidualCapacity() {
            // Saturar um arco
            Arc arc = graph.getOutgoingArcs(0).get(0);
            arc.setFlow(arc.getCapacity());

            List<Arc> residual = graph.getResidualArcs(0);

            assertEquals(1, residual.size());
            assertTrue(residual.get(0).hasResidualCapacity());
        }

        @Test
        @DisplayName("getSolutionArcs deve retornar apenas arcos com fluxo positivo")
        void getSolutionArcsShouldReturnOnlyPositiveFlowArcs() {
            // Definir fluxo em alguns arcos
            graph.getAllArcs().get(0).setFlow(3);
            graph.getAllArcs().get(2).setFlow(2);

            List<Arc> solution = graph.getSolutionArcs();

            assertEquals(2, solution.size());
            assertTrue(solution.stream().allMatch(a -> a.getFlow() > 0));
        }
    }

    @Nested
    @DisplayName("Custo Total")
    class TotalCost {

        @Test
        @DisplayName("Custo total deve ser zero sem fluxo")
        void totalCostShouldBeZeroWithoutFlow() {
            graph.addArc(0, 3, 1.5, 5);
            graph.addArc(1, 4, 2.0, 3);

            assertEquals(0, graph.getTotalCost(), 0.001);
        }

        @Test
        @DisplayName("Custo total deve somar custo * fluxo de cada arco")
        void totalCostShouldSumCostTimesFlow() {
            Arc arc1 = graph.addArc(0, 3, 1.5, 5);
            Arc arc2 = graph.addArc(1, 4, 2.0, 3);

            arc1.setFlow(2); // custo = 1.5 * 2 = 3.0
            arc2.setFlow(3); // custo = 2.0 * 3 = 6.0

            assertEquals(9.0, graph.getTotalCost(), 0.001);
        }
    }

    @Nested
    @DisplayName("Reset de Fluxos")
    class FlowReset {

        @Test
        @DisplayName("resetFlows deve zerar todos os fluxos")
        void resetFlowsShouldZeroAllFlows() {
            Arc arc1 = graph.addArc(0, 3, 1.5, 5);
            Arc arc2 = graph.addArc(1, 4, 2.0, 3);

            arc1.setFlow(3);
            arc2.setFlow(2);

            graph.resetFlows();

            assertEquals(0, arc1.getFlow());
            assertEquals(0, arc2.getFlow());
            assertEquals(0, graph.getTotalCost(), 0.001);
        }

        @Test
        @DisplayName("resetFlows deve também zerar arcos reversos")
        void resetFlowsShouldAlsoZeroReverseArcs() {
            Arc arc = graph.addArc(0, 3, 1.5, 5);
            arc.addFlow(3);

            graph.resetFlows();

            assertEquals(0, arc.getFlow());
            assertEquals(0, arc.getReverse().getFlow());
        }
    }
}
