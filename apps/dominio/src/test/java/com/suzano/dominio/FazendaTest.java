package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class FazendaTest {

    @Test
    void constructorSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);

        assertEquals(1, fazenda.getId());
        assertEquals("Fazenda A", fazenda.getNome());
        assertEquals("00.000.000/0001-00", fazenda.getCnpj());
        assertEquals("Rua 1", fazenda.getEndereco());
        assertEquals("Cidade A", fazenda.getMunicipio());
        assertEquals(nucleo, fazenda.getNucleo());
        assertNotNull(fazenda.getUnidadesProdutivas());
        assertTrue(fazenda.getUnidadesProdutivas().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            assertEquals("Cidade B", fazenda.getMunicipio());
        });
    }

    @Test
    void gettersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
        Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
        Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
        assertEquals(2, fazenda.getId());
        assertEquals("Fazenda B", fazenda.getNome());
        assertEquals("11.111.111/0001-11", fazenda.getCnpj());
        assertEquals("Rua 2", fazenda.getEndereco());
        assertEquals("Cidade B", fazenda.getMunicipio());
        assertEquals(nucleo, fazenda.getNucleo());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
            Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
            Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
            assertEquals("22.222.222/0001-22", fazenda.getCnpj());
        });
    }

    @Test
    void settersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);

        fazenda.setId(2);
        fazenda.setNome("Fazenda B");
        fazenda.setCnpj("11.111.111/0001-11");
        fazenda.setEndereco("Rua 2");
        fazenda.setMunicipio("Cidade B");
        UnidadeFlorestal outra = new UnidadeFlorestal(2, "BA", "UF Leste");
        Nucleo outroNucleo = new Nucleo(2, "Nucleo B", outra);
        fazenda.setNucleo(outroNucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
        List<UnidadeProdutiva> unidades = Arrays.asList(unidadeProdutiva);
        fazenda.setUnidadesProdutivas(unidades);

        assertEquals(2, fazenda.getId());
        assertEquals("Fazenda B", fazenda.getNome());
        assertEquals("11.111.111/0001-11", fazenda.getCnpj());
        assertEquals("Rua 2", fazenda.getEndereco());
        assertEquals("Cidade B", fazenda.getMunicipio());
        assertEquals(outroNucleo, fazenda.getNucleo());
        assertEquals(unidades, fazenda.getUnidadesProdutivas());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            fazenda.setNome("Fazenda X");
            assertEquals("Fazenda Y", fazenda.getNome());
        });
    }
}
