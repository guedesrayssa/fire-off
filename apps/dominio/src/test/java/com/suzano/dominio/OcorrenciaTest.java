package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class OcorrenciaTest {

    @Test
    void constructorSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        LocalDateTime inicio = LocalDateTime.of(2026, 2, 12, 10, 30);
        Ocorrencia ocorrencia = new Ocorrencia(1, "Incendio A", "aberta", inicio, 5, -23.5, -46.6, "alto", fazenda);

        assertEquals(1, ocorrencia.getId());
        assertEquals("Incendio A", ocorrencia.getNome());
        assertEquals("aberta", ocorrencia.getStatus());
        assertEquals(inicio, ocorrencia.getIniciadoEm());
        assertEquals(5, ocorrencia.getCountReports());
        assertEquals(-23.5, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-46.6, ocorrencia.getLongitude(), 0.0001);
        assertEquals("alto", ocorrencia.getNivel());
        assertEquals(fazenda, ocorrencia.getFazenda());
        assertNotNull(ocorrencia.getFocos());
        assertNotNull(ocorrencia.getReports());
        assertTrue(ocorrencia.getFocos().isEmpty());
        assertTrue(ocorrencia.getReports().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            Ocorrencia ocorrencia = new Ocorrencia(1, "Incendio A", "aberta", LocalDateTime.now(), 5, -23.5, -46.6, "alto", fazenda);
            assertEquals("Incendio B", ocorrencia.getNome());
        });
    }

    @Test
    void gettersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
        Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
        Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
        LocalDateTime inicio = LocalDateTime.of(2026, 2, 12, 11, 0);
        Ocorrencia ocorrencia = new Ocorrencia(2, "Incendio B", "aberta", inicio, 8, -10.0, -40.0, "medio", fazenda);

        assertEquals(2, ocorrencia.getId());
        assertEquals("Incendio B", ocorrencia.getNome());
        assertEquals(8, ocorrencia.getCountReports());
        assertEquals(-10.0, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-40.0, ocorrencia.getLongitude(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
            Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
            Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
            Ocorrencia ocorrencia = new Ocorrencia(2, "Incendio B", "aberta", LocalDateTime.now(), 8, -10.0, -40.0, "medio", fazenda);
            assertEquals(9, ocorrencia.getCountReports());
        });
    }

    @Test
    void settersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        Ocorrencia ocorrencia = new Ocorrencia(1, "Incendio A", "aberta", LocalDateTime.now(), 5, -23.5, -46.6, "alto", fazenda);

        ocorrencia.setId(2);
        ocorrencia.setNome("Incendio B");
        ocorrencia.setStatus("encerrada");
        ocorrencia.setIniciadoEm(LocalDateTime.of(2026, 2, 12, 12, 0));
        ocorrencia.setEncerradoEm(LocalDateTime.of(2026, 2, 12, 13, 0));
        ocorrencia.setCountReports(9);
        ocorrencia.setLatitude(-11.0);
        ocorrencia.setLongitude(-41.0);
        ocorrencia.setNivel("baixo");
        ocorrencia.setFazenda(fazenda);

        Foco foco = new Foco(1, 10.0, 20.0, "alto", Foco.Status.INICIADO, LocalDateTime.now(), "copa", new UnidadeProdutiva(1, "UP A", fazenda));
        Report report = new Report(1, "camera", LocalDateTime.now(), ocorrencia);
        List<Foco> focos = Arrays.asList(foco);
        List<Report> reports = Arrays.asList(report);
        ocorrencia.setFocos(focos);
        ocorrencia.setReports(reports);

        assertEquals(2, ocorrencia.getId());
        assertEquals("Incendio B", ocorrencia.getNome());
        assertEquals("encerrada", ocorrencia.getStatus());
        assertEquals(9, ocorrencia.getCountReports());
        assertEquals(-11.0, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-41.0, ocorrencia.getLongitude(), 0.0001);
        assertEquals("baixo", ocorrencia.getNivel());
        assertEquals(focos, ocorrencia.getFocos());
        assertEquals(reports, ocorrencia.getReports());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            Ocorrencia ocorrencia = new Ocorrencia(1, "Incendio A", "aberta", LocalDateTime.now(), 5, -23.5, -46.6, "alto", fazenda);
            ocorrencia.setStatus("em atendimento");
            assertEquals("aberta", ocorrencia.getStatus());
        });
    }
}
