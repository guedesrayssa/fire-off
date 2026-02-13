package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes da classe UnidadeFlorestal")
public class UnidadeFlorestalTest {

    private UnidadeFlorestal unidadeFlorestal;

    @BeforeEach
    public void setUp() {
        unidadeFlorestal = new UnidadeFlorestal(1, "SP", "UF São Paulo");
    }

    @Test
    @DisplayName("Deve criar unidade florestal com valores corretos")
    public void testCriarUnidadeFlorestal() {
        assertNotNull(unidadeFlorestal);
        assertEquals(1, unidadeFlorestal.getId());
        assertEquals("SP", unidadeFlorestal.getEstado());
        assertEquals("UF São Paulo", unidadeFlorestal.getNome());
    }

    @Test
    @DisplayName("Deve inicializar lista de núcleos vazia")
    public void testNucleosVazio() {
        assertNotNull(unidadeFlorestal.getIdNucleos());
        assertTrue(unidadeFlorestal.getIdNucleos().isEmpty());
    }

    @Test
    @DisplayName("Deve retornar ID da unidade florestal")
    public void testGetId() {
        assertEquals(1, unidadeFlorestal.getId());
    }

    @Test
    @DisplayName("Deve retornar estado")
    public void testGetEstado() {
        assertEquals("SP", unidadeFlorestal.getEstado());
    }

    @Test
    @DisplayName("Deve retornar nome")
    public void testGetNome() {
        assertEquals("UF São Paulo", unidadeFlorestal.getNome());
    }

    @Test
    @DisplayName("Deve retornar lista de núcleos")
    public void testGetNucleos() {
        assertNotNull(unidadeFlorestal.getIdNucleos());
        assertEquals(0, unidadeFlorestal.getIdNucleos().size());
    }

    @Test
    @DisplayName("Deve criar unidade florestal em Minas Gerais")
    public void testUnidadeFlorestalMG() {
        UnidadeFlorestal ufMG = new UnidadeFlorestal(2, "MG", "UF Minas Gerais");
        assertEquals("MG", ufMG.getEstado());
        assertEquals("UF Minas Gerais", ufMG.getNome());
    }

    @Test
    @DisplayName("Deve criar unidade florestal no Espírito Santo")
    public void testUnidadeFlorestalES() {
        UnidadeFlorestal ufES = new UnidadeFlorestal(3, "ES", "UF Espírito Santo");
        assertEquals("ES", ufES.getEstado());
        assertEquals("UF Espírito Santo", ufES.getNome());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new UnidadeFlorestal(0, "SP", "UF SP"));
    }

    @Test
    @DisplayName("Deve falhar com estado vazio")
    public void testEstadoVazio() {
        assertThrows(IllegalArgumentException.class, () -> new UnidadeFlorestal(1, " ", "UF SP"));
    }

    @Test
    @DisplayName("Deve falhar com nome vazio")
    public void testNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> new UnidadeFlorestal(1, "SP", " "));
    }
}
