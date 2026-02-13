package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class UnidadeFlorestalTest {

    @Test
    void constructorSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        assertEquals(1, unidade.getId());
        assertEquals("SP", unidade.getEstado());
        assertEquals("UF Norte", unidade.getNome());
        assertNotNull(unidade.getNucleos());
        assertTrue(unidade.getNucleos().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            assertEquals(2, unidade.getId());
        });
    }

    @Test
    void gettersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
        assertEquals(2, unidade.getId());
        assertEquals("MG", unidade.getEstado());
        assertEquals("UF Sul", unidade.getNome());
        assertTrue(unidade.getNucleos().isEmpty());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
            assertEquals("RJ", unidade.getEstado());
        });
    }

    @Test
    void settersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        List<Nucleo> nucleos = Arrays.asList(nucleo);

        unidade.setId(3);
        unidade.setEstado("PR");
        unidade.setNome("UF Centro");
        unidade.setNucleos(nucleos);

        assertEquals(3, unidade.getId());
        assertEquals("PR", unidade.getEstado());
        assertEquals("UF Centro", unidade.getNome());
        assertEquals(nucleos, unidade.getNucleos());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            unidade.setEstado("BA");
            assertEquals("CE", unidade.getEstado());
        });
    }
}
