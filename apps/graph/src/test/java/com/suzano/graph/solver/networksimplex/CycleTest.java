package com.suzano.graph.solver.networksimplex;

import com.suzano.graph.flow.Arc;
import com.suzano.graph.solver.impl.networksimplex.Cycle;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cycle - Ciclo formado pelo arco entrante na árvore geradora")
class CycleTest {

    private final Arc arc0 = new Arc(0, 1, 1.0, 5);
    private final Arc arc1 = new Arc(1, 2, 2.0, 5);
    private final Arc arc2 = new Arc(2, 0, 3.0, 5);

    @Nested
    @DisplayName("Construtor com listas de mesmo tamanho")
    class ValidConstruction {

        @Test
        @DisplayName("Não deve lançar exceção quando arcs e forward têm mesmo tamanho")
        void shouldNotThrowWhenSameSize() {
            assertDoesNotThrow(() ->
                new Cycle(List.of(arc0, arc1, arc2), List.of(true, false, true))
            );
        }

        @Test
        @DisplayName("Deve aceitar listas de tamanho 1")
        void shouldAcceptSizeOne() {
            assertDoesNotThrow(() ->
                new Cycle(List.of(arc0), List.of(true))
            );
        }
    }

    @Nested
    @DisplayName("Construtor com listas de tamanhos diferentes")
    class InvalidConstruction {

        @Test
        @DisplayName("Deve lançar IllegalArgumentException quando arcs tem mais elementos")
        void shouldThrowWhenArcsLonger() {
            assertThrows(IllegalArgumentException.class, () ->
                new Cycle(List.of(arc0, arc1), List.of(true))
            );
        }

        @Test
        @DisplayName("Deve lançar IllegalArgumentException quando forward tem mais elementos")
        void shouldThrowWhenForwardLonger() {
            assertThrows(IllegalArgumentException.class, () ->
                new Cycle(List.of(arc0), List.of(true, false))
            );
        }

        @Test
        @DisplayName("Mensagem da exceção menciona os tamanhos divergentes")
        void exceptionMessageMentionsSizes() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new Cycle(List.of(arc0, arc1), List.of(true))
            );
            String msg = ex.getMessage();
            assertNotNull(msg);
            assertTrue(msg.contains("2") && msg.contains("1"),
                "Mensagem deveria mencionar os tamanhos 2 e 1, mas foi: " + msg);
        }
    }

    @Nested
    @DisplayName("Ciclo de tamanho zero")
    class EmptyCycle {

        @Test
        @DisplayName("Listas vazias devem ser aceitas sem exceção")
        void shouldAcceptEmptyLists() {
            assertDoesNotThrow(() -> new Cycle(List.of(), List.of()));
        }

        @Test
        @DisplayName("size() deve ser 0 para listas vazias")
        void sizeShouldBeZero() {
            Cycle cycle = new Cycle(List.of(), List.of());
            assertEquals(0, cycle.size());
        }
    }

    @Nested
    @DisplayName("size() retorna número de arcos")
    class SizeMethod {

        @Test
        @DisplayName("size() deve ser 1 para ciclo com 1 arco")
        void sizeOneArc() {
            assertEquals(1, new Cycle(List.of(arc0), List.of(true)).size());
        }

        @Test
        @DisplayName("size() deve ser 3 para ciclo com 3 arcos")
        void sizeThreeArcs() {
            assertEquals(3, new Cycle(List.of(arc0, arc1, arc2), List.of(true, false, true)).size());
        }
    }

    @Nested
    @DisplayName("arcs e forward mantêm ordem de inserção")
    class FieldOrder {

        @Test
        @DisplayName("arcs deve manter a ordem dos arcos passados ao construtor")
        void arcsShouldPreserveOrder() {
            Cycle cycle = new Cycle(List.of(arc0, arc1, arc2), List.of(true, false, true));
            assertSame(arc0, cycle.arcs.get(0));
            assertSame(arc1, cycle.arcs.get(1));
            assertSame(arc2, cycle.arcs.get(2));
        }

        @Test
        @DisplayName("forward deve manter a ordem dos booleans passados ao construtor")
        void forwardShouldPreserveOrder() {
            Cycle cycle = new Cycle(List.of(arc0, arc1, arc2), List.of(true, false, true));
            assertTrue(cycle.forward.get(0));
            assertFalse(cycle.forward.get(1));
            assertTrue(cycle.forward.get(2));
        }

        @Test
        @DisplayName("posição i de arcs corresponde à posição i de forward")
        void positionCorrespondence() {
            List<Arc> arcs = List.of(arc0, arc1);
            List<Boolean> fwd = List.of(false, true);
            Cycle cycle = new Cycle(arcs, fwd);
            for (int i = 0; i < cycle.size(); i++) {
                assertSame(arcs.get(i), cycle.arcs.get(i), "Arco na posição " + i + " divergiu");
                assertEquals(fwd.get(i), cycle.forward.get(i), "Direção na posição " + i + " divergiu");
            }
        }
    }
}
