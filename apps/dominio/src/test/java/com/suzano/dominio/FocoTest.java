package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DisplayName("Testes da classe Foco")
public class FocoTest {

    private Foco foco;
    private UnidadeProdutiva unidadeProdutiva;
    private LocalDateTime timestamp;

    @BeforeEach
    public void setUp() {
        timestamp = LocalDateTime.of(2026, 2, 12, 10, 30);
        
        UnidadeFlorestal uf = new UnidadeFlorestal(1, "SP", "UF São Paulo");
        Nucleo nucleo = new Nucleo(1, "Núcleo Sul", uf);
        Fazenda fazenda = new Fazenda(1, "Fazenda Teste", "12.345.678/0001-90", 
            "Endereço Teste", nucleo);
        unidadeProdutiva = new UnidadeProdutiva(1, "UP 001", fazenda);
        
        foco = new Foco(1, -23.5, -46.6, "alto", "ativo", 
            timestamp, "copa", unidadeProdutiva);
    }

    @Test
    @DisplayName("Deve criar foco com valores corretos")
    public void testCriarFoco() {
        assertNotNull(foco);
        assertEquals(1, foco.getId());
        assertEquals(timestamp, foco.getIniciadoEm());
        assertEquals(-23.5, foco.getLatitude(), 0.01);
        assertEquals(-46.6, foco.getLongitude(), 0.01);
        assertEquals("alto", foco.getNivel());
        assertEquals(unidadeProdutiva, foco.getUnidadeProdutiva());
    }

    @Test
    @DisplayName("Deve inicializar finalizado_em como null")
    public void testFinalizadoEmNull() {
        assertNull(foco.getFinalizadoEm());
    }

    @Test
    @DisplayName("Deve inicializar lista de recursos vazia")
    public void testRecursosVazio() {
        assertNotNull(foco.getRecursosAtendimento());
        assertTrue(foco.getRecursosAtendimento().isEmpty());
    }

    @Test
    @DisplayName("Deve atualizar status")
    public void testAtualizarStatus() {
        String status = foco.atualizar_status();
        assertEquals("ativo", status);
    }

    @Test
    @DisplayName("Deve criar foco tipo rasteiro")
    public void testFocoTipoRasteiro() {
        Foco focoRasteiro = new Foco(2, -23.5, -46.6, "medio", "ativo", 
            timestamp, "rasteiro", unidadeProdutiva);
        assertEquals("rasteiro", focoRasteiro.getTipoDeIncendio());
    }

    @Test
    @DisplayName("Deve criar foco tipo subterrâneo")
    public void testFocoTipoSubterraneo() {
        Foco focoSubterraneo = new Foco(3, -23.5, -46.6, "baixo", "ativo", 
            timestamp, "subterraneo", unidadeProdutiva);
        assertEquals("subterraneo", focoSubterraneo.getTipoDeIncendio());
    }

    @Test
    @DisplayName("Deve criar foco com status controlado")
    public void testFocoStatusControlado() {
        Foco focoControlado = new Foco(4, -23.5, -46.6, "medio", "controlado", 
            timestamp, "copa", unidadeProdutiva);
        assertEquals("controlado", focoControlado.getStatus());
    }

    @Test
    @DisplayName("Deve retornar todos os getters corretamente")
    public void testGetters() {
        assertEquals(1, foco.getId());
        assertEquals(timestamp, foco.getIniciadoEm());
        assertEquals(-23.5, foco.getLatitude(), 0.01);
        assertEquals(-46.6, foco.getLongitude(), 0.01);
        assertEquals("alto", foco.getNivel());
        assertEquals(unidadeProdutiva, foco.getUnidadeProdutiva());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(0, -23.5, -46.6, "alto", "ativo",
            timestamp, "copa", unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com latitude invalida")
    public void testLatitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, 120.0, -46.6, "alto", "ativo",
            timestamp, "copa", unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com longitude invalida")
    public void testLongitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, -23.5, 200.0, "alto", "ativo",
            timestamp, "copa", unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com nivel vazio")
    public void testNivelVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, -23.5, -46.6, " ", "ativo",
            timestamp, "copa", unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com status vazio")
    public void testStatusVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, -23.5, -46.6, "alto", " ",
            timestamp, "copa", unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com iniciado_em nulo")
    public void testIniciadoEmNulo() {
        assertThrows(NullPointerException.class, () -> new Foco(1, -23.5, -46.6, "alto", "ativo",
            null, "copa", unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com tipo_de_incendio vazio")
    public void testTipoDeIncendioVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, -23.5, -46.6, "alto", "ativo",
            timestamp, " ", unidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com unidade produtiva nula")
    public void testUnidadeProdutivaNula() {
        assertThrows(NullPointerException.class, () -> new Foco(1, -23.5, -46.6, "alto", "ativo",
            timestamp, "copa", null));
    }
}
