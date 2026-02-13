package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DisplayName("Testes da classe Foco")
public class FocoTest {

    private Foco foco;
    private int idUnidadeProdutiva;
    private LocalDateTime timestamp;

    @BeforeEach
    public void setUp() {
        timestamp = LocalDateTime.of(2026, 2, 12, 10, 30);
        idUnidadeProdutiva = 1;
        
        foco = new Foco(1, -23.5, -46.6, "alto", Foco.Status.EM_ATENDIMENTO, 
            timestamp, "copa", idUnidadeProdutiva);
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
        assertEquals(idUnidadeProdutiva, foco.getIdUnidadeProdutiva());
    }

    @Test
    @DisplayName("Deve inicializar finalizado_em como null")
    public void testFinalizadoEmNull() {
        assertNull(foco.getFinalizadoEm());
    }

    @Test
    @DisplayName("Deve inicializar lista de recursos vazia")
    public void testRecursosVazio() {
        assertNotNull(foco.getIdRecursosAtendimento());
        assertTrue(foco.getIdRecursosAtendimento().isEmpty());
    }

    @Test
    @DisplayName("Deve atualizar status")
    public void testAtualizarStatus() {
        Foco.Status statusAtualizado = foco.atualizar_status(Foco.Status.ENCERRADO);
        assertEquals(Foco.Status.ENCERRADO, statusAtualizado);
        assertEquals(Foco.Status.ENCERRADO, foco.getStatus());
    }

    @Test
    @DisplayName("Deve criar foco tipo rasteiro")
    public void testFocoTipoRasteiro() {
        Foco focoRasteiro = new Foco(2, -23.5, -46.6, "medio", Foco.Status.EM_ATENDIMENTO, 
            timestamp, "rasteiro", idUnidadeProdutiva);
        assertEquals("rasteiro", focoRasteiro.getTipoDeIncendio());
    }

    @Test
    @DisplayName("Deve criar foco tipo subterrâneo")
    public void testFocoTipoSubterraneo() {
        Foco focoSubterraneo = new Foco(3, -23.5, -46.6, "baixo", Foco.Status.EM_ATENDIMENTO, 
            timestamp, "subterraneo", idUnidadeProdutiva);
        assertEquals("subterraneo", focoSubterraneo.getTipoDeIncendio());
    }

    @Test
    @DisplayName("Deve criar foco com status encerrado")
    public void testFocoStatusEncerrado() {
        Foco focoEncerrado = new Foco(4, -23.5, -46.6, "medio", Foco.Status.ENCERRADO, 
            timestamp, "copa", idUnidadeProdutiva);
        assertEquals(Foco.Status.ENCERRADO, focoEncerrado.getStatus());
    }

    @Test
    @DisplayName("Deve atualizar de EM_ATENDIMENTO para ENCERRADO")
    public void testAtualizarParaEncerrado() {
        foco.atualizar_status(Foco.Status.ENCERRADO);
        assertEquals(Foco.Status.ENCERRADO, foco.getStatus());
        assertNotNull(foco.getFinalizadoEm());
    }

    @Test
    @DisplayName("Deve atualizar de EM_ATENDIMENTO para INICIADO")
    public void testAtualizarParaIniciado() {
        foco.atualizar_status(Foco.Status.INICIADO);
        assertEquals(Foco.Status.INICIADO, foco.getStatus());
    }

    @Test
    @DisplayName("Deve retornar todos os getters corretamente")
    public void testGetters() {
        assertEquals(1, foco.getId());
        assertEquals(timestamp, foco.getIniciadoEm());
        assertEquals(-23.5, foco.getLatitude(), 0.01);
        assertEquals(-46.6, foco.getLongitude(), 0.01);
        assertEquals("alto", foco.getNivel());
        assertEquals(idUnidadeProdutiva, foco.getIdUnidadeProdutiva());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(0, -23.5, -46.6, "alto", Foco.Status.EM_ATENDIMENTO,
            timestamp, "copa", idUnidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com latitude invalida")
    public void testLatitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, 120.0, -46.6, "alto", Foco.Status.EM_ATENDIMENTO,
            timestamp, "copa", idUnidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com longitude invalida")
    public void testLongitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, -23.5, 200.0, "alto", Foco.Status.EM_ATENDIMENTO,
            timestamp, "copa", idUnidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com nivel vazio")
    public void testNivelVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, -23.5, -46.6, " ", Foco.Status.EM_ATENDIMENTO,
            timestamp, "copa", idUnidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com status nulo")
    public void testStatusNulo() {
        assertThrows(NullPointerException.class, () -> foco.atualizar_status(null));
    }

    @Test
    @DisplayName("Deve falhar com iniciado_em nulo")
    public void testIniciadoEmNulo() {
        assertThrows(NullPointerException.class, () -> new Foco(1, -23.5, -46.6, "alto", Foco.Status.EM_ATENDIMENTO,
            null, "copa", idUnidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com tipo_de_incendio vazio")
    public void testTipoDeIncendioVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, -23.5, -46.6, "alto", Foco.Status.EM_ATENDIMENTO,
            timestamp, " ", idUnidadeProdutiva));
    }

    @Test
    @DisplayName("Deve falhar com id_unidade_produtiva invalido")
    public void testIdUnidadeProdutvivaInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Foco(1, -23.5, -46.6, "alto", Foco.Status.EM_ATENDIMENTO,
            timestamp, "copa", 0));
    }
}
