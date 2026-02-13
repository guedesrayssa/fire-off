package com.suzano.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class FocoTest {

    @Test
    void constructorSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
        LocalDateTime iniciado = LocalDateTime.of(2026, 2, 12, 10, 30);

        Foco foco = new Foco(1, 10.0, 20.0, "alto", Foco.Status.INICIADO, iniciado, "copa", unidadeProdutiva);

        assertEquals(1, foco.getId());
        assertEquals(10.0, foco.getLatitude(), 0.0001);
        assertEquals(20.0, foco.getLongitude(), 0.0001);
        assertEquals("alto", foco.getNivel());
        assertEquals(Foco.Status.INICIADO, foco.getStatus());
        assertEquals(iniciado, foco.getIniciadoEm());
        assertNull(foco.getFinalizadoEm());
        assertEquals("copa", foco.getTipoDeIncendio());
        assertEquals(unidadeProdutiva, foco.getUnidadeProdutiva());
        assertNotNull(foco.getRecursosAtendimento());
        assertTrue(foco.getRecursosAtendimento().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
            Foco foco = new Foco(1, 10.0, 20.0, "alto", Foco.Status.INICIADO, LocalDateTime.now(), "copa", unidadeProdutiva);
            assertEquals(Foco.Status.EM_ATENDIMENTO, foco.getStatus());
        });
    }

    @Test
    void gettersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
        Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
        Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(2, "UP B", fazenda);
        Foco foco = new Foco(2, 11.0, 21.0, "medio", Foco.Status.EM_ATENDIMENTO, LocalDateTime.now(), "rasteiro", unidadeProdutiva);

        assertEquals(2, foco.getId());
        assertEquals(11.0, foco.getLatitude(), 0.0001);
        assertEquals(21.0, foco.getLongitude(), 0.0001);
        assertEquals("medio", foco.getNivel());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(2, "MG", "UF Sul");
            Nucleo nucleo = new Nucleo(2, "Nucleo B", unidade);
            Fazenda fazenda = new Fazenda(2, "Fazenda B", "11.111.111/0001-11", "Rua 2", "Cidade B", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(2, "UP B", fazenda);
            Foco foco = new Foco(2, 11.0, 21.0, "medio", Foco.Status.EM_ATENDIMENTO, LocalDateTime.now(), "rasteiro", unidadeProdutiva);
            assertEquals(12.0, foco.getLatitude(), 0.0001);
        });
    }

    @Test
    void settersSuccess() {
        UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
        Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
        Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
        Foco foco = new Foco(1, 10.0, 20.0, "alto", Foco.Status.INICIADO, LocalDateTime.now(), "copa", unidadeProdutiva);

        foco.setId(2);
        foco.setLatitude(11.0);
        foco.setLongitude(21.0);
        foco.setNivel("medio");
        foco.setStatus(Foco.Status.EM_ATENDIMENTO);
        foco.setIniciadoEm(LocalDateTime.of(2026, 2, 12, 11, 0));
        foco.setFinalizadoEm(LocalDateTime.of(2026, 2, 12, 12, 0));
        foco.setTipoDeIncendio("rasteiro");
        foco.setUnidadeProdutiva(unidadeProdutiva);
        Recurso recurso = new Recurso(1, 4, "area", 10, 1.0, 2.0);
        List<Recurso> recursos = Arrays.asList(recurso);
        foco.setRecursosAtendimento(recursos);

        assertEquals(2, foco.getId());
        assertEquals(11.0, foco.getLatitude(), 0.0001);
        assertEquals(21.0, foco.getLongitude(), 0.0001);
        assertEquals("medio", foco.getNivel());
        assertEquals(Foco.Status.EM_ATENDIMENTO, foco.getStatus());
        assertEquals("rasteiro", foco.getTipoDeIncendio());
        assertEquals(recursos, foco.getRecursosAtendimento());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            UnidadeFlorestal unidade = new UnidadeFlorestal(1, "SP", "UF Norte");
            Nucleo nucleo = new Nucleo(1, "Nucleo A", unidade);
            Fazenda fazenda = new Fazenda(1, "Fazenda A", "00.000.000/0001-00", "Rua 1", "Cidade A", nucleo);
            UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva(1, "UP A", fazenda);
            Foco foco = new Foco(1, 10.0, 20.0, "alto", Foco.Status.INICIADO, LocalDateTime.now(), "copa", unidadeProdutiva);
            foco.setTipoDeIncendio("subterraneo");
            assertEquals("copa", foco.getTipoDeIncendio());
        });
    }
}
