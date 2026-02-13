package com.suzano.dominio;

import java.time.LocalDateTime;

public class InfosAmbientais {
    private int id;
    private LocalDateTime data_coleta;
    private String bioma;
    private String topografia;
    private String historico_temperatura;
    private String historico_incendios;
    private String historico_chuvas;
    private double ima;
    private UnidadeProdutiva unidadeProdutiva;

    public InfosAmbientais(int id, LocalDateTime data_coleta, String bioma, String topografia, String historico_temperatura, String historico_incendios, String historico_chuvas, double ima, UnidadeProdutiva unidadeProdutiva) {
        requirePositive("id", id);
        requireNonNull("data_coleta", data_coleta);
        requireNonBlank("bioma", bioma);
        requireNonBlank("topografia", topografia);
        requireNonBlank("historico_temperatura", historico_temperatura);
        requireNonBlank("historico_incendios", historico_incendios);
        requireNonBlank("historico_chuvas", historico_chuvas);
        requireNonNegative("ima", ima);
        requireNonNull("unidadeProdutiva", unidadeProdutiva);
        this.id = id;
        this.data_coleta = data_coleta;
        this.bioma = bioma;
        this.topografia = topografia;
        this.historico_temperatura = historico_temperatura;
        this.historico_incendios = historico_incendios;
        this.historico_chuvas = historico_chuvas;
        this.ima = ima;
        this.unidadeProdutiva = unidadeProdutiva;
    }

    public int getId() { return id; }
    public LocalDateTime getDataColeta() { return data_coleta; }
    public String getBioma() { return bioma; }
    public String getTopografia() { return topografia; }
    public String getHistoricoTemperatura() { return historico_temperatura; }
    public String getHistoricoIncendios() { return historico_incendios; }
    public String getHistoricoChuvas() { return historico_chuvas; }
    public double getIma() { return ima; }
    public UnidadeProdutiva getUnidadeProdutiva() { return unidadeProdutiva; }

    private static void requirePositive(String field, int value) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " deve ser maior que zero");
        }
    }

    private static void requireNonNegative(String field, double value) {
        if (value < 0) {
            throw new IllegalArgumentException(field + " nao pode ser negativo");
        }
    }

    private static void requireNonBlank(String field, String value) {
        if (value == null) {
            throw new NullPointerException(field + " nao pode ser nulo");
        }
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " nao pode ser vazio");
        }
    }

    private static void requireNonNull(String field, Object value) {
        if (value == null) {
            throw new NullPointerException(field + " nao pode ser nulo");
        }
    }
}