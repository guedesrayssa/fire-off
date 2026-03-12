package com.suzano.graph.solver.networksimplex;

import com.suzano.graph.flow.Arc;
import com.suzano.graph.solver.impl.networksimplex.TreeNodeData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TreeNodeData - Dados estruturais de nó na árvore geradora")
class TreeNodeDataTest {

    // Arco simples reutilizado nos testes que precisam de um parentArc não-nulo
    private final Arc dummyArc = new Arc(0, 1, 2.0, 10);

    @Nested
    @DisplayName("Construtor de 4 parâmetros")
    class FourArgConstructor {

        @Test
        @DisplayName("Deve inicializar todos os campos corretamente")
        void shouldInitializeAllFields() {
            TreeNodeData node = new TreeNodeData(3, dummyArc, 2, 7.5);

            assertEquals(3, node.parent, "parent deve ser 3");
            assertSame(dummyArc, node.parentArc, "parentArc deve ser o mesmo objeto");
            assertEquals(2, node.depth, "depth deve ser 2");
            assertEquals(7.5, node.potential, 1e-9, "potential deve ser 7.5");
        }

        @Test
        @DisplayName("Deve aceitar parent=-1 e parentArc=null para nó raiz")
        void shouldAcceptRootNodeValues() {
            TreeNodeData root = new TreeNodeData(-1, null, 0, 0.0);

            assertEquals(-1, root.parent);
            assertNull(root.parentArc);
            assertEquals(0, root.depth);
            assertEquals(0.0, root.potential, 1e-9);
        }

        @Test
        @DisplayName("Deve aceitar potential negativo")
        void shouldAcceptNegativePotential() {
            TreeNodeData node = new TreeNodeData(0, dummyArc, 1, -42.0);

            assertEquals(-42.0, node.potential, 1e-9);
        }
    }

    @Nested
    @DisplayName("Construtor de 3 parâmetros inicializa potential = 0.0")
    class ThreeArgConstructor {

        @Test
        @DisplayName("potential deve ser 0.0 quando não informado")
        void shouldDefaultPotentialToZero() {
            TreeNodeData node = new TreeNodeData(1, dummyArc, 2);

            assertEquals(0.0, node.potential, 1e-9, "potential padrão deve ser 0.0");
        }

        @Test
        @DisplayName("Os demais campos devem ser inicializados corretamente")
        void shouldInitializeOtherFields() {
            TreeNodeData node = new TreeNodeData(5, dummyArc, 3);

            assertEquals(5, node.parent);
            assertSame(dummyArc, node.parentArc);
            assertEquals(3, node.depth);
        }
    }

    @Nested
    @DisplayName("Campos são mutáveis")
    class Mutability {

        @Test
        @DisplayName("Deve refletir novo valor atribuído a parent")
        void shouldReflectNewParent() {
            TreeNodeData node = new TreeNodeData(0, dummyArc, 1, 1.0);
            node.parent = 99;
            assertEquals(99, node.parent);
        }

        @Test
        @DisplayName("Deve refletir novo valor atribuído a depth")
        void shouldReflectNewDepth() {
            TreeNodeData node = new TreeNodeData(0, dummyArc, 1, 1.0);
            node.depth = 7;
            assertEquals(7, node.depth);
        }

        @Test
        @DisplayName("Deve refletir novo valor atribuído a potential")
        void shouldReflectNewPotential() {
            TreeNodeData node = new TreeNodeData(0, dummyArc, 1, 1.0);
            node.potential = -3.14;
            assertEquals(-3.14, node.potential, 1e-9);
        }

        @Test
        @DisplayName("Deve refletir novo arco atribuído a parentArc")
        void shouldReflectNewParentArc() {
            Arc newArc = new Arc(2, 3, 5.0, 4);
            TreeNodeData node = new TreeNodeData(0, dummyArc, 1, 1.0);
            node.parentArc = newArc;
            assertSame(newArc, node.parentArc);
        }
    }

    @Nested
    @DisplayName("toString() contém parent, depth e potential")
    class ToStringFormat {

        @Test
        @DisplayName("toString deve conter o valor de parent")
        void shouldContainParent() {
            TreeNodeData node = new TreeNodeData(42, null, 0, 0.0);
            assertTrue(node.toString().contains("42"),
                "toString deve conter o valor de parent (42), mas foi: " + node);
        }

        @Test
        @DisplayName("toString deve conter o valor de depth")
        void shouldContainDepth() {
            TreeNodeData node = new TreeNodeData(0, null, 5, 0.0);
            assertTrue(node.toString().contains("5"),
                "toString deve conter o valor de depth (5), mas foi: " + node);
        }

        @Test
        @DisplayName("toString deve conter o valor de potential formatado")
        void shouldContainPotential() {
            TreeNodeData node = new TreeNodeData(0, null, 0, 3.1416);
            String str = node.toString();
            assertTrue(str.contains("3.1416") || str.contains("3.14"),
                "toString deve conter o potential, mas foi: " + str);
        }
    }
}
