package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RecursoTest {

    @Test
    void constructorSuccess() {
        Recurso recurso = new Recurso(1, 4, "area", 10, 1.0, 2.0);
        assertEquals(1, recurso.getIdRecurso());
        assertEquals(4, recurso.getBrigadistas());
        assertEquals("area", recurso.getAreaCobertura());
        assertEquals(10, recurso.getTempoPreparacao());
        assertEquals(1.0, recurso.getLatitude(), 0.0001);
        assertEquals(2.0, recurso.getLongitude(), 0.0001);
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Recurso recurso = new Recurso(1, 4, "area", 10, 1.0, 2.0);
            assertEquals(5, recurso.getBrigadistas());
        });
    }

    @Test
    void gettersSuccess() {
        Recurso recurso = new Recurso(2, 6, "area2", 20, 3.0, 4.0);
        assertEquals(2, recurso.getIdRecurso());
        assertEquals(6, recurso.getBrigadistas());
        assertEquals("area2", recurso.getAreaCobertura());
        assertEquals(20, recurso.getTempoPreparacao());
        assertEquals(3.0, recurso.getLatitude(), 0.0001);
        assertEquals(4.0, recurso.getLongitude(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Recurso recurso = new Recurso(2, 6, "area2", 20, 3.0, 4.0);
            assertEquals(5.0, recurso.getLongitude(), 0.0001);
        });
    }

    @Test
    void settersSuccess() {
        Recurso recurso = new Recurso(1, 4, "area", 10, 1.0, 2.0);
        recurso.setIdRecurso(2);
        recurso.setBrigadistas(5);
        recurso.setAreaCobertura("area2");
        recurso.setTempoPreparacao(20);
        recurso.setLatitude(3.0);
        recurso.setLongitude(4.0);

        assertEquals(2, recurso.getIdRecurso());
        assertEquals(5, recurso.getBrigadistas());
        assertEquals("area2", recurso.getAreaCobertura());
        assertEquals(20, recurso.getTempoPreparacao());
        assertEquals(3.0, recurso.getLatitude(), 0.0001);
        assertEquals(4.0, recurso.getLongitude(), 0.0001);
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Recurso recurso = new Recurso(1, 4, "area", 10, 1.0, 2.0);
            recurso.setTempoPreparacao(30);
            assertEquals(10, recurso.getTempoPreparacao());
        });
    }
}
