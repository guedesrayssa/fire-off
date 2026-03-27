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

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Arc - Aresta do grafo de fluxo")
class ArcTest {

    private DynamicResourceCluster cluster;
    private Incident incident;
    private Arc arc;

    @BeforeEach
    void setUp() {
        cluster = new DynamicResourceCluster(
            ResourceType.WATER_TRUCK,
            new GeoPoint(-23.5, -46.6),
            5
        );

        Farm farm = new Farm("Fazenda Teste");
        farm.setLocation(new GeoPoint(-23.55, -46.65));
        incident = new Incident(
            1, farm,
            new GeoPoint(-23.6, -46.7),
            IncidentStatus.OPEN,
            3, 2.5
        );

        arc = new Arc(0, 1, 1.5, 5, cluster, incident);
    }

    @Nested
    @DisplayName("Construção")
    class Construction {

        @Test
        @DisplayName("Deve criar arco com todos os parâmetros")
        void shouldCreateArcWithAllParameters() {
            assertEquals(0, arc.getFrom());
            assertEquals(1, arc.getTo());
            assertEquals(1.5, arc.getCost(), 0.001);
            assertEquals(5, arc.getCapacity());
            assertEquals(0, arc.getFlow());
            assertSame(cluster, arc.getCluster());
            assertSame(incident, arc.getIncident());
        }

        @Test
        @DisplayName("Deve criar arco simplificado (sem entidades de domínio)")
        void shouldCreateSimplifiedArc() {
            Arc simpleArc = new Arc(2, 3, 0.5, 10);

            assertEquals(2, simpleArc.getFrom());
            assertEquals(3, simpleArc.getTo());
            assertEquals(0.5, simpleArc.getCost(), 0.001);
            assertEquals(10, simpleArc.getCapacity());
            assertNull(simpleArc.getCluster());
            assertNull(simpleArc.getIncident());
        }
    }

    @Nested
    @DisplayName("Capacidade Residual")
    class ResidualCapacity {

        @Test
        @DisplayName("Capacidade residual inicial deve ser igual à capacidade total")
        void initialResidualCapacityShouldEqualTotalCapacity() {
            assertEquals(5, arc.getResidualCapacity());
        }

        @Test
        @DisplayName("Capacidade residual deve diminuir com fluxo")
        void residualCapacityShouldDecreaseWithFlow() {
            arc.setFlow(3);
            assertEquals(2, arc.getResidualCapacity());
        }

        @Test
        @DisplayName("Capacidade residual zero quando fluxo igual à capacidade")
        void residualCapacityShouldBeZeroWhenFlowEqualsCapacity() {
            arc.setFlow(5);
            assertEquals(0, arc.getResidualCapacity());
            assertFalse(arc.hasResidualCapacity());
        }

        @Test
        @DisplayName("hasResidualCapacity deve retornar true quando há capacidade")
        void hasResidualCapacityShouldReturnTrueWhenCapacityAvailable() {
            assertTrue(arc.hasResidualCapacity());
            arc.setFlow(4);
            assertTrue(arc.hasResidualCapacity());
        }
    }

    @Nested
    @DisplayName("Fluxo")
    class Flow {

        @Test
        @DisplayName("Deve permitir definir fluxo válido")
        void shouldAllowValidFlow() {
            arc.setFlow(3);
            assertEquals(3, arc.getFlow());
        }

        @Test
        @DisplayName("Deve rejeitar fluxo negativo")
        void shouldRejectNegativeFlow() {
            assertThrows(IllegalArgumentException.class, () -> arc.setFlow(-1));
        }

        @Test
        @DisplayName("Deve rejeitar fluxo maior que capacidade")
        void shouldRejectFlowExceedingCapacity() {
            assertThrows(IllegalArgumentException.class, () -> arc.setFlow(6));
        }

        @Test
        @DisplayName("Deve permitir fluxo igual à capacidade")
        void shouldAllowFlowEqualToCapacity() {
            arc.setFlow(5);
            assertEquals(5, arc.getFlow());
        }
    }

    @Nested
    @DisplayName("addFlow com arco reverso")
    class AddFlowWithReverse {

        private Arc reverseArc;

        @BeforeEach
        void setUpReverse() {
            reverseArc = new Arc(1, 0, -1.5, 0);
            arc.setReverse(reverseArc);
            reverseArc.setReverse(arc);
        }

        @Test
        @DisplayName("addFlow deve incrementar fluxo e decrementar reverso")
        void addFlowShouldUpdateBothArcs() {
            arc.addFlow(3);

            assertEquals(3, arc.getFlow());
            assertEquals(-3, reverseArc.getFlow());
        }

        @Test
        @DisplayName("addFlow deve permitir decrementar via arco reverso")
        void addFlowShouldAllowDecrementViaReverse() {
            arc.addFlow(3);
            reverseArc.addFlow(2); // "desfaz" 2 unidades de fluxo

            assertEquals(1, arc.getFlow());
            assertEquals(-1, reverseArc.getFlow());
        }

        @Test
        @DisplayName("addFlow deve rejeitar fluxo que excede capacidade residual")
        void addFlowShouldRejectExceedingResidualCapacity() {
            assertThrows(IllegalArgumentException.class, () -> arc.addFlow(6));
        }

        @Test
        @DisplayName("addFlow não deve permitir desfazer mais do que foi enviado")
        void addFlowShouldNotAllowUndoingMoreThanSent() {
            arc.addFlow(3);
            // Arco reverso tem capacidade residual de 3 (o que foi enviado pelo direto)
            // Tentar "desfazer" 4 deve falhar
            assertThrows(IllegalArgumentException.class, () -> reverseArc.addFlow(4));
        }
    }

    @Nested
    @DisplayName("Arco Reverso")
    class ReverseArc {

        @Test
        @DisplayName("isReverseArc deve identificar arcos reversos corretamente")
        void isReverseArcShouldIdentifyReverseArcs() {
            Arc reverse = new Arc(1, 0, -1.5, 0);

            assertFalse(arc.isReverseArc());
            assertTrue(reverse.isReverseArc());
        }

        @Test
        @DisplayName("Arco reverso deve ter custo negativo")
        void reverseArcShouldHaveNegativeCost() {
            Arc reverse = new Arc(1, 0, -1.5, 0);

            assertTrue(reverse.getCost() < 0);
        }
    }
}
