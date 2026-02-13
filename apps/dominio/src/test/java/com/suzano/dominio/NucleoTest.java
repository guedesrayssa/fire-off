package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class NucleoTest {

    @Test
    void constructorSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        assertEquals(1, nucleo.getId());
        assertEquals("Nucleo A", nucleo.getNome());
        assertEquals(unidade, nucleo.getUnidadeFlorestal());
        assertNotNull(nucleo.getFazendas());
        assertTrue(nucleo.getFazendas().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            assertEquals("Nucleo B", nucleo.getNome());
        });
    }

    @Test
    void gettersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
        Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
        assertEquals(2, nucleo.getId());
        assertEquals("Nucleo B", nucleo.getNome());
        assertEquals(unidade, nucleo.getUnidadeFlorestal());
        assertTrue(nucleo.getFazendas().isEmpty());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
            Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
            assertEquals(3, nucleo.getId());
        });
    }

    @Test
    void settersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        UnidadeFlorestal outra = new UnidadeFlorestal(2, "BA", "UF Leste");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        List<Fazenda> fazendas = Arrays.asList(fazenda);

        nucleo.setId(2);
        nucleo.setNome("Nucleo B");
        nucleo.setUnidadeFlorestal(outra);
        nucleo.setFazendas(fazendas);

        assertEquals(2, nucleo.getId());
        assertEquals("Nucleo B", nucleo.getNome());
        assertEquals(outra, nucleo.getUnidadeFlorestal());
        assertEquals(fazendas, nucleo.getFazendas());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            nucleo.setNome("Nucleo C");
            assertEquals("Nucleo D", nucleo.getNome());
        });
    }
}
