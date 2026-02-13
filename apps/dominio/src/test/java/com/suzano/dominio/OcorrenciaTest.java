package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DisplayName("Testes da classe Ocorrencia")
public class OcorrenciaTest {

    private Ocorrencia ocorrencia;
    private LocalDateTime timestamp;

    @BeforeEach
    public void setUp() {
        timestamp = LocalDateTime.of(2026, 2, 12, 10, 30);
        ocorrencia = new Ocorrencia(1, "Incêndio Fazenda A", "aberta", 
            timestamp, 5, -23.5, -46.6, "alto", 1);
    }

    @Test
    @DisplayName("Deve criar ocorrência com valores corretos")
    public void testCriarOcorrencia() {
        assertNotNull(ocorrencia);
        assertEquals(1, ocorrencia.getId());
        assertEquals("Incêndio Fazenda A", ocorrencia.getNome());
        assertEquals("aberta", ocorrencia.getStatus());
        assertEquals(timestamp, ocorrencia.getIniciadoEm());
        assertEquals(5, ocorrencia.getCountReports());
        assertEquals(-23.5, ocorrencia.getLatitude(), 0.01);
        assertEquals(-46.6, ocorrencia.getLongitude(), 0.01);
        assertEquals("alto", ocorrencia.getNivel());
        assertEquals(1, ocorrencia.getIdFazenda());
    }

    @Test
    @DisplayName("Deve inicializar listas vazias de focos e reports")
    public void testListasVazias() {
        assertNotNull(ocorrencia.getIdFocos());
        assertNotNull(ocorrencia.getIdReports());
        assertTrue(ocorrencia.getIdFocos().isEmpty());
        assertTrue(ocorrencia.getIdReports().isEmpty());
    }

    @Test
    @DisplayName("Deve retornar encerrado_em como null inicialmente")
    public void testEncerradoEmNull() {
        assertNull(ocorrencia.getEncerradoEm());
    }

    @Test
    @DisplayName("Deve calcular distância")
    public void testCalcularDistancia() {
        int distancia = ocorrencia.calcularDistancia();
        assertEquals(0, distancia);
    }

    @Test
    @DisplayName("Deve retornar todos os getters corretamente")
    public void testGetters() {
        assertEquals(1, ocorrencia.getId());
        assertEquals("Incêndio Fazenda A", ocorrencia.getNome());
        assertEquals("aberta", ocorrencia.getStatus());
        assertEquals(timestamp, ocorrencia.getIniciadoEm());
        assertEquals(5, ocorrencia.getCountReports());
        assertEquals(-23.5, ocorrencia.getLatitude(), 0.01);
        assertEquals(-46.6, ocorrencia.getLongitude(), 0.01);
        assertEquals("alto", ocorrencia.getNivel());
        assertEquals(1, ocorrencia.getIdFazenda());
    }

    @Test
    @DisplayName("Deve criar ocorrência com nível baixo")
    public void testOcorrenciaNivelBaixo() {
        Ocorrencia ocorrenciaBaixa = new Ocorrencia(2, "Incêndio Pequeno", "aberta", 
            timestamp, 1, -23.5, -46.6, "baixo", 1);
        assertEquals("baixo", ocorrenciaBaixa.getNivel());
    }

    @Test
    @DisplayName("Deve criar ocorrência com nível médio")
    public void testOcorrenciaNivelMedio() {
        Ocorrencia ocorrenciaMedia = new Ocorrencia(3, "Incêndio Médio", "aberta", 
            timestamp, 3, -23.5, -46.6, "medio", 1);
        assertEquals("medio", ocorrenciaMedia.getNivel());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Ocorrencia(0, "Teste", "aberta",
            timestamp, 1, -23.5, -46.6, "alto", 1));
    }

    @Test
    @DisplayName("Deve falhar com nome nulo")
    public void testNomeNulo() {
        assertThrows(NullPointerException.class, () -> new Ocorrencia(1, null, "aberta",
            timestamp, 1, -23.5, -46.6, "alto", 1));
    }

    @Test
    @DisplayName("Deve falhar com status vazio")
    public void testStatusVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Ocorrencia(1, "Teste", " ",
            timestamp, 1, -23.5, -46.6, "alto", 1));
    }

    @Test
    @DisplayName("Deve falhar com iniciado_em nulo")
    public void testIniciadoEmNulo() {
        assertThrows(NullPointerException.class, () -> new Ocorrencia(1, "Teste", "aberta",
            null, 1, -23.5, -46.6, "alto", 1));
    }

    @Test
    @DisplayName("Deve falhar com count_reports negativo")
    public void testCountReportsNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Ocorrencia(1, "Teste", "aberta",
            timestamp, -1, -23.5, -46.6, "alto", 1));
    }

    @Test
    @DisplayName("Deve falhar com latitude invalida")
    public void testLatitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Ocorrencia(1, "Teste", "aberta",
            timestamp, 1, 120.0, -46.6, "alto", 1));
    }

    @Test
    @DisplayName("Deve falhar com longitude invalida")
    public void testLongitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Ocorrencia(1, "Teste", "aberta",
            timestamp, 1, -23.5, 200.0, "alto", 1));
    }

    @Test
    @DisplayName("Deve falhar com nivel vazio")
    public void testNivelVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Ocorrencia(1, "Teste", "aberta",
            timestamp, 1, -23.5, -46.6, " ", 1));
    }

    @Test
    @DisplayName("Deve falhar com id_fazenda invalido")
    public void testIdFazendaInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Ocorrencia(1, "Teste", "aberta",
            timestamp, 1, -23.5, -46.6, "alto", 0));
    }
}
