package com.suzano.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

@DisplayName("Testes da classe Rastreador")
public class RastreadorTest {

    private Rastreador rastreador;

    @BeforeEach
    public void setUp() {
        rastreador = new Rastreador(1, -23.5, -46.6, 1);
    }

    @Test
    @DisplayName("Deve criar rastreador com valores corretos")
    public void testCriarRastreador() {
        assertNotNull(rastreador);
        assertEquals(1, rastreador.getId());
        assertEquals(-23.5, rastreador.getLatitude(), 0.01);
        assertEquals(-46.6, rastreador.getLongitude(), 0.01);
    }

    @Test
    @DisplayName("Deve inicializar lista de recursos vazia")
    public void testRecursosDisponiveisVazio() {
        assertNotNull(rastreador.getRecursosDisponiveis());
        assertTrue(rastreador.getRecursosDisponiveis().isEmpty());
    }

    @Test
    @DisplayName("Deve retornar ID do rastreador")
    public void testGetId() {
        assertEquals(1, rastreador.getId());
    }

    @Test
    @DisplayName("Deve retornar latitude")
    public void testGetLatitude() {
        assertEquals(-23.5, rastreador.getLatitude(), 0.01);
    }

    @Test
    @DisplayName("Deve retornar longitude")
    public void testGetLongitude() {
        assertEquals(-46.6, rastreador.getLongitude(), 0.01);
    }

    @Test
    @DisplayName("Deve atualizar disponibilidade de recursos")
    public void testAtualizarDisponibilidade() {
        List<Recurso> recursos = rastreador.atualizar_disponibilidade();
        assertNotNull(recursos);
        assertTrue(recursos.isEmpty());
    }

    @Test
    @DisplayName("Deve retornar lista de recursos disponíveis")
    public void testGetRecursosDisponiveis() {
        List<Recurso> recursos = rastreador.getRecursosDisponiveis();
        assertNotNull(recursos);
        assertEquals(0, recursos.size());
    }

    @Test
    @DisplayName("Deve criar rastreador em localização diferente")
    public void testRastreadorLocalizacaoDiferente() {
        Rastreador rastreador2 = new Rastreador(2, -22.9, -47.1, 2);
        assertEquals(2, rastreador2.getId());
        assertEquals(-22.9, rastreador2.getLatitude(), 0.01);
        assertEquals(-47.1, rastreador2.getLongitude(), 0.01);
    }

    @Test
    @DisplayName("Deve falhar com id invalido")
    public void testIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Rastreador(0, -23.5, -46.6, 1));
    }

    @Test
    @DisplayName("Deve falhar com id_local invalido")
    public void testIdLocalInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Rastreador(1, -23.5, -46.6, 0));
    }

    @Test
    @DisplayName("Deve falhar com latitude invalida")
    public void testLatitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Rastreador(1, 120.0, -46.6, 1));
    }

    @Test
    @DisplayName("Deve falhar com longitude invalida")
    public void testLongitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Rastreador(1, -23.5, 200.0, 1));
    }
}
