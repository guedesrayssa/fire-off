package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes da classe Nucleo")
public class NucleoTest {

    private Nucleo nucleo;
    private UnidadeFlorestal unidadeFlorestal;

    @BeforeEach
    public void setUp() {
        unidadeFlorestal = new UnidadeFlorestal(1, "SP", "UF São Paulo");
        nucleo = new Nucleo(1, "Núcleo Sul", unidadeFlorestal);
    }

    @Test
    @DisplayName("Deve criar núcleo com valores corretos")
    public void testCriarNucleo() {
        assertNotNull(nucleo);
        assertEquals(1, nucleo.getId());
        assertEquals("Núcleo Sul", nucleo.getNome());
        assertEquals(unidadeFlorestal, nucleo.getUnidade());
    }

    @Test
    @DisplayName("Deve inicializar lista de fazendas vazia")
    public void testFazendasVazio() {
        assertNotNull(nucleo.getFazendas());
        assertTrue(nucleo.getFazendas().isEmpty());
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
        assertEquals(unidadeFlorestal, nucleo.getUnidade());
        assertEquals("SP", nucleo.getUnidade().getEstado());
    }

    @Test
    @DisplayName("Deve retornar lista de fazendas")
    public void testGetFazendas() {
        assertNotNull(nucleo.getFazendas());
        assertEquals(0, nucleo.getFazendas().size());
    }

    @Test
    @DisplayName("Deve criar núcleo norte")
    public void testNucleoNorte() {
        Nucleo nucleoNorte = new Nucleo(2, "Núcleo Norte", unidadeFlorestal);
        assertEquals("Núcleo Norte", nucleoNorte.getNome());
    }

    @Test
    @DisplayName("Deve criar núcleo leste")
    public void testNucleoLeste() {
        Nucleo nucleoLeste = new Nucleo(3, "Núcleo Leste", unidadeFlorestal);
        assertEquals("Núcleo Leste", nucleoLeste.getNome());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Nucleo(0, "Nucleo", unidadeFlorestal));
    }

    @Test
    @DisplayName("Deve falhar com nome vazio")
    public void testNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Nucleo(1, " ", unidadeFlorestal));
    }

    @Test
    @DisplayName("Deve falhar com unidade nula")
    public void testUnidadeNula() {
        assertThrows(NullPointerException.class, () -> new Nucleo(1, "Nucleo", null));
    }
}
