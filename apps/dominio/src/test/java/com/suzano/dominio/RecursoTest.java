package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

@DisplayName("Testes da classe Recurso")
public class RecursoTest {

    private Recurso recurso;

    @BeforeEach
    public void setUp() {
        recurso = new Recurso(1, 10, "5km", 15, -23.5, -46.6);
    }

    @Test
    @DisplayName("Deve criar recurso com valores corretos")
    public void testCriarRecurso() {
        assertNotNull(recurso);
        assertEquals(1, recurso.getIdRecurso());
        assertEquals(10, recurso.getBrigadistas());
        assertEquals("5km", recurso.getAreaCobertura());
        assertEquals(15, recurso.getTempoPreparacao());
        assertEquals(-23.5, recurso.getLatitude(), 0.01);
        assertEquals(-46.6, recurso.getLongitude(), 0.01);
    }

    @Test
    @DisplayName("Deve retornar ID do recurso")
    public void testGetIdRecurso() {
        assertEquals(1, recurso.getIdRecurso());
    }

    @Test
    @DisplayName("Deve retornar quantidade de brigadistas")
    public void testGetBrigadistas() {
        assertEquals(10, recurso.getBrigadistas());
    }

    @Test
    @DisplayName("Deve retornar área de cobertura")
    public void testGetAreaCobertura() {
        assertEquals("5km", recurso.getAreaCobertura());
    }

    @Test
    @DisplayName("Deve retornar tempo de preparação")
    public void testGetTempoPreparacao() {
        assertEquals(15, recurso.getTempoPreparacao());
    }

    @Test
    @DisplayName("Deve retornar latitude")
    public void testGetLatitude() {
        assertEquals(-23.5, recurso.getLatitude(), 0.01);
    }

    @Test
    @DisplayName("Deve retornar longitude")
    public void testGetLongitude() {
        assertEquals(-46.6, recurso.getLongitude(), 0.01);
    }

    @Test
    @DisplayName("Deve atualizar brigadistas")
    public void testAtualizarBrigadista() {
        List resultado = recurso.atualizar_brigadista();
        assertNull(resultado);
    }

    @Test
    @DisplayName("Deve atualizar localização")
    public void testAtualizarLocalizacao() {
        List resultado = recurso.atualizar_localizacao();
        assertNull(resultado);
    }

    @Test
    @DisplayName("Deve criar recurso com 5 brigadistas")
    public void testRecursoPoucosBrigadistas() {
        Recurso recursoPequeno = new Recurso(2, 5, "3km", 10, -23.5, -46.6);
        assertEquals(5, recursoPequeno.getBrigadistas());
    }

    @Test
    @DisplayName("Deve criar recurso com 20 brigadistas")
    public void testRecursoMuitosBrigadistas() {
        Recurso recursoGrande = new Recurso(3, 20, "10km", 20, -23.5, -46.6);
        assertEquals(20, recursoGrande.getBrigadistas());
    }

    @Test
    @DisplayName("Deve criar recurso com tempo de preparação rápido")
    public void testRecursoPreparacaoRapida() {
        Recurso recursoRapido = new Recurso(4, 10, "5km", 5, -23.5, -46.6);
        assertEquals(5, recursoRapido.getTempoPreparacao());
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Recurso(0, 10, "5km", 15, -23.5, -46.6));
    }

    @Test
    @DisplayName("Deve falhar com brigadistas negativos")
    public void testBrigadistasNegativos() {
        assertThrows(IllegalArgumentException.class, () -> new Recurso(1, -1, "5km", 15, -23.5, -46.6));
    }

    @Test
    @DisplayName("Deve falhar com area de cobertura vazia")
    public void testAreaCoberturaVazia() {
        assertThrows(IllegalArgumentException.class, () -> new Recurso(1, 10, " ", 15, -23.5, -46.6));
    }

    @Test
    @DisplayName("Deve falhar com tempo de preparacao negativo")
    public void testTempoPreparacaoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Recurso(1, 10, "5km", -1, -23.5, -46.6));
    }

    @Test
    @DisplayName("Deve falhar com latitude invalida")
    public void testLatitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Recurso(1, 10, "5km", 15, 120.0, -46.6));
    }

    @Test
    @DisplayName("Deve falhar com longitude invalida")
    public void testLongitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Recurso(1, 10, "5km", 15, -23.5, 200.0));
    }
}
