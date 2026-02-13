package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes da classe UnidadeProdutiva")
public class UnidadeProdutivaTest {

    private UnidadeProdutiva unidadeProdutiva;
    private Fazenda fazenda;

    @BeforeEach
    public void setUp() {
        UnidadeFlorestal uf = new UnidadeFlorestal(1, "SP", "UF São Paulo");
        Nucleo nucleo = new Nucleo(1, "Núcleo Sul", uf);
        fazenda = new Fazenda(1, "Fazenda Santa Rita", "12.345.678/0001-90", 
            "Rodovia SP-100, km 45", nucleo);
        unidadeProdutiva = new UnidadeProdutiva(1, "UP 001", fazenda);
    }

    @Test
    @DisplayName("Deve criar unidade produtiva com valores corretos")
    public void testCriarUnidadeProdutiva() {
        assertNotNull(unidadeProdutiva);
        assertEquals(1, unidadeProdutiva.getId());
        assertEquals("UP 001", unidadeProdutiva.getNome());
        assertEquals(fazenda, unidadeProdutiva.getFazenda());
    }

    @Test
    @DisplayName("Deve inicializar listas vazias")
    public void testListasVazias() {
        assertNotNull(unidadeProdutiva.getInfosAmbientais());
        assertNotNull(unidadeProdutiva.getFocos());
        assertTrue(unidadeProdutiva.getInfosAmbientais().isEmpty());
        assertTrue(unidadeProdutiva.getFocos().isEmpty());
    }

    @Test
    @DisplayName("Deve retornar ID da unidade produtiva")
    public void testGetId() {
        assertEquals(1, unidadeProdutiva.getId());
    }

    @Test
    @DisplayName("Deve retornar nome da unidade produtiva")
    public void testGetNome() {
        assertEquals("UP 001", unidadeProdutiva.getNome());
    }

    @Test
    @DisplayName("Deve retornar fazenda relacionada")
    public void testGetFazenda() {
        assertEquals(fazenda, unidadeProdutiva.getFazenda());
        assertEquals("Fazenda Santa Rita", unidadeProdutiva.getFazenda().getNome());
    }

    @Test
    @DisplayName("Deve retornar lista de informações ambientais")
    public void testGetInfosAmbientais() {
        assertNotNull(unidadeProdutiva.getInfosAmbientais());
        assertEquals(0, unidadeProdutiva.getInfosAmbientais().size());
    }

    @Test
    @DisplayName("Deve retornar lista de focos")
    public void testGetFocos() {
        assertNotNull(unidadeProdutiva.getFocos());
        assertEquals(0, unidadeProdutiva.getFocos().size());
    }

    @Test
    @DisplayName("Deve criar unidade produtiva com nome diferente")
    public void testUnidadeProdutivaOutroNome() {
        UnidadeProdutiva up2 = new UnidadeProdutiva(2, "UP 002", fazenda);
        assertEquals("UP 002", up2.getNome());
    }

    @Test
    @DisplayName("Deve criar múltiplas unidades produtivas para mesma fazenda")
    public void testMultiplasUnidadesProdutivas() {
        UnidadeProdutiva up2 = new UnidadeProdutiva(2, "UP 002", fazenda);
        UnidadeProdutiva up3 = new UnidadeProdutiva(3, "UP 003", fazenda);
        
        assertEquals(fazenda, up2.getFazenda());
        assertEquals(fazenda, up3.getFazenda());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new UnidadeProdutiva(0, "UP 001", fazenda));
    }

    @Test
    @DisplayName("Deve falhar com nome vazio")
    public void testNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> new UnidadeProdutiva(1, " ", fazenda));
    }

    @Test
    @DisplayName("Deve falhar com fazenda nula")
    public void testFazendaNula() {
        assertThrows(NullPointerException.class, () -> new UnidadeProdutiva(1, "UP 001", null));
    }
}
