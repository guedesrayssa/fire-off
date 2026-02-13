package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes da classe Fazenda")
public class FazendaTest {

    private Fazenda fazenda;
    private Nucleo nucleo;

    @BeforeEach
    public void setUp() {
        UnidadeFlorestal uf = new UnidadeFlorestal(1, "SP", "UF São Paulo");
        nucleo = new Nucleo(1, "Núcleo Sul", uf);
        fazenda = new Fazenda(1, "Fazenda Santa Rita", "12.345.678/0001-90", 
            "Rodovia SP-100, km 45", nucleo);
    }

    @Test
    @DisplayName("Deve criar fazenda com valores corretos")
    public void testCriarFazenda() {
        assertNotNull(fazenda);
        assertEquals(1, fazenda.getId());
        assertEquals("Fazenda Santa Rita", fazenda.getNome());
        assertEquals("12.345.678/0001-90", fazenda.getCnpj());
        assertEquals("Rodovia SP-100, km 45", fazenda.getEndereco());
        assertEquals(nucleo, fazenda.getNucleo());
    }

    @Test
    @DisplayName("Deve inicializar lista de unidades produtivas vazia")
    public void testUnidadesProdutivasVazio() {
        assertNotNull(fazenda.getUnidadesProdutivas());
        assertTrue(fazenda.getUnidadesProdutivas().isEmpty());
    }

    @Test
    @DisplayName("Deve retornar ID da fazenda")
    public void testGetId() {
        assertEquals(1, fazenda.getId());
    }

    @Test
    @DisplayName("Deve retornar nome da fazenda")
    public void testGetNome() {
        assertEquals("Fazenda Santa Rita", fazenda.getNome());
    }

    @Test
    @DisplayName("Deve retornar CNPJ da fazenda")
    public void testGetCnpj() {
        assertEquals("12.345.678/0001-90", fazenda.getCnpj());
    }

    @Test
    @DisplayName("Deve retornar endereço da fazenda")
    public void testGetEndereco() {
        assertEquals("Rodovia SP-100, km 45", fazenda.getEndereco());
    }

    @Test
    @DisplayName("Deve retornar núcleo relacionado")
    public void testGetNucleo() {
        assertEquals(nucleo, fazenda.getNucleo());
        assertEquals("Núcleo Sul", fazenda.getNucleo().getNome());
    }

    @Test
    @DisplayName("Deve retornar lista de unidades produtivas")
    public void testGetUnidadesProdutivas() {
        assertNotNull(fazenda.getUnidadesProdutivas());
        assertEquals(0, fazenda.getUnidadesProdutivas().size());
    }

    @Test
    @DisplayName("Deve criar fazenda com outro CNPJ")
    public void testFazendaOutroCnpj() {
        Fazenda fazenda2 = new Fazenda(2, "Fazenda Boa Vista", "98.765.432/0001-10", 
            "Rodovia SP-200, km 30", nucleo);
        assertEquals("98.765.432/0001-10", fazenda2.getCnpj());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(0, "Fazenda", "12.345.678/0001-90",
            "Endereco", nucleo));
    }

    @Test
    @DisplayName("Deve falhar com nome vazio")
    public void testNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(1, " ", "12.345.678/0001-90",
            "Endereco", nucleo));
    }

    @Test
    @DisplayName("Deve falhar com cnpj vazio")
    public void testCnpjVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(1, "Fazenda", " ",
            "Endereco", nucleo));
    }

    @Test
    @DisplayName("Deve falhar com endereco vazio")
    public void testEnderecoVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(1, "Fazenda", "12.345.678/0001-90",
            " ", nucleo));
    }

    @Test
    @DisplayName("Deve falhar com nucleo nulo")
    public void testNucleoNulo() {
        assertThrows(NullPointerException.class, () -> new Fazenda(1, "Fazenda", "12.345.678/0001-90",
            "Endereco", null));
    }
}
