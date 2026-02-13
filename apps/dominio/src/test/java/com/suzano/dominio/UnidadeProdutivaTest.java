package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes da classe UnidadeProdutiva")
public class UnidadeProdutivaTest {

    private UnidadeProdutiva unidadeProdutiva;

    @BeforeEach
    public void setUp() {
        unidadeProdutiva = new UnidadeProdutiva(1, "UP 001", 1);
    }

    @Test
    @DisplayName("Deve criar unidade produtiva com valores corretos")
    public void testCriarUnidadeProdutiva() {
        assertNotNull(unidadeProdutiva);
        assertEquals(1, unidadeProdutiva.getId());
        assertEquals("UP 001", unidadeProdutiva.getNome());
        assertEquals(1, unidadeProdutiva.getIdFazenda());
    }

    @Test
    @DisplayName("Deve inicializar listas vazias")
    public void testListasVazias() {
        assertNotNull(unidadeProdutiva.getIdInfosAmbientais());
        assertNotNull(unidadeProdutiva.getIdFocos());
        assertTrue(unidadeProdutiva.getIdInfosAmbientais().isEmpty());
        assertTrue(unidadeProdutiva.getIdFocos().isEmpty());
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
        assertEquals(1, unidadeProdutiva.getIdFazenda());
    }

    @Test
    @DisplayName("Deve retornar lista de informações ambientais")
    public void testGetInfosAmbientais() {
        assertNotNull(unidadeProdutiva.getIdInfosAmbientais());
        assertEquals(0, unidadeProdutiva.getIdInfosAmbientais().size());
    }

    @Test
    @DisplayName("Deve retornar lista de focos")
    public void testGetFocos() {
        assertNotNull(unidadeProdutiva.getIdFocos());
        assertEquals(0, unidadeProdutiva.getIdFocos().size());
    }

    @Test
    @DisplayName("Deve criar unidade produtiva com nome diferente")
    public void testUnidadeProdutivaOutroNome() {
        UnidadeProdutiva up2 = new UnidadeProdutiva(2, "UP 002", 1);
        assertEquals("UP 002", up2.getNome());
    }

    @Test
    @DisplayName("Deve criar múltiplas unidades produtivas para mesma fazenda")
    public void testMultiplasUnidadesProdutivas() {
        UnidadeProdutiva up2 = new UnidadeProdutiva(2, "UP 002", 1);
        UnidadeProdutiva up3 = new UnidadeProdutiva(3, "UP 003", 1);
        
        assertEquals(1, up2.getIdFazenda());
        assertEquals(1, up3.getIdFazenda());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new UnidadeProdutiva(0, "UP 001", 1));
    }

    @Test
    @DisplayName("Deve falhar com nome vazio")
    public void testNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> new UnidadeProdutiva(1, " ", 1));
    }

    @Test
    @DisplayName("Deve falhar com id_fazenda invalido")
    public void testIdFazendaInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new UnidadeProdutiva(1, "UP 001", 0));
    }
}
