package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DisplayName("Testes da classe Report")
public class ReportTest {

    private Report report;
    private Ocorrencia ocorrencia;
    private LocalDateTime timestamp;

    @BeforeEach
    public void setUp() {
        timestamp = LocalDateTime.of(2026, 2, 12, 10, 30);
        ocorrencia = new Ocorrencia(1, "Incêndio Fazenda A", "aberta", 
            timestamp, 5, -23.5, -46.6, "alto", 1);
        report = new Report(1, "0800", timestamp, ocorrencia);
    }

    @Test
    @DisplayName("Deve criar report com valores corretos")
    public void testCriarReport() {
        assertNotNull(report);
        assertEquals(1, report.getId());
        assertEquals("0800", report.getTipo());
        assertEquals(timestamp, report.getTimestamp());
        assertEquals(ocorrencia, report.getOcorrencia());
    }

    @Test
    @DisplayName("Deve retornar ID correto")
    public void testGetId() {
        assertEquals(1, report.getId());
    }

    @Test
    @DisplayName("Deve retornar tipo correto")
    public void testGetTipo() {
        assertEquals("0800", report.getTipo());
    }

    @Test
    @DisplayName("Deve retornar timestamp correto")
    public void testGetTimestamp() {
        assertEquals(timestamp, report.getTimestamp());
    }

    @Test
    @DisplayName("Deve retornar ocorrência relacionada")
    public void testGetOcorrencia() {
        assertEquals(ocorrencia, report.getOcorrencia());
        assertEquals(1, report.getOcorrencia().getId());
    }

    @Test
    @DisplayName("Deve criar report do tipo câmera")
    public void testReportTipoCamera() {
        Report reportCamera = new Report(2, "camera", timestamp, ocorrencia);
        assertEquals("camera", reportCamera.getTipo());
    }

    @Test
    @DisplayName("Deve criar report do tipo satélite")
    public void testReportTipoSatelite() {
        Report reportSatelite = new Report(3, "satelite", timestamp, ocorrencia);
        assertEquals("satelite", reportSatelite.getTipo());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Report(0, "0800", timestamp, ocorrencia));
    }

    @Test
    @DisplayName("Deve falhar com tipo nulo")
    public void testTipoNulo() {
        assertThrows(NullPointerException.class, () -> new Report(1, null, timestamp, ocorrencia));
    }

    @Test
    @DisplayName("Deve falhar com tipo vazio")
    public void testTipoVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Report(1, " ", timestamp, ocorrencia));
    }

    @Test
    @DisplayName("Deve falhar com timestamp nulo")
    public void testTimestampNulo() {
        assertThrows(NullPointerException.class, () -> new Report(1, "0800", null, ocorrencia));
    }

    @Test
    @DisplayName("Deve falhar com ocorrencia nula")
    public void testOcorrenciaNula() {
        assertThrows(NullPointerException.class, () -> new Report(1, "0800", timestamp, null));
    }
}
