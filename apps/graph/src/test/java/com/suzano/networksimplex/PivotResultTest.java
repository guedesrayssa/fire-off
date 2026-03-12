package com.suzano.graph.solver.networksimplex;

import com.suzano.graph.flow.Arc;
import com.suzano.graph.solver.impl.networksimplex.PivotResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PivotResult - Resultado de uma operação de pivot no Network Simplex")
class PivotResultTest {

    private final Arc entering = new Arc(0, 1, 2.0, 10);
    private final Arc leaving  = new Arc(1, 2, 3.0, 10);

    @Nested
    @DisplayName("Construtor inicializa os três campos")
    class Construction {

        @Test
        @DisplayName("entering deve ser o arco passado ao construtor")
        void shouldStoreEntering() {
            PivotResult pr = new PivotResult(entering, leaving, 5);
            assertSame(entering, pr.entering);
        }

        @Test
        @DisplayName("leaving deve ser o arco passado ao construtor")
        void shouldStoreLeaving() {
            PivotResult pr = new PivotResult(entering, leaving, 5);
            assertSame(leaving, pr.leaving);
        }

        @Test
        @DisplayName("delta deve ser o valor passado ao construtor")
        void shouldStoreDelta() {
            PivotResult pr = new PivotResult(entering, leaving, 7);
            assertEquals(7, pr.delta);
        }

        @Test
        @DisplayName("Deve aceitar delta = 0 (pivot degenerado)")
        void shouldAcceptZeroDelta() {
            PivotResult pr = new PivotResult(entering, leaving, 0);
            assertEquals(0, pr.delta);
        }
    }

    @Nested
    @DisplayName("isDegenerate() retorna true quando delta == 0")
    class DegenerateTrue {

        @Test
        @DisplayName("isDegenerate() deve ser true para delta = 0")
        void shouldBeTrueForZeroDelta() {
            assertTrue(new PivotResult(entering, leaving, 0).isDegenerate());
        }
    }

    @Nested
    @DisplayName("isDegenerate() retorna false quando delta > 0")
    class DegenerateFalse {

        @Test
        @DisplayName("isDegenerate() deve ser false para delta = 1")
        void shouldBeFalseForDeltaOne() {
            assertFalse(new PivotResult(entering, leaving, 1).isDegenerate());
        }

        @Test
        @DisplayName("isDegenerate() deve ser false para delta grande")
        void shouldBeFalseForLargeDelta() {
            assertFalse(new PivotResult(entering, leaving, 999).isDegenerate());
        }
    }

    @Nested
    @DisplayName("toString() contém entering, leaving e delta")
    class ToStringFormat {

        @Test
        @DisplayName("toString deve conter a palavra 'entering'")
        void shouldContainEnteringLabel() {
            String str = new PivotResult(entering, leaving, 3).toString();
            assertTrue(str.contains("entering"),
                "toString deveria conter 'entering', mas foi: " + str);
        }

        @Test
        @DisplayName("toString deve conter a palavra 'leaving'")
        void shouldContainLeavingLabel() {
            String str = new PivotResult(entering, leaving, 3).toString();
            assertTrue(str.contains("leaving"),
                "toString deveria conter 'leaving', mas foi: " + str);
        }

        @Test
        @DisplayName("toString deve conter o valor de delta")
        void shouldContainDeltaValue() {
            String str = new PivotResult(entering, leaving, 42).toString();
            assertTrue(str.contains("42"),
                "toString deveria conter '42', mas foi: " + str);
        }

        @Test
        @DisplayName("toString de pivot degenerado deve indicar degeneração")
        void shouldIndicateDegenerateWhenDeltaZero() {
            String str = new PivotResult(entering, leaving, 0).toString();
            assertTrue(str.toLowerCase().contains("degenerate") || str.contains("0"),
                "toString de pivot degenerado deveria mencionar degeneração ou delta=0, mas foi: " + str);
        }
    }
}
