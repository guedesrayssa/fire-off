package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DisplayName("Testes da classe InfosAmbientais")
public class InfosAmbientaisTest {

    private InfosAmbientais infosAmbientais;
    private UnidadeProdutiva unidadeProdutiva;
    private LocalDateTime dataColeta;

    @BeforeEach
    public void setUp() {
        dataColeta = LocalDateTime.of(2026, 2, 12, 10, 30);
        
        UnidadeFlorestal uf = new UnidadeFlorestal(1, "SP", "UF São Paulo");
        Nucleo nucleo = new Nucleo(1, "Núcleo Sul", uf);
        Fazenda fazenda = new Fazenda(1, "Fazenda Santa Rita", "12.345.678/0001-90", 
            "Rodovia SP-100, km 45", nucleo);
        unidadeProdutiva = new UnidadeProdutiva(1, "UP 001", fazenda);
        
        infosAmbientais = new InfosAmbientais(1, dataColeta, "Cerrado", "plano", 
            "temp_historico", "incendios_historico", "chuvas_historico", 0.8, unidadeProdutiva);
    }

    @Test
    @DisplayName("Deve criar informações ambientais com valores corretos")
    public void testCriarInfosAmbientais() {
        assertNotNull(infosAmbientais);
        assertEquals(1, infosAmbientais.getId());
        assertEquals(dataColeta, infosAmbientais.getDataColeta());
        assertEquals("Cerrado", infosAmbientais.getBioma());
        assertEquals("plano", infosAmbientais.getTopografia());
        assertEquals("temp_historico", infosAmbientais.getHistoricoTemperatura());
        assertEquals("incendios_historico", infosAmbientais.getHistoricoIncendios());
        assertEquals("chuvas_historico", infosAmbientais.getHistoricoChuvas());
        assertEquals(0.8, infosAmbientais.getIma(), 0.0001);
        assertEquals(unidadeProdutiva, infosAmbientais.getUnidadeProdutiva());
    }

    @Test
    @DisplayName("Deve retornar ID das informações ambientais")
    public void testGetId() {
        assertEquals(1, infosAmbientais.getId());
    }

    @Test
    @DisplayName("Deve retornar data de coleta")
    public void testGetDataColeta() {
        assertEquals(dataColeta, infosAmbientais.getDataColeta());
    }

    @Test
    @DisplayName("Deve retornar bioma")
    public void testGetBioma() {
        assertEquals("Cerrado", infosAmbientais.getBioma());
    }

    @Test
    @DisplayName("Deve retornar topografia")
    public void testGetTopografia() {
        assertEquals("plano", infosAmbientais.getTopografia());
    }

    @Test
    @DisplayName("Deve retornar histórico de temperatura")
    public void testGetHistoricoTemperatura() {
        assertEquals("temp_historico", infosAmbientais.getHistoricoTemperatura());
    }

    @Test
    @DisplayName("Deve retornar histórico de incêndios")
    public void testGetHistoricoIncendios() {
        assertEquals("incendios_historico", infosAmbientais.getHistoricoIncendios());
    }

    @Test
    @DisplayName("Deve retornar histórico de chuvas")
    public void testGetHistoricoChuvas() {
        assertEquals("chuvas_historico", infosAmbientais.getHistoricoChuvas());
    }

    @Test
    @DisplayName("Deve retornar IMA")
    public void testGetIma() {
        assertEquals(0.8, infosAmbientais.getIma(), 0.0001);
    }

    @Test
    @DisplayName("Deve retornar unidade produtiva relacionada")
    public void testGetUnidadeProdutiva() {
        assertEquals(unidadeProdutiva, infosAmbientais.getUnidadeProdutiva());
    }

    @Test
    @DisplayName("Deve criar infos ambientais para bioma Mata Atlântica")
    public void testBiomaMataAtlantica() {
        InfosAmbientais infosMataAtlantica = new InfosAmbientais(2, dataColeta, 
            "Mata Atlântica", "montanhoso", "temp_historico", "incendios_historico", 
            "chuvas_historico", 0.6, unidadeProdutiva);
        assertEquals("Mata Atlântica", infosMataAtlantica.getBioma());
    }

    @Test
    @DisplayName("Deve criar infos ambientais com IMA alto")
    public void testImaAlto() {
        InfosAmbientais infosImaAlto = new InfosAmbientais(3, dataColeta, "Cerrado", 
            "plano", "temp_historico", "incendios_historico", "chuvas_historico", 
            0.95, unidadeProdutiva);
        assertEquals(0.95, infosImaAlto.getIma(), 0.0001);
    }

    @Test
    @DisplayName("Deve criar infos ambientais com topografia montanhosa")
    public void testTopografiaMontanhosa() {
        InfosAmbientais infosMontanha = new InfosAmbientais(4, dataColeta, "Cerrado", 
            "montanhoso", "temp_historico", "incendios_historico", "chuvas_historico", 
            0.7, unidadeProdutiva);
        assertEquals("montanhoso", infosMontanha.getTopografia());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new InfosAmbientais(0, dataColeta, "Cerrado",
            "plano", "temp_historico", "incendios_historico", "chuvas_historico", 0.8, unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com data de coleta nula")
    public void testDataColetaNula() {
        assertThrows(NullPointerException.class, () -> new InfosAmbientais(1, null, "Cerrado",
            "plano", "temp_historico", "incendios_historico", "chuvas_historico", 0.8, unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com bioma vazio")
    public void testBiomaVazio() {
        assertThrows(IllegalArgumentException.class, () -> new InfosAmbientais(1, dataColeta, " ",
            "plano", "temp_historico", "incendios_historico", "chuvas_historico", 0.8, unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com topografia vazia")
    public void testTopografiaVazia() {
        assertThrows(IllegalArgumentException.class, () -> new InfosAmbientais(1, dataColeta, "Cerrado",
            " ", "temp_historico", "incendios_historico", "chuvas_historico", 0.8, unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com historico de temperatura vazio")
    public void testHistoricoTemperaturaVazio() {
        assertThrows(IllegalArgumentException.class, () -> new InfosAmbientais(1, dataColeta, "Cerrado",
            "plano", " ", "incendios_historico", "chuvas_historico", 0.8, unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com historico de incendios vazio")
    public void testHistoricoIncendiosVazio() {
        assertThrows(IllegalArgumentException.class, () -> new InfosAmbientais(1, dataColeta, "Cerrado",
            "plano", "temp_historico", " ", "chuvas_historico", 0.8, unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com historico de chuvas vazio")
    public void testHistoricoChuvasVazio() {
        assertThrows(IllegalArgumentException.class, () -> new InfosAmbientais(1, dataColeta, "Cerrado",
            "plano", "temp_historico", "incendios_historico", " ", 0.8, unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com IMA negativo")
    public void testImaNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new InfosAmbientais(1, dataColeta, "Cerrado",
            "plano", "temp_historico", "incendios_historico", "chuvas_historico", -0.1, unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com unidade produtiva nula")
    public void testUnidadeProdutivaNula() {
        assertThrows(NullPointerException.class, () -> new InfosAmbientais(1, dataColeta, "Cerrado",
            "plano", "temp_historico", "incendios_historico", "chuvas_historico", 0.8, null));
    }
}
