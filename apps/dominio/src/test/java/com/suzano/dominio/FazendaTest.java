package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes da classe Fazenda")
public class FazendaTest {

    private Fazenda fazenda;

    @BeforeEach
    public void setUp() {
        fazenda = new Fazenda(1, "Fazenda Santa Rita", "12.345.678/0001-90", 
            "Rodovia SP-100, km 45", 1);
    }

    @Test
    @DisplayName("Deve criar fazenda com valores corretos")
    public void testCriarFazenda() {
        assertNotNull(fazenda);
        assertEquals(1, fazenda.getId());
        assertEquals("Fazenda Santa Rita", fazenda.getNome());
        assertEquals("12.345.678/0001-90", fazenda.getCnpj());
        assertEquals("Rodovia SP-100, km 45", fazenda.getEndereco());
        assertEquals(1, fazenda.getIdNucleo());
    }

    @Test
    @DisplayName("Deve inicializar lista de unidades produtivas vazia")
    public void testUnidadesProdutivasVazio() {
        assertNotNull(fazenda.getIdUnidadesProdutivas());
        assertTrue(fazenda.getIdUnidadesProdutivas().isEmpty());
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
        assertEquals(1, fazenda.getIdNucleo());
    }

    @Test
    @DisplayName("Deve retornar lista de unidades produtivas")
    public void testGetUnidadesProdutivas() {
        assertNotNull(fazenda.getIdUnidadesProdutivas());
        assertEquals(0, fazenda.getIdUnidadesProdutivas().size());
    }

    @Test
    @DisplayName("Deve criar fazenda com outro CNPJ")
    public void testFazendaOutroCnpj() {
        Fazenda fazenda2 = new Fazenda(2, "Fazenda Boa Vista", "98.765.432/0001-10", 
            "Rodovia SP-200, km 30", 1);
        assertEquals("98.765.432/0001-10", fazenda2.getCnpj());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(0, "Fazenda", "12.345.678/0001-90",
            "Endereco", 1));
    }

    @Test
    @DisplayName("Deve falhar com nome vazio")
    public void testNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(1, " ", "12.345.678/0001-90",
            "Endereco", 1));
    }

    @Test
    @DisplayName("Deve falhar com cnpj vazio")
    public void testCnpjVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(1, "Fazenda", " ",
            "Endereco", 1));
    }

    @Test
    @DisplayName("Deve falhar com endereco vazio")
    public void testEnderecoVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(1, "Fazenda", "12.345.678/0001-90",
            " ", 1));
    }

    @Test
    @DisplayName("Deve falhar com id_nucleo invalido")
    public void testIdNucleoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Fazenda(1, "Fazenda", "12.345.678/0001-90",
            "Endereco", 0));
    }
}
