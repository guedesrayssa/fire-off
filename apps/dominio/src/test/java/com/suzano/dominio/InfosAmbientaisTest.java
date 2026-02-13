package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class InfosAmbientaisTest {

    @Test
    void constructorSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
        LocalDateTime data = LocalDateTime.of(2026, 2, 12, 10, 0);

        InfosAmbientais infos = new InfosAmbientais(1, data, "bioma", "topo", "temp", "inc", "chuva", 1.5, unidadeProdutiva);

        assertEquals(1, infos.getId());
        assertEquals(data, infos.getDataColeta());
        assertEquals("bioma", infos.getBioma());
        assertEquals("topo", infos.getTopografia());
        assertEquals("temp", infos.getHistoricoTemperatura());
        assertEquals("inc", infos.getHistoricoIncendios());
        assertEquals("chuva", infos.getHistoricoChuvas());
        assertEquals(1.5, infos.getIma(), 0.0001);
        assertEquals(unidadeProdutiva, infos.getUnidadeProdutiva());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
            InfosAmbientais infos = new InfosAmbientais(1, LocalDateTime.now(), "bioma", "topo", "temp", "inc", "chuva", 1.5, unidadeProdutiva);
            assertEquals(2.0, infos.getIma(), 0.0001);
        });
    }

    @Test
    void gettersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
        Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
        Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(2, "UP B", fazenda);
        InfosAmbientais infos = new InfosAmbientais(2, LocalDateTime.now(), "bioma2", "topo2", "temp2", "inc2", "chuva2", 2.5, unidadeProdutiva);

        assertEquals(2, infos.getId());
        assertEquals("bioma2", infos.getBioma());
        assertEquals("topo2", infos.getTopografia());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
            Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
            Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(2, "UP B", fazenda);
            InfosAmbientais infos = new InfosAmbientais(2, LocalDateTime.now(), "bioma2", "topo2", "temp2", "inc2", "chuva2", 2.5, unidadeProdutiva);
            assertEquals("bioma3", infos.getBioma());
        });
    }

    @Test
    void settersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
        InfosAmbientais infos = new InfosAmbientais(1, LocalDateTime.now(), "bioma", "topo", "temp", "inc", "chuva", 1.5, unidadeProdutiva);

        infos.setId(2);
        infos.setBioma("bioma2");
        infos.setTopografia("topo2");
        infos.setHistoricoTemperatura("temp2");
        infos.setHistoricoIncendios("inc2");
        infos.setHistoricoChuvas("chuva2");
        infos.setIma(2.5);
        UnidadeProdutiva outra = new UnidadeProdutiva(2, "UP B", fazenda);
        infos.setUnidadeProdutiva(outra);

        assertEquals(2, infos.getId());
        assertEquals("bioma2", infos.getBioma());
        assertEquals("topo2", infos.getTopografia());
        assertEquals("temp2", infos.getHistoricoTemperatura());
        assertEquals("inc2", infos.getHistoricoIncendios());
        assertEquals("chuva2", infos.getHistoricoChuvas());
        assertEquals(2.5, infos.getIma(), 0.0001);
        assertEquals(outra, infos.getUnidadeProdutiva());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
            InfosAmbientais infos = new InfosAmbientais(1, LocalDateTime.now(), "bioma", "topo", "temp", "inc", "chuva", 1.5, unidadeProdutiva);
            infos.setTopografia("topoX");
            assertEquals("topoY", infos.getTopografia());
        });
    }
}
