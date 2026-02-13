package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class RastreadorTest {

    @Test
    void constructorSuccess() {
        Rastreador rastreador = new Rastreador(1, 10.0, 20.0);
        assertEquals(1, rastreador.getId());
        assertEquals(10.0, rastreador.getLatitude(), 0.0001);
        assertEquals(20.0, rastreador.getLongitude(), 0.0001);
        assertNotNull(rastreador.getRecursos());
        assertTrue(rastreador.getRecursos().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Rastreador rastreador = new Rastreador(1, 10.0, 20.0);
            assertEquals(2, rastreador.getId());
        });
    }

    @Test
    void gettersSuccess() {
        Rastreador rastreador = new Rastreador(2, 11.0, 21.0);
        assertEquals(2, rastreador.getId());
        assertEquals(11.0, rastreador.getLatitude(), 0.0001);
        assertEquals(21.0, rastreador.getLongitude(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Rastreador rastreador = new Rastreador(2, 11.0, 21.0);
            assertEquals(12.0, rastreador.getLatitude(), 0.0001);
        });
    }

    @Test
    void settersSuccess() {
        Rastreador rastreador = new Rastreador(1, 10.0, 20.0);
        Recurso recurso = new Recurso(1, 4, "area", 10, 1.0, 2.0);
        List<Recurso> recursos = Arrays.asList(recurso);

        rastreador.setId(2);
        rastreador.setLatitude(11.0);
        rastreador.setLongitude(21.0);
        rastreador.setRecursos(recursos);

        assertEquals(2, rastreador.getId());
        assertEquals(11.0, rastreador.getLatitude(), 0.0001);
        assertEquals(21.0, rastreador.getLongitude(), 0.0001);
        assertEquals(recursos, rastreador.getRecursos());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Rastreador rastreador = new Rastreador(1, 10.0, 20.0);
            rastreador.setId(3);
            assertEquals(4, rastreador.getId());
        });
    }
}
