package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class UnidadeProdutivaTest {

    @Test
    void constructorSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);

        assertEquals(1, unidadeProdutiva.getId());
        assertEquals("UP A", unidadeProdutiva.getNome());
        assertEquals(fazenda, unidadeProdutiva.getFazenda());
        assertNotNull(unidadeProdutiva.getInfosAmbientais());
        assertNotNull(unidadeProdutiva.getFocos());
        assertTrue(unidadeProdutiva.getInfosAmbientais().isEmpty());
        assertTrue(unidadeProdutiva.getFocos().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
            assertEquals("UP B", unidadeProdutiva.getNome());
        });
    }

    @Test
    void gettersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
        Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
        Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(2, "UP B", fazenda);

        assertEquals(2, unidadeProdutiva.getId());
        assertEquals("UP B", unidadeProdutiva.getNome());
        assertEquals(fazenda, unidadeProdutiva.getFazenda());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
            Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
            Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(2, "UP B", fazenda);
            assertEquals(3, unidadeProdutiva.getId());
        });
    }

    @Test
    void settersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);

        unidadeProdutiva.setId(2);
        unidadeProdutiva.setNome("UP B");
        UnidadeFlorestal outra = new UnidadeFlorestal(2, "BA", "UF Leste");
        Nucleo outroNucleo = new Nucleo(2, "Nucleo B", outra);
        Fazenda outraFazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", outroNucleo);
        unidadeProdutiva.setFazenda(outraFazenda);

        InfosAmbientais infos = new InfosAmbientais(1, LocalDateTime.now(), "bioma", "topo", "temp", "inc", "chuva", 1.2, unidadeProdutiva);
        Foco foco = new Foco(1, 10.0, 20.0, "alto", Foco.Status.INICIADO, LocalDateTime.now(), "copa", unidadeProdutiva);
        List<InfosAmbientais> infosList = Arrays.asList(infos);
        List<Foco> focosList = Arrays.asList(foco);
        unidadeProdutiva.setInfosAmbientais(infosList);
        unidadeProdutiva.setFocos(focosList);

        assertEquals(2, unidadeProdutiva.getId());
        assertEquals("UP B", unidadeProdutiva.getNome());
        assertEquals(outraFazenda, unidadeProdutiva.getFazenda());
        assertEquals(infosList, unidadeProdutiva.getInfosAmbientais());
        assertEquals(focosList, unidadeProdutiva.getFocos());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
            unidadeProdutiva.setNome("UP C");
            assertEquals("UP D", unidadeProdutiva.getNome());
        });
    }
}
