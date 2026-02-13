package com.suzano.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Foco {
    private int id;
    private double latitude;
    private double longitude;
    private String nivel;
    private String status;
    private LocalDateTime iniciado_em;
    private LocalDateTime finalizado_em;
    private String tipo_de_incendio;
    private UnidadeProdutiva unidadeProdutiva;
    private List<Recurso> recursosAtendimento;

    public Foco(int id, double latitude, double longitude, String nivel, String status, LocalDateTime iniciado_em, String tipo_de_incendio, UnidadeProdutiva unidadeProdutiva) {
        requirePositive("id", id);
        requireLatitude(latitude);
        requireLongitude(longitude);
        requireNonBlank("nivel", nivel);
        requireNonBlank("status", status);
        requireNonNull("iniciado_em", iniciado_em);
        requireNonBlank("tipo_de_incendio", tipo_de_incendio);
        requireNonNull("unidadeProdutiva", unidadeProdutiva);
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nivel = nivel;
        this.status = status;
        this.iniciado_em = iniciado_em;
        this.finalizado_em = null;
        this.tipo_de_incendio = tipo_de_incendio;
        this.unidadeProdutiva = unidadeProdutiva;
        this.recursosAtendimento = new ArrayList<>();
    }

    public int getId() { return id; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getNivel() { return nivel; }
    public String getStatus() { return status; }
    public LocalDateTime getIniciadoEm() { return iniciado_em; }
    public LocalDateTime getFinalizadoEm() { return finalizado_em; }
    public String getTipoDeIncendio() { return tipo_de_incendio; }
    public UnidadeProdutiva getUnidadeProdutiva() { return unidadeProdutiva; }
    public List<Recurso> getRecursosAtendimento() { return recursosAtendimento; }

    public String atualizar_status() {
        return this.status;
    }

    private static void requirePositive(String field, int value) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " deve ser maior que zero");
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

    private static void requireLatitude(double value) {
        if (value < -90.0 || value > 90.0) {
            throw new IllegalArgumentException("latitude fora do intervalo");
        }
    }

    private static void requireLongitude(double value) {
        if (value < -180.0 || value > 180.0) {
            throw new IllegalArgumentException("longitude fora do intervalo");
        }
    }
}