package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReportTest {

    @Test
    void constructorSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        LocalDateTime inicio = LocalDateTime.of(2026, 2, 12, 10, 30);
        Ocorrencia ocorrencia = new Ocorrencia(1, "Incendio A", "aberta", inicio, 5, -23.5, -46.6, "alto", fazenda);
        Report report = new Report(1, "camera", inicio, ocorrencia);

        assertEquals(1, report.getId());
        assertEquals("camera", report.getTipo());
        assertEquals(inicio, report.getTimestamp());
        assertEquals(ocorrencia, report.getOcorrencia());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            LocalDateTime inicio = LocalDateTime.of(2026, 2, 12, 10, 30);
            Ocorrencia ocorrencia = new Ocorrencia(1, "Incendio A", "aberta", inicio, 5, -23.5, -46.6, "alto", fazenda);
            Report report = new Report(1, "camera", inicio, ocorrencia);
            assertEquals("satelite", report.getTipo());
        });
    }

    @Test
    void gettersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
        Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
        Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
        LocalDateTime inicio = LocalDateTime.of(2026, 2, 12, 11, 0);
        Ocorrencia ocorrencia = new Ocorrencia(2, "Incendio B", "aberta", inicio, 1, -10.0, -40.0, "medio", fazenda);
        Report report = new Report(2, "satelite", inicio, ocorrencia);

        assertEquals(2, report.getId());
        assertEquals("satelite", report.getTipo());
        assertEquals(inicio, report.getTimestamp());
        assertEquals(ocorrencia, report.getOcorrencia());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
            Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
            Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
            LocalDateTime inicio = LocalDateTime.of(2026, 2, 12, 11, 0);
            Ocorrencia ocorrencia = new Ocorrencia(2, "Incendio B", "aberta", inicio, 1, -10.0, -40.0, "medio", fazenda);
            Report report = new Report(2, "satelite", inicio, ocorrencia);
            assertEquals("camera", report.getTipo());
        });
    }

    @Test
    void settersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        LocalDateTime inicio = LocalDateTime.of(2026, 2, 12, 10, 30);
        Ocorrencia ocorrencia = new Ocorrencia(1, "Incendio A", "aberta", inicio, 5, -23.5, -46.6, "alto", fazenda);
        Report report = new Report(1, "camera", inicio, ocorrencia);

        report.setId(2);
        report.setTipo("satelite");
        LocalDateTime novo = LocalDateTime.of(2026, 2, 12, 12, 0);
        report.setTimestamp(novo);
        Ocorrencia outra = new Ocorrencia(2, "Incendio B", "aberta", inicio, 1, -20.0, -45.0, "medio", fazenda);
        report.setOcorrencia(outra);

        assertEquals(2, report.getId());
        assertEquals("satelite", report.getTipo());
        assertEquals(novo, report.getTimestamp());
        assertEquals(outra, report.getOcorrencia());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            LocalDateTime inicio = LocalDateTime.of(2026, 2, 12, 10, 30);
            Ocorrencia ocorrencia = new Ocorrencia(1, "Incendio A", "aberta", inicio, 5, -23.5, -46.6, "alto", fazenda);
            Report report = new Report(1, "camera", inicio, ocorrencia);
            report.setTipo("satelite");
            assertEquals("camera", report.getTipo());
        });
    }
}
