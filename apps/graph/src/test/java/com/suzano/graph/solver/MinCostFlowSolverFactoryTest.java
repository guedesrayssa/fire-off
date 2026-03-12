package com.suzano.graph.solver;

import com.suzano.graph.solver.model.SolverType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MinCostFlowSolverFactory - Factory de solvers")
class MinCostFlowSolverFactoryTest {

    @Test
    @DisplayName("Deve rejeitar tipo nulo")
    void shouldRejectNullType() {
        assertThrows(NullPointerException.class, () ->
            MinCostFlowSolverFactory.create(null)
        );
    }

    @Test
    @DisplayName("Solvers não implementados devem lançar UnsupportedOperationException")
    void unimplementedSolversShouldThrowException() {
        assertThrows(UnsupportedOperationException.class, () ->
            MinCostFlowSolverFactory.create(SolverType.SSP)
        );
    }

    @Test
    @DisplayName("isAvailable deve retornar false para solvers não implementados")
    void isAvailableShouldReturnFalseForUnimplemented() {
        assertFalse(MinCostFlowSolverFactory.isAvailable(SolverType.SSP));
        assertFalse(MinCostFlowSolverFactory.isAvailable(null));
    }
}
