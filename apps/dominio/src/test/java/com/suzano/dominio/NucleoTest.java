package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes da classe Nucleo")
public class NucleoTest {

    private Nucleo nucleo;

    @BeforeEach
    public void setUp() {
        nucleo = new Nucleo(1, "Núcleo Sul", 1);
    }

    @Test
    @DisplayName("Deve criar núcleo com valores corretos")
    public void testCriarNucleo() {
        assertNotNull(nucleo);
        assertEquals(1, nucleo.getId());
        assertEquals("Núcleo Sul", nucleo.getNome());
        assertEquals(1, nucleo.getIdUnidadeFlorestal());
    }

    @Test
    @DisplayName("Deve inicializar lista de fazendas vazia")
    public void testFazendasVazio() {
        assertNotNull(nucleo.getIdFazendas());
        assertTrue(nucleo.getIdFazendas().isEmpty());
    }

    @Test
    @DisplayName("Deve retornar ID do núcleo")
    public void testGetId() {
        assertEquals(1, nucleo.getId());
    }

    @Test
    @DisplayName("Deve retornar nome do núcleo")
    public void testGetNome() {
        assertEquals("Núcleo Sul", nucleo.getNome());
    }

    @Test
    @DisplayName("Deve retornar unidade florestal relacionada")
    public void testGetUnidade() {
        assertEquals(1, nucleo.getIdUnidadeFlorestal());
    }

    @Test
    @DisplayName("Deve retornar lista de fazendas")
    public void testGetFazendas() {
        assertNotNull(nucleo.getIdFazendas());
        assertEquals(0, nucleo.getIdFazendas().size());
    }

    @Test
    @DisplayName("Deve criar núcleo norte")
    public void testNucleoNorte() {
        Nucleo nucleoNorte = new Nucleo(2, "Núcleo Norte", 1);
        assertEquals("Núcleo Norte", nucleoNorte.getNome());
    }

    @Test
    @DisplayName("Deve criar núcleo leste")
    public void testNucleoLeste() {
        Nucleo nucleoLeste = new Nucleo(3, "Núcleo Leste", 1);
        assertEquals("Núcleo Leste", nucleoLeste.getNome());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Nucleo(0, "Nucleo", 1));
    }

    @Test
    @DisplayName("Deve falhar com nome vazio")
    public void testNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Nucleo(1, " ", 1));
    }

    @Test
    @DisplayName("Deve falhar com id_unidade_florestal invalido")
    public void testIdUnidadeFlorestalInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Nucleo(1, "Nucleo", 0));
    }
}
